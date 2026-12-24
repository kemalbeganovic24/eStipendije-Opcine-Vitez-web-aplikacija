# Verzije

## v0.7.0 – Nova stranica za prijavu

- Prijava izgleda isto kao u desktop aplikaciji
- Svijetla i tamna tema na svim stranicama; izbor se pamti u pregledniku

## v0.6.0 – Dokumenti i podnošenje

- PDF dokumenti uz prijavu u privatnom Cloudflare R2 bucketu
- Provjera sadržaja i veličine PDF-a; svako otvaranje se bilježi u audit log
- Podnošenje prijave s provjerom obaveznih podataka, prosjeka i dokumenata
- Za R2 je potrebno `app.pohrana=r2` i `r2.` vrijednosti (vidi `application-local.properties.example`)

## v0.5.0 – Prijave na konkurs

- Nacrt prijave popunjen podacima s profila: kreiranje, izmjena i brisanje
- Članovi domaćinstva i njihova primanja
- Student vidi samo svoje prijave, komisija dodijeljene, administrator sve

## v0.4.0 – Registracija i profil

- Registracija studenta s provjerom JMBG-a
- Studentski profil: lični podaci, studij i račun za isplatu

## v0.3.0 – Korisnici

- Lista korisnika s pretragom i filterom po ulozi
- Kreiranje administratora i članova komisije, izmjena podataka i nova lozinka
- Brisanje deaktivira račun, jer na njega pokazuju prijave i audit log

## v0.2.0 – Kategorije

- Kategorije stipendija unutar konkursa: dodavanje, izmjena i brisanje
- Provjera da zbir kvota ne prelazi broj stipendija

## v0.1.0 – Konkursi

- Spring Boot MVC projekat i konekcija na zajedničku MySQL bazu
- Prijava na stranicu istim računom kao u desktop aplikaciji i odjava
- Konkursi: lista s pretragom, prikaz, kreiranje, izmjena i brisanje
- CI testovi i automatski release
