package ba.vitez.estipendija.util;

import at.favre.lib.crypto.bcrypt.BCrypt;

import java.nio.charset.StandardCharsets;

/** BCrypt lozinke; isti format i ista pravila kao u desktop aplikaciji. */
public final class Lozinke {

    private static final int COST = 12;

    private Lozinke() {
    }

    /** Provjerava pravila i vraća hash za upis u bazu. */
    public static String hashiraj(String lozinka) {
        if (lozinka == null || lozinka.isBlank() || lozinka.codePointCount(0, lozinka.length()) < 8) {
            throw new GreskaUnosa("Lozinka mora imati najmanje 8 znakova.");
        }
        if (lozinka.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new GreskaUnosa("Lozinka smije imati najviše 72 bajta.");
        }
        return BCrypt.withDefaults().hashToString(COST, lozinka.toCharArray());
    }

    public static boolean odgovara(String lozinka, String hash) {
        return BCrypt.verifyer().verify(lozinka.toCharArray(), hash).verified;
    }
}
