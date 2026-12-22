package ba.vitez.estipendija.service;

import ba.vitez.estipendija.dao.AuditDao;
import ba.vitez.estipendija.dao.KorisnikDao;
import ba.vitez.estipendija.model.Korisnik;
import ba.vitez.estipendija.util.GreskaUnosa;
import ba.vitez.estipendija.util.Lozinke;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

/** Prijava, odjava i provjera sesije. Računi su isti kao u desktop aplikaciji. */
@Service
public class AuthService {

    public static final String SESIJA_ID = "korisnikId";
    private static final String SESIJA_HASH = "lozinkaHash";
    private static final int NAJVISE_POKUSAJA = 5;
    private static final int MINUTA_ZAKLJUCANO = 15;

    /** Poredi se i kad korisnik ne postoji, da trajanje odgovora ne otkrije koja imena postoje. */
    private static final String LAZNI_HASH = Lozinke.hashiraj("nepostojeci-korisnik");

    private final KorisnikDao korisnici;
    private final AuditDao audit;

    public AuthService(KorisnikDao korisnici, AuditDao audit) {
        this.korisnici = korisnici;
        this.audit = audit;
    }

    /**
     * Provjerava lozinku i otvara sesiju; za neuspjeh baca GreskaUnosa.
     * Namjerno nije u transakciji: neuspjeli pokušaj mora ostati zapisan i kad se baci greška.
     */
    public void prijavi(String korisnickoIme, String lozinka, HttpServletRequest zahtjev) {
        if (korisnickoIme.isBlank() || lozinka.isEmpty()) {
            throw new GreskaUnosa("Unesite korisničko ime i lozinku.");
        }
        Korisnik racun = korisnici.nadjiZaPrijavu(korisnickoIme.strip());
        boolean tacna = Lozinke.odgovara(lozinka, racun == null ? LAZNI_HASH : racun.getLozinkaHash());

        if (racun == null) {
            audit.zapisi(null, "LOGIN_FAILED", "korisnici", null, "Nepoznato korisničko ime");
            throw new GreskaUnosa("Korisničko ime ili lozinka nisu ispravni.");
        }
        long id = racun.getId();
        if (!racun.isAktivan()) {
            audit.zapisi(id, "LOGIN_FAILED", "korisnici", id, "Deaktiviran račun");
            throw new GreskaUnosa("Korisničko ime ili lozinka nisu ispravni.");
        }
        if (racun.isZakljucan()) {
            audit.zapisi(id, "LOGIN_FAILED", "korisnici", id, "Račun je zaključan");
            throw new GreskaUnosa("Račun je privremeno zaključan zbog previše pokušaja. Pokušajte kasnije.");
        }
        if (!tacna) {
            korisnici.zabiljeziNeuspjeh(id, NAJVISE_POKUSAJA, MINUTA_ZAKLJUCANO);
            audit.zapisi(id, "LOGIN_FAILED", "korisnici", id, "Pogrešna lozinka");
            throw new GreskaUnosa("Korisničko ime ili lozinka nisu ispravni.");
        }
        if (!korisnici.zabiljeziUspjeh(id)) {
            throw new GreskaUnosa("Prijava trenutno nije moguća. Pokušajte kasnije.");
        }
        audit.zapisi(id, "LOGIN", "korisnici", id, "Uspješna prijava");

        HttpSession sesija = zahtjev.getSession(true);
        zahtjev.changeSessionId(); // novi ID sesije sprečava podmetanje tuđe sesije
        sesija.setAttribute(SESIJA_ID, id);
        sesija.setAttribute(SESIJA_HASH, racun.getLozinkaHash());
    }

    /**
     * Vraća korisnika iz sesije ili null ako je račun deaktiviran ili je lozinka promijenjena
     * (na webu ili u desktopu), pa sesija više ne važi.
     */
    public Korisnik izSesije(HttpSession sesija) {
        Korisnik racun = korisnici.nadjiAktivnog((Long) sesija.getAttribute(SESIJA_ID));
        return racun != null && racun.getLozinkaHash().equals(sesija.getAttribute(SESIJA_HASH)) ? racun : null;
    }

    public void odjavi(Korisnik korisnik, HttpSession sesija) {
        audit.zapisi(korisnik.getId(), "LOGOUT", "korisnici", korisnik.getId(), "Odjava");
        sesija.invalidate();
    }
}
