package ba.vitez.estipendija.model;

/** Priloženi PDF (tabele dokumenti_prijave i pdf_datoteke). Sadržaj datoteke nije u bazi. */
public class Dokument {

    private long id;
    private long prijavaId;
    private long zahtjevId;
    private Long clanId; // null znači da se odnosi na studenta
    private int redniBroj;
    private StatusDokumenta status;
    private String napomenaKomisije;
    private String originalniNaziv;
    private String storageKljuc;
    private long velicinaBajta;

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

    public long getZahtjevId() {
        return zahtjevId;
    }

    public void setZahtjevId(long zahtjevId) {
        this.zahtjevId = zahtjevId;
    }

    public Long getClanId() {
        return clanId;
    }

    public void setClanId(Long clanId) {
        this.clanId = clanId;
    }

    public int getRedniBroj() {
        return redniBroj;
    }

    public void setRedniBroj(int redniBroj) {
        this.redniBroj = redniBroj;
    }

    public StatusDokumenta getStatus() {
        return status;
    }

    public void setStatus(StatusDokumenta status) {
        this.status = status;
    }

    public String getNapomenaKomisije() {
        return napomenaKomisije;
    }

    public void setNapomenaKomisije(String napomenaKomisije) {
        this.napomenaKomisije = napomenaKomisije;
    }

    public String getOriginalniNaziv() {
        return originalniNaziv;
    }

    public void setOriginalniNaziv(String originalniNaziv) {
        this.originalniNaziv = originalniNaziv;
    }

    public String getStorageKljuc() {
        return storageKljuc;
    }

    public void setStorageKljuc(String storageKljuc) {
        this.storageKljuc = storageKljuc;
    }

    public long getVelicinaBajta() {
        return velicinaBajta;
    }

    public void setVelicinaBajta(long velicinaBajta) {
        this.velicinaBajta = velicinaBajta;
    }
}
