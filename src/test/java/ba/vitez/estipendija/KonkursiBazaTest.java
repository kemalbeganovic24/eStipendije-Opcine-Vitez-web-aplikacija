package ba.vitez.estipendija;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KonkursiBazaTest extends BazaTest {

    /** Ispravna forma konkursa. */
    static Map<String, String> konkurs(String naziv) {
        return new HashMap<>(Map.of("naziv", naziv, "akademskaGodina", "2027/2028", "ukupanBudzet", "5000",
                "brojStipendija", "3", "datumOd", "2027-10-01", "datumDo", "2027-10-31"));
    }

    @Test
    void bezPrijaveSeOtvaraForma() {
        Preglednik.Odgovor o = gost().get("/konkursi");
        assertEquals(302, o.status());
        assertTrue(o.adresa().endsWith("/prijava"));
        assertEquals(401, gost().post("/prijava", Map.of("korisnickoIme", "nema", "lozinka", "x")).status());
    }

    @Test
    void crudKrozSveCetiriMetode() {
        Preglednik admin = kao("demo.admin");
        long id = admin.post("/konkursi", konkurs("CRUD <b>test</b>")).id();
        String html = admin.get("/konkursi/" + id).html();
        assertTrue(html.contains("CRUD &lt;b&gt;test")); // HTML iz unosa se ne izvršava
        assertTrue(html.contains("31.10.2027. 23:59"));
        assertTrue(admin.get("/konkursi/" + id + "/uredi").html().contains("value=\"2027-10-31\""));

        assertEquals(302, admin.put("/konkursi/" + id, konkurs("Izmijenjen")).status());
        assertTrue(admin.get("/konkursi/" + id).html().contains("Izmijenjen"));
        assertEquals(302, admin.delete("/konkursi/" + id).status());
        assertEquals(404, admin.get("/konkursi/" + id).status());
    }

    @Test
    void neispravanUnosVracaPopunjenuFormu() {
        Map<String, String> unos = konkurs("Moj naziv");
        unos.put("datumDo", "2027-01-01");
        Preglednik.Odgovor o = kao("demo.admin").post("/konkursi", unos);
        assertEquals(422, o.status());
        assertTrue(o.html().contains("Moj naziv") && o.html().contains("prije početka"));
    }

    @Test
    void otvorenKonkursJeZakljucan() {
        Preglednik admin = kao("demo.admin");
        assertEquals(422, admin.put("/konkursi/2", konkurs("X")).status());
        assertEquals(422, admin.delete("/konkursi/2").status());
    }

    @Test
    void studentNeVidiNacrtINeKreiraKonkurs() {
        Preglednik student = kao("demo.lejla");
        assertEquals(404, student.get("/konkursi/3").status());
        assertFalse(student.get("/konkursi").html().contains("Nacrt buduceg"));
        assertEquals(403, student.post("/konkursi", konkurs("X")).status());
    }
}
