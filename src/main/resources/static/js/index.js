let latestRates = [];

async function loadRates() {
  const rows = document.getElementById('rows');
  const status = document.getElementById('status');
  const lookupStatus = document.getElementById('lookup-status');
  try {
    const res = await fetch('/api/rates');
    if (!res.ok) throw new Error('HTTP ' + res.status);
    const rates = await res.json();
    latestRates = rates;
    populatePairSelector(rates);

    if (rates.length === 0) {
      rows.innerHTML = '<tr><td colspan="4" class="status">No rates found.</td></tr>';
      status.textContent = '0 rates loaded from the database.';
      lookupStatus.textContent = 'No pairs available to look up.';
      status.classList.remove('err');
      lookupStatus.classList.remove('err');
      return;
    }

    rows.innerHTML = rates.map(rate => `
      <tr>
        <td class="mono">${rate.base}</td>
        <td class="mono">${rate.quote}</td>
        <td>${Number(rate.rate).toFixed(4)}</td>
        <td class="mono">${rate.rateDate}</td>
      </tr>`).join('');
    status.textContent = `${rates.length} latest rates loaded from the database.`;
    status.classList.remove('err');
    lookupStatus.classList.remove('err');
    lookupRateForSelectedPair();
  } catch (err) {
    rows.innerHTML = '<tr><td colspan="4" class="status err">Could not load rates.</td></tr>';
    status.textContent = 'Is the app running and the database seeded? Try /api/health/db. (' + err.message + ')';
    status.classList.add('err');
    lookupStatus.textContent = 'Could not load pair choices. (' + err.message + ')';
    lookupStatus.classList.add('err');
  }
}

function populatePairSelector(rates) {
  const pairSelect = document.getElementById('pair-select');
  const lookupStatus = document.getElementById('lookup-status');

  if (rates.length === 0) {
    pairSelect.innerHTML = '<option value="">No pairs</option>';
    pairSelect.disabled = true;
    return;
  }

  pairSelect.disabled = false;
  pairSelect.innerHTML = rates.map(rate => {
    const pair = `${rate.base}/${rate.quote}`;
    const selected = pair === 'EUR/USD' ? ' selected' : '';
    return `<option value="${pair}"${selected}>${pair}</option>`;
  }).join('');
  lookupStatus.textContent = 'Select a pair to load one latest rate.';
}

async function lookupRateForSelectedPair(event) {
  if (event) {
    event.preventDefault();
  }

  const pairSelect = document.getElementById('pair-select');
  const lookupStatus = document.getElementById('lookup-status');
  const lookupResult = document.getElementById('lookup-result');
  const selectedPair = pairSelect.value;

  if (!selectedPair) {
    lookupResult.hidden = true;
    lookupStatus.textContent = 'No pair selected.';
    return;
  }

  const [base, quote] = selectedPair.split('/');

  try {
    const res = await fetch(`/api/rates/${base}/${quote}`);
    const payload = await res.json();
    if (!res.ok) {
      throw new Error(payload.error || ('HTTP ' + res.status));
    }

    lookupResult.hidden = false;
    lookupResult.innerHTML = `
      <h3>${payload.base}/${payload.quote}</h3>
      <p class="lede">Latest rate: <span class="mono">${Number(payload.rate).toFixed(4)}</span></p>
      <p class="status">Rate date: <span class="mono">${payload.rateDate}</span></p>`;
    lookupStatus.textContent = `Loaded ${payload.base}/${payload.quote}.`;
    lookupStatus.classList.remove('err');
  } catch (err) {
    lookupResult.hidden = true;
    lookupStatus.textContent = 'Could not load pair: ' + err.message;
    lookupStatus.classList.add('err');
  }
}

loadRates();
document.getElementById('lookup-form').addEventListener('submit', lookupRateForSelectedPair);