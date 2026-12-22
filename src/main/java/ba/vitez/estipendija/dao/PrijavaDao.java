package ba.vitez.estipendija.dao;

import ba.vitez.estipendija.model.Korisnik;
import ba.vitez.estipendija.model.Prijava;
import ba.vitez.estipendija.model.StatusPrijave;
import ba.vitez.estipendija.model.Student;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/** SQL za prijave na konkurs (tabela prijave). */
@Repository
public class PrijavaDao extends BazniDao {

    private static final String UPIT = """
            SELECT p.*, k.naziv AS konkurs, k.datum_do AS rok, kat.naziv AS kategorija, kat.min_prosjek,
                   CONCAT(u.ime, ' ', u.prezime) AS student,
                   (k.status = 'OTVOREN' AND UTC_TIMESTAMP(6) BETWEEN k.datum_od AND k.datum_do) AS konkurs_otvoren
            FROM prijave p
            JOIN konkursi k ON k.id = p.konkurs_id
            JOIN kategorije_stipendija kat ON kat.id = p.kategorija_id
            JOIN studenti s ON s.id = p.student_id
            JOIN korisnici u ON u.id = s.korisnik_id
            """;

    /**
     * Administrator vidi sve prijave, komisija samo dodijeljene, a student samo svoje.
     * Uslov koriste i lista i prikaz, pa se pravilo ne može razići.
     */
    private static final String VIDLJIVO = """
            (? = 'ADMIN'
             OR (? = 'STUDENT' AND s.korisnik_id = ?)
             OR (? = 'KOMISIJA' AND EXISTS (
                    SELECT 1 FROM dodjele_prijava d
                    WHERE d.prijava_id = p.id AND d.komisija_korisnik_id = ? AND d.status <> 'OTKAZANA')))
            """;

    public PrijavaDao(JdbcTemplate baza) {
        super(baza);
    }

    /** READ: prijave koje korisnik smije vidjeti, uz pretragu i filter. */
    public List<Prijava> nadjiSve(Korisnik k, String pojam, StatusPrijave status) {
        String uloga = k.getUloga().name();
        return baza.query(UPIT + " WHERE " + VIDLJIVO + """
                  AND (? = '' OR LOCATE(?, CONCAT_WS(' ', p.broj_protokola, u.ime, u.prezime, k.naziv)) > 0)
                  AND (? IS NULL OR p.status = ?)
                ORDER BY p.id DESC
                """, red(Prijava.class), uloga, uloga, k.getId(), uloga, k.getId(), pojam, pojam,
                naziv(status), naziv(status));
    }

    /** READ: jedna prijava ili null ako ne postoji ili je korisnik ne smije vidjeti. */
    public Prijava nadji(Korisnik k, long id) {
        String uloga = k.getUloga().name();
        return jedan(UPIT + " WHERE p.id = ? AND " + VIDLJIVO, red(Prijava.class),
                id, uloga, uloga, k.getId(), uloga, k.getId());
    }

    /** Jedan student ima najviše jednu prijavu po konkursu. */
    public Long nadjiId(long studentId, long konkursId) {
        List<Long> redovi = baza.queryForList("SELECT id FROM prijave WHERE student_id = ? AND konkurs_id = ?",
                Long.class, studentId, konkursId);
        return redovi.isEmpty() ? null : redovi.get(0);
    }

    /** Zaključava prijavu do kraja transakcije; true ako je još nacrt. */
    public boolean zakljucajNacrt(long id) {
        List<String> status = baza.queryForList("SELECT status FROM prijave WHERE id = ? FOR UPDATE", String.class, id);
        return status.contains(StatusPrijave.DRAFT.name());
    }

    /** CREATE: nova prijava je uvijek nacrt. Podaci o studiju dolaze iz forme. */
    public long kreiraj(long studentId, long konkursId, long kategorijaId, Student studij) {
        return dodaj("""
                INSERT INTO prijave (student_id, konkurs_id, kategorija_id, fakultet_snapshot, univerzitet_snapshot,
                                     smjer_snapshot, ciklus_studija_snapshot, godina_studija_snapshot, prosjek_ocjena_snapshot)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, studentId, konkursId, kategorijaId, studij.getNazivFakulteta(), studij.getNazivUniverziteta(),
                studij.getSmjer(), studij.getCiklusStudija(), studij.getGodinaStudija(), studij.getProsjekOcjena());
    }

    public void izmijeni(long id, long kategorijaId, Student studij) {
        baza.update("""
                UPDATE prijave
                SET kategorija_id = ?, fakultet_snapshot = ?, univerzitet_snapshot = ?, smjer_snapshot = ?,
                    ciklus_studija_snapshot = ?, godina_studija_snapshot = ?, prosjek_ocjena_snapshot = ?
                WHERE id = ?
                """, kategorijaId, studij.getNazivFakulteta(), studij.getNazivUniverziteta(), studij.getSmjer(),
                naziv(studij.getCiklusStudija()), studij.getGodinaStudija(), studij.getProsjekOcjena(), id);
    }

    /**
     * Označava da je nacrt mijenjan. Desktop po ovom vremenu prepoznaje da je student
     * u međuvremenu radio na webu, pa ne prepisuje nove podatke starim.
     */
    public void oznaciIzmjenu(long id) {
        baza.update("UPDATE prijave SET azuriran_at = UTC_TIMESTAMP(6) WHERE id = ?", id);
    }

    /** DELETE: briše se samo nacrt (to čuva i trigger). */
    public void obrisi(long id) {
        baza.update("DELETE FROM prijave WHERE id = ? AND status = 'DRAFT'", id);
    }

    /** Podnošenje: trigger u bazi provjerava rok, dodjeljuje broj protokola i vrijeme zaprimanja. */
    public void podnesi(long id) {
        baza.update("UPDATE prijave SET status = 'PODNESENA' WHERE id = ? AND status = 'DRAFT'", id);
    }
}
