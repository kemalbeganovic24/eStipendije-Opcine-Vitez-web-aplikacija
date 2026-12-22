package ba.vitez.estipendija.dao;

import ba.vitez.estipendija.model.Kategorija;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/** SQL za kategorije stipendija (tabela kategorije_stipendija). */
@Repository
public class KategorijaDao extends BazniDao {

    public KategorijaDao(JdbcTemplate baza) {
        super(baza);
    }

    public List<Kategorija> nadjiZaKonkurs(long konkursId) {
        return baza.query("SELECT * FROM kategorije_stipendija WHERE konkurs_id = ? ORDER BY id",
                red(Kategorija.class), konkursId);
    }

    public Kategorija nadjiPoId(long id) {
        return jedan("SELECT * FROM kategorije_stipendija WHERE id = ?", red(Kategorija.class), id);
    }

    /** Zbir kvota aktivnih kategorija, bez kategorije koja se upravo mijenja (0 = nijedna). */
    public int zbirKvota(long konkursId, long osimId) {
        Integer zbir = baza.queryForObject("""
                SELECT COALESCE(SUM(kvota_stipendija), 0) FROM kategorije_stipendija
                WHERE konkurs_id = ? AND aktivna = TRUE AND id <> ?
                """, Integer.class, konkursId, osimId);
        return zbir == null ? 0 : zbir;
    }

    public long kreiraj(long konkursId, Kategorija k) {
        return dodaj("""
                INSERT INTO kategorije_stipendija (konkurs_id, naziv, opis, kvota_stipendija, min_prosjek, aktivna)
                VALUES (?, ?, ?, ?, ?, ?)
                """, konkursId, k.getNaziv(), k.getOpis(), k.getKvotaStipendija(), k.getMinProsjek(), k.isAktivna());
    }

    public void izmijeni(long id, Kategorija k) {
        baza.update("""
                UPDATE kategorije_stipendija
                SET naziv = ?, opis = ?, kvota_stipendija = ?, min_prosjek = ?, aktivna = ? WHERE id = ?
                """, k.getNaziv(), k.getOpis(), k.getKvotaStipendija(), k.getMinProsjek(), k.isAktivna(), id);
    }

    public void obrisi(long id) {
        baza.update("DELETE FROM kategorije_stipendija WHERE id = ?", id);
    }
}
