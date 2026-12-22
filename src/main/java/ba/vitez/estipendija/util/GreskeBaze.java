package ba.vitez.estipendija.util;

import org.springframework.dao.DataAccessException;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Prevodi greške baze u poruke razumljive korisniku. Ključ je naziv ograničenja iz db/schema.sql. */
public final class GreskeBaze {

    private static final Map<String, String> PORUKE = new LinkedHashMap<>();

    static {
        PORUKE.put("uq_korisnici_username", "Korisničko ime je već zauzeto.");
        PORUKE.put("uq_korisnici_email", "E-mail adresa je već zauzeta.");
        PORUKE.put("uq_studenti_jmbg", "Za uneseni JMBG već postoji račun.");
        PORUKE.put("uq_kategorije_naziv", "Kategorija s tim nazivom već postoji u ovom konkursu.");
        PORUKE.put("uq_prijava_student_konkurs", "Već imate prijavu na ovaj konkurs.");
        PORUKE.put("fk_kategorije_konkurs", "Konkurs ima kategorije. Prvo ih obrišite.");
        PORUKE.put("fk_dok_prijava", "Prijava ima priložene dokumente. Prvo ih uklonite.");
        PORUKE.put("fk_dok_clan", "Za ovog člana je priložen dokument. Prvo ga uklonite.");
    }

    private GreskeBaze() {
    }

    /**
     * Vraća tekst greške za korisnika. Nepoznatu grešku baca dalje, jer je to
     * greška u programu ili u vezi s bazom, a ne u unosu.
     */
    public static String poruka(RuntimeException greska) {
        if (greska instanceof GreskaUnosa) {
            return greska.getMessage();
        }
        if (greska instanceof DataAccessException dao && dao.getRootCause() instanceof SQLException sql) {
            String tekst = String.valueOf(sql.getMessage());
            // 45000 šalju triggeri iz db/triggers.sql i njihova poruka je već na našem jeziku.
            if ("45000".equals(sql.getSQLState())) {
                return tekst + ".";
            }
            for (Map.Entry<String, String> unos : PORUKE.entrySet()) {
                if (tekst.contains(unos.getKey())) {
                    return unos.getValue();
                }
            }
            if (sql.getErrorCode() == 1451) { // red na koji pokazuje strani ključ
                return "Podatak se koristi na drugom mjestu (npr. kriteriji, dokumenti ili komisija), pa se ne može obrisati.";
            }
        }
        throw greska;
    }
}
