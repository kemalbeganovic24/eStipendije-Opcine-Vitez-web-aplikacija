package ba.vitez.estipendija.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Konkurs za stipendije (tabela konkursi). Datumi su u UTC vremenu. */
public class Konkurs {

    private long id;
    private String naziv;
    private String akademskaGodina;
    private String opis;
    private BigDecimal ukupanBudzet;
    private int brojStipendija;
    private LocalDateTime datumOd;
    private LocalDateTime datumDo;
    private LocalDateTime rokDopune;
    private LocalDateTime rokZalbi;
    private StatusKonkursa status;

    /** Podaci konkursa se mijenjaju samo dok je nacrt. */
    public boolean jeNacrt() {
        return status == StatusKonkursa.NACRT;
    }

    /** Da li student u ovom trenutku može predati prijavu. */
    public boolean primaPrijave(LocalDateTime sadaUtc) {
        return status == StatusKonkursa.OTVOREN && !sadaUtc.isBefore(datumOd) && !sadaUtc.isAfter(datumDo);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNaziv() {
        return naziv;
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
    }

    public String getAkademskaGodina() {
        return akademskaGodina;
    }

    public void setAkademskaGodina(String akademskaGodina) {
        this.akademskaGodina = akademskaGodina;
    }

    public String getOpis() {
        return opis;
    }

    public void setOpis(String opis) {
        this.opis = opis;
    }

    public BigDecimal getUkupanBudzet() {
        return ukupanBudzet;
    }

    public void setUkupanBudzet(BigDecimal ukupanBudzet) {
        this.ukupanBudzet = ukupanBudzet;
    }

    public int getBrojStipendija() {
        return brojStipendija;
    }

    public void setBrojStipendija(int brojStipendija) {
        this.brojStipendija = brojStipendija;
    }

    public LocalDateTime getDatumOd() {
        return datumOd;
    }

    public void setDatumOd(LocalDateTime datumOd) {
        this.datumOd = datumOd;
    }

    public LocalDateTime getDatumDo() {
        return datumDo;
    }

    public void setDatumDo(LocalDateTime datumDo) {
        this.datumDo = datumDo;
    }

    public LocalDateTime getRokDopune() {
        return rokDopune;
    }

    public void setRokDopune(LocalDateTime rokDopune) {
        this.rokDopune = rokDopune;
    }

    public LocalDateTime getRokZalbi() {
        return rokZalbi;
    }

    public void setRokZalbi(LocalDateTime rokZalbi) {
        this.rokZalbi = rokZalbi;
    }

    public StatusKonkursa getStatus() {
        return status;
    }

    public void setStatus(StatusKonkursa status) {
        this.status = status;
    }
}
