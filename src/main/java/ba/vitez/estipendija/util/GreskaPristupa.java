package ba.vitez.estipendija.util;

/** Korisnik nema pravo na ovu radnju. */
public class GreskaPristupa extends GreskaAplikacije {

    public GreskaPristupa(String poruka) {
        super(poruka, 403);
    }
}
