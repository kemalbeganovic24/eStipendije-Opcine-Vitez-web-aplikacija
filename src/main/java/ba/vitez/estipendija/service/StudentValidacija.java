package ba.vitez.estipendija.service;

import ba.vitez.estipendija.model.CiklusStudija;
import ba.vitez.estipendija.model.Student;
import ba.vitez.estipendija.model.VrstaRacuna;
import ba.vitez.estipendija.util.Datumi;
import ba.vitez.estipendija.util.GreskaUnosa;
import ba.vitez.estipendija.util.Validacija;

import java.math.BigInteger;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/** Provjera studentskih podataka. Pravila za JMBG i račun ista su kao u desktop aplikaciji. */
final class StudentValidacija {

    private StudentValidacija() {
    }

    /** Podaci za registraciju: JMBG, datum rođenja i kontakt. */
    static Student noviStudent(Map<String, String> unos) {
        Student s = new Student();
        s.setDatumRodjenja(Validacija.obavezanDatum(unos, "datumRodjenja", "Datum rođenja"));
        s.setJmbg(jmbg(unos.get("jmbg"), s.getDatumRodjenja()));
        kontakt(unos, s);
        return s;
    }

    /** @param postojeci nepromijenjen broj računa se ne provjerava ponovo */
    static Student profil(Map<String, String> unos, Student postojeci) {
        Student s = new Student();
        s.setImeRoditelja(Validacija.tekst(unos, "imeRoditelja", "Ime roditelja", 100));
        kontakt(unos, s);
        studij(unos, s);
        s.setBrojIndeksa(Validacija.tekst(unos, "brojIndeksa", "Broj indeksa", 50));
        s.setNazivBanke(Validacija.tekst(unos, "nazivBanke", "Naziv banke", 150));

        String broj = Validacija.tekst(unos, "brojRacuna", "Broj računa", 64);
        VrstaRacuna vrsta = Validacija.izbor(unos.get("vrstaRacuna"), VrstaRacuna.class);
        boolean isti = Objects.equals(broj, postojeci.getBrojRacuna()) && vrsta == postojeci.getVrstaRacuna();
        s.setBrojRacuna(isti ? broj : racun(broj, vrsta));
        s.setVrstaRacuna(vrsta);
        return s;
    }

    /** Podaci o studiju; koriste ih profil i prijava na konkurs. */
    static void studij(Map<String, String> unos, Student s) {
        s.setNazivFakulteta(Validacija.tekst(unos, "nazivFakulteta", "Fakultet", 255));
        s.setNazivUniverziteta(Validacija.tekst(unos, "nazivUniverziteta", "Univerzitet", 255));
        s.setSmjer(Validacija.tekst(unos, "smjer", "Smjer", 255));
        s.setCiklusStudija(Validacija.izbor(unos.get("ciklusStudija"), CiklusStudija.class));
        s.setGodinaStudija(Validacija.cijeliBroj(unos, "godinaStudija", "Godina studija", 1, 8));
        s.setProsjekOcjena(Validacija.decimalniBroj(unos, "prosjekOcjena", "Prosjek ocjena", "1", "10"));
    }

    private static void kontakt(Map<String, String> unos, Student s) {
        s.setAdresa(Validacija.obavezanTekst(unos, "adresa", "Adresa", 255));
        s.setMjesto(Validacija.obavezanTekst(unos, "mjesto", "Mjesto", 120));
        s.setOpcina(Validacija.obavezanTekst(unos, "opcina", "Općina", 120));
        s.setTelefon(Validacija.tekst(unos, "telefon", "Telefon", 30));
    }

    /** JMBG: 13 cifara, početak odgovara datumu rođenja, zadnja cifra je kontrolna. */
    static String jmbg(String vrijednost, LocalDate datum) {
        String jmbg = vrijednost == null ? "" : vrijednost.strip();
        if (!jmbg.matches("[0-9]{13}")) {
            throw new GreskaUnosa("JMBG mora sadržavati tačno 13 cifara.");
        }
        if (datum.isAfter(LocalDate.now(Datumi.ZONA))) {
            throw new GreskaUnosa("Unesite važeći datum rođenja.");
        }
        String pocetak = String.format(Locale.ROOT, "%02d%02d%03d", datum.getDayOfMonth(), datum.getMonthValue(),
                datum.getYear() % 1000);
        if (!jmbg.startsWith(pocetak)) {
            throw new GreskaUnosa("Datum rođenja se ne podudara s JMBG-om.");
        }
        int zbir = 0;
        for (int i = 0; i < 6; i++) {
            zbir += (7 - i) * ((jmbg.charAt(i) - '0') + (jmbg.charAt(i + 6) - '0'));
        }
        int kontrolna = 11 - zbir % 11;
        if (jmbg.charAt(12) - '0' != (kontrolna > 9 ? 0 : kontrolna)) {
            throw new GreskaUnosa("Kontrolna cifra JMBG-a nije ispravna.");
        }
        return jmbg;
    }

    /** Provjerava kontrolne cifre i vraća broj računa bez razmaka i crtica. */
    static String racun(String broj, VrstaRacuna vrsta) {
        if (broj == null && vrsta == null) {
            return null;
        }
        if (broj == null || vrsta == null) {
            throw new GreskaUnosa("Unesite broj i odaberite vrstu računa.");
        }
        String racun = broj.replaceAll("\\s", "").toUpperCase(Locale.ROOT);
        if (vrsta == VrstaRacuna.DOMACI) {
            racun = racun.replace("-", "");
            if (!racun.matches("[0-9]{16}") || !ispravanDomaci(racun)) {
                throw new GreskaUnosa("Domaći račun mora imati 16 cifara i ispravan kontrolni broj.");
            }
        } else if (!racun.matches("BA[0-9]{18}") || !ispravanDomaci(racun.substring(4))
                || !kontrolneCifre(racun.substring(2, 4))
                || mod97(racun.substring(4) + "1110" + racun.substring(2, 4)) != 1) { // B = 11, A = 10
            throw new GreskaUnosa("Unesite ispravan IBAN iz BiH: oznaka BA i 18 cifara.");
        }
        return racun;
    }

    private static boolean ispravanDomaci(String racun) {
        return kontrolneCifre(racun.substring(14)) && mod97(racun) == 1;
    }

    /** Kontrolne cifre su između 02 i 98. */
    private static boolean kontrolneCifre(String cifre) {
        int broj = Integer.parseInt(cifre);
        return broj >= 2 && broj <= 98;
    }

    private static int mod97(String cifre) {
        return new BigInteger(cifre).mod(BigInteger.valueOf(97)).intValue();
    }
}
