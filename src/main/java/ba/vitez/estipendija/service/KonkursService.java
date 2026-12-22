package ba.vitez.estipendija.service;

import ba.vitez.estipendija.dao.AuditDao;
import ba.vitez.estipendija.dao.KategorijaDao;
import ba.vitez.estipendija.dao.KonkursDao;
import ba.vitez.estipendija.model.Konkurs;
import ba.vitez.estipendija.model.Korisnik;
import ba.vitez.estipendija.model.StatusKonkursa;
import ba.vitez.estipendija.util.GreskaUnosa;
import ba.vitez.estipendija.util.NijePronadjeno;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/** Poslovna pravila za konkurse. Svaka izmjena je jedna transakcija i upisuje se u audit log. */
@Service
public class KonkursService {

    private final KonkursDao konkursi;
    private final KategorijaDao kategorije;
    private final AuditDao audit;

    public KonkursService(KonkursDao konkursi, KategorijaDao kategorije, AuditDao audit) {
        this.konkursi = konkursi;
        this.kategorije = kategorije;
        this.audit = audit;
    }

    public List<Konkurs> lista(Korisnik korisnik, String pojam, StatusKonkursa status) {
        return konkursi.nadjiSve(pojam.strip(), status, !korisnik.jeStudent());
    }

    /** Student ne vidi konkurs koji je još nacrt. */
    public Konkurs nadji(Korisnik korisnik, long id) {
        Konkurs konkurs = konkursi.nadjiPoId(id);
        if (konkurs == null || (konkurs.jeNacrt() && korisnik.jeStudent())) {
            throw new NijePronadjeno("Konkurs ne postoji.");
        }
        return konkurs;
    }

    /** Zaključava konkurs i provjerava da se još smije mijenjati. Poziva se unutar transakcije. */
    Konkurs zakljucajNacrt(long id) {
        Konkurs konkurs = konkursi.zakljucaj(id);
        if (konkurs == null) {
            throw new NijePronadjeno("Konkurs ne postoji.");
        }
        if (!konkurs.jeNacrt()) {
            throw new GreskaUnosa("Konkurs više nije nacrt, pa se ne može mijenjati.");
        }
        return konkurs;
    }

    @Transactional
    public long kreiraj(Korisnik korisnik, Map<String, String> unos) {
        long id = konkursi.kreiraj(KonkursValidacija.provjeri(unos), korisnik.getId());
        audit.zapisi(korisnik.getId(), "INSERT", "konkursi", id, "Kreiran konkurs (nacrt)");
        return id;
    }

    @Transactional
    public void izmijeni(Korisnik korisnik, long id, Map<String, String> unos) {
        Konkurs izmjene = KonkursValidacija.provjeri(unos);
        zakljucajNacrt(id);
        int zbir = kategorije.zbirKvota(id, 0);
        if (zbir > izmjene.getBrojStipendija()) {
            throw new GreskaUnosa("Broj stipendija ne može biti manji od zbira kvota kategorija (" + zbir + ").");
        }
        konkursi.izmijeni(id, izmjene, korisnik.getId());
        audit.zapisi(korisnik.getId(), "UPDATE", "konkursi", id, "Izmijenjeni podaci konkursa");
    }

    @Transactional
    public void obrisi(Korisnik korisnik, long id) {
        zakljucajNacrt(id);
        konkursi.obrisi(id);
        audit.zapisi(korisnik.getId(), "DELETE", "konkursi", id, "Obrisan nacrt konkursa");
    }
}
