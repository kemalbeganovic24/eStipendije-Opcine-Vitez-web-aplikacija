package ba.vitez.estipendija.model;

/** Status konkursa. Nazivi konstanti su isti kao u bazi. */
public enum StatusKonkursa {
    NACRT("Nacrt"),
    OTVOREN("Otvoren"),
    ZATVOREN("Zatvoren"),
    OBJAVLJEN("Objavljen"),
    ARHIVIRAN("Arhiviran");

    private final String naziv;

    StatusKonkursa(String naziv) {
        this.naziv = naziv;
    }

    /** Naziv za prikaz korisniku. */
    public String getNaziv() {
        return naziv;
    }
}
