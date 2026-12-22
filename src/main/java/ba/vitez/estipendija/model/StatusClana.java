package ba.vitez.estipendija.model;

/** Status člana domaćinstva. Nazivi konstanti su isti kao u bazi. */
public enum StatusClana {
    ZAPOSLEN("Zaposlen"),
    PENZIONER("Penzioner"),
    NEZAPOSLEN("Nezaposlen"),
    STUDENT_UCENIK("Student ili učenik"),
    DIJETE("Dijete"),
    OSTALO("Ostalo");

    private final String naziv;

    StatusClana(String naziv) {
        this.naziv = naziv;
    }

    /** Naziv za prikaz korisniku. */
    public String getNaziv() {
        return naziv;
    }
}
