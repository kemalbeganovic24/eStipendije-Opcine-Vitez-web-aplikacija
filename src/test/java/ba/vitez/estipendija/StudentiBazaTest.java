package ba.vitez.estipendija;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentiBazaTest extends BazaTest {

    static final Map<String, String> STUDIJ = Map.of("nazivUniverziteta", "Univerzitet u Zenici",
            "nazivFakulteta", "Politehnički fakultet", "smjer", "Softversko inženjerstvo", "ciklusStudija", "I",
            "godinaStudija", "3", "prosjekOcjena", "8,75");

    /** Izmišljeni podaci za registraciju, s ispravnim JMBG-om za 01.01.2006. */
    static Map<String, String> noviStudent() {
        String ime = "stud." + System.nanoTime();
        return new HashMap<>(Map.of("ime", "Test", "prezime", "Student", "email", ime + "@primjer.invalid",
                "korisnickoIme", ime, "lozinka", "Lozinka123", "datumRodjenja", "2006-01-01", "jmbg", testniJmbg(),
                "adresa", "Testna 1", "mjesto", "Vitez", "opcina", "Vitez"));
    }

    private static String testniJmbg() {
        while (true) {
            String osnova = String.format("0101006%05d", ThreadLocalRandom.current().nextInt(100_000));
            int zbir = 0;
            for (int i = 0; i < 6; i++) {
                zbir += (7 - i) * ((osnova.charAt(i) - '0') + (osnova.charAt(i + 6) - '0'));
            }
            int kontrolna = 11 - zbir % 11;
            if (kontrolna != 10) {
                return osnova + (kontrolna > 9 ? 0 : kontrolna);
            }
        }
    }

    @Test
    void registracijaIProfil() {
        Map<String, String> podaci = noviStudent();
        assertEquals(302, gost().post("/registracija", podaci).status());
        Preglednik student = gost().prijavi(podaci.get("korisnickoIme"), "Lozinka123");
        assertTrue(student.get("/profil").html().contains(podaci.get("jmbg")));

        Map<String, String> izmjena = new HashMap<>(podaci);
        izmjena.putAll(STUDIJ);
        izmjena.putAll(Map.of("vrstaRacuna", "IBAN", "brojRacuna", "BA39 1290 0794 0102 8494"));
        assertEquals(302, student.put("/profil", izmjena).status());
        String html = student.get("/profil").html();
        assertTrue(html.contains("value=\"8.75\"") && html.contains("BA391290079401028494"));

        // Isti JMBG ne može dobiti drugi račun
        podaci.put("korisnickoIme", podaci.get("korisnickoIme") + "x");
        podaci.put("email", "x" + podaci.get("email"));
        assertTrue(gost().post("/registracija", podaci).html().contains("JMBG već postoji"));
    }

    @Test
    void administratorNemaStudentskiProfil() {
        assertEquals(403, kao("demo.admin").get("/profil").status());
    }
}
