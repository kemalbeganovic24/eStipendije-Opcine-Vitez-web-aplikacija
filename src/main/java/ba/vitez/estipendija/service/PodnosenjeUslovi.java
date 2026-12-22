package ba.vitez.estipendija.service;

import ba.vitez.estipendija.model.Dokument;
import ba.vitez.estipendija.model.Prijava;
import ba.vitez.estipendija.model.TrazeniDokument;
import ba.vitez.estipendija.util.GreskaUnosa;

import java.util.ArrayList;
import java.util.List;

/** Pravila za dokumente i podnošenje prijave. Ne pristupa bazi, pa se lako testira. */
final class PodnosenjeUslovi {

    private PodnosenjeUslovi() {
    }

    /** Uz svaki traženi dokument stavlja već priložene PDF-ove. */
    static List<TrazeniDokument> spoji(List<TrazeniDokument> trazeni, List<Dokument> prilozeni) {
        for (TrazeniDokument t : trazeni) {
            prilozeni.stream().filter(t::odgovara).forEach(t.getPrilozi()::add);
        }
        return trazeni;
    }

    /** Nakon promjene kategorije, godine ili člana ne smije ostati dokument koji se više ne traži. */
    static void zabraniVisak(List<TrazeniDokument> trazeni, List<Dokument> prilozeni) {
        for (Dokument d : prilozeni) {
            if (trazeni.stream().noneMatch(t -> t.odgovara(d))) {
                throw new GreskaUnosa("Prvo uklonite dokument koji se više ne traži: " + d.getOriginalniNaziv() + ".");
            }
        }
    }

    /** Šta još nedostaje da se prijava može podnijeti; prazna lista znači da je spremna. */
    static List<String> stoNedostaje(Prijava p, List<TrazeniDokument> dokumenti) {
        List<String> lista = new ArrayList<>();
        if (p.getFakultetSnapshot() == null || p.getCiklusStudijaSnapshot() == null
                || p.getGodinaStudijaSnapshot() == null || p.getProsjekOcjenaSnapshot() == null) {
            lista.add("Unesite fakultet, ciklus, godinu studija i prosjek ocjena.");
        } else if (p.getMinProsjek() != null && p.getProsjekOcjenaSnapshot().compareTo(p.getMinProsjek()) < 0) {
            lista.add("Prosjek je manji od minimalnog za ovu kategoriju (" + p.getMinProsjek().toPlainString() + ").");
        }
        for (TrazeniDokument d : dokumenti) {
            if (d.isObavezan() && d.getPrilozi().isEmpty()) {
                lista.add("Priložite: " + d.getNaziv() + (d.getOsoba() == null ? "" : " (" + d.getOsoba() + ")") + ".");
            }
        }
        return lista;
    }
}
