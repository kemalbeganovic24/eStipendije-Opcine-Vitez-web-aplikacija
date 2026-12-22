package ba.vitez.estipendija.dao;

import ba.vitez.estipendija.model.Korisnik;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** SQL za korisničke račune (tabele korisnici i uloge). */
@Repository
public class KorisnikDao extends BazniDao {

    private static final String KOLONE = "k.id, k.ime, k.prezime, k.korisnicko_ime, k.email, k.aktivan, u.sifra AS uloga";
    private static final String IZ = " FROM korisnici k JOIN uloge u ON u.id = k.uloga_id ";

    public KorisnikDao(JdbcTemplate baza) {
        super(baza);
    }

    /** Račun za prijavu, zajedno s hashom lozinke i podatkom da li je zaključan. */
    public Korisnik nadjiZaPrijavu(String korisnickoIme) {
        return jedan("SELECT " + KOLONE + ", k.lozinka_hash, "
                + "(k.zakljucan_do IS NOT NULL AND k.zakljucan_do > UTC_TIMESTAMP(6)) AS zakljucan"
                + IZ + "WHERE k.korisnicko_ime = ?", red(Korisnik.class), korisnickoIme);
    }

    /** Aktivan račun za provjeru sesije pri svakom zahtjevu. */
    public Korisnik nadjiAktivnog(long id) {
        return jedan("SELECT " + KOLONE + ", k.lozinka_hash" + IZ + "WHERE k.id = ? AND k.aktivan = TRUE",
                red(Korisnik.class), id);
    }

    /** Nakon previše neuspjelih pokušaja račun se zaključava (isto pravilo kao u desktopu). */
    public void zabiljeziNeuspjeh(long id, int najvisePokusaja, int minuta) {
        baza.update("""
                UPDATE korisnici
                SET neuspjeli_pokusaji = IF(zakljucan_do IS NULL, neuspjeli_pokusaji + 1, 1),
                    zakljucan_do = IF(neuspjeli_pokusaji >= ?, DATE_ADD(UTC_TIMESTAMP(6), INTERVAL ? MINUTE), NULL)
                WHERE id = ? AND aktivan = TRUE
                  AND (zakljucan_do IS NULL OR zakljucan_do <= UTC_TIMESTAMP(6))
                """, najvisePokusaja, minuta, id);
    }

    /** Uspješna prijava briše brojač. Vraća false ako je račun u međuvremenu zaključan. */
    public boolean zabiljeziUspjeh(long id) {
        return baza.update("""
                UPDATE korisnici
                SET neuspjeli_pokusaji = 0, zakljucan_do = NULL, zadnja_prijava_at = UTC_TIMESTAMP(6)
                WHERE id = ? AND aktivan = TRUE
                  AND (zakljucan_do IS NULL OR zakljucan_do <= UTC_TIMESTAMP(6))
                """, id) == 1;
    }
}
