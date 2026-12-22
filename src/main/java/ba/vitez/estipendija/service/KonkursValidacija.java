package ba.vitez.estipendija.service;

import ba.vitez.estipendija.model.Konkurs;
import ba.vitez.estipendija.util.Datumi;
import ba.vitez.estipendija.util.GreskaUnosa;

import java.time.LocalDate;
import java.util.Map;

import static ba.vitez.estipendija.util.Validacija.datum;
import static ba.vitez.estipendija.util.Validacija.obavezanBroj;
import static ba.vitez.estipendija.util.Validacija.obavezanDatum;
import static ba.vitez.estipendija.util.Validacija.obavezanDecimalni;
import static ba.vitez.estipendija.util.Validacija.obavezanTekst;
import static ba.vitez.estipendija.util.Validacija.tekst;

/** Provjerava formu konkursa i pretvara je u model. Ne pristupa bazi, pa se lako testira. */
final class KonkursValidacija {

    private KonkursValidacija() {
    }

    static Konkurs provjeri(Map<String, String> unos) {
        Konkurs k = new Konkurs();
        k.setNaziv(obavezanTekst(unos, "naziv", "Naziv konkursa", 255));
        k.setAkademskaGodina(akademskaGodina(obavezanTekst(unos, "akademskaGodina", "Akademska godina", 9)));
        k.setOpis(tekst(unos, "opis", "Opis", 5000));
        k.setUkupanBudzet(obavezanDecimalni(unos, "ukupanBudzet", "Ukupni budžet", "0.01", "999999999999.99"));
        k.setBrojStipendija(obavezanBroj(unos, "brojStipendija", "Broj stipendija", 1, 1_000_000));

        LocalDate od = obavezanDatum(unos, "datumOd", "Početak konkursa");
        LocalDate kraj = obavezanDatum(unos, "datumDo", "Završetak konkursa");
        LocalDate dopuna = datum(unos, "rokDopune", "Rok za dopunu");
        LocalDate zalbe = datum(unos, "rokZalbi", "Rok za žalbe");
        if (kraj.isBefore(od)) {
            throw new GreskaUnosa("Završetak ne može biti prije početka konkursa.");
        }
        if (dopuna != null && dopuna.isBefore(kraj)) {
            throw new GreskaUnosa("Rok za dopunu ne može biti prije završetka konkursa.");
        }
        if (zalbe != null && zalbe.isBefore(kraj)) {
            throw new GreskaUnosa("Rok za žalbe ne može biti prije završetka konkursa.");
        }
        k.setDatumOd(Datumi.pocetakDana(od));
        k.setDatumDo(Datumi.krajDana(kraj));
        k.setRokDopune(Datumi.krajDana(dopuna));
        k.setRokZalbi(Datumi.krajDana(zalbe));
        return k;
    }

    private static String akademskaGodina(String vrijednost) {
        if (vrijednost.matches("20[0-9]{2}/[0-9]{4}")
                && Integer.parseInt(vrijednost.substring(5)) == Integer.parseInt(vrijednost.substring(0, 4)) + 1) {
            return vrijednost;
        }
        throw new GreskaUnosa("Akademska godina mora biti u obliku 2026/2027 (uzastopne godine).");
    }
}
