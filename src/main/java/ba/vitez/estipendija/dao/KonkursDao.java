package ba.vitez.estipendija.dao;

import ba.vitez.estipendija.model.Konkurs;
import ba.vitez.estipendija.model.StatusKonkursa;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/** SQL za konkurse (tabela konkursi). */
@Repository
public class KonkursDao extends BazniDao {

    public KonkursDao(JdbcTemplate baza) {
        super(baza);
    }

    /** READ: lista s pretragom i filterom. Studenti ne vide konkurse koji su još nacrt. */
    public List<Konkurs> nadjiSve(String pojam, StatusKonkursa status, boolean saNacrtima) {
        return baza.query("""
                SELECT * FROM konkursi
                WHERE (? = '' OR LOCATE(?, naziv) > 0 OR LOCATE(?, akademska_godina) > 0)
                  AND (? IS NULL OR status = ?)
                  AND (? OR status <> 'NACRT')
                ORDER BY datum_od DESC, id DESC
                """, red(Konkurs.class), pojam, pojam, pojam, naziv(status), naziv(status), saNacrtima);
    }

    public Konkurs nadjiPoId(long id) {
        return jedan("SELECT * FROM konkursi WHERE id = ?", red(Konkurs.class), id);
    }

    /** Zaključava red do kraja transakcije, da ga desktop ne promijeni istovremeno. */
    public Konkurs zakljucaj(long id) {
        return jedan("SELECT * FROM konkursi WHERE id = ? FOR UPDATE", red(Konkurs.class), id);
    }

    /** CREATE: novi konkurs je uvijek NACRT. */
    public long kreiraj(Konkurs k, long korisnikId) {
        return dodaj("""
                INSERT INTO konkursi (naziv, akademska_godina, opis, ukupan_budzet, broj_stipendija,
                                      datum_od, datum_do, rok_dopune, rok_zalbi, status, kreirao_korisnik_id)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'NACRT', ?)
                """, k.getNaziv(), k.getAkademskaGodina(), k.getOpis(), k.getUkupanBudzet(), k.getBrojStipendija(),
                k.getDatumOd(), k.getDatumDo(), k.getRokDopune(), k.getRokZalbi(), korisnikId);
    }

    /** UPDATE: mijenja se samo nacrt. */
    public void izmijeni(long id, Konkurs k, long korisnikId) {
        baza.update("""
                UPDATE konkursi
                SET naziv = ?, akademska_godina = ?, opis = ?, ukupan_budzet = ?, broj_stipendija = ?,
                    datum_od = ?, datum_do = ?, rok_dopune = ?, rok_zalbi = ?, izmijenio_korisnik_id = ?
                WHERE id = ? AND status = 'NACRT'
                """, k.getNaziv(), k.getAkademskaGodina(), k.getOpis(), k.getUkupanBudzet(), k.getBrojStipendija(),
                k.getDatumOd(), k.getDatumDo(), k.getRokDopune(), k.getRokZalbi(), korisnikId, id);
    }

    /** DELETE: briše se samo nacrt. */
    public void obrisi(long id) {
        baza.update("DELETE FROM konkursi WHERE id = ? AND status = 'NACRT'", id);
    }
}
