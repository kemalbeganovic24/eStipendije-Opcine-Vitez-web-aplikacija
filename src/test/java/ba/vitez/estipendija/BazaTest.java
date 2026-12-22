package ba.vitez.estipendija;

import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Osnova za testove koji pokreću cijelu aplikaciju nad LOKALNOM bazom s podacima iz db/seed.sql.
 * db.sslMode=DISABLED je dozvoljen samo za localhost, pa se ovi testovi ne mogu pokrenuti nad Aivenom.
 */
@Tag("baza")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "db.host=127.0.0.1",
        "db.port=${TEST_DB_PORT:3306}",
        "db.username=${TEST_DB_USERNAME:root}",
        "db.password=${TEST_DB_PASSWORD:}",
        "db.sslMode=DISABLED",
        "app.pohrana=lokalno",
        "app.documents.dir=${java.io.tmpdir}/estipendija-test"
})
abstract class BazaTest {

    static final String DEMO_LOZINKA = "Test123!Demo";

    @Value("${local.server.port}")
    private int port;

    /** Preglednik bez prijave. */
    Preglednik gost() {
        return new Preglednik(port);
    }

    Preglednik kao(String korisnik) {
        return gost().prijavi(korisnik, DEMO_LOZINKA);
    }
}
