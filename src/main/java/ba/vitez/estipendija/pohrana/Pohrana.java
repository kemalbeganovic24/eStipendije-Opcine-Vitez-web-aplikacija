package ba.vitez.estipendija.pohrana;

/**
 * Pohrana PDF datoteka. U bazi je samo ključ (npr. prijava-5/uuid.pdf), isti oblik kao u desktop aplikaciji.
 * Preglednik nikad ne pristupa pohrani direktno, nego preko kontrolera koji provjerava pravo pristupa.
 */
public interface Pohrana {

    void sacuvaj(String kljuc, byte[] sadrzaj);

    /** Vraća sadržaj ili null ako datoteka ne postoji. */
    byte[] procitaj(String kljuc);

    void obrisi(String kljuc);
}
