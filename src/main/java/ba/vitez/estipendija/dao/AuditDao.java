package ba.vitez.estipendija.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Evidencija izmjena (tabela audit_log), zajednička s desktop aplikacijom. */
@Repository
public class AuditDao extends BazniDao {

    public AuditDao(JdbcTemplate baza) {
        super(baza);
    }

    /** @param akcija INSERT, UPDATE, DELETE, STATUS_CHANGE, LOGIN, LOGIN_FAILED, LOGOUT ili DOCUMENT_DOWNLOAD */
    public void zapisi(Long korisnikId, String akcija, String entitet, Long entitetId, String opis) {
        baza.update("INSERT INTO audit_log (korisnik_id, akcija, entitet, entitet_id, opis) VALUES (?, ?, ?, ?, ?)",
                korisnikId, akcija, entitet, entitetId, "[web] " + opis);
    }
}
