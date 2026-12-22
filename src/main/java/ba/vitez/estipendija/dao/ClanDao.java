package ba.vitez.estipendija.dao;

import ba.vitez.estipendija.model.Clan;
import ba.vitez.estipendija.model.Primanje;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/** SQL za članove domaćinstva i njihova primanja (tabele clanovi_domacinstva i primanja_clanova). */
@Repository
public class ClanDao extends BazniDao {

    public ClanDao(JdbcTemplate baza) {
        super(baza);
    }

    /** READ: članovi jedne prijave sa zbirom primanja; podnosilac je prvi. */
    public List<Clan> nadjiZaPrijavu(long prijavaId) {
        return baza.query("""
                SELECT c.*, COALESCE(SUM(pr.mjesecni_iznos), 0) AS primanja
                FROM clanovi_domacinstva c LEFT JOIN primanja_clanova pr ON pr.clan_domacinstva_id = c.id
                WHERE c.prijava_id = ? GROUP BY c.id ORDER BY c.je_podnosilac DESC, c.id
                """, red(Clan.class), prijavaId);
    }

    public Clan nadjiPoId(long id) {
        return jedan("SELECT * FROM clanovi_domacinstva WHERE id = ?", red(Clan.class), id);
    }

    public long kreiraj(long prijavaId, Clan c) {
        return dodaj("""
                INSERT INTO clanovi_domacinstva (prijava_id, ime_prezime, srodstvo, godina_rodjenja, status_clana, je_podnosilac)
                VALUES (?, ?, ?, ?, ?, ?)
                """, prijavaId, c.getImePrezime(), c.getSrodstvo(), c.getGodinaRodjenja(), c.getStatusClana(),
                c.isJePodnosilac());
    }

    public void izmijeni(long id, Clan c) {
        baza.update("""
                UPDATE clanovi_domacinstva SET ime_prezime = ?, srodstvo = ?, godina_rodjenja = ?, status_clana = ?
                WHERE id = ?
                """, c.getImePrezime(), naziv(c.getSrodstvo()), c.getGodinaRodjenja(), naziv(c.getStatusClana()), id);
    }

    /** DELETE: prvo primanja, pa član (strani ključ to zahtijeva). */
    public void obrisi(long id) {
        baza.update("DELETE FROM primanja_clanova WHERE clan_domacinstva_id = ?", id);
        baza.update("DELETE FROM clanovi_domacinstva WHERE id = ?", id);
    }

    public void obrisiZaPrijavu(long prijavaId) {
        baza.update("""
                DELETE pr FROM primanja_clanova pr JOIN clanovi_domacinstva c ON c.id = pr.clan_domacinstva_id
                WHERE c.prijava_id = ?
                """, prijavaId);
        baza.update("DELETE FROM clanovi_domacinstva WHERE prijava_id = ?", prijavaId);
    }

    public List<Primanje> nadjiPrimanja(long clanId) {
        return baza.query("SELECT * FROM primanja_clanova WHERE clan_domacinstva_id = ? ORDER BY id",
                red(Primanje.class), clanId);
    }

    public void dodajPrimanje(long clanId, Primanje p) {
        baza.update("INSERT INTO primanja_clanova (clan_domacinstva_id, vrsta_primanja, opis, mjesecni_iznos) VALUES (?, ?, ?, ?)",
                clanId, naziv(p.getVrstaPrimanja()), p.getOpis(), p.getMjesecniIznos());
    }

    /** Briše primanje samo ako pripada navedenom članu. */
    public boolean obrisiPrimanje(long id, long clanId) {
        return baza.update("DELETE FROM primanja_clanova WHERE id = ? AND clan_domacinstva_id = ?", id, clanId) == 1;
    }
}
