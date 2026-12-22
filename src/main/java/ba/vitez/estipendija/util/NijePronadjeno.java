package ba.vitez.estipendija.util;

/** Podatak ne postoji ili ga korisnik ne smije vidjeti. */
public class NijePronadjeno extends GreskaAplikacije {

    public NijePronadjeno(String poruka) {
        super(poruka, 404);
    }
}
