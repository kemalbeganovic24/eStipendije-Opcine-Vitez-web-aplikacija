package ba.vitez.estipendija.service;

import ba.vitez.estipendija.dao.AuditDao;
import ba.vitez.estipendija.dao.KorisnikDao;
import ba.vitez.estipendija.model.Korisnik;
import ba.vitez.estipendija.model.Uloga;
import ba.vitez.estipendija.util.GreskaUnosa;
import ba.vitez.estipendija.util.Lozinke;
import ba.vitez.estipendija.util.NijePronadjeno;
import ba.vitez.estipendija.util.Validacija;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/** Administracija korisničkih računa. */
@Service
public class KorisnikService {

    /** Studenti se registruju sami, pa ih administrator ne kreira. */
    public static final List<Uloga> SLUZBENE_ULOGE = List.of(Uloga.KOMISIJA, Uloga.ADMIN);

    private final KorisnikDao korisnici;
    private final AuditDao audit;

    public KorisnikService(KorisnikDao korisnici, AuditDao audit) {
        this.korisnici = korisnici;
        this.audit = audit;
    }

    public List<Korisnik> lista(String pojam, Uloga uloga) {
        return korisnici.nadjiSve(pojam.strip(), uloga);
    }

    public Korisnik nadji(long id) {
        Korisnik korisnik = korisnici.nadjiPoId(id);
        if (korisnik == null) {
            throw new NijePronadjeno("Korisnik ne postoji.");
        }
        return korisnik;
    }

    @Transactional
    public void kreiraj(Korisnik admin, Map<String, String> unos) {
        Korisnik novi = RacunValidacija.noviRacun(unos);
        Uloga uloga = Validacija.obavezanIzbor(unos, "uloga", "ulogu", Uloga.class);
        if (!SLUZBENE_ULOGE.contains(uloga)) {
            throw new GreskaUnosa("Odaberite ulogu administratora ili člana komisije.");
        }
        long id = korisnici.kreiraj(novi, Lozinke.hashiraj(unos.get("lozinka")), uloga);
        audit.zapisi(admin.getId(), "INSERT", "korisnici", id, "Kreiran službeni račun");
    }

    /** Korisničko ime i uloga se ne mijenjaju. Prazna lozinka znači da ostaje stara. */
    @Transactional
    public void izmijeni(Korisnik admin, long id, Map<String, String> unos) {
        Korisnik izmjene = RacunValidacija.osoba(unos);
        izmjene.setAktivan("da".equals(unos.get("aktivan")));
        if (!izmjene.isAktivan()) {
            zabraniVlastiDeaktiviranje(admin, id);
        }
        String lozinka = unos.get("lozinka");
        boolean novaLozinka = lozinka != null && !lozinka.isEmpty();
        if (novaLozinka) {
            korisnici.postaviLozinku(id, Lozinke.hashiraj(lozinka));
        }
        korisnici.izmijeni(id, izmjene);
        audit.zapisi(admin.getId(), "UPDATE", "korisnici", id, novaLozinka ? "Izmijenjen račun i lozinka" : "Izmijenjen račun");
    }

    /** Račun se deaktivira, a ne briše, jer na njega pokazuju prijave i audit log. */
    @Transactional
    public void deaktiviraj(Korisnik admin, long id) {
        zabraniVlastiDeaktiviranje(admin, id);
        korisnici.deaktiviraj(id);
        audit.zapisi(admin.getId(), "STATUS_CHANGE", "korisnici", id, "Deaktiviran korisnički račun");
    }

    private static void zabraniVlastiDeaktiviranje(Korisnik admin, long id) {
        if (admin.getId() == id) {
            throw new GreskaUnosa("Ne možete deaktivirati vlastiti račun.");
        }
    }
}
