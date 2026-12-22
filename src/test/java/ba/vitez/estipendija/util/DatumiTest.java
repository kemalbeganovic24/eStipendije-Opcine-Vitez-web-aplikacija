package ba.vitez.estipendija.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DatumiTest {

    @Test
    void zimiJeSarajevoJedanSatIspredUtc() {
        assertEquals(LocalDateTime.of(2026, 12, 21, 23, 0), Datumi.pocetakDana(LocalDate.of(2026, 12, 22)));
        assertEquals(LocalDateTime.of(2026, 12, 22, 22, 59, 59), Datumi.krajDana(LocalDate.of(2026, 12, 22)));
    }

    @Test
    void ljetiJeDvaSataIspredUtc() {
        assertEquals(LocalDateTime.of(2026, 6, 30, 22, 0), Datumi.pocetakDana(LocalDate.of(2026, 7, 1)));
    }

    @Test
    void datumSeVracaUFormuBezPomaka() {
        assertEquals("2026-10-25", Datumi.zaPolje(Datumi.krajDana(LocalDate.of(2026, 10, 25))));
        assertEquals("", Datumi.zaPolje(null));
    }

    @Test
    void prikazDatumaINovca() {
        Prikaz prikaz = new Prikaz();
        assertEquals("22.12.2026. 23:59", prikaz.vrijeme(Datumi.krajDana(LocalDate.of(2026, 12, 22))));
        assertEquals("–", prikaz.vrijeme(""));
        assertEquals("1.234,50 KM", prikaz.novac(new java.math.BigDecimal("1234.5")));
    }
}
