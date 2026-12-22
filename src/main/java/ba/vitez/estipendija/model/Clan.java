package ba.vitez.estipendija.model;

import java.math.BigDecimal;

/** Član domaćinstva (tabela clanovi_domacinstva). */
public class Clan {

    private long id;
    private long prijavaId;
    private String imePrezime;
    private Srodstvo srodstvo;
    private int godinaRodjenja;
    private StatusClana statusClana;
    private boolean jePodnosilac;
    private BigDecimal primanja; // zbir mjesečnih primanja

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getPrijavaId() {
        return prijavaId;
    }

    public void setPrijavaId(long prijavaId) {
        this.prijavaId = prijavaId;
    }

    public String getImePrezime() {
        return imePrezime;
    }

    public void setImePrezime(String imePrezime) {
        this.imePrezime = imePrezime;
    }

    public Srodstvo getSrodstvo() {
        return srodstvo;
    }

    public void setSrodstvo(Srodstvo srodstvo) {
        this.srodstvo = srodstvo;
    }

    public int getGodinaRodjenja() {
        return godinaRodjenja;
    }

    public void setGodinaRodjenja(int godinaRodjenja) {
        this.godinaRodjenja = godinaRodjenja;
    }

    public StatusClana getStatusClana() {
        return statusClana;
    }

    public void setStatusClana(StatusClana statusClana) {
        this.statusClana = statusClana;
    }

    public boolean isJePodnosilac() {
        return jePodnosilac;
    }

    public void setJePodnosilac(boolean jePodnosilac) {
        this.jePodnosilac = jePodnosilac;
    }

    public BigDecimal getPrimanja() {
        return primanja;
    }

    public void setPrimanja(BigDecimal primanja) {
        this.primanja = primanja;
    }
}
