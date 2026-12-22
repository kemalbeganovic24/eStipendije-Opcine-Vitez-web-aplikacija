package ba.vitez.estipendija.service;

import ba.vitez.estipendija.dao.AuditDao;
import ba.vitez.estipendija.dao.ClanDao;
import ba.vitez.estipendija.dao.PrijavaDao;
import ba.vitez.estipendija.model.Clan;
import ba.vitez.estipendija.model.Kategorija;
import ba.vitez.estipendija.model.Konkurs;
import ba.vitez.estipendija.model.Korisnik;
import ba.vitez.estipendija.model.Prijava;
import ba.vitez.estipendija.model.Srodstvo;
import ba.vitez.estipendija.model.StatusClana;
import ba.vitez.estipendija.model.StatusPrijave;
import ba.vitez.estipendija.model.Student;
import ba.vitez.estipendija.util.Datumi;
import ba.vitez.estipendija.util.GreskaUnosa;
import ba.vitez.estipendija.util.NijePronadjeno;
import ba.vitez.estipendija.util.Validacija;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/** Pravila za prijave na konkurs. Student mijenja samo vlastiti nacrt. */
@Service
public class PrijavaService {

    private final PrijavaDao prijave;
    private final ClanDao clanovi;
    private final KonkursService konkursi;
    private final KategorijaService kategorije;
    private final StudentService studenti;
    private final AuditDao audit;

    public PrijavaService(PrijavaDao prijave, ClanDao clanovi, KonkursService konkursi, KategorijaService kategorije,
                          StudentService studenti, AuditDao audit) {
        this.prijave = prijave;
        this.clanovi = clanovi;
        this.konkursi = konkursi;
        this.kategorije = kategorije;
        this.studenti = studenti;
        this.audit = audit;
    }

    public List<Prijava> lista(Korisnik korisnik, String pojam, StatusPrijave status) {
        return prijave.nadjiSve(korisnik, pojam.strip(), status);
    }

    /** Prijava koju korisnik smije vidjeti; tuđa prijava izgleda kao nepostojeća. */
    public Prijava nadji(Korisnik korisnik, long id) {
        Prijava prijava = prijave.nadji(korisnik, id);
        if (prijava == null) {
            throw new NijePronadjeno("Prijava ne postoji.");
        }
        return prijava;
    }

    /** ID postojeće prijave studenta na konkurs ili null. */
    public Long postojeca(Korisnik korisnik, long konkursId) {
        return prijave.nadjiId(studenti.profil(korisnik).getId(), konkursId);
    }

    /** Konkurs za novu prijavu; baca grešku ako prijave nisu otvorene. */
    public Konkurs otvorenKonkurs(Korisnik korisnik, long konkursId) {
        Konkurs konkurs = konkursi.nadji(korisnik, konkursId);
        if (!konkurs.primaPrijave(Datumi.sadaUtc())) {
            throw new GreskaUnosa("Konkurs trenutno nije otvoren za prijave.");
        }
        return konkurs;
    }

    public List<Kategorija> aktivneKategorije(long konkursId) {
        return kategorije.zaKonkurs(konkursId).stream().filter(Kategorija::isAktivna).toList();
    }

    @Transactional
    public long kreiraj(Korisnik korisnik, long konkursId, Map<String, String> unos) {
        otvorenKonkurs(korisnik, konkursId);
        long kategorijaId = kategorija(unos, konkursId);
        Student student = studenti.profil(korisnik);
        long id = prijave.kreiraj(student.getId(), konkursId, kategorijaId, studij(unos));

        // Podnosilac je uvijek prvi član kućne liste.
        Clan podnosilac = new Clan();
        podnosilac.setImePrezime(korisnik.getPunoIme());
        podnosilac.setSrodstvo(Srodstvo.STUDENT);
        podnosilac.setGodinaRodjenja(student.getDatumRodjenja().getYear());
        podnosilac.setStatusClana(StatusClana.STUDENT_UCENIK);
        podnosilac.setJePodnosilac(true);
        clanovi.kreiraj(id, podnosilac);
        audit.zapisi(korisnik.getId(), "INSERT", "prijave", id, "Kreiran nacrt prijave");
        return id;
    }

    @Transactional
    public void izmijeni(Korisnik korisnik, Prijava prijava, Map<String, String> unos) {
        long kategorijaId = kategorija(unos, prijava.getKonkursId());
        Student studij = studij(unos);
        mijenjajNacrt(korisnik, prijava.getId(), "Izmijenjen nacrt prijave",
                () -> prijave.izmijeni(prijava.getId(), kategorijaId, studij));
    }

    /**
     * Zajednički okvir za svaku izmjenu nacrta (i članova domaćinstva): zaključa prijavu,
     * provjeri status, izvrši posao i upiše audit log, sve u jednoj transakciji.
     */
    @Transactional
    public void mijenjajNacrt(Korisnik korisnik, long prijavaId, String opis, Runnable posao) {
        if (!prijave.zakljucajNacrt(prijavaId)) {
            throw new GreskaUnosa("Prijava je već podnesena i ne može se mijenjati.");
        }
        posao.run();
        prijave.oznaciIzmjenu(prijavaId);
        audit.zapisi(korisnik.getId(), "UPDATE", "prijave", prijavaId, opis);
    }

    @Transactional
    public void obrisi(Korisnik korisnik, long id) {
        if (!prijave.zakljucajNacrt(id)) {
            throw new GreskaUnosa("Podnesena prijava se ne može obrisati.");
        }
        clanovi.obrisiZaPrijavu(id);
        prijave.obrisi(id);
        audit.zapisi(korisnik.getId(), "DELETE", "prijave", id, "Obrisan nacrt prijave");
    }

    /** Odabrana kategorija mora biti aktivna i pripadati ovom konkursu. */
    private long kategorija(Map<String, String> unos, long konkursId) {
        Long id = Validacija.id(unos.get("kategorijaId"));
        if (id == null || aktivneKategorije(konkursId).stream().noneMatch(k -> k.getId() == id)) {
            throw new GreskaUnosa("Odaberite kategoriju.");
        }
        return id;
    }

    private static Student studij(Map<String, String> unos) {
        Student studij = new Student();
        StudentValidacija.studij(unos, studij);
        return studij;
    }
}
