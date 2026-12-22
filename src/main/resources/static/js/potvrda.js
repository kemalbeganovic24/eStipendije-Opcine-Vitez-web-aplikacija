/** Prije slanja forme s atributom data-potvrda traži potvrdu (npr. brisanje). */
document.addEventListener('submit', (dogadjaj) => {
  const pitanje = dogadjaj.target.dataset.potvrda;
  if (pitanje && !window.confirm(pitanje)) dogadjaj.preventDefault();
});
