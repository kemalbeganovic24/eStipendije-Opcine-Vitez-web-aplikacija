package ba.vitez.estipendija.model;

/** Status priloženog dokumenta. Nazivi konstanti su isti kao u bazi. */
public enum StatusDokumenta {
    NA_CEKANJU("Čeka pregled"),
    ODOBREN("Odobren"),
    ODBIJEN("Odbijen"),
    DOPUNA_TRAZENA("Tražena dopuna");

    private final String naziv;

    StatusDokumenta(String naziv) {
        this.naziv = naziv;
    }

    /** Naziv za prikaz korisniku. */
    public String getNaziv() {
        return naziv;
    }
}
