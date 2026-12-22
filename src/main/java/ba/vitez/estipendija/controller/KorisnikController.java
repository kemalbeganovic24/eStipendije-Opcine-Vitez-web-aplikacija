package ba.vitez.estipendija.controller;

import ba.vitez.estipendija.config.Dozvoljeno;
import ba.vitez.estipendija.model.Korisnik;
import ba.vitez.estipendija.model.Uloga;
import ba.vitez.estipendija.service.KorisnikService;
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

import java.util.Map;

/** Korisnički računi; sve metode su samo za administratora. */
@Controller
public class KorisnikController {

    private final KorisnikService korisnici;

    public KorisnikController(KorisnikService korisnici) {
        this.korisnici = korisnici;
    }

    /** GET /korisnici: lista s pretragom. */
    @GetMapping("/korisnici")
    @Dozvoljeno(Uloga.ADMIN)
    public String lista(@RequestParam(name = "pojam", defaultValue = "") String pojam,
                        @RequestParam(name = "uloga", defaultValue = "") String uloga, Model model) {
        model.addAttribute("korisnici", korisnici.lista(pojam, Validacija.izbor(uloga, Uloga.class)));
        model.addAttribute("uloge", Uloga.values());
        model.addAttribute("pojam", pojam);
        model.addAttribute("uloga", uloga);
        return "korisnici/lista";
    }

    /** GET /korisnici/novi: prazna forma. */
    @GetMapping("/korisnici/novi")
    @Dozvoljeno(Uloga.ADMIN)
    public String novi(Model model) {
        return forma(model, null, Map.of());
    }

    /** GET /korisnici/5/uredi: popunjena forma. */
    @GetMapping("/korisnici/{id}/uredi")
    @Dozvoljeno(Uloga.ADMIN)
    public String uredi(@PathVariable("id") long id, Model model) {
        Korisnik racun = korisnici.nadji(id);
        return forma(model, racun, Map.of("ime", racun.getIme(), "prezime", racun.getPrezime(),
                "email", racun.getEmail(), "aktivan", racun.isAktivan() ? "da" : ""));
    }

    /** POST /korisnici: novi službeni račun. */
    @PostMapping("/korisnici")
    @Dozvoljeno(Uloga.ADMIN)
    public String kreiraj(@RequestAttribute("korisnik") Korisnik admin, @RequestParam Map<String, String> unos,
                          Model model, HttpServletResponse odgovor, RedirectAttributes poruke) {
        try {
            korisnici.kreiraj(admin, unos);
            poruke.addFlashAttribute("poruka", "Korisnik je kreiran.");
            return "redirect:/korisnici";
        } catch (GreskaUnosa | DataAccessException greska) {
            return formaSGreskom(model, odgovor, null, unos, greska);
        }
    }

    /** PUT /korisnici/5: izmjena podataka i po potrebi nova lozinka. */
    @PutMapping("/korisnici/{id}")
    @Dozvoljeno(Uloga.ADMIN)
    public String izmijeni(@RequestAttribute("korisnik") Korisnik admin, @PathVariable("id") long id,
                           @RequestParam Map<String, String> unos, Model model, HttpServletResponse odgovor,
                           RedirectAttributes poruke) {
        Korisnik racun = korisnici.nadji(id);
        try {
            korisnici.izmijeni(admin, id, unos);
            poruke.addFlashAttribute("poruka", "Izmjene su sačuvane.");
            return "redirect:/korisnici";
        } catch (GreskaUnosa | DataAccessException greska) {
            return formaSGreskom(model, odgovor, racun, unos, greska);
        }
    }

    /** DELETE /korisnici/5: deaktiviranje računa. */
    @DeleteMapping("/korisnici/{id}")
    @Dozvoljeno(Uloga.ADMIN)
    public String deaktiviraj(@RequestAttribute("korisnik") Korisnik admin, @PathVariable("id") long id,
                              RedirectAttributes poruke) {
        korisnici.nadji(id);
        korisnici.deaktiviraj(admin, id);
        poruke.addFlashAttribute("poruka", "Račun je deaktiviran.");
        return "redirect:/korisnici";
    }

    /** @param racun postojeći račun ili null za novi */
    private static String forma(Model model, Korisnik racun, Map<String, String> unos) {
        model.addAttribute("racun", racun);
        model.addAttribute("unos", unos);
        model.addAttribute("sluzbeneUloge", KorisnikService.SLUZBENE_ULOGE);
        return "korisnici/forma";
    }

    private static String formaSGreskom(Model model, HttpServletResponse odgovor, Korisnik racun,
                                        Map<String, String> unos, RuntimeException greska) {
        model.addAttribute("greska", GreskeBaze.poruka(greska));
        odgovor.setStatus(422);
        return forma(model, racun, unos);
    }
}
