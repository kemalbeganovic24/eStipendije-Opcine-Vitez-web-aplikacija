package ba.vitez.estipendija.util;

/** Neispravan unos: forma se ponovo prikazuje s porukom i unesenim vrijednostima. */
public class GreskaUnosa extends GreskaAplikacije {

    public GreskaUnosa(String poruka) {
        super(poruka, 422);
    }
}
