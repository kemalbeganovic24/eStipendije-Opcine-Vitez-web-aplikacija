package ba.vitez.estipendija.pohrana;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.checksums.RequestChecksumCalculation;
import software.amazon.awssdk.core.checksums.ResponseChecksumValidation;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.net.URI;

/** Privatni Cloudflare R2 bucket. R2 koristi isti protokol kao Amazon S3, pa koristimo AWS biblioteku. */
public class R2Pohrana implements Pohrana {

    private final S3Client klijent;
    private final String bucket;

    public R2Pohrana(String endpoint, String bucket, String accessKey, String secretKey) {
        this.bucket = bucket;
        this.klijent = S3Client.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.of("auto"))
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)))
                // R2 ne podržava sve novije S3 mogućnosti
                .requestChecksumCalculation(RequestChecksumCalculation.WHEN_REQUIRED)
                .responseChecksumValidation(ResponseChecksumValidation.WHEN_REQUIRED)
                .serviceConfiguration(S3Configuration.builder()
                        .pathStyleAccessEnabled(true)
                        .chunkedEncodingEnabled(false)
                        .build())
                .build();
    }

    @Override
    public void sacuvaj(String kljuc, byte[] sadrzaj) {
        klijent.putObject(PutObjectRequest.builder().bucket(bucket).key(kljuc).contentType("application/pdf").build(),
                RequestBody.fromBytes(sadrzaj));
    }

    @Override
    public byte[] procitaj(String kljuc) {
        try {
            return klijent.getObjectAsBytes(GetObjectRequest.builder().bucket(bucket).key(kljuc).build()).asByteArray();
        } catch (NoSuchKeyException nemaDatoteke) {
            return null;
        }
    }

    @Override
    public void obrisi(String kljuc) {
        klijent.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(kljuc).build());
    }
}
