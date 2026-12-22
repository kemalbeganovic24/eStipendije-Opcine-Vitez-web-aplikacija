package ba.vitez.estipendija.model;

/** Vrsta mjesečnog primanja. Nazivi konstanti su isti kao u bazi. */
public enum VrstaPrimanja {
    PLATA("Plata"),
    PENZIJA("Penzija"),
    SOCIJALNA_POMOC("Socijalna pomoć"),
    HONORAR("Honorar"),
    OSTALO("Ostalo");

    private final String naziv;

    VrstaPrimanja(String naziv) {
        this.naziv = naziv;
    }

    /** Naziv za prikaz korisniku. */
    public String getNaziv() {
        return naziv;
    }
}
