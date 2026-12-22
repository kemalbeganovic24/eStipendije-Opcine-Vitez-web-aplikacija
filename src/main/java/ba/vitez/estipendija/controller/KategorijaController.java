package ba.vitez.estipendija.controller;

import ba.vitez.estipendija.config.Dozvoljeno;
import ba.vitez.estipendija.model.Kategorija;
import ba.vitez.estipendija.model.Korisnik;
import ba.vitez.estipendija.model.Uloga;
import ba.vitez.estipendija.service.KategorijaService;
import ba.vitez.estipendija.service.KonkursService;
import ba.vitez.estipendija.util.GreskaUnosa;
import ba.vitez.estipendija.util.GreskeBaze;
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

import java.util.HashMap;
import java.util.Map;

/** Kategorije stipendija. Lista kategorija je na stranici konkursa. */
@Controller
public class KategorijaController {

    private final KategorijaService kategorije;
    private final KonkursService konkursi;

    public KategorijaController(KategorijaService kategorije, KonkursService konkursi) {
        this.kategorije = kategorije;
        this.konkursi = konkursi;
    }

    /** GET: prazna forma. */
    @GetMapping("/konkursi/{konkursId}/kategorije/nova")
    @Dozvoljeno(Uloga.ADMIN)
    public String nova(@RequestAttribute("korisnik") Korisnik korisnik, @PathVariable("konkursId") long konkursId,
                       Model model) {
        konkursi.nadji(korisnik, konkursId);
        return forma(model, konkursId, null, Map.of("aktivna", "da"));
    }

    /** GET: forma popunjena podacima iz baze. */
    @GetMapping("/kategorije/{id}/uredi")
    @Dozvoljeno(Uloga.ADMIN)
    public String uredi(@PathVariable("id") long id, Model model) {
        Kategorija k = kategorije.nadji(id);
        Map<String, String> unos = new HashMap<>();
        unos.put("naziv", k.getNaziv());
        unos.put("opis", k.getOpis());
        unos.put("kvotaStipendija", String.valueOf(k.getKvotaStipendija()));
        unos.put("minProsjek", k.getMinProsjek() == null ? "" : k.getMinProsjek().toPlainString());
        unos.put("aktivna", k.isAktivna() ? "da" : "");
        return forma(model, k.getKonkursId(), id, unos);
    }

    /** POST: kreiranje. */
    @PostMapping("/konkursi/{konkursId}/kategorije")
    @Dozvoljeno(Uloga.ADMIN)
    public String kreiraj(@RequestAttribute("korisnik") Korisnik korisnik, @PathVariable("konkursId") long konkursId,
                          @RequestParam Map<String, String> unos, Model model, HttpServletResponse odgovor,
                          RedirectAttributes poruke) {
        try {
            kategorije.kreiraj(korisnik, konkursId, unos);
            poruke.addFlashAttribute("poruka", "Kategorija je dodana.");
            return "redirect:/konkursi/" + konkursId;
        } catch (GreskaUnosa | DataAccessException greska) {
            return formaSGreskom(model, odgovor, konkursId, null, unos, greska);
        }
    }

    /** PUT: izmjena. */
    @PutMapping("/kategorije/{id}")
    @Dozvoljeno(Uloga.ADMIN)
    public String izmijeni(@RequestAttribute("korisnik") Korisnik korisnik, @PathVariable("id") long id,
                           @RequestParam Map<String, String> unos, Model model, HttpServletResponse odgovor,
                           RedirectAttributes poruke) {
        Kategorija kategorija = kategorije.nadji(id);
        try {
            kategorije.izmijeni(korisnik, kategorija, unos);
            poruke.addFlashAttribute("poruka", "Kategorija je izmijenjena.");
            return "redirect:/konkursi/" + kategorija.getKonkursId();
        } catch (GreskaUnosa | DataAccessException greska) {
            return formaSGreskom(model, odgovor, kategorija.getKonkursId(), id, unos, greska);
        }
    }

    /** DELETE: brisanje. */
    @DeleteMapping("/kategorije/{id}")
    @Dozvoljeno(Uloga.ADMIN)
    public String obrisi(@RequestAttribute("korisnik") Korisnik korisnik, @PathVariable("id") long id,
                         RedirectAttributes poruke) {
        Kategorija kategorija = kategorije.nadji(id);
        kategorije.obrisi(korisnik, kategorija);
        poruke.addFlashAttribute("poruka", "Kategorija je obrisana.");
        return "redirect:/konkursi/" + kategorija.getKonkursId();
    }

    private static String forma(Model model, long konkursId, Long id, Map<String, String> unos) {
        model.addAttribute("konkursId", konkursId);
        model.addAttribute("id", id);
        model.addAttribute("unos", unos);
        return "kategorije/forma";
    }

    private static String formaSGreskom(Model model, HttpServletResponse odgovor, long konkursId, Long id,
                                        Map<String, String> unos, RuntimeException greska) {
        model.addAttribute("greska", GreskeBaze.poruka(greska));
        odgovor.setStatus(422);
        return forma(model, konkursId, id, unos);
    }
}
