package ba.vitez.estipendija.service;

import ba.vitez.estipendija.dao.AuditDao;
import ba.vitez.estipendija.dao.KategorijaDao;
import ba.vitez.estipendija.model.Kategorija;
import ba.vitez.estipendija.model.Konkurs;
import ba.vitez.estipendija.model.Korisnik;
import ba.vitez.estipendija.util.GreskaUnosa;
import ba.vitez.estipendija.util.NijePronadjeno;
import ba.vitez.estipendija.util.Validacija;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/** Pravila za kategorije: mijenjaju se samo dok je konkurs nacrt. */
@Service
public class KategorijaService {

    private static final String TABELA = "kategorije_stipendija";

    private final KategorijaDao kategorije;
    private final KonkursService konkursi;
    private final AuditDao audit;

    public KategorijaService(KategorijaDao kategorije, KonkursService konkursi, AuditDao audit) {
        this.kategorije = kategorije;
        this.konkursi = konkursi;
        this.audit = audit;
    }

    public List<Kategorija> zaKonkurs(long konkursId) {
        return kategorije.nadjiZaKonkurs(konkursId);
    }

    public Kategorija nadji(long id) {
        Kategorija kategorija = kategorije.nadjiPoId(id);
        if (kategorija == null) {
            throw new NijePronadjeno("Kategorija ne postoji.");
        }
        return kategorija;
    }

    @Transactional
    public void kreiraj(Korisnik korisnik, long konkursId, Map<String, String> unos) {
        Kategorija nova = provjeri(unos);
        provjeriKvotu(konkursi.zakljucajNacrt(konkursId), nova, 0);
        long id = kategorije.kreiraj(konkursId, nova);
        audit.zapisi(korisnik.getId(), "INSERT", TABELA, id,
                "Dodana kategorija „" + nova.getNaziv() + "” (konkurs " + konkursId + ")");
    }

    @Transactional
    public void izmijeni(Korisnik korisnik, Kategorija postojeca, Map<String, String> unos) {
        Kategorija izmjene = provjeri(unos);
        provjeriKvotu(konkursi.zakljucajNacrt(postojeca.getKonkursId()), izmjene, postojeca.getId());
        kategorije.izmijeni(postojeca.getId(), izmjene);
        audit.zapisi(korisnik.getId(), "UPDATE", TABELA, postojeca.getId(),
                "Izmijenjena kategorija „" + izmjene.getNaziv() + "”");
    }

    @Transactional
    public void obrisi(Korisnik korisnik, Kategorija kategorija) {
        konkursi.zakljucajNacrt(kategorija.getKonkursId());
        kategorije.obrisi(kategorija.getId());
        audit.zapisi(korisnik.getId(), "DELETE", TABELA, kategorija.getId(),
                "Obrisana kategorija „" + kategorija.getNaziv() + "”");
    }

    private static Kategorija provjeri(Map<String, String> unos) {
        Kategorija k = new Kategorija();
        k.setNaziv(Validacija.obavezanTekst(unos, "naziv", "Naziv kategorije", 150));
        k.setOpis(Validacija.tekst(unos, "opis", "Opis", 2000));
        k.setKvotaStipendija(Validacija.obavezanBroj(unos, "kvotaStipendija", "Kvota stipendija", 1, 100_000));
        k.setMinProsjek(Validacija.decimalniBroj(unos, "minProsjek", "Minimalni prosjek", "1", "10"));
        k.setAktivna("da".equals(unos.get("aktivna"))); // neoznačena kućica se uopće ne šalje
        return k;
    }

    /** Zbir kvota aktivnih kategorija ne smije preći broj stipendija konkursa. */
    private void provjeriKvotu(Konkurs konkurs, Kategorija kategorija, long osimId) {
        int zbir = kategorije.zbirKvota(konkurs.getId(), osimId)
                + (kategorija.isAktivna() ? kategorija.getKvotaStipendija() : 0);
        if (zbir > konkurs.getBrojStipendija()) {
            throw new GreskaUnosa("Zbir kvota (" + zbir + ") veći je od broja stipendija konkursa ("
                    + konkurs.getBrojStipendija() + ").");
        }
    }
}
