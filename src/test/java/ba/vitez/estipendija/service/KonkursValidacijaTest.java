package ba.vitez.estipendija.service;

import ba.vitez.estipendija.model.Konkurs;
import ba.vitez.estipendija.util.GreskaUnosa;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KonkursValidacijaTest {

    @Test
    void ispravanKonkurs() {
        Konkurs k = KonkursValidacija.provjeri(ispravan());
        assertEquals("Stipendije", k.getNaziv());
        assertEquals(new BigDecimal("10000.50"), k.getUkupanBudzet());
        assertNull(k.getOpis());
        assertNull(k.getRokDopune());
    }

    @Test
    void neispravniPodaciSeOdbijaju() {
        odbija("naziv", " ", "Naziv konkursa");
        odbija("akademskaGodina", "2026/2028", "uzastopne");
        odbija("ukupanBudzet", "-5", "budžet");
        odbija("brojStipendija", "0", "Broj stipendija");
        odbija("datumDo", "2027-02-31", "ispravan datum");
        odbija("datumDo", "2026-09-30", "prije početka");
        odbija("rokDopune", "2026-10-30", "dopunu");
    }

    private static void odbija(String polje, String vrijednost, String poruka) {
        Map<String, String> unos = ispravan();
        unos.put(polje, vrijednost);
        GreskaUnosa greska = assertThrows(GreskaUnosa.class, () -> KonkursValidacija.provjeri(unos));
        assertTrue(greska.getMessage().contains(poruka), greska.getMessage());
    }

    private static Map<String, String> ispravan() {
        return new HashMap<>(Map.of("naziv", " Stipendije ", "akademskaGodina", "2026/2027", "opis", "",
                "ukupanBudzet", "10000,50", "brojStipendija", "5", "datumOd", "2026-10-01", "datumDo", "2026-10-31",
                "rokDopune", ""));
    }
}
