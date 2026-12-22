package ba.vitez.estipendija.controller;

import ba.vitez.estipendija.config.Dozvoljeno;
import ba.vitez.estipendija.model.Korisnik;
import ba.vitez.estipendija.service.AuthService;
import ba.vitez.estipendija.util.GreskaUnosa;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;

/** Prijava na stranicu i odjava. */
@Controller
public class PrijavaController {

    private final AuthService auth;

    public PrijavaController(AuthService auth) {
        this.auth = auth;
    }

    /** Početna adresa vodi na konkurse ili, bez prijave, na formu za prijavu. */
    @GetMapping("/")
    public String pocetna() {
        return "redirect:/konkursi";
    }

    /** GET: forma za prijavu. */
    @GetMapping("/prijava")
    @Dozvoljeno(svima = true)
    public String forma(@RequestAttribute(name = "korisnik", required = false) Korisnik korisnik) {
        return korisnik == null ? "sistem/prijava" : "redirect:/konkursi";
    }

    /** POST: provjera lozinke i otvaranje sesije. */
    @PostMapping("/prijava")
    @Dozvoljeno(svima = true)
    public String prijavi(@RequestParam(name = "korisnickoIme", defaultValue = "") String korisnickoIme,
                          @RequestParam(name = "lozinka", defaultValue = "") String lozinka,
                          HttpServletRequest zahtjev, HttpServletResponse odgovor, Model model) {
        try {
            auth.prijavi(korisnickoIme, lozinka, zahtjev);
            return "redirect:/konkursi";
        } catch (GreskaUnosa greska) {
            odgovor.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            model.addAttribute("greska", greska.getMessage());
            model.addAttribute("korisnickoIme", korisnickoIme);
            return "sistem/prijava";
        }
    }

    /** DELETE: odjava briše sesiju. */
    @DeleteMapping("/prijava")
    public String odjavi(@RequestAttribute("korisnik") Korisnik korisnik, HttpSession sesija) {
        auth.odjavi(korisnik, sesija);
        return "redirect:/prijava";
    }
}
