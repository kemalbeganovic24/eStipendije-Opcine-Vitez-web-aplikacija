package ba.vitez.estipendija.config;

import ba.vitez.estipendija.pohrana.LokalnaPohrana;
import ba.vitez.estipendija.pohrana.Pohrana;
import ba.vitez.estipendija.pohrana.R2Pohrana;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;

/** Bira gdje se čuvaju PDF dokumenti: app.pohrana=r2 (zajednički bucket) ili lokalno (ovaj računar). */
@Configuration
public class PohranaConfig {

    private static final Logger LOG = LoggerFactory.getLogger(PohranaConfig.class);

    @Bean
    public Pohrana pohrana(@Value("${app.pohrana}") String vrsta,
                           @Value("${app.documents.dir}") String folder,
                           @Value("${r2.endpoint}") String endpoint,
                           @Value("${r2.bucket}") String bucket,
                           @Value("${r2.accessKey}") String accessKey,
                           @Value("${r2.secretKey}") String secretKey) {
        switch (vrsta) {
            case "r2":
                if (endpoint.isBlank() || accessKey.isBlank() || secretKey.isBlank()) {
                    throw new IllegalStateException("Za app.pohrana=r2 postavi r2.endpoint, r2.accessKey i r2.secretKey (vidi README).");
                }
                LOG.info("PDF dokumenti: Cloudflare R2, bucket {}", bucket);
                return new R2Pohrana(endpoint, bucket, accessKey, secretKey);
            case "lokalno":
                LOG.warn("PDF dokumenti se čuvaju samo na ovom računaru: {}", folder);
                return new LokalnaPohrana(Path.of(folder));
            default:
                throw new IllegalStateException("app.pohrana mora biti r2 ili lokalno.");
        }
    }
}
