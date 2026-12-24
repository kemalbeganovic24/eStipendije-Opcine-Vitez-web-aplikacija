/**
 * Svijetla i tamna tema. Izbor se pamti u ovom pregledniku.
 * Učitava se u <head> prije sadržaja, da stranica ne bljesne u pogrešnoj temi.
 */
(() => {
  const KLJUC = 'estipendija-tema';
  const korijen = document.documentElement;

  // Pristup pohrani može biti zabranjen (npr. privatni prozor); tada tema važi samo za ovu stranicu.
  const procitaj = () => { try { return localStorage.getItem(KLJUC); } catch { return null; } };
  const zapamti = (tema) => { try { localStorage.setItem(KLJUC, tema); } catch { /* nije važno */ } };

  const postavi = (tema) => {
    korijen.dataset.tema = tema;
    document.querySelectorAll('[data-promijeni-temu]').forEach((dugme) => {
      dugme.textContent = tema === 'tamna' ? 'Svijetla tema' : 'Tamna tema';
    });
  };

  postavi(procitaj() === 'tamna' ? 'tamna' : 'svijetla');

  document.addEventListener('DOMContentLoaded', () => {
    postavi(korijen.dataset.tema); // sada postoje i dugmad
    document.addEventListener('click', (dogadjaj) => {
      if (!dogadjaj.target.closest('[data-promijeni-temu]')) return;
      const nova = korijen.dataset.tema === 'tamna' ? 'svijetla' : 'tamna';
      postavi(nova);
      zapamti(nova);
    });
  });
})();
