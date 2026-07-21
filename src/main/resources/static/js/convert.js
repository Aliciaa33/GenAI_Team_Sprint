document.getElementById('conversion-form').addEventListener('submit', async event => {
  event.preventDefault();
  const form = event.target;
  const result = document.getElementById('conversion-result');
  const base = form.base.value;
  const quote = form.quote.value;
  const amount = form.amount.value;

  result.textContent = 'Calculating…';
  result.classList.remove('err');

  try {
    const response = await fetch(`/api/convert?base=${base}&quote=${quote}&amount=${amount}`);
    const body = await response.json();
    if (!response.ok) throw new Error(body.error || `HTTP ${response.status}`);

    result.textContent = `${body.amount} ${base} → ${body.converted} ${quote} at ${body.rate}. `
      + `Fee: ${body.fee} ${base}; total: ${body.total} ${base}.`;
  } catch (error) {
    result.textContent = `Could not calculate: ${error.message}`;
    result.classList.add('err');
  }
});
