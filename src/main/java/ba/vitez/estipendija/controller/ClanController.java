package ba.vitez.estipendija.controller;

import ba.vitez.estipendija.config.Dozvoljeno;
import ba.vitez.estipendija.model.Clan;
import ba.vitez.estipendija.model.Korisnik;
import ba.vitez.estipendija.model.Srodstvo;
import ba.vitez.estipendija.model.StatusClana;
import ba.vitez.estipendija.model.Uloga;
import ba.vitez.estipendija.model.VrstaPrimanja;
import ba.vitez.estipendija.service.ClanService;
import ba.vitez.estipendija.service.PrijavaService;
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

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/** Članovi domaćinstva i njihova primanja; uređuje ih student u svom nacrtu. */
@Controller
public class ClanController {

    private final ClanService clanovi;
    private final PrijavaService prijave;

    public ClanController(ClanService clanovi, PrijavaService prijave) {
        this.clanovi = clanovi;
        this.prijave = prijave;
    }

    /** GET: prazna forma. */
    @GetMapping("/prijave/{prijavaId}/clanovi/novi")
    @Dozvoljeno(Uloga.STUDENT)
    public String novi(@RequestAttribute("korisnik") Korisnik korisnik, @PathVariable("prijavaId") long prijavaId,
                       Model model) {
        prijave.nadji(korisnik, prijavaId);
        return forma(model, prijavaId, null, Map.of());
    }

    /** GET: forma popunjena podacima iz baze, s primanjima. */
    @GetMapping("/clanovi/{id}/uredi")
    @Dozvoljeno(Uloga.STUDENT)
    public String uredi(@RequestAttribute("korisnik") Korisnik korisnik, @PathVariable("id") long id, Model model) {
        Clan clan = clanovi.nadji(korisnik, id);
        return forma(model, clan.getPrijavaId(), clan, uFormu(clan));
    }

    /** POST: novi član. */
    @PostMapping("/prijave/{prijavaId}/clanovi")
    @Dozvoljeno(Uloga.STUDENT)
    public String kreiraj(@RequestAttribute("korisnik") Korisnik korisnik, @PathVariable("prijavaId") long prijavaId,
                          @RequestParam Map<String, String> unos, Model model, HttpServletResponse odgovor,
                          RedirectAttributes poruke) {
        try {
            long id = clanovi.kreiraj(korisnik, prijavaId, unos);
            poruke.addFlashAttribute("poruka", "Član je dodan. Unesite njegova primanja ako ih ima.");
            return "redirect:/clanovi/" + id + "/uredi";
        } catch (GreskaUnosa | DataAccessException greska) {
            return formaSGreskom(model, odgovor, prijavaId, null, unos, greska);
        }
    }

    /** PUT: izmjena člana. */
    @PutMapping("/clanovi/{id}")
    @Dozvoljeno(Uloga.STUDENT)
    public String izmijeni(@RequestAttribute("korisnik") Korisnik korisnik, @PathVariable("id") long id,
                           @RequestParam Map<String, String> unos, Model model, HttpServletResponse odgovor,
                           RedirectAttributes poruke) {
        Clan clan = clanovi.nadji(korisnik, id);
        try {
            clanovi.izmijeni(korisnik, clan, unos);
            poruke.addFlashAttribute("poruka", "Član je sačuvan.");
            return "redirect:/prijave/" + clan.getPrijavaId();
        } catch (GreskaUnosa | DataAccessException greska) {
            return formaSGreskom(model, odgovor, clan.getPrijavaId(), clan, unos, greska);
        }
    }

    /** DELETE: brisanje člana i njegovih primanja. */
    @DeleteMapping("/clanovi/{id}")
    @Dozvoljeno(Uloga.STUDENT)
    public String obrisi(@RequestAttribute("korisnik") Korisnik korisnik, @PathVariable("id") long id,
                         RedirectAttributes poruke) {
        Clan clan = clanovi.nadji(korisnik, id);
        clanovi.obrisi(korisnik, clan);
        poruke.addFlashAttribute("poruka", "Član je obrisan.");
        return "redirect:/prijave/" + clan.getPrijavaId();
    }

    /** POST: novo primanje člana. */
    @PostMapping("/clanovi/{id}/primanja")
    @Dozvoljeno(Uloga.STUDENT)
    public String dodajPrimanje(@RequestAttribute("korisnik") Korisnik korisnik, @PathVariable("id") long id,
                                @RequestParam Map<String, String> unos, Model model, HttpServletResponse odgovor,
                                RedirectAttributes poruke) {
        Clan clan = clanovi.nadji(korisnik, id);
        try {
            clanovi.dodajPrimanje(korisnik, clan, unos);
            poruke.addFlashAttribute("poruka", "Primanje je dodano.");
            return "redirect:/clanovi/" + id + "/uredi";
        } catch (GreskaUnosa | DataAccessException greska) {
            return formaSGreskom(model, odgovor, clan.getPrijavaId(), clan, uFormu(clan), greska);
        }
    }

    /** DELETE: brisanje primanja. */
    @DeleteMapping("/clanovi/{id}/primanja/{primanjeId}")
    @Dozvoljeno(Uloga.STUDENT)
    public String obrisiPrimanje(@RequestAttribute("korisnik") Korisnik korisnik, @PathVariable("id") long id,
                                 @PathVariable("primanjeId") long primanjeId, RedirectAttributes poruke) {
        clanovi.obrisiPrimanje(korisnik, clanovi.nadji(korisnik, id), primanjeId);
        poruke.addFlashAttribute("poruka", "Primanje je obrisano.");
        return "redirect:/clanovi/" + id + "/uredi";
    }

    /** @param clan postojeći član ili null za novog */
    private String forma(Model model, long prijavaId, Clan clan, Map<String, String> unos) {
        model.addAttribute("prijavaId", prijavaId);
        model.addAttribute("clan", clan);
        model.addAttribute("unos", unos);
        model.addAttribute("primanja", clan == null ? List.of() : clanovi.primanja(clan.getId()));
        model.addAttribute("srodstva", Arrays.stream(Srodstvo.values()).filter(s -> s != Srodstvo.STUDENT).toList());
        model.addAttribute("statusiClana", StatusClana.values());
        model.addAttribute("vrstePrimanja", VrstaPrimanja.values());
        return "clanovi/forma";
    }

    private String formaSGreskom(Model model, HttpServletResponse odgovor, long prijavaId, Clan clan,
                                 Map<String, String> unos, RuntimeException greska) {
        model.addAttribute("greska", GreskeBaze.poruka(greska));
        odgovor.setStatus(422);
        return forma(model, prijavaId, clan, unos);
    }

    private static Map<String, String> uFormu(Clan c) {
        return Map.of("imePrezime", c.getImePrezime(), "srodstvo", c.getSrodstvo().name(),
                "godinaRodjenja", String.valueOf(c.getGodinaRodjenja()), "statusClana", c.getStatusClana().name());
    }
}
