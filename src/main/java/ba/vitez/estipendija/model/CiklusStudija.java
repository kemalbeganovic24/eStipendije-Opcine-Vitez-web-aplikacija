package ba.vitez.estipendija.model;

/** Ciklus studija. Nazivi konstanti su isti kao u bazi. */
public enum CiklusStudija {
    I("I ciklus"),
    II("II ciklus"),
    III("III ciklus");

    private final String naziv;

    CiklusStudija(String naziv) {
        this.naziv = naziv;
    }

    /** Naziv za prikaz korisniku. */
    public String getNaziv() {
        return naziv;
    }
}
