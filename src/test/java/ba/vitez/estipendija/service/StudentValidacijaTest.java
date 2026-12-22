package ba.vitez.estipendija.service;

import ba.vitez.estipendija.model.VrstaRacuna;
import ba.vitez.estipendija.util.GreskaUnosa;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StudentValidacijaTest {

    @Test
    void jmbgProvjeravaDatumIKontrolnuCifru() {
        LocalDate datum = LocalDate.of(2006, 1, 1);
        assertEquals("0101006500006", StudentValidacija.jmbg("0101006500006", datum));
        assertThrows(GreskaUnosa.class, () -> StudentValidacija.jmbg("0101006500007", datum));
        assertThrows(GreskaUnosa.class, () -> StudentValidacija.jmbg("0101006500006", datum.minusYears(1)));
        assertThrows(GreskaUnosa.class, () -> StudentValidacija.jmbg("123", datum));
    }

    @Test
    void racunProvjeravaKontrolniBroj() {
        // Javni primjer IBAN-a za BiH
        assertEquals("BA391290079401028494", StudentValidacija.racun("BA39 1290 0794 0102 8494", VrstaRacuna.IBAN));
        assertEquals("1290079401028494", StudentValidacija.racun("129-007-94010284-94", VrstaRacuna.DOMACI));
        assertNull(StudentValidacija.racun(null, null));
        assertThrows(GreskaUnosa.class, () -> StudentValidacija.racun("1290079401028495", VrstaRacuna.DOMACI));
        assertThrows(GreskaUnosa.class, () -> StudentValidacija.racun("BA391290079401028495", VrstaRacuna.IBAN));
        assertThrows(GreskaUnosa.class, () -> StudentValidacija.racun("123", null));
    }
}
