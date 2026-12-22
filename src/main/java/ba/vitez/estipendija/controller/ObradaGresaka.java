package ba.vitez.estipendija.controller;

import ba.vitez.estipendija.util.GreskaAplikacije;
import ba.vitez.estipendija.util.GreskeBaze;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.dao.DataAccessException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.ModelAndView;

/**
 * Greške koje kontroler nije sam obradio. Sve što ovdje nije navedeno Spring prikazuje
 * kroz stranicu error.ftlh, bez detalja za korisnika.
 */
@ControllerAdvice
public class ObradaGresaka {

    @ExceptionHandler(GreskaAplikacije.class)
    public ModelAndView greskaAplikacije(GreskaAplikacije greska, HttpServletResponse odgovor) {
        return stranica(greska.getMessage(), greska.getStatus(), odgovor);
    }

    @ExceptionHandler(DataAccessException.class)
    public ModelAndView greskaBaze(DataAccessException greska, HttpServletResponse odgovor) {
        return stranica(GreskeBaze.poruka(greska), 422, odgovor);
    }

    /** Prevelika ili prekinuto poslana datoteka. */
    @ExceptionHandler(MultipartException.class)
    public ModelAndView greskaDatoteke(HttpServletResponse odgovor) {
        return stranica("Datoteka nije primljena. PDF smije imati najviše 12 MB.", 422, odgovor);
    }

    private static ModelAndView stranica(String tekst, int status, HttpServletResponse odgovor) {
        odgovor.setStatus(status);
        return new ModelAndView("greska", "tekst", tekst);
    }
}
