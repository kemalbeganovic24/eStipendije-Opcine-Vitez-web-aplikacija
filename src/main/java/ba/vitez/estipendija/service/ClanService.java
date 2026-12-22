package ba.vitez.estipendija.service;

import ba.vitez.estipendija.dao.ClanDao;
import ba.vitez.estipendija.model.Clan;
import ba.vitez.estipendija.model.Korisnik;
import ba.vitez.estipendija.model.Primanje;
import ba.vitez.estipendija.model.Srodstvo;
import ba.vitez.estipendija.model.StatusClana;
import ba.vitez.estipendija.model.VrstaPrimanja;
import ba.vitez.estipendija.util.GreskaUnosa;
import ba.vitez.estipendija.util.NijePronadjeno;
import ba.vitez.estipendija.util.Validacija;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Year;
import java.util.List;
import java.util.Map;

/** Članovi domaćinstva i njihova primanja. Mijenjaju se samo u nacrtu prijave. */
@Service
public class ClanService {

    private final ClanDao clanovi;
    private final PrijavaService prijave;

    public ClanService(ClanDao clanovi, PrijavaService prijave) {
        this.clanovi = clanovi;
        this.prijave = prijave;
    }

    public List<Clan> zaPrijavu(long prijavaId) {
        return clanovi.nadjiZaPrijavu(prijavaId);
    }

    public List<Primanje> primanja(long clanId) {
        return clanovi.nadjiPrimanja(clanId);
    }

    /** Učitava člana i kroz njegovu prijavu provjerava pravo pristupa. */
    public Clan nadji(Korisnik korisnik, long id) {
        Clan clan = clanovi.nadjiPoId(id);
        if (clan == null) {
            throw new NijePronadjeno("Član domaćinstva ne postoji.");
        }
        prijave.nadji(korisnik, clan.getPrijavaId());
        return clan;
    }

    public long kreiraj(Korisnik korisnik, long prijavaId, Map<String, String> unos) {
        prijave.nadji(korisnik, prijavaId);
        Clan novi = provjeri(unos);
        long[] id = new long[1];
        prijave.mijenjajNacrt(korisnik, prijavaId, "Dodan član domaćinstva",
                () -> id[0] = clanovi.kreiraj(prijavaId, novi));
        return id[0];
    }

    /** Podnosiocu se mijenja samo status, jer ostali podaci dolaze s njegovog računa. */
    public void izmijeni(Korisnik korisnik, Clan clan, Map<String, String> unos) {
        Clan izmjene;
        if (clan.isJePodnosilac()) {
            izmjene = clan;
            izmjene.setStatusClana(Validacija.obavezanIzbor(unos, "statusClana", "status člana", StatusClana.class));
        } else {
            izmjene = provjeri(unos);
        }
        prijave.mijenjajNacrt(korisnik, clan.getPrijavaId(), "Izmijenjen član domaćinstva",
                () -> clanovi.izmijeni(clan.getId(), izmjene));
    }

    public void obrisi(Korisnik korisnik, Clan clan) {
        if (clan.isJePodnosilac()) {
            throw new GreskaUnosa("Podnosilac prijave mora ostati na kućnoj listi.");
        }
        prijave.mijenjajNacrt(korisnik, clan.getPrijavaId(), "Obrisan član domaćinstva",
                () -> clanovi.obrisi(clan.getId()));
    }

    public void dodajPrimanje(Korisnik korisnik, Clan clan, Map<String, String> unos) {
        Primanje p = new Primanje();
        p.setVrstaPrimanja(Validacija.obavezanIzbor(unos, "vrstaPrimanja", "vrstu primanja", VrstaPrimanja.class));
        p.setOpis(Validacija.tekst(unos, "opis", "Opis", 255));
        p.setMjesecniIznos(Validacija.obavezanDecimalni(unos, "mjesecniIznos", "Mjesečni iznos", "0", "9999999999.99"));
        prijave.mijenjajNacrt(korisnik, clan.getPrijavaId(), "Dodano primanje člana",
                () -> clanovi.dodajPrimanje(clan.getId(), p));
    }

    public void obrisiPrimanje(Korisnik korisnik, Clan clan, long primanjeId) {
        prijave.mijenjajNacrt(korisnik, clan.getPrijavaId(), "Obrisano primanje člana", () -> {
            if (!clanovi.obrisiPrimanje(primanjeId, clan.getId())) {
                throw new NijePronadjeno("Primanje ne postoji.");
            }
        });
    }

    /** Mjesečni prihod domaćinstva podijeljen brojem članova. */
    public static BigDecimal prihodPoClanu(List<Clan> clanovi) {
        BigDecimal ukupno = clanovi.stream().map(Clan::getPrimanja).reduce(BigDecimal.ZERO, BigDecimal::add);
        return clanovi.isEmpty() ? ukupno
                : ukupno.divide(BigDecimal.valueOf(clanovi.size()), 2, RoundingMode.HALF_UP);
    }

    private static Clan provjeri(Map<String, String> unos) {
        Clan c = new Clan();
        c.setImePrezime(Validacija.obavezanTekst(unos, "imePrezime", "Ime i prezime", 200));
        c.setSrodstvo(Validacija.obavezanIzbor(unos, "srodstvo", "srodstvo", Srodstvo.class));
        if (c.getSrodstvo() == Srodstvo.STUDENT) {
            throw new GreskaUnosa("Podnosilac je već na kućnoj listi.");
        }
        c.setGodinaRodjenja(Validacija.obavezanBroj(unos, "godinaRodjenja", "Godina rođenja", 1900, Year.now().getValue()));
        c.setStatusClana(Validacija.obavezanIzbor(unos, "statusClana", "status člana", StatusClana.class));
        return c;
    }
}
