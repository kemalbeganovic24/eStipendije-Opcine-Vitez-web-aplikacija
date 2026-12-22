package ba.vitez.estipendija.config;

import ba.vitez.estipendija.model.Korisnik;
import ba.vitez.estipendija.service.AuthService;
import ba.vitez.estipendija.util.Prikaz;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Za svaki zahtjev iz baze čita prijavljenog korisnika, pa deaktiviran račun odmah gubi pristup.
 * Postavlja i podatke koje koriste sve stranice: korisnik, putanja, verzija i prikaz.
 */
@Component
public class KorisnikFilter extends OncePerRequestFilter {

    private final AuthService auth;
    private final String verzija;
    private final Prikaz prikaz = new Prikaz();

    public KorisnikFilter(AuthService auth, @Value("${aplikacija.verzija}") String verzija) {
        this.auth = auth;
        this.verzija = verzija;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest zahtjev) {
        String putanja = zahtjev.getRequestURI();
        return putanja.startsWith("/css/") || putanja.startsWith("/js/") || putanja.startsWith("/img/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest zahtjev, HttpServletResponse odgovor, FilterChain lanac)
            throws ServletException, IOException {
        zahtjev.setAttribute("verzija", verzija);
        zahtjev.setAttribute("putanja", zahtjev.getRequestURI());
        zahtjev.setAttribute("prikaz", prikaz);

        HttpSession sesija = zahtjev.getSession(false);
        if (sesija != null && sesija.getAttribute(AuthService.SESIJA_ID) != null) {
            Korisnik korisnik = auth.izSesije(sesija);
            if (korisnik == null) {
                sesija.invalidate();
            } else {
                zahtjev.setAttribute("korisnik", korisnik);
            }
        }
        lanac.doFilter(zahtjev, odgovor);
    }
}
