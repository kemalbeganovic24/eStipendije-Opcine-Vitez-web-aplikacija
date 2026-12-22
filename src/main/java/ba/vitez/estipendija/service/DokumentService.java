package ba.vitez.estipendija.service;

import ba.vitez.estipendija.dao.AuditDao;
import ba.vitez.estipendija.dao.DokumentDao;
import ba.vitez.estipendija.model.Dokument;
import ba.vitez.estipendija.model.Korisnik;
import ba.vitez.estipendija.model.TrazeniDokument;
import ba.vitez.estipendija.pohrana.Pohrana;
import ba.vitez.estipendija.util.GreskaUnosa;
import ba.vitez.estipendija.util.NijePronadjeno;
import ba.vitez.estipendija.util.Pdf;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** PDF dokumenti uz prijavu: metapodaci idu u bazu, a sadržaj u pohranu. */
@Service
public class DokumentService {

    private static final Logger LOG = LoggerFactory.getLogger(DokumentService.class);

    private final DokumentDao dokumenti;
    private final PrijavaService prijave;
    private final Pohrana pohrana;
    private final AuditDao audit;

    public DokumentService(DokumentDao dokumenti, PrijavaService prijave, Pohrana pohrana, AuditDao audit) {
        this.dokumenti = dokumenti;
        this.prijave = prijave;
        this.pohrana = pohrana;
        this.audit = audit;
    }

    /** Dokument je dostupan samo onome ko smije vidjeti prijavu kojoj pripada. */
    public Dokument nadji(Korisnik korisnik, long id) {
        Dokument dokument = dokumenti.nadjiPoId(id);
        if (dokument == null) {
            throw new NijePronadjeno("Dokument ne postoji.");
        }
        prijave.nadji(korisnik, dokument.getPrijavaId());
        return dokument;
    }

    /** @param clanId član domaćinstva na kojeg se dokument odnosi ili null za studenta */
    public void prilozi(Korisnik korisnik, long prijavaId, Long zahtjevId, Long clanId, String naziv, byte[] sadrzaj) {
        if (!prijave.nadji(korisnik, prijavaId).jeNacrt()) {
            throw new GreskaUnosa("Dokumenti se prilažu samo uz nacrt prijave.");
        }
        TrazeniDokument trazeni = dokumenti.nadjiTrazene(prijavaId).stream()
                .filter(t -> Objects.equals(t.getZahtjevId(), zahtjevId) && Objects.equals(t.getClanId(), clanId))
                .findFirst().orElseThrow(() -> new GreskaUnosa("Ovaj dokument se ne traži za prijavu."));
        Pdf.provjeri(naziv, sadrzaj, trazeni.getMaksimalnoBajta());

        String sigurniNaziv = UUID.randomUUID() + ".pdf";
        Dokument novi = new Dokument();
        novi.setPrijavaId(prijavaId);
        novi.setZahtjevId(trazeni.getZahtjevId());
        novi.setClanId(clanId);
        novi.setOriginalniNaziv(naziv);
        novi.setStorageKljuc("prijava-" + prijavaId + "/" + sigurniNaziv);
        novi.setVelicinaBajta(sadrzaj.length);

        // Prvo datoteka, pa baza: tako u bazi nikad nema zapisa bez datoteke.
        pohrana.sacuvaj(novi.getStorageKljuc(), sadrzaj);
        try {
            prijave.mijenjajNacrt(korisnik, prijavaId, "Priložen dokument „" + trazeni.getNaziv() + "”",
                    () -> dokumenti.kreiraj(novi, sigurniNaziv, sha256(sadrzaj), korisnik.getId()));
        } catch (GreskaUnosa | DataAccessException greska) {
            // Kad je baza sigurno odbila upis, brišemo i datoteku. Ako je veza pukla, ishod nije poznat pa ostaje.
            if (greska instanceof GreskaUnosa || bazaJeOdbila((DataAccessException) greska)) {
                ukloniIzPohrane(List.of(novi.getStorageKljuc()));
            }
            throw greska;
        }
    }

    /** Vraća sadržaj PDF-a; svako otvaranje se bilježi u audit log. */
    public byte[] sadrzaj(Korisnik korisnik, Dokument dokument) {
        byte[] sadrzaj = pohrana.procitaj(dokument.getStorageKljuc());
        if (sadrzaj == null) {
            throw new NijePronadjeno("Datoteka nije u zajedničkoj pohrani. Moguće je da je priložena na drugom računaru.");
        }
        audit.zapisi(korisnik.getId(), "DOCUMENT_DOWNLOAD", "dokumenti_prijave", dokument.getId(), "Otvoren PDF");
        return sadrzaj;
    }

    public void ukloni(Korisnik korisnik, Dokument dokument) {
        List<String> kljucevi = new ArrayList<>();
        prijave.mijenjajNacrt(korisnik, dokument.getPrijavaId(),
                "Uklonjen dokument „" + dokument.getOriginalniNaziv() + "”",
                () -> kljucevi.addAll(dokumenti.obrisi(dokument)));
        ukloniIzPohrane(kljucevi); // tek kad je baza sačuvala brisanje
    }

    /** Baza je već sačuvana, pa neuspjelo brisanje datoteke ne smije srušiti zahtjev. */
    private void ukloniIzPohrane(List<String> kljucevi) {
        for (String kljuc : kljucevi) {
            try {
                pohrana.obrisi(kljuc);
            } catch (RuntimeException greska) {
                LOG.warn("Datoteka {} nije obrisana iz pohrane.", kljuc, greska);
            }
        }
    }

    /** SQLSTATE 08 označava prekid veze. */
    private static boolean bazaJeOdbila(DataAccessException greska) {
        return greska.getRootCause() instanceof SQLException sql && sql.getSQLState() != null
                && !sql.getSQLState().startsWith("08");
    }

    private static String sha256(byte[] sadrzaj) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(sadrzaj));
        } catch (NoSuchAlgorithmException nemoguce) {
            throw new IllegalStateException(nemoguce);
        }
    }
}
