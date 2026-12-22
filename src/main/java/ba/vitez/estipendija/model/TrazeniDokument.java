package ba.vitez.estipendija.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Jedan dokument koji se traži za prijavu, za jednu osobu: studenta ili člana domaćinstva. */
public class TrazeniDokument {

    private long zahtjevId;
    private Long clanId; // null znači student
    private String osoba;
    private String naziv;
    private String napomena;
    private boolean obavezan;
    private Long maksimalnoBajta;
    private final List<Dokument> prilozi = new ArrayList<>();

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

    public String getOsoba() {
        return osoba;
    }

    public void setOsoba(String osoba) {
        this.osoba = osoba;
    }

    public String getNaziv() {
        return naziv;
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
    }

    public String getNapomena() {
        return napomena;
    }

    public void setNapomena(String napomena) {
        this.napomena = napomena;
    }

    public boolean isObavezan() {
        return obavezan;
    }

    public void setObavezan(boolean obavezan) {
        this.obavezan = obavezan;
    }

    public Long getMaksimalnoBajta() {
        return maksimalnoBajta;
    }

    public void setMaksimalnoBajta(Long maksimalnoBajta) {
        this.maksimalnoBajta = maksimalnoBajta;
    }

    /** Već priloženi PDF-ovi za ovaj zahtjev i osobu. */
    public List<Dokument> getPrilozi() {
        return prilozi;
    }

    /** Da li priloženi dokument pripada ovom zahtjevu i osobi. */
    public boolean odgovara(Dokument dokument) {
        return zahtjevId == dokument.getZahtjevId() && Objects.equals(clanId, dokument.getClanId());
    }
}
