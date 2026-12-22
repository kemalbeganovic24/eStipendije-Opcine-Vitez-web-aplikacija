package ba.vitez.estipendija.model;

import java.math.BigDecimal;

/** Mjesečno primanje člana domaćinstva (tabela primanja_clanova). */
public class Primanje {

    private long id;
    private VrstaPrimanja vrstaPrimanja;
    private String opis;
    private BigDecimal mjesecniIznos;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public VrstaPrimanja getVrstaPrimanja() {
        return vrstaPrimanja;
    }

    public void setVrstaPrimanja(VrstaPrimanja vrstaPrimanja) {
        this.vrstaPrimanja = vrstaPrimanja;
    }

    public String getOpis() {
        return opis;
    }

    public void setOpis(String opis) {
        this.opis = opis;
    }

    public BigDecimal getMjesecniIznos() {
        return mjesecniIznos;
    }

    public void setMjesecniIznos(BigDecimal mjesecniIznos) {
        this.mjesecniIznos = mjesecniIznos;
    }
}
