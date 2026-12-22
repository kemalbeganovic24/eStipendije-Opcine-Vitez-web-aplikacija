package ba.vitez.estipendija.model;

/** Status prijave na konkurs. Nazivi konstanti su isti kao u bazi. */
public enum StatusPrijave {
    DRAFT("Nacrt"),
    PODNESENA("Podnesena"),
    U_PROVJERI("U provjeri"),
    DOPUNA_TRAZENA("Tražena dopuna"),
    PROVJERENA("Provjerena"),
    BODOVANA("Bodovana"),
    NA_RANG_LISTI("Na rang-listi"),
    ODOBRENA("Odobrena"),
    ODBIJENA("Odbijena"),
    ZALBA("Žalba"),
    KONACNA("Konačna"),
    POVUCENA("Povučena");

    private final String naziv;

    StatusPrijave(String naziv) {
        this.naziv = naziv;
    }

    /** Naziv za prikaz korisniku. */
    public String getNaziv() {
        return naziv;
    }
}
