package ba.vitez.estipendija.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.URI;
import java.util.Set;

/**
 * Sigurnosna zaglavlja i zaštita od CSRF napada: izmjene prihvatamo samo ako ih je
 * poslala naša stranica, a ne neka druga web lokacija.
 */
@Component
public class SigurnosniFilter extends OncePerRequestFilter {

    private static final Set<String> SAMO_CITANJE = Set.of("GET", "HEAD", "OPTIONS");

    @Override
    protected void doFilterInternal(HttpServletRequest zahtjev, HttpServletResponse odgovor, FilterChain lanac)
            throws ServletException, IOException {
        odgovor.setHeader("X-Content-Type-Options", "nosniff");
        odgovor.setHeader("X-Frame-Options", "SAMEORIGIN");
        odgovor.setHeader("Referrer-Policy", "same-origin");
        // PDF čitač u pregledniku ne radi uz ovo pravilo, a PDF ionako nije HTML stranica.
        if (!zahtjev.getRequestURI().startsWith("/dokumenti/")) {
            odgovor.setHeader("Content-Security-Policy",
                    "default-src 'self'; object-src 'none'; base-uri 'self'; form-action 'self'; frame-ancestors 'self'");
        }
        if (!SAMO_CITANJE.contains(zahtjev.getMethod()) && !saNaseStranice(zahtjev)) {
            odgovor.sendError(HttpServletResponse.SC_FORBIDDEN, "Zahtjev nije poslan s ove stranice.");
            return;
        }
        lanac.doFilter(zahtjev, odgovor);
    }

    private static boolean saNaseStranice(HttpServletRequest zahtjev) {
        String porijeklo = zahtjev.getHeader("Sec-Fetch-Site");
        if (porijeklo != null) {
            return porijeklo.equals("same-origin");
        }
        String izvor = zahtjev.getHeader("Origin");
        if (izvor == null) {
            return true; // nije preglednik, pa nema ni kolačića koji bi se zloupotrijebio
        }
        try {
            return zahtjev.getHeader("Host").equals(URI.create(izvor).getRawAuthority());
        } catch (IllegalArgumentException neispravan) {
            return false;
        }
    }
}
