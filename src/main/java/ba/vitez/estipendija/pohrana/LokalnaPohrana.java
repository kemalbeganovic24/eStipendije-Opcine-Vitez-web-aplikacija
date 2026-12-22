package ba.vitez.estipendija.pohrana;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/** Folder na ovom računaru; zadano isti koji koristi desktop aplikacija. */
public class LokalnaPohrana implements Pohrana {

    private final Path folder;

    public LokalnaPohrana(Path folder) {
        this.folder = folder.toAbsolutePath().normalize();
    }

    @Override
    public void sacuvaj(String kljuc, byte[] sadrzaj) {
        try {
            Path datoteka = putanja(kljuc);
            Files.createDirectories(datoteka.getParent());
            Files.write(datoteka, sadrzaj, StandardOpenOption.CREATE_NEW);
        } catch (IOException greska) {
            throw new UncheckedIOException(greska);
        }
    }

    @Override
    public byte[] procitaj(String kljuc) {
        try {
            Path datoteka = putanja(kljuc);
            return Files.isRegularFile(datoteka) ? Files.readAllBytes(datoteka) : null;
        } catch (IOException greska) {
            throw new UncheckedIOException(greska);
        }
    }

    @Override
    public void obrisi(String kljuc) {
        try {
            Files.deleteIfExists(putanja(kljuc));
        } catch (IOException greska) {
            throw new UncheckedIOException(greska);
        }
    }

    /** Ključ ne smije izaći iz foldera (npr. ../../fajl). */
    private Path putanja(String kljuc) {
        Path datoteka = folder.resolve(kljuc).normalize();
        if (!datoteka.startsWith(folder) || datoteka.equals(folder)) {
            throw new IllegalArgumentException("Neispravan ključ dokumenta.");
        }
        return datoteka;
    }
}
