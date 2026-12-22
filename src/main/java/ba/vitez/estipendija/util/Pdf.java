package ba.vitez.estipendija.util;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;

/** Provjera PDF-a po sadržaju, jer se nastavak .pdf može dati bilo kojoj datoteci. */
public final class Pdf {

    /** 12 MB, isti limit kao u desktop aplikaciji. */
    public static final long NAJVISE_BAJTA = 12L * 1024 * 1024;

    private static final byte[] POCETAK = "%PDF-".getBytes(StandardCharsets.US_ASCII);

    private Pdf() {
    }

    /** @param limit manji limit iz konkursa ili null */
    public static void provjeri(String naziv, byte[] sadrzaj, Long limit) {
        if (naziv == null || naziv.isBlank() || sadrzaj.length == 0) {
            throw new GreskaUnosa("Odaberite PDF dokument.");
        }
        if (naziv.length() > 255 || naziv.length() < 5 || !naziv.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new GreskaUnosa("Odaberite datoteku s nastavkom .pdf i nazivom do 255 znakova.");
        }
        long najvise = limit == null ? NAJVISE_BAJTA : Math.min(limit, NAJVISE_BAJTA);
        if (sadrzaj.length > najvise) {
            throw new GreskaUnosa(String.format(Locale.ROOT, "PDF prelazi dozvoljenu veličinu od %.1f MB.",
                    najvise / 1024.0 / 1024.0));
        }
        if (!Arrays.equals(Arrays.copyOf(sadrzaj, POCETAK.length), POCETAK)) {
            throw new GreskaUnosa("Sadržaj datoteke „" + naziv + "” nije u PDF formatu.");
        }
        try (PDDocument pdf = Loader.loadPDF(sadrzaj)) {
            if (pdf.isEncrypted()) {
                throw new GreskaUnosa("„" + naziv + "” je zaštićen. Odaberite PDF bez lozinke.");
            }
            if (pdf.getNumberOfPages() < 1) {
                throw new GreskaUnosa("PDF mora imati barem jednu stranicu.");
            }
        } catch (InvalidPasswordException zasticen) {
            throw new GreskaUnosa("„" + naziv + "” je zaštićen. Odaberite PDF bez lozinke.");
        } catch (IOException neispravan) {
            throw new GreskaUnosa("„" + naziv + "” nije čitljiv PDF.");
        }
    }
}
