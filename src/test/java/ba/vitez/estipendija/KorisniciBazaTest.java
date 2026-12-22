package ba.vitez.estipendija;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KorisniciBazaTest extends BazaTest {

    @Test
    void zivotniCiklusRacuna() {
        Preglednik admin = kao("demo.admin");
        String ime = "kom." + System.nanoTime();
        Map<String, String> unos = new HashMap<>(Map.of("ime", "Nova", "prezime", "Članica",
                "email", ime + "@primjer.invalid", "korisnickoIme", ime, "uloga", "KOMISIJA", "lozinka", "PrvaLozinka1"));
        assertEquals(302, admin.post("/korisnici", unos).status());
        assertTrue(admin.post("/korisnici", unos).html().contains("Korisničko ime je već zauzeto"));
        String id = admin.get("/korisnici?pojam=" + ime).html().replaceAll("(?s).*?/korisnici/([0-9]+)/uredi.*", "$1");

        Preglednik komisija = gost().prijavi(ime, "PrvaLozinka1");
        assertEquals(403, komisija.get("/korisnici").status());

        // Nova lozinka prekida staru sesiju
        unos.put("lozinka", "DrugaLozinka1");
        unos.put("aktivan", "da");
        assertEquals(302, admin.put("/korisnici/" + id, unos).status());
        assertTrue(komisija.get("/konkursi").adresa().endsWith("/prijava"));

        // Deaktiviran račun odmah gubi pristup
        Preglednik ponovo = gost().prijavi(ime, "DrugaLozinka1");
        assertEquals(302, admin.delete("/korisnici/" + id).status());
        assertTrue(ponovo.get("/konkursi").adresa().endsWith("/prijava"));
    }

    @Test
    void administratorNeMozeDeaktiviratiSebe() {
        assertEquals(422, kao("demo.admin").delete("/korisnici/1").status());
    }
}
