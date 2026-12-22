package ba.vitez.estipendija.dao;

import ba.vitez.estipendija.model.Student;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** SQL za studentske profile (tabela studenti). */
@Repository
public class StudentDao extends BazniDao {

    public StudentDao(JdbcTemplate baza) {
        super(baza);
    }

    public Student nadjiPoKorisniku(long korisnikId) {
        return jedan("SELECT * FROM studenti WHERE korisnik_id = ?", red(Student.class), korisnikId);
    }

    /** CREATE: obavezni podaci pri registraciji; ostalo student dopunjava na profilu. */
    public void kreiraj(long korisnikId, Student s) {
        baza.update("""
                INSERT INTO studenti (korisnik_id, jmbg, datum_rodjenja, adresa, mjesto, opcina, telefon)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """, korisnikId, s.getJmbg(), s.getDatumRodjenja(), s.getAdresa(), s.getMjesto(), s.getOpcina(),
                s.getTelefon());
    }

    /** UPDATE: JMBG i datum rođenja se ne mijenjaju (JMBG čuva i trigger u bazi). */
    public void izmijeni(long id, Student s) {
        baza.update("""
                UPDATE studenti
                SET ime_roditelja = ?, adresa = ?, mjesto = ?, opcina = ?, telefon = ?,
                    naziv_fakulteta = ?, naziv_univerziteta = ?, smjer = ?, ciklus_studija = ?, godina_studija = ?,
                    prosjek_ocjena = ?, broj_indeksa = ?, broj_racuna = ?, vrsta_racuna = ?, naziv_banke = ?
                WHERE id = ?
                """, s.getImeRoditelja(), s.getAdresa(), s.getMjesto(), s.getOpcina(), s.getTelefon(),
                s.getNazivFakulteta(), s.getNazivUniverziteta(), s.getSmjer(), naziv(s.getCiklusStudija()),
                s.getGodinaStudija(), s.getProsjekOcjena(), s.getBrojIndeksa(), s.getBrojRacuna(),
                naziv(s.getVrstaRacuna()), s.getNazivBanke(), id);
    }
}
