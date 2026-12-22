package ba.vitez.estipendija.model;

/** Vrsta bankovnog računa. Nazivi konstanti su isti kao u bazi. */
public enum VrstaRacuna {
    DOMACI("Domaći račun"),
    IBAN("IBAN");

    private final String naziv;

    VrstaRacuna(String naziv) {
        this.naziv = naziv;
    }

    /** Naziv za prikaz korisniku. */
    public String getNaziv() {
        return naziv;
    }
}
