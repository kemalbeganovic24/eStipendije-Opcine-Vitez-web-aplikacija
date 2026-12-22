package ba.vitez.estipendija.dao;

import ba.vitez.estipendija.model.Dokument;
import ba.vitez.estipendija.model.TrazeniDokument;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/** SQL za tražene i priložene dokumente (zahtjevi_dokumenata, dokumenti_prijave i pdf_datoteke). */
@Repository
public class DokumentDao extends BazniDao {

    private static final String PRILOG = """
            SELECT d.id, d.prijava_id, d.zahtjev_dokumenta_id AS zahtjev_id, d.clan_domacinstva_id AS clan_id,
                   d.redni_broj, d.status, d.napomena_komisije, f.originalni_naziv, f.storage_kljuc, f.velicina_bajta
            FROM dokumenti_prijave d JOIN pdf_datoteke f ON f.id = d.pdf_datoteka_id
            """;

    public DokumentDao(JdbcTemplate baza) {
        super(baza);
    }

    /** READ: šta se traži za prijavu, prema kategoriji, godini i ciklusu studija i članovima domaćinstva. */
    public List<TrazeniDokument> nadjiTrazene(long prijavaId) {
        return baza.query("""
                SELECT z.id AS zahtjev_id, c.id AS clan_id, c.ime_prezime AS osoba,
                       t.naziv, z.napomena, z.obavezan, z.maksimalno_bajta
                FROM prijave p
                JOIN zahtjevi_dokumenata z ON z.konkurs_id = p.konkurs_id
                JOIN tipovi_dokumenata t ON t.id = z.tip_dokumenta_id
                LEFT JOIN clanovi_domacinstva c ON c.prijava_id = p.id
                     AND (z.odnosi_se_na = 'CLAN_DOMACINSTVA'
                          OR (z.odnosi_se_na = 'SVI_PUNOLJETNI' AND YEAR(UTC_DATE()) - c.godina_rodjenja >= 18))
                WHERE p.id = ? AND z.aktivan = TRUE
                  AND (z.kategorija_id IS NULL OR z.kategorija_id = p.kategorija_id)
                  AND (z.godina_od IS NULL OR p.godina_studija_snapshot >= z.godina_od)
                  AND (z.godina_do IS NULL OR p.godina_studija_snapshot <= z.godina_do)
                  AND (z.ciklus_studija IS NULL OR z.ciklus_studija = p.ciklus_studija_snapshot)
                  AND (z.odnosi_se_na = 'STUDENT' OR c.id IS NOT NULL)
                ORDER BY z.id, c.id
                """, red(TrazeniDokument.class), prijavaId);
    }

    /** READ: zadnja verzija svakog priloženog dokumenta. */
    public List<Dokument> nadjiPrilozene(long prijavaId) {
        return baza.query(PRILOG + """
                WHERE d.prijava_id = ? AND NOT EXISTS (
                  SELECT 1 FROM dokumenti_prijave n
                  WHERE n.prijava_id = d.prijava_id AND n.zahtjev_dokumenta_id = d.zahtjev_dokumenta_id
                    AND n.subjekt_kljuc = d.subjekt_kljuc AND n.redni_broj = d.redni_broj AND n.verzija > d.verzija)
                ORDER BY d.redni_broj
                """, red(Dokument.class), prijavaId);
    }

    public Dokument nadjiPoId(long id) {
        return jedan(PRILOG + "WHERE d.id = ?", red(Dokument.class), id);
    }

    /** CREATE: metapodaci datoteke i veza s prijavom. Uz isti zahtjev može stajati više PDF-ova. */
    public void kreiraj(Dokument d, String sigurniNaziv, String sha256, long korisnikId) {
        long datotekaId = dodaj("""
                INSERT INTO pdf_datoteke (originalni_naziv, sigurni_naziv, storage_kljuc, velicina_bajta, sha256_hash,
                                          postavio_korisnik_id)
                VALUES (?, ?, ?, ?, ?, ?)
                """, d.getOriginalniNaziv(), sigurniNaziv, d.getStorageKljuc(), d.getVelicinaBajta(), sha256, korisnikId);
        Integer redniBroj = baza.queryForObject("""
                SELECT COALESCE(MAX(redni_broj), 0) + 1 FROM dokumenti_prijave
                WHERE prijava_id = ? AND zahtjev_dokumenta_id = ? AND clan_domacinstva_id <=> ?
                """, Integer.class, d.getPrijavaId(), d.getZahtjevId(), d.getClanId());
        baza.update("""
                INSERT INTO dokumenti_prijave (prijava_id, zahtjev_dokumenta_id, clan_domacinstva_id, redni_broj, pdf_datoteka_id)
                VALUES (?, ?, ?, ?, ?)
                """, d.getPrijavaId(), d.getZahtjevId(), d.getClanId(), redniBroj, datotekaId);
    }

    /** DELETE: briše sve verzije dokumenta i vraća ključeve datoteka koje treba ukloniti iz pohrane. */
    public List<String> obrisi(Dokument d) {
        List<Long> datoteke = baza.queryForList("""
                SELECT pdf_datoteka_id FROM dokumenti_prijave
                WHERE prijava_id = ? AND zahtjev_dokumenta_id = ? AND clan_domacinstva_id <=> ? AND redni_broj = ?
                """, Long.class, d.getPrijavaId(), d.getZahtjevId(), d.getClanId(), d.getRedniBroj());
        return datoteke.stream().map(id -> {
            String kljuc = baza.queryForObject("SELECT storage_kljuc FROM pdf_datoteke WHERE id = ?", String.class, id);
            baza.update("DELETE FROM dokumenti_prijave WHERE pdf_datoteka_id = ?", id);
            baza.update("DELETE FROM pdf_datoteke WHERE id = ?", id);
            return kljuc;
        }).toList();
    }
}
