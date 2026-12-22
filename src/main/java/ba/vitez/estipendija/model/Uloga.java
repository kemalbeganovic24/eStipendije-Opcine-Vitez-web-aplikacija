package ba.vitez.estipendija.model;

/** Uloga korisnika. Nazivi konstanti su isti kao u bazi. */
public enum Uloga {
    ADMIN("Administrator"),
    KOMISIJA("Član komisije"),
    STUDENT("Student");

    private final String naziv;

    Uloga(String naziv) {
        this.naziv = naziv;
    }

    /** Naziv za prikaz korisniku. */
    public String getNaziv() {
        return naziv;
    }
}
