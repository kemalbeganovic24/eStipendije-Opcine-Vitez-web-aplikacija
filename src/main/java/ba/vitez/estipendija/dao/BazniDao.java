package ba.vitez.estipendija.dao;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Objects;

/**
 * Zajednički dio svih DAO klasa. Svi upiti su prepared statementi (znak ? umjesto vrijednosti),
 * što štiti od SQL injectiona. Kolona broj_stipendija automatski puni polje brojStipendija.
 */
abstract class BazniDao {

    protected final JdbcTemplate baza;

    protected BazniDao(JdbcTemplate baza) {
        this.baza = baza;
    }

    protected static <T> RowMapper<T> red(Class<T> model) {
        return BeanPropertyRowMapper.newInstance(model);
    }

    /** Vraća prvi red ili null ako ga nema. */
    protected <T> T jedan(String sql, RowMapper<T> red, Object... podaci) {
        List<T> redovi = baza.query(sql, red, podaci);
        return redovi.isEmpty() ? null : redovi.get(0);
    }

    /** Izvršava INSERT i vraća ID koji je dodijelila baza. */
    protected long dodaj(String sql, Object... podaci) {
        KeyHolder kljuc = new GeneratedKeyHolder();
        baza.update(veza -> {
            PreparedStatement upis = veza.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < podaci.length; i++) {
                Object vrijednost = podaci[i];
                upis.setObject(i + 1, vrijednost instanceof Enum<?> izbor ? izbor.name() : vrijednost);
            }
            return upis;
        }, kljuc);
        return Objects.requireNonNull(kljuc.getKey()).longValue();
    }

    /** Naziv enuma za upis u bazu; null ostaje null. */
    protected static String naziv(Enum<?> vrijednost) {
        return vrijednost == null ? null : vrijednost.name();
    }
}
