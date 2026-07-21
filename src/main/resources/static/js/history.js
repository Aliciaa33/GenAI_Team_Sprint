async function loadHistory() {
  const rows = document.getElementById('transfer-rows');
  const status = document.getElementById('history-status');
  try {
    const response = await fetch('/api/transfers');
    if (!response.ok) throw new Error(`HTTP ${response.status}`);
    const transfers = await response.json();

    if (transfers.length === 0) {
      rows.innerHTML = '<tr><td colspan="6" class="status">No transfers found.</td></tr>';
      return;
    }

    rows.innerHTML = transfers.map(transfer => `
      <tr>
        <td>${new Date(transfer.executedAt).toLocaleString()}</td>
        <td>${transfer.fromAccount}</td>
        <td>${transfer.toAccount}</td>
        <td>${transfer.amount}</td>
        <td class="mono">${transfer.currencyCode}</td>
        <td>${transfer.status}</td>
      </tr>`).join('');
    status.textContent = `${transfers.length} transfers loaded, newest first.`;
    status.classList.remove('err');
  } catch (error) {
    rows.innerHTML = '<tr><td colspan="6" class="status err">Could not load transfer history.</td></tr>';
    status.textContent = error.message;
    status.classList.add('err');
  }
}

loadHistory();
