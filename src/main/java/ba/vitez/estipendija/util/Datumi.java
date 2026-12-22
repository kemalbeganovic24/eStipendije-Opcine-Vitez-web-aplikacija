package ba.vitez.estipendija.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

/**
 * Datumi su u bazi u UTC, a korisnik ih unosi i vidi po sarajevskom vremenu.
 * Isto pravilo koristi DateTimes u desktop aplikaciji.
 */
public final class Datumi {

    public static final ZoneId ZONA = ZoneId.of("Europe/Sarajevo");

    private Datumi() {
    }

    /** 00:00 po lokalnom vremenu, izraženo u UTC. */
    public static LocalDateTime pocetakDana(LocalDate datum) {
        return datum == null ? null : uUtc(datum.atStartOfDay(ZONA));
    }

    /** 23:59:59 po lokalnom vremenu, izraženo u UTC. */
    public static LocalDateTime krajDana(LocalDate datum) {
        return datum == null ? null : uUtc(datum.atTime(23, 59, 59).atZone(ZONA));
    }

    public static ZonedDateTime lokalno(LocalDateTime utc) {
        return utc.atZone(ZoneOffset.UTC).withZoneSameInstant(ZONA);
    }

    /** Vrijednost za polje {@code <input type="date">}. */
    public static String zaPolje(LocalDateTime utc) {
        return utc == null ? "" : lokalno(utc).toLocalDate().toString();
    }

    public static LocalDateTime sadaUtc() {
        return LocalDateTime.now(ZoneOffset.UTC);
    }

    private static LocalDateTime uUtc(ZonedDateTime vrijeme) {
        return vrijeme.withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime();
    }
}
