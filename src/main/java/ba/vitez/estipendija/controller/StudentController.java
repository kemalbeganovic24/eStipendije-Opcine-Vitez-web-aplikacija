package ba.vitez.estipendija.controller;

import ba.vitez.estipendija.config.Dozvoljeno;
import ba.vitez.estipendija.model.CiklusStudija;
import ba.vitez.estipendija.model.Korisnik;
import ba.vitez.estipendija.model.Student;
import ba.vitez.estipendija.model.Uloga;
import ba.vitez.estipendija.model.VrstaRacuna;
import ba.vitez.estipendija.service.StudentService;
import ba.vitez.estipendija.util.GreskaUnosa;
import ba.vitez.estipendija.util.GreskeBaze;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

/** Registracija studenta i njegov profil. */
@Controller
public class StudentController {

    private final StudentService studenti;

    public StudentController(StudentService studenti) {
        this.studenti = studenti;
    }

    /** GET /registracija: prazna forma. */
    @GetMapping("/registracija")
    @Dozvoljeno(svima = true)
    public String registracija(@RequestAttribute(name = "korisnik", required = false) Korisnik korisnik, Model model) {
        if (korisnik != null) {
            return "redirect:/konkursi";
        }
        model.addAttribute("unos", Map.of("opcina", "Vitez"));
        return "studenti/registracija";
    }

    /** POST /registracija: novi račun i profil. */
    @PostMapping("/registracija")
    @Dozvoljeno(svima = true)
    public String registruj(@RequestParam Map<String, String> unos, Model model, HttpServletResponse odgovor,
                            RedirectAttributes poruke) {
        try {
            studenti.registruj(unos);
            poruke.addFlashAttribute("poruka", "Račun je kreiran. Sada se možete prijaviti.");
            return "redirect:/prijava";
        } catch (GreskaUnosa | DataAccessException greska) {
            model.addAttribute("greska", GreskeBaze.poruka(greska));
            model.addAttribute("unos", unos);
            odgovor.setStatus(422);
            return "studenti/registracija";
        }
    }

    /** GET /profil: forma popunjena podacima iz baze. */
    @GetMapping("/profil")
    @Dozvoljeno(Uloga.STUDENT)
    public String profil(@RequestAttribute("korisnik") Korisnik korisnik, Model model) {
        Student student = studenti.profil(korisnik);
        return forma(model, student, uFormu(student));
    }

    /** PUT /profil: izmjena. */
    @PutMapping("/profil")
    @Dozvoljeno(Uloga.STUDENT)
    public String izmijeni(@RequestAttribute("korisnik") Korisnik korisnik, @RequestParam Map<String, String> unos,
                           Model model, HttpServletResponse odgovor, RedirectAttributes poruke) {
        try {
            studenti.izmijeniProfil(korisnik, unos);
            poruke.addFlashAttribute("poruka", "Profil je sačuvan.");
            return "redirect:/profil";
        } catch (GreskaUnosa | DataAccessException greska) {
            model.addAttribute("greska", GreskeBaze.poruka(greska));
            odgovor.setStatus(422);
            return forma(model, studenti.profil(korisnik), unos);
        }
    }

    private static String forma(Model model, Student student, Map<String, String> unos) {
        model.addAttribute("student", student);
        model.addAttribute("unos", unos);
        model.addAttribute("ciklusi", CiklusStudija.values());
        model.addAttribute("vrsteRacuna", VrstaRacuna.values());
        return "studenti/profil";
    }

    private static Map<String, String> uFormu(Student s) {
        Map<String, String> unos = new HashMap<>();
        unos.put("imeRoditelja", s.getImeRoditelja());
        unos.put("adresa", s.getAdresa());
        unos.put("mjesto", s.getMjesto());
        unos.put("opcina", s.getOpcina());
        unos.put("telefon", s.getTelefon());
        unos.put("brojIndeksa", s.getBrojIndeksa());
        unos.put("brojRacuna", s.getBrojRacuna());
        unos.put("vrstaRacuna", s.getVrstaRacuna() == null ? "" : s.getVrstaRacuna().name());
        unos.put("nazivBanke", s.getNazivBanke());
        unos.putAll(studijUFormu(s));
        return unos;
    }

    /** Polja o studiju; koristi ih i forma za prijavu na konkurs. */
    static Map<String, String> studijUFormu(Student s) {
        Map<String, String> unos = new HashMap<>();
        unos.put("nazivFakulteta", s.getNazivFakulteta());
        unos.put("nazivUniverziteta", s.getNazivUniverziteta());
        unos.put("smjer", s.getSmjer());
        unos.put("ciklusStudija", s.getCiklusStudija() == null ? "" : s.getCiklusStudija().name());
        unos.put("godinaStudija", s.getGodinaStudija() == null ? "" : s.getGodinaStudija().toString());
        unos.put("prosjekOcjena", s.getProsjekOcjena() == null ? "" : s.getProsjekOcjena().toPlainString());
        return unos;
    }
}
