package ba.vitez.estipendija.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Formatiranje vrijednosti u stranicama, npr. {@code ${prikaz.novac(k.ukupanBudzet)}}.
 * Metode primaju Object, da stranica može poslati i praznu vrijednost ({@code k.rokDopune!}).
 */
public class Prikaz {

    private static final DateTimeFormatter DATUM = DateTimeFormatter.ofPattern("dd.MM.yyyy.");
    private static final DateTimeFormatter VRIJEME = DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm");

    public String datum(Object vrijednost) {
        if (vrijednost instanceof LocalDate datum) {
            return DATUM.format(datum);
        }
        return vrijednost instanceof LocalDateTime utc ? DATUM.format(Datumi.lokalno(utc)) : "–";
    }

    public String vrijeme(Object vrijednost) {
        return vrijednost instanceof LocalDateTime utc ? VRIJEME.format(Datumi.lokalno(utc)) : "–";
    }

    /** Iznos u obliku 1.234,50 KM. */
    public String novac(Object vrijednost) {
        return vrijednost instanceof BigDecimal iznos ? String.format(Locale.GERMANY, "%,.2f KM", iznos) : "–";
    }

    /** Decimalni broj s dvije decimale, npr. prosjek 8.75. */
    public String broj(Object vrijednost) {
        return vrijednost instanceof BigDecimal broj ? broj.setScale(2, RoundingMode.HALF_UP).toPlainString() : "–";
    }
}
