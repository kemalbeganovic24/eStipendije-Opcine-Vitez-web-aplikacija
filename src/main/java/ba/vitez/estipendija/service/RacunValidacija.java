package ba.vitez.estipendija.service;

import ba.vitez.estipendija.model.Korisnik;
import ba.vitez.estipendija.util.GreskaUnosa;
import ba.vitez.estipendija.util.Validacija;

import java.util.Map;

/** Provjera podataka korisničkog računa; pravila su ista kao u desktop aplikaciji. */
final class RacunValidacija {

    private RacunValidacija() {
    }

    /** Ime, prezime i e-mail. */
    static Korisnik osoba(Map<String, String> unos) {
        Korisnik k = new Korisnik();
        k.setIme(Validacija.obavezanTekst(unos, "ime", "Ime", 100));
        k.setPrezime(Validacija.obavezanTekst(unos, "prezime", "Prezime", 100));
        k.setEmail(Validacija.obavezanTekst(unos, "email", "E-mail", 254));
        if (!k.getEmail().matches("[^@\\s]+@[^@\\s.]+(?:\\.[^@\\s.]+)+")) {
            throw new GreskaUnosa("Unesite ispravnu e-mail adresu.");
        }
        return k;
    }

    /** Osoba i korisničko ime za novi račun. */
    static Korisnik noviRacun(Map<String, String> unos) {
        Korisnik k = osoba(unos);
        k.setKorisnickoIme(Validacija.obavezanTekst(unos, "korisnickoIme", "Korisničko ime", 100));
        if (!k.getKorisnickoIme().matches("[\\p{L}\\p{M}0-9._-]{3,}")) {
            throw new GreskaUnosa("Korisničko ime mora imati najmanje 3 znaka: slova, cifre, tačka, crtica ili donja crta.");
        }
        return k;
    }
}
