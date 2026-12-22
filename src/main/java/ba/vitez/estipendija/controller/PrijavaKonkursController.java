package ba.vitez.estipendija.controller;

import ba.vitez.estipendija.config.Dozvoljeno;
import ba.vitez.estipendija.model.CiklusStudija;
import ba.vitez.estipendija.model.Clan;
import ba.vitez.estipendija.model.Konkurs;
import ba.vitez.estipendija.model.Korisnik;
import ba.vitez.estipendija.model.Prijava;
import ba.vitez.estipendija.model.StatusPrijave;
import ba.vitez.estipendija.model.Student;
import ba.vitez.estipendija.model.TrazeniDokument;
import ba.vitez.estipendija.model.Uloga;
import ba.vitez.estipendija.service.ClanService;
import ba.vitez.estipendija.service.PrijavaService;
import ba.vitez.estipendija.service.StudentService;
import ba.vitez.estipendija.util.GreskaUnosa;
import ba.vitez.estipendija.util.GreskeBaze;
import ba.vitez.estipendija.util.Validacija;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

/** Prijave studenata na konkurs. */
@Controller
public class PrijavaKonkursController {

    private final PrijavaService prijave;
    private final ClanService clanovi;
    private final StudentService studenti;

    public PrijavaKonkursController(PrijavaService prijave, ClanService clanovi, StudentService studenti) {
        this.prijave = prijave;
        this.clanovi = clanovi;
        this.studenti = studenti;
    }

    /** GET /prijave: lista; šta je u njoj zavisi od uloge. */
    @GetMapping("/prijave")
    public String lista(@RequestAttribute("korisnik") Korisnik korisnik,
                        @RequestParam(name = "pojam", defaultValue = "") String pojam,
                        @RequestParam(name = "status", defaultValue = "") String status, Model model) {
        model.addAttribute("prijave", prijave.lista(korisnik, pojam, Validacija.izbor(status, StatusPrijave.class)));
        model.addAttribute("statusi", StatusPrijave.values());
        model.addAttribute("pojam", pojam);
        model.addAttribute("status", status);
        return "prijave/lista";
    }

    /** GET /prijave/5: jedna prijava s domaćinstvom i dokumentima. */
    @GetMapping("/prijave/{id}")
    public String prikaz(@RequestAttribute("korisnik") Korisnik korisnik, @PathVariable("id") long id, Model model) {
        Prijava prijava = prijave.nadji(korisnik, id);
        List<Clan> domacinstvo = clanovi.zaPrijavu(id);
        List<TrazeniDokument> dokumenti = prijave.dokumenti(id);
        model.addAttribute("prijava", prijava);
        model.addAttribute("dokumenti", dokumenti);
        model.addAttribute("nedostaje", prijave.stoNedostaje(prijava, dokumenti));
        model.addAttribute("clanovi", domacinstvo);
        model.addAttribute("prihodPoClanu", ClanService.prihodPoClanu(domacinstvo));
        model.addAttribute("mozeMijenjati", korisnik.jeStudent() && prijava.jeNacrt() && prijava.isKonkursOtvoren());
        return "prijave/prikaz";
    }

    /** GET /prijave/nova?konkurs=5: forma popunjena podacima s profila. */
    @GetMapping("/prijave/nova")
    @Dozvoljeno(Uloga.STUDENT)
    public String nova(@RequestAttribute("korisnik") Korisnik korisnik, @RequestParam("konkurs") long konkursId,
                       Model model) {
        Konkurs konkurs = prijave.otvorenKonkurs(korisnik, konkursId);
        Long postojeca = prijave.postojeca(korisnik, konkursId);
        if (postojeca != null) {
            return "redirect:/prijave/" + postojeca;
        }
        return forma(model, null, konkursId, konkurs.getNaziv(), StudentController.studijUFormu(studenti.profil(korisnik)));
    }

    /** GET /prijave/5/uredi: forma popunjena podacima prijave. */
    @GetMapping("/prijave/{id}/uredi")
    @Dozvoljeno(Uloga.STUDENT)
    public String uredi(@RequestAttribute("korisnik") Korisnik korisnik, @PathVariable("id") long id, Model model) {
        Prijava p = prijave.nadji(korisnik, id);
        if (!p.jeNacrt()) {
            throw new GreskaUnosa("Prijava je već podnesena i ne može se mijenjati.");
        }
        Student studij = new Student();
        studij.setNazivFakulteta(p.getFakultetSnapshot());
        studij.setNazivUniverziteta(p.getUniverzitetSnapshot());
        studij.setSmjer(p.getSmjerSnapshot());
        studij.setCiklusStudija(p.getCiklusStudijaSnapshot());
        studij.setGodinaStudija(p.getGodinaStudijaSnapshot());
        studij.setProsjekOcjena(p.getProsjekOcjenaSnapshot());
        Map<String, String> unos = StudentController.studijUFormu(studij);
        unos.put("kategorijaId", String.valueOf(p.getKategorijaId()));
        return forma(model, id, p.getKonkursId(), p.getKonkurs(), unos);
    }

    /** POST /prijave: novi nacrt. */
    @PostMapping("/prijave")
    @Dozvoljeno(Uloga.STUDENT)
    public String kreiraj(@RequestAttribute("korisnik") Korisnik korisnik, @RequestParam("konkursId") long konkursId,
                          @RequestParam Map<String, String> unos, Model model, HttpServletResponse odgovor,
                          RedirectAttributes poruke) {
        Konkurs konkurs = prijave.otvorenKonkurs(korisnik, konkursId);
        try {
            long id = prijave.kreiraj(korisnik, konkursId, unos);
            poruke.addFlashAttribute("poruka", "Nacrt prijave je sačuvan. Dodajte članove domaćinstva.");
            return "redirect:/prijave/" + id;
        } catch (GreskaUnosa | DataAccessException greska) {
            model.addAttribute("greska", GreskeBaze.poruka(greska));
            odgovor.setStatus(422);
            return forma(model, null, konkursId, konkurs.getNaziv(), unos);
        }
    }

    /** PUT /prijave/5: izmjena nacrta. */
    @PutMapping("/prijave/{id}")
    @Dozvoljeno(Uloga.STUDENT)
    public String izmijeni(@RequestAttribute("korisnik") Korisnik korisnik, @PathVariable("id") long id,
                           @RequestParam Map<String, String> unos, Model model, HttpServletResponse odgovor,
                           RedirectAttributes poruke) {
        Prijava prijava = prijave.nadji(korisnik, id);
        try {
            prijave.izmijeni(korisnik, prijava, unos);
            poruke.addFlashAttribute("poruka", "Prijava je sačuvana.");
            return "redirect:/prijave/" + id;
        } catch (GreskaUnosa | DataAccessException greska) {
            model.addAttribute("greska", GreskeBaze.poruka(greska));
            odgovor.setStatus(422);
            return forma(model, id, prijava.getKonkursId(), prijava.getKonkurs(), unos);
        }
    }

    /** PUT /prijave/5/podnesi: podnošenje; nakon toga se prijava više ne mijenja. */
    @PutMapping("/prijave/{id}/podnesi")
    @Dozvoljeno(Uloga.STUDENT)
    public String podnesi(@RequestAttribute("korisnik") Korisnik korisnik, @PathVariable("id") long id,
                          RedirectAttributes poruke) {
        prijave.nadji(korisnik, id);
        prijave.podnesi(korisnik, id);
        poruke.addFlashAttribute("poruka", "Prijava je podnesena.");
        return "redirect:/prijave/" + id;
    }

    /** DELETE /prijave/5: brisanje nacrta. */
    @DeleteMapping("/prijave/{id}")
    @Dozvoljeno(Uloga.STUDENT)
    public String obrisi(@RequestAttribute("korisnik") Korisnik korisnik, @PathVariable("id") long id,
                         RedirectAttributes poruke) {
        prijave.nadji(korisnik, id);
        prijave.obrisi(korisnik, id);
        poruke.addFlashAttribute("poruka", "Nacrt prijave je obrisan.");
        return "redirect:/prijave";
    }

    private String forma(Model model, Long id, long konkursId, String konkurs, Map<String, String> unos) {
        model.addAttribute("id", id);
        model.addAttribute("konkursId", konkursId);
        model.addAttribute("konkurs", konkurs);
        model.addAttribute("kategorije", prijave.aktivneKategorije(konkursId));
        model.addAttribute("ciklusi", CiklusStudija.values());
        model.addAttribute("unos", unos);
        return "prijave/forma";
    }
}
