package ba.vitez.estipendija.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Prijava na konkurs (tabela prijave). Podaci o studiju su prepisani s profila (snapshot),
 * pa kasnija izmjena profila ne mijenja prijavu. */
public class Prijava {

    private long id;
    private long studentId;
    private long konkursId;
    private long kategorijaId;
    private String fakultetSnapshot;
    private String univerzitetSnapshot;
    private String smjerSnapshot;
    private CiklusStudija ciklusStudijaSnapshot;
    private Integer godinaStudijaSnapshot;
    private BigDecimal prosjekOcjenaSnapshot;
    private String brojProtokola; // dodjeljuje ga baza pri podnošenju
    private LocalDateTime vrijemeZaprimanja;
    private StatusPrijave status;
    private String konkurs; // naziv iz tabele konkursi
    private LocalDateTime rok;
    private boolean konkursOtvoren;
    private String kategorija;
    private BigDecimal minProsjek;
    private String student;

    public boolean jeNacrt() {
        return status == StatusPrijave.DRAFT;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getStudentId() {
        return studentId;
    }

    public void setStudentId(long studentId) {
        this.studentId = studentId;
    }

    public long getKonkursId() {
        return konkursId;
    }

    public void setKonkursId(long konkursId) {
        this.konkursId = konkursId;
    }

    public long getKategorijaId() {
        return kategorijaId;
    }

    public void setKategorijaId(long kategorijaId) {
        this.kategorijaId = kategorijaId;
    }

    public String getFakultetSnapshot() {
        return fakultetSnapshot;
    }

    public void setFakultetSnapshot(String fakultetSnapshot) {
        this.fakultetSnapshot = fakultetSnapshot;
    }

    public String getUniverzitetSnapshot() {
        return univerzitetSnapshot;
    }

    public void setUniverzitetSnapshot(String univerzitetSnapshot) {
        this.univerzitetSnapshot = univerzitetSnapshot;
    }

    public String getSmjerSnapshot() {
        return smjerSnapshot;
    }

    public void setSmjerSnapshot(String smjerSnapshot) {
        this.smjerSnapshot = smjerSnapshot;
    }

    public CiklusStudija getCiklusStudijaSnapshot() {
        return ciklusStudijaSnapshot;
    }

    public void setCiklusStudijaSnapshot(CiklusStudija ciklusStudijaSnapshot) {
        this.ciklusStudijaSnapshot = ciklusStudijaSnapshot;
    }

    public Integer getGodinaStudijaSnapshot() {
        return godinaStudijaSnapshot;
    }

    public void setGodinaStudijaSnapshot(Integer godinaStudijaSnapshot) {
        this.godinaStudijaSnapshot = godinaStudijaSnapshot;
    }

    public BigDecimal getProsjekOcjenaSnapshot() {
        return prosjekOcjenaSnapshot;
    }

    public void setProsjekOcjenaSnapshot(BigDecimal prosjekOcjenaSnapshot) {
        this.prosjekOcjenaSnapshot = prosjekOcjenaSnapshot;
    }

    public String getBrojProtokola() {
        return brojProtokola;
    }

    public void setBrojProtokola(String brojProtokola) {
        this.brojProtokola = brojProtokola;
    }

    public LocalDateTime getVrijemeZaprimanja() {
        return vrijemeZaprimanja;
    }

    public void setVrijemeZaprimanja(LocalDateTime vrijemeZaprimanja) {
        this.vrijemeZaprimanja = vrijemeZaprimanja;
    }

    public StatusPrijave getStatus() {
        return status;
    }

    public void setStatus(StatusPrijave status) {
        this.status = status;
    }

    public String getKonkurs() {
        return konkurs;
    }

    public void setKonkurs(String konkurs) {
        this.konkurs = konkurs;
    }

    public LocalDateTime getRok() {
        return rok;
    }

    public void setRok(LocalDateTime rok) {
        this.rok = rok;
    }

    public boolean isKonkursOtvoren() {
        return konkursOtvoren;
    }

    public void setKonkursOtvoren(boolean konkursOtvoren) {
        this.konkursOtvoren = konkursOtvoren;
    }

    public String getKategorija() {
        return kategorija;
    }

    public void setKategorija(String kategorija) {
        this.kategorija = kategorija;
    }

    public BigDecimal getMinProsjek() {
        return minProsjek;
    }

    public void setMinProsjek(BigDecimal minProsjek) {
        this.minProsjek = minProsjek;
    }

    public String getStudent() {
        return student;
    }

    public void setStudent(String student) {
        this.student = student;
    }
}
