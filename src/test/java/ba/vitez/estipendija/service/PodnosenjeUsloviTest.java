package ba.vitez.estipendija.service;

import ba.vitez.estipendija.model.CiklusStudija;
import ba.vitez.estipendija.model.Dokument;
import ba.vitez.estipendija.model.Prijava;
import ba.vitez.estipendija.model.TrazeniDokument;
import ba.vitez.estipendija.util.GreskaUnosa;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PodnosenjeUsloviTest {

    @Test
    void nedostajuSamoObavezniDokumenti() {
        List<TrazeniDokument> trazeni = List.of(trazeni(1, null, "CIPS", true), trazeni(2, 9L, "Platna lista", true),
                trazeni(3, null, "Nagrada", false));
        PodnosenjeUslovi.spoji(trazeni, List.of(prilog(1, null)));
        assertEquals(List.of("Priložite: Platna lista (Otac)."), PodnosenjeUslovi.stoNedostaje(prijava("8.00"), trazeni));
    }

    @Test
    void prosjekIspodMinimumaINepotpunStudij() {
        assertTrue(PodnosenjeUslovi.stoNedostaje(prijava("6.99"), List.of()).get(0).contains("manji od minimalnog"));
        assertTrue(PodnosenjeUslovi.stoNedostaje(prijava(null), List.of()).get(0).contains("Unesite"));
    }

    @Test
    void prilogKojiSeViseNeTraziJeVisak() {
        List<TrazeniDokument> trazeni = List.of(trazeni(2, 9L, "Platna lista", true));
        assertDoesNotThrow(() -> PodnosenjeUslovi.zabraniVisak(trazeni, List.of(prilog(2, 9L))));
        assertThrows(GreskaUnosa.class, () -> PodnosenjeUslovi.zabraniVisak(trazeni, List.of(prilog(2, 8L))));
    }

    private static Prijava prijava(String prosjek) {
        Prijava p = new Prijava();
        p.setFakultetSnapshot("PTF");
        p.setCiklusStudijaSnapshot(CiklusStudija.I);
        p.setGodinaStudijaSnapshot(3);
        p.setProsjekOcjenaSnapshot(prosjek == null ? null : new BigDecimal(prosjek));
        p.setMinProsjek(new BigDecimal("7.00"));
        return p;
    }

    private static TrazeniDokument trazeni(long zahtjev, Long clan, String naziv, boolean obavezan) {
        TrazeniDokument t = new TrazeniDokument();
        t.setZahtjevId(zahtjev);
        t.setClanId(clan);
        t.setOsoba(clan == null ? null : "Otac");
        t.setNaziv(naziv);
        t.setObavezan(obavezan);
        return t;
    }

    private static Dokument prilog(long zahtjev, Long clan) {
        Dokument d = new Dokument();
        d.setZahtjevId(zahtjev);
        d.setClanId(clan);
        d.setOriginalniNaziv("a.pdf");
        return d;
    }
}
