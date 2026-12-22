package ba.vitez.estipendija.model;

/** Srodstvo člana domaćinstva; STUDENT je podnosilac prijave. Nazivi konstanti su isti kao u bazi. */
public enum Srodstvo {
    STUDENT("Podnosilac"),
    OTAC("Otac"),
    MAJKA("Majka"),
    BRAT("Brat"),
    SESTRA("Sestra"),
    SUPRUZNIK("Supružnik"),
    DIJETE("Dijete"),
    DJED_NANA("Djed ili nana"),
    DRUGO("Drugo");

    private final String naziv;

    Srodstvo(String naziv) {
        this.naziv = naziv;
    }

    /** Naziv za prikaz korisniku. */
    public String getNaziv() {
        return naziv;
    }
}
