package ba.vitez.estipendija;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DokumentiBazaTest extends BazaTest {

    private static final String ZAHTJEV = "7"; // obavezan dokument demo konkursa 2

    @Test
    void prilaganjeIPodnosenje() throws IOException {
        Map<String, String> podaci = StudentiBazaTest.noviStudent();
        gost().post("/registracija", podaci);
        Preglednik student = gost().prijavi(podaci.get("korisnickoIme"), "Lozinka123");
        String prijava = "/prijave/" + student.post("/prijave", PrijaveBazaTest.prijava("4")).id();

        // Bez obaveznog dokumenta nema podnošenja, a lažni PDF se odbija
        assertTrue(student.put(prijava + "/podnesi", Map.of()).html().contains("Priložite"));
        assertEquals(422, student.datoteka(prijava + "/dokumenti", ZAHTJEV, "nije pdf".getBytes(StandardCharsets.UTF_8)).status());

        assertEquals(302, student.datoteka(prijava + "/dokumenti", ZAHTJEV, pdf()).status());
        String html = student.get(prijava).html();
        assertTrue(html.contains("Uvjerenje čćšđž.pdf"));
        String dokument = "/dokumenti/" + html.replaceAll("(?s).*?/dokumenti/([0-9]+).*", "$1");
        assertTrue(student.get(dokument).html().startsWith("%PDF-"));
        assertEquals(404, kao("demo.lejla").get(dokument).status());

        assertEquals(302, student.put(prijava + "/podnesi", Map.of()).status());
        assertTrue(student.get(prijava).html().contains("STIP-2026-K2-"));
        assertEquals(422, student.put(prijava + "/podnesi", Map.of()).status());
        assertEquals(422, student.delete(dokument).status());
    }

    private static byte[] pdf() throws IOException {
        try (PDDocument dokument = new PDDocument(); ByteArrayOutputStream izlaz = new ByteArrayOutputStream()) {
            dokument.addPage(new PDPage());
            dokument.save(izlaz);
            return izlaz.toByteArray();
        }
    }
}
