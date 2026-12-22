package ba.vitez.estipendija;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KategorijeBazaTest extends BazaTest {

    private static Map<String, String> kategorija(String naziv, String kvota) {
        return new HashMap<>(Map.of("naziv", naziv, "kvotaStipendija", kvota, "minProsjek", "7,50", "aktivna", "da"));
    }

    @Test
    void crudIProvjeraKvote() {
        Preglednik admin = kao("demo.admin");
        long konkurs = admin.post("/konkursi", KonkursiBazaTest.konkurs("Za kategorije")).id(); // 3 stipendije
        String adresa = "/konkursi/" + konkurs + "/kategorije";

        assertEquals(302, admin.post(adresa, kategorija("Socijalna", "2")).status());
        assertTrue(admin.post(adresa, kategorija("Socijalna", "1")).html().contains("već postoji"));
        assertTrue(admin.post(adresa, kategorija("Druga", "2")).html().contains("Zbir kvota (4)"));

        String html = admin.get("/konkursi/" + konkurs).html();
        String id = html.replaceAll("(?s).*?/kategorije/([0-9]+)/uredi.*", "$1");
        assertTrue(admin.get("/kategorije/" + id + "/uredi").html().contains("value=\"7.50\""));
        assertEquals(302, admin.put("/kategorije/" + id, kategorija("Socijalna", "3")).status());

        // Konkurs se ne briše dok ima kategoriju
        assertTrue(admin.delete("/konkursi/" + konkurs).html().contains("Prvo ih obrišite"));
        assertEquals(302, admin.delete("/kategorije/" + id).status());
        assertEquals(302, admin.delete("/konkursi/" + konkurs).status());
    }
}
