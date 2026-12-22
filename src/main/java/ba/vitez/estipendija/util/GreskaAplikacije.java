package ba.vitez.estipendija.util;

/** Greška čiju poruku korisnik smije vidjeti. */
public abstract class GreskaAplikacije extends RuntimeException {

    private final int status;

    protected GreskaAplikacije(String poruka, int status) {
        super(poruka);
        this.status = status;
    }

    /** HTTP status odgovora. */
    public int getStatus() {
        return status;
    }
}
