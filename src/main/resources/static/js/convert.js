async function loadPairs() {
  const pairSelect = document.getElementById('convert-pair');
  const status = document.getElementById('convert-status');

  try {
    const res = await fetch('/api/rates');
    if (!res.ok) throw new Error('HTTP ' + res.status);

    const rates = await res.json();
    if (rates.length === 0) {
      pairSelect.innerHTML = '<option value="">No pairs</option>';
      pairSelect.disabled = true;
      status.textContent = 'No tradeable pairs are available.';
      return;
    }

    pairSelect.disabled = false;
    pairSelect.innerHTML = rates.map(rate => {
      const pair = `${rate.base}/${rate.quote}`;
      const selected = pair === 'EUR/USD' ? ' selected' : '';
      return `<option value="${pair}"${selected}>${pair}</option>`;
    }).join('');
    status.textContent = 'Pick a pair and amount to run a conversion.';
    status.classList.remove('err');
  } catch (err) {
    pairSelect.innerHTML = '<option value="">Could not load</option>';
    pairSelect.disabled = true;
    status.textContent = 'Could not load pairs. (' + err.message + ')';
    status.classList.add('err');
  }
}

async function convertAmount(event) {
  event.preventDefault();

  const form = event.target;
  const status = document.getElementById('convert-status');
  const result = document.getElementById('convert-result');
  const [base, quote] = form.pair.value.split('/');
  const amount = form.amount.value.trim();

  if (!base || !quote) {
    result.hidden = true;
    status.textContent = 'Choose a pair first.';
    status.classList.add('err');
    return;
  }

  try {
    const params = new URLSearchParams({ base, quote, amount });
    const res = await fetch('/api/convert?' + params.toString());
    const payload = await res.json();
    if (!res.ok) {
      throw new Error(payload.error || ('HTTP ' + res.status));
    }

    await recordTransfer(payload.base, payload.quote, payload.amount);

    result.hidden = false;
    result.innerHTML = `
      <h3>${payload.base}/${payload.quote}</h3>
      <p class="lede">Converted: <span class="mono">${Number(payload.converted).toFixed(2)} ${payload.quote}</span></p>
      <p class="status">Rate: <span class="mono">${Number(payload.rate).toFixed(4)}</span></p>
      <p class="status">Fee: <span class="mono">${Number(payload.fee).toFixed(2)} ${payload.base}</span></p>
      <p class="status">Total charge: <span class="mono">${Number(payload.total).toFixed(2)} ${payload.base}</span></p>`;
    status.textContent = `Converted ${Number(payload.amount).toFixed(2)} ${payload.base}.`;
    status.classList.remove('err');
  } catch (err) {
    result.hidden = true;
    status.textContent = 'Could not convert: ' + err.message;
    status.classList.add('err');
  }
}

async function recordTransfer(base, quote, amount) {
  const res = await fetch('/api/transfers', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ base, quote, amount })
  });

  if (!res.ok) {
    const payload = await res.json().catch(() => ({}));
    throw new Error(payload.error || ('HTTP ' + res.status));
  }
}

loadPairs();
document.getElementById('convert-form').addEventListener('submit', convertAmount);