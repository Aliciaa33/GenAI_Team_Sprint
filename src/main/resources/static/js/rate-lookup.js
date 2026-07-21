// Home-page single-pair lookup: GET /api/rates/{base}/{quote}.
document.getElementById('rate-lookup-form').addEventListener('submit', async event => {
  event.preventDefault();
  const base = document.getElementById('base').value;
  const quote = document.getElementById('quote').value;
  const result = document.getElementById('rate-result');

  result.textContent = 'Loading…';
  result.classList.remove('err');

  try {
    const response = await fetch(`/api/rates/${base}/${quote}`);
    const body = await response.json();
    if (!response.ok) throw new Error(body.error || `HTTP ${response.status}`);

    result.textContent = `${body.base}/${body.quote}: ${body.rate} (${body.rateDate})`;
  } catch (error) {
    result.textContent = `Could not find this rate: ${error.message}`;
    result.classList.add('err');
  }
});
