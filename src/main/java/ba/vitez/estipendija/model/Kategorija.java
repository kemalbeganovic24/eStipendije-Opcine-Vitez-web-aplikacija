package ba.vitez.estipendija.model;

import java.math.BigDecimal;

/** Kategorija stipendije unutar konkursa (tabela kategorije_stipendija). */
public class Kategorija {

    private long id;
    private long konkursId;
    private String naziv;
    private String opis;
    private int kvotaStipendija;
    private BigDecimal minProsjek; // null znači da nema minimuma
    private boolean aktivna;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getKonkursId() {
        return konkursId;
    }

    public void setKonkursId(long konkursId) {
        this.konkursId = konkursId;
    }

    public String getNaziv() {
        return naziv;
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
    }

    public String getOpis() {
        return opis;
    }

    public void setOpis(String opis) {
        this.opis = opis;
    }

    public int getKvotaStipendija() {
        return kvotaStipendija;
    }

    public void setKvotaStipendija(int kvotaStipendija) {
        this.kvotaStipendija = kvotaStipendija;
    }

    public BigDecimal getMinProsjek() {
        return minProsjek;
    }

    public void setMinProsjek(BigDecimal minProsjek) {
        this.minProsjek = minProsjek;
    }

    public boolean isAktivna() {
        return aktivna;
    }

    public void setAktivna(boolean aktivna) {
        this.aktivna = aktivna;
    }
}
