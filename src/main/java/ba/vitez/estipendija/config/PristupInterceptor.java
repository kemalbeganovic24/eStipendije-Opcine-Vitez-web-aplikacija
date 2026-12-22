package ba.vitez.estipendija.config;

import ba.vitez.estipendija.model.Korisnik;
import ba.vitez.estipendija.util.GreskaPristupa;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

/** Prije svake metode kontrolera provjerava prijavu i ulogu prema oznaci {@link Dozvoljeno}. */
@Component
public class PristupInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest zahtjev, HttpServletResponse odgovor, Object metoda) throws Exception {
        if (!(metoda instanceof HandlerMethod kontroler)) {
            return true; // slike, CSS i JavaScript
        }
        Dozvoljeno pravilo = kontroler.getMethodAnnotation(Dozvoljeno.class);
        if (pravilo != null && pravilo.svima()) {
            return true;
        }
        Korisnik korisnik = (Korisnik) zahtjev.getAttribute("korisnik");
        if (korisnik == null) {
            odgovor.sendRedirect("/prijava");
            return false;
        }
        if (pravilo != null && !Arrays.asList(pravilo.value()).contains(korisnik.getUloga())) {
            throw new GreskaPristupa("Nemate pravo pristupa ovoj stranici.");
        }
        return true;
    }
}
