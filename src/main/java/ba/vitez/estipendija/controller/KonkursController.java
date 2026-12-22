package ba.vitez.estipendija.controller;

import ba.vitez.estipendija.config.Dozvoljeno;
import ba.vitez.estipendija.model.Konkurs;
import ba.vitez.estipendija.model.Korisnik;
import ba.vitez.estipendija.model.StatusKonkursa;
import ba.vitez.estipendija.model.Uloga;
import ba.vitez.estipendija.service.KategorijaService;
import ba.vitez.estipendija.service.KonkursService;
import ba.vitez.estipendija.util.Datumi;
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

import java.util.HashMap;
import java.util.Map;

/** Konkursi: prima zahtjev, poziva servis i bira stranicu. SQL-a i pravila ovdje nema. */
@Controller
public class KonkursController {

    private final KonkursService konkursi;
    private final KategorijaService kategorije;

    public KonkursController(KonkursService konkursi, KategorijaService kategorije) {
        this.konkursi = konkursi;
        this.kategorije = kategorije;
    }

    /** GET /konkursi: lista s pretragom. */
    @GetMapping("/konkursi")
    public String lista(@RequestAttribute("korisnik") Korisnik korisnik,
                        @RequestParam(name = "pojam", defaultValue = "") String pojam,
                        @RequestParam(name = "status", defaultValue = "") String status, Model model) {
        StatusKonkursa filter = Validacija.izbor(status, StatusKonkursa.class);
        model.addAttribute("konkursi", konkursi.lista(korisnik, pojam, filter));
        model.addAttribute("statusi", StatusKonkursa.values());
        model.addAttribute("pojam", pojam);
        model.addAttribute("status", status);
        return "konkursi/lista";
    }

    /** GET /konkursi/5: jedan konkurs s kategorijama. */
    @GetMapping("/konkursi/{id}")
    public String prikaz(@RequestAttribute("korisnik") Korisnik korisnik, @PathVariable("id") long id, Model model) {
        Konkurs konkurs = konkursi.nadji(korisnik, id);
        model.addAttribute("konkurs", konkurs);
        model.addAttribute("kategorije", kategorije.zaKonkurs(id));
        model.addAttribute("mozePrijaviti", korisnik.jeStudent() && konkurs.primaPrijave(Datumi.sadaUtc()));
        model.addAttribute("mozeMijenjati", korisnik.getUloga() == Uloga.ADMIN && konkurs.jeNacrt());
        return "konkursi/prikaz";
    }

    /** GET /konkursi/novi: prazna forma. */
    @GetMapping("/konkursi/novi")
    @Dozvoljeno(Uloga.ADMIN)
    public String novi(Model model) {
        return forma(model, null, Map.of());
    }

    /** GET /konkursi/5/uredi: forma popunjena podacima iz baze. */
    @GetMapping("/konkursi/{id}/uredi")
    @Dozvoljeno(Uloga.ADMIN)
    public String uredi(@RequestAttribute("korisnik") Korisnik korisnik, @PathVariable("id") long id, Model model) {
        Konkurs konkurs = konkursi.nadji(korisnik, id);
        if (!konkurs.jeNacrt()) {
            throw new GreskaUnosa("Mijenjati se može samo konkurs u nacrtu.");
        }
        return forma(model, id, uFormu(konkurs));
    }

    /** POST /konkursi: kreiranje. */
    @PostMapping("/konkursi")
    @Dozvoljeno(Uloga.ADMIN)
    public String kreiraj(@RequestAttribute("korisnik") Korisnik korisnik, @RequestParam Map<String, String> unos,
                          Model model, HttpServletResponse odgovor, RedirectAttributes poruke) {
        try {
            long id = konkursi.kreiraj(korisnik, unos);
            poruke.addFlashAttribute("poruka", "Konkurs je kreiran.");
            return "redirect:/konkursi/" + id;
        } catch (GreskaUnosa | DataAccessException greska) {
            return formaSGreskom(model, odgovor, null, unos, greska);
        }
    }

    /** PUT /konkursi/5: izmjena. */
    @PutMapping("/konkursi/{id}")
    @Dozvoljeno(Uloga.ADMIN)
    public String izmijeni(@RequestAttribute("korisnik") Korisnik korisnik, @PathVariable("id") long id,
                           @RequestParam Map<String, String> unos, Model model, HttpServletResponse odgovor,
                           RedirectAttributes poruke) {
        try {
            konkursi.izmijeni(korisnik, id, unos);
            poruke.addFlashAttribute("poruka", "Izmjene su sačuvane.");
            return "redirect:/konkursi/" + id;
        } catch (GreskaUnosa | DataAccessException greska) {
            return formaSGreskom(model, odgovor, id, unos, greska);
        }
    }

    /** DELETE /konkursi/5: brisanje nacrta. */
    @DeleteMapping("/konkursi/{id}")
    @Dozvoljeno(Uloga.ADMIN)
    public String obrisi(@RequestAttribute("korisnik") Korisnik korisnik, @PathVariable("id") long id,
                         RedirectAttributes poruke) {
        konkursi.obrisi(korisnik, id);
        poruke.addFlashAttribute("poruka", "Konkurs je obrisan.");
        return "redirect:/konkursi";
    }

    /** Ista forma za novi konkurs (id je null) i za izmjenu. */
    private static String forma(Model model, Long id, Map<String, String> unos) {
        model.addAttribute("id", id);
        model.addAttribute("unos", unos);
        return "konkursi/forma";
    }

    /** Vraća formu s porukom i onim što je korisnik već upisao. */
    private static String formaSGreskom(Model model, HttpServletResponse odgovor, Long id, Map<String, String> unos,
                                        RuntimeException greska) {
        model.addAttribute("greska", GreskeBaze.poruka(greska));
        odgovor.setStatus(422);
        return forma(model, id, unos);
    }

    private static Map<String, String> uFormu(Konkurs k) {
        Map<String, String> unos = new HashMap<>();
        unos.put("naziv", k.getNaziv());
        unos.put("akademskaGodina", k.getAkademskaGodina());
        unos.put("opis", k.getOpis());
        unos.put("ukupanBudzet", k.getUkupanBudzet().toPlainString());
        unos.put("brojStipendija", String.valueOf(k.getBrojStipendija()));
        unos.put("datumOd", Datumi.zaPolje(k.getDatumOd()));
        unos.put("datumDo", Datumi.zaPolje(k.getDatumDo()));
        unos.put("rokDopune", Datumi.zaPolje(k.getRokDopune()));
        unos.put("rokZalbi", Datumi.zaPolje(k.getRokZalbi()));
        return unos;
    }
}
