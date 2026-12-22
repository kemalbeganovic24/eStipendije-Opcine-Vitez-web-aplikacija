package ba.vitez.estipendija;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrijaveBazaTest extends BazaTest {

    /** Forma prijave na otvoreni demo konkurs iz db/seed.sql. */
    static Map<String, String> prijava(String kategorija) {
        Map<String, String> unos = new HashMap<>(StudentiBazaTest.STUDIJ);
        unos.put("konkursId", "2");
        unos.put("kategorijaId", kategorija);
        return unos;
    }

    @Test
    void nacrtIDomacinstvo() {
        Map<String, String> podaci = StudentiBazaTest.noviStudent();
        gost().post("/registracija", podaci);
        Preglednik student = gost().prijavi(podaci.get("korisnickoIme"), "Lozinka123");

        long id = student.post("/prijave", prijava("4")).id();
        assertTrue(student.post("/prijave", prijava("4")).html().contains("Već imate prijavu"));
        assertTrue(student.put("/prijave/" + id, prijava("1")).html().contains("Odaberite kategoriju"));

        long clan = student.post("/prijave/" + id + "/clanovi", Map.of("imePrezime", "Test Otac", "srodstvo", "OTAC",
                "godinaRodjenja", "1975", "statusClana", "ZAPOSLEN")).id();
        student.post("/clanovi/" + clan + "/primanja", Map.of("vrstaPrimanja", "PLATA", "mjesecniIznos", "1250,50"));
        assertTrue(student.get("/prijave/" + id).html().contains("625,25 KM")); // 1250,50 na dva člana

        // Drugi student ne vidi i ne mijenja ništa od ovoga
        Preglednik drugi = kao("demo.lejla");
        assertEquals(404, drugi.get("/prijave/" + id).status());
        assertEquals(404, drugi.delete("/prijave/" + id).status());
        assertEquals(404, drugi.delete("/clanovi/" + clan).status());

        assertEquals(302, student.delete("/prijave/" + id).status());
        assertEquals(404, student.get("/prijave/" + id).status());
    }

    @Test
    void vidljivostZavisiOdUloge() {
        Preglednik komisija = kao("demo.komisija1"); // dodijeljene prijave 1 i 3
        assertEquals(200, komisija.get("/prijave/1").status());
        assertEquals(404, komisija.get("/prijave/2").status());
        assertEquals(200, kao("demo.admin").get("/prijave/2").status());
    }

    @Test
    void podnesenaPrijavaJeZakljucana() {
        Preglednik tarik = kao("demo.tarik");
        assertEquals(422, tarik.put("/prijave/5", prijava("4")).status());
        assertEquals(422, tarik.delete("/prijave/5").status());
        assertEquals(422, tarik.get("/prijave/nova?konkurs=1").status());
    }
}
