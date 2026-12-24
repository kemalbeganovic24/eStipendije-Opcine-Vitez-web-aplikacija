# eStipendija Vitez – web aplikacija

Web dio projekta eStipendija Vitez, u Javi (Spring Boot). Koristi **istu MySQL bazu** kao desktop (JavaFX) aplikacija, pa su podaci uneseni u jednoj odmah vidljivi u drugoj.

```
Desktop (JavaFX)  ──┐
                    ├──► Aiven MySQL (podaci)
Web (Spring Boot) ──┘
        └──────────────► Cloudflare R2 (PDF dokumenti)
```

## Pokretanje na Windowsu

1. IntelliJ IDEA: **File → Open** → folder projekta. Sačekaj da učita Maven zavisnosti.
2. **File → Project Structure → Project SDK**: JDK 27 (isti kao za desktop).
3. Otvori `src/main/java/ba/vitez/estipendija/EstipendijaApplication.java` i klikni zelenu strelicu.
4. Otvori http://localhost:8080 i prijavi se računom iz desktop aplikacije.

Iz PowerShella: `.\mvnw.cmd spring-boot:run`

### Podaci za bazu

Ako ti desktop aplikacija radi, **ne treba ništa podešavati**. Web čita iste environment varijable (`DB_HOST`, `DB_PORT`, `DB_USERNAME`, `DB_PASSWORD`, `DB_TRUSTSTORE_PASSWORD`), isti `~/.estipendija/application-local.properties` i isti truststore `~/.estipendija/aiven-truststore.p12`.

Ako si podatke držao u `application-local.properties` unutar desktop projekta, kopiraj taj fajl i u ovaj folder.

### PDF dokumenti

Bez podešavanja se PDF-ovi čuvaju samo na tvom računaru, u `~/.estipendija/documents` (isti folder kao desktop). Da ih vidi cijeli tim, u `~/.estipendija/application-local.properties` dodaj `app.pohrana=r2` i `r2.` vrijednosti iz `application-local.properties.example`.

Desktop trenutno čita PDF-ove samo iz lokalnog foldera, pa datoteke iz R2 neće otvoriti dok se i on ne prebaci na R2.

## Struktura (MVC)

Glavni paket je `src/main/java/ba/vitez/estipendija/`.

| Folder | Šta sadrži |
|---|---|
| `model/` | **Model**: Korisnik, Konkurs i drugi podaci iz baze |
| `src/main/resources/templates/` | **View**: FreeMarker stranice i forme (`.ftlh`) |
| `controller/` | **Controller**: prima zahtjev, zove servis, bira stranicu |
| `service/` | Poslovna pravila, validacija i transakcije |
| `dao/` | Sav SQL |
| `pohrana/` | PDF datoteke: Cloudflare R2 ili lokalni folder |
| `config/` | Baza, provjera prijave i uloga, sigurnost |
| `util/` | Datumi, provjere unosa, lozinke, greške |
| `src/main/resources/static/` | CSS, JavaScript i slike |
| `db/` | Kopija SQL skripti iz desktop repozitorija, za lokalne testove |

Šema baze se mijenja samo u desktop repozitoriju. Nakon izmjene ovdje prekopirajte novu verziju skripti.

## HTTP metode

HTML forma zna poslati samo GET i POST. Za PUT i DELETE forma šalje POST na adresu s `?_method=PUT` ili `?_method=DELETE`, a Springov `HiddenHttpMethodFilter` to pretvori u pravu metodu.

| Metoda | Adresa | Šta radi |
|---|---|---|
| GET | `/konkursi`, `/konkursi/{id}` | lista i prikaz |
| GET | `/konkursi/novi`, `/konkursi/{id}/uredi` | prazna i popunjena forma |
| POST | `/konkursi` | kreiranje |
| PUT | `/konkursi/{id}` | izmjena |
| DELETE | `/konkursi/{id}` | brisanje |

## Testovi

- `.\mvnw.cmd test`: jedinični testovi, bez baze
- `.\mvnw.cmd "-Dtest.excluded.groups=" test`: i testovi nad **lokalnim** MySQL-om sa skriptama iz `db/` (korisnik i lozinka: `TEST_DB_USERNAME`, `TEST_DB_PASSWORD`). Nad Aivenom se ne mogu pokrenuti.

## Nova verzija

1. Grana `feature/<opis>`, izmjene i pull request u `main`.
2. U istom PR-u promijeni `<version>` u `pom.xml` i dodaj odjeljak u `CHANGELOG.md`.
3. Nakon spajanja: `git tag -a v0.X.0 -m "v0.X.0"` i `git push origin v0.X.0`.

GitHub Actions tada pokreće testove i objavljuje release s JAR fajlom i opisom iz `CHANGELOG.md`.

## Tim
Tim za desktop aplikaciju:
Kemal Beganović, Emir Đelilbašić, Ramo Kozlić, Mugdin Krnjić. Politehnički fakultet Univerziteta u Zenici, 2026/2027.

Tim za web aplikaciju:
Kemal Beganović, Emir Đelilbašić, Ramo Kozlić. Politehnički fakultet Univerziteta u Zenici, 2026/2027.
