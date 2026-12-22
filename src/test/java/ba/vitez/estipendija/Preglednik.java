package ba.vitez.estipendija;

import java.io.IOException;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Mali preglednik za testove: pamti kolačiće i šalje forme kao pravi preglednik. */
class Preglednik {

    /** @param adresa adresa preusmjerenja ili prazan tekst */
    record Odgovor(int status, String adresa, String html) {
        long id() {
            return Long.parseLong(adresa.replaceAll("^.*?/([0-9]+).*$", "$1"));
        }
    }

    private final String osnova;
    private final HttpClient klijent = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();

    Preglednik(int port) {
        this.osnova = "http://localhost:" + port;
    }

    Preglednik prijavi(String ime, String lozinka) {
        Odgovor odgovor = post("/prijava", Map.of("korisnickoIme", ime, "lozinka", lozinka));
        if (odgovor.status() != 302) {
            throw new AssertionError("Prijava nije uspjela: " + ime);
        }
        return this;
    }

    Odgovor get(String putanja) {
        return posalji(HttpRequest.newBuilder(URI.create(osnova + putanja)).GET());
    }

    Odgovor post(String putanja, Map<String, String> polja) {
        String tijelo = polja.entrySet().stream()
                .map(p -> p.getKey() + "=" + URLEncoder.encode(p.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        return posalji(HttpRequest.newBuilder(URI.create(osnova + putanja))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(tijelo)));
    }

    /** Kao HTML forma: POST s ?_method=PUT. */
    Odgovor put(String putanja, Map<String, String> polja) {
        return post(putanja + "?_method=PUT", polja);
    }

    Odgovor delete(String putanja) {
        return post(putanja + "?_method=DELETE", Map.of());
    }

    /** Šalje PDF kao forma s enctype="multipart/form-data". */
    Odgovor datoteka(String putanja, String zahtjevId, byte[] sadrzaj) {
        String granica = "----estipendija";
        byte[] pocetak = ("--" + granica + "\r\nContent-Disposition: form-data; name=\"zahtjevId\"\r\n\r\n" + zahtjevId
                + "\r\n--" + granica + "\r\nContent-Disposition: form-data; name=\"datoteka\"; "
                + "filename=\"Uvjerenje čćšđž.pdf\"\r\nContent-Type: application/pdf\r\n\r\n").getBytes(StandardCharsets.UTF_8);
        byte[] kraj = ("\r\n--" + granica + "--\r\n").getBytes(StandardCharsets.UTF_8);
        return posalji(HttpRequest.newBuilder(URI.create(osnova + putanja))
                .header("Content-Type", "multipart/form-data; boundary=" + granica)
                .POST(HttpRequest.BodyPublishers.ofByteArrays(List.of(pocetak, sadrzaj, kraj))));
    }

    Odgovor posalji(HttpRequest.Builder zahtjev) {
        try {
            HttpResponse<String> o = klijent.send(zahtjev.build(), HttpResponse.BodyHandlers.ofString());
            return new Odgovor(o.statusCode(), o.headers().firstValue("Location").orElse(""), o.body());
        } catch (IOException greska) {
            throw new AssertionError(greska);
        } catch (InterruptedException prekid) {
            Thread.currentThread().interrupt();
            throw new AssertionError(prekid);
        }
    }
}
