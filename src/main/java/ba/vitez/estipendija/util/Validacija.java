package ba.vitez.estipendija.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;

/**
 * Provjere unosa iz formi. Svaka metoda prima cijelu formu, naziv polja u formi i naziv za poruku.
 * Pravila prate db/schema.sql i desktop aplikaciju, da obje prihvataju iste podatke.
 */
public final class Validacija {

    private Validacija() {
    }

    /** Neobavezan tekst: prazno polje postaje null. */
    public static String tekst(Map<String, String> unos, String polje, String naziv, int najvise) {
        String vrijednost = unos.get(polje);
        if (vrijednost == null || vrijednost.isBlank()) {
            return null;
        }
        String cisto = vrijednost.strip();
        if (cisto.codePointCount(0, cisto.length()) > najvise) {
            throw new GreskaUnosa("Polje „" + naziv + "” smije imati najviše " + najvise + " znakova.");
        }
        return cisto;
    }

    public static String obavezanTekst(Map<String, String> unos, String polje, String naziv, int najvise) {
        String vrijednost = tekst(unos, polje, naziv, najvise);
        if (vrijednost == null) {
            throw new GreskaUnosa("Popunite polje „" + naziv + "”.");
        }
        return vrijednost;
    }

    /** Neobavezan cijeli broj. */
    public static Integer cijeliBroj(Map<String, String> unos, String polje, String naziv, int min, int max) {
        String vrijednost = tekst(unos, polje, naziv, 20);
        if (vrijednost == null) {
            return null;
        }
        if (vrijednost.matches("[0-9]{1,9}")) {
            int broj = Integer.parseInt(vrijednost);
            if (broj >= min && broj <= max) {
                return broj;
            }
        }
        throw new GreskaUnosa("Polje „" + naziv + "” mora biti cijeli broj između " + min + " i " + max + ".");
    }

    public static int obavezanBroj(Map<String, String> unos, String polje, String naziv, int min, int max) {
        obavezanTekst(unos, polje, naziv, 20);
        return cijeliBroj(unos, polje, naziv, min, max);
    }

    /** Neobavezan decimalni broj s najviše dvije decimale; prihvata zarez i tačku. */
    public static BigDecimal decimalniBroj(Map<String, String> unos, String polje, String naziv, String min, String max) {
        String vrijednost = tekst(unos, polje, naziv, 20);
        if (vrijednost == null) {
            return null;
        }
        String broj = vrijednost.replace(',', '.');
        if (broj.matches("[0-9]+([.][0-9]{1,2})?")) {
            BigDecimal rezultat = new BigDecimal(broj);
            if (rezultat.compareTo(new BigDecimal(min)) >= 0 && rezultat.compareTo(new BigDecimal(max)) <= 0) {
                return rezultat;
            }
        }
        throw new GreskaUnosa("Polje „" + naziv + "” mora biti broj između " + min + " i " + max
                + ", s najviše dvije decimale.");
    }

    public static BigDecimal obavezanDecimalni(Map<String, String> unos, String polje, String naziv, String min, String max) {
        obavezanTekst(unos, polje, naziv, 20);
        return decimalniBroj(unos, polje, naziv, min, max);
    }

    /** Neobavezan datum iz polja {@code <input type="date">}. */
    public static LocalDate datum(Map<String, String> unos, String polje, String naziv) {
        String vrijednost = tekst(unos, polje, naziv, 10);
        if (vrijednost == null) {
            return null;
        }
        try {
            LocalDate datum = LocalDate.parse(vrijednost);
            if (datum.getYear() >= 1900 && datum.getYear() <= 2100) {
                return datum;
            }
        } catch (DateTimeParseException neispravan) {
            // ista poruka kao za godinu izvan raspona
        }
        throw new GreskaUnosa("Polje „" + naziv + "” nije ispravan datum.");
    }

    public static LocalDate obavezanDatum(Map<String, String> unos, String polje, String naziv) {
        obavezanTekst(unos, polje, naziv, 10);
        return datum(unos, polje, naziv);
    }

    /** Vrijednost iz padajuće liste; prazno ili nepoznato postaje null. */
    public static <E extends Enum<E>> E izbor(String vrijednost, Class<E> vrsta) {
        for (E mogucnost : vrsta.getEnumConstants()) {
            if (mogucnost.name().equals(vrijednost)) {
                return mogucnost;
            }
        }
        return null;
    }

    public static <E extends Enum<E>> E obavezanIzbor(Map<String, String> unos, String polje, String naziv, Class<E> vrsta) {
        E izabrano = izbor(unos.get(polje), vrsta);
        if (izabrano == null) {
            throw new GreskaUnosa("Odaberite: " + naziv + ".");
        }
        return izabrano;
    }

    /** ID iz skrivenog polja forme; neispravna vrijednost postaje null. */
    public static Long id(String vrijednost) {
        return vrijednost != null && vrijednost.matches("[1-9][0-9]{0,14}") ? Long.valueOf(vrijednost) : null;
    }
}
