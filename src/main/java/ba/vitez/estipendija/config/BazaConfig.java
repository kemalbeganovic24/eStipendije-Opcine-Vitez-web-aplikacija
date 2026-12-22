package ba.vitez.estipendija.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

/**
 * Konekcija na MySQL. Web i desktop koriste ISTU bazu na Aivenu i isti TLS truststore,
 * pa je izmjena u jednoj aplikaciji odmah vidljiva u drugoj.
 */
@Configuration
public class BazaConfig {

    @Bean
    public DataSource dataSource(@Value("${db.host}") String host,
                                 @Value("${db.port}") int port,
                                 @Value("${db.name}") String naziv,
                                 @Value("${db.username}") String korisnik,
                                 @Value("${db.password}") String lozinka,
                                 @Value("${db.sslMode}") String sslMode,
                                 @Value("${db.truststorePassword}") String truststoreLozinka) {
        if (host.isBlank() || korisnik.isBlank() || lozinka.isBlank()) {
            throw new IllegalStateException("Nedostaju podaci za bazu. Postavi DB_HOST, DB_PORT, DB_USERNAME i "
                    + "DB_PASSWORD ili napravi application-local.properties (vidi README).");
        }
        HikariDataSource izvor = new HikariDataSource();
        izvor.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/" + naziv);
        izvor.setUsername(korisnik);
        izvor.setPassword(lozinka);
        izvor.setMaximumPoolSize(5); // Aiven plan ima ograničen broj konekcija, a dijelimo ih s desktopom
        izvor.addDataSourceProperty("sslMode", sslMode);
        // DATETIME kolone su u UTC, pa i sesija baze mora biti u UTC.
        izvor.addDataSourceProperty("connectionTimeZone", "UTC");
        izvor.addDataSourceProperty("forceConnectionTimeZoneToSession", "true");

        if ("VERIFY_IDENTITY".equals(sslMode)) {
            Path truststore = Path.of(System.getProperty("user.home"), ".estipendija", "aiven-truststore.p12");
            if (!Files.isRegularFile(truststore)) {
                throw new IllegalStateException("Nedostaje TLS truststore: " + truststore + " (vidi README).");
            }
            izvor.addDataSourceProperty("trustCertificateKeyStoreUrl", truststore.toUri().toString());
            izvor.addDataSourceProperty("trustCertificateKeyStoreType", "PKCS12");
            izvor.addDataSourceProperty("trustCertificateKeyStorePassword", truststoreLozinka);
            izvor.addDataSourceProperty("fallbackToSystemTrustStore", "false");
        } else if (Set.of("localhost", "127.0.0.1").contains(host)) {
            izvor.addDataSourceProperty("allowPublicKeyRetrieval", "true");
        } else {
            throw new IllegalStateException("Baza izvan ovog računara zahtijeva db.sslMode=VERIFY_IDENTITY.");
        }
        return izvor;
    }
}
