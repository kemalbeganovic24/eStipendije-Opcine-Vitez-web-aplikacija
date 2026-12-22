package ba.vitez.estipendija.model;

import java.time.LocalDateTime;

/** Korisnički račun (tabele korisnici i uloge). */
public class Korisnik {

    private long id;
    private String ime;
    private String prezime;
    private String korisnickoIme;
    private String email;
    private boolean aktivan;
    private Uloga uloga;
    private String lozinkaHash;
    private boolean zakljucan; // izračunava ga baza iz kolone zakljucan_do
    private LocalDateTime zadnjaPrijavaAt;

    public String getPunoIme() {
        return ime + " " + prezime;
    }

    public boolean jeStudent() {
        return uloga == Uloga.STUDENT;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getIme() {
        return ime;
    }

    public void setIme(String ime) {
        this.ime = ime;
    }

    public String getPrezime() {
        return prezime;
    }

    public void setPrezime(String prezime) {
        this.prezime = prezime;
    }

    public String getKorisnickoIme() {
        return korisnickoIme;
    }

    public void setKorisnickoIme(String korisnickoIme) {
        this.korisnickoIme = korisnickoIme;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isAktivan() {
        return aktivan;
    }

    public void setAktivan(boolean aktivan) {
        this.aktivan = aktivan;
    }

    public Uloga getUloga() {
        return uloga;
    }

    public void setUloga(Uloga uloga) {
        this.uloga = uloga;
    }

    public String getLozinkaHash() {
        return lozinkaHash;
    }

    public void setLozinkaHash(String lozinkaHash) {
        this.lozinkaHash = lozinkaHash;
    }

    public boolean isZakljucan() {
        return zakljucan;
    }

    public void setZakljucan(boolean zakljucan) {
        this.zakljucan = zakljucan;
    }

    public LocalDateTime getZadnjaPrijavaAt() {
        return zadnjaPrijavaAt;
    }

    public void setZadnjaPrijavaAt(LocalDateTime zadnjaPrijavaAt) {
        this.zadnjaPrijavaAt = zadnjaPrijavaAt;
    }
}
