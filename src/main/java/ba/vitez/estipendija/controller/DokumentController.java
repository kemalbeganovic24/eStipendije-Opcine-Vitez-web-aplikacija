package ba.vitez.estipendija.controller;

import ba.vitez.estipendija.config.Dozvoljeno;
import ba.vitez.estipendija.model.Dokument;
import ba.vitez.estipendija.model.Korisnik;
import ba.vitez.estipendija.model.Uloga;
import ba.vitez.estipendija.service.DokumentService;
import ba.vitez.estipendija.util.Validacija;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** PDF dokumenti uz prijavu. Lista dokumenata je na stranici prijave. */
@Controller
public class DokumentController {

    private final DokumentService dokumenti;

    public DokumentController(DokumentService dokumenti) {
        this.dokumenti = dokumenti;
    }

    /** POST: prilaganje PDF-a. */
    @PostMapping("/prijave/{prijavaId}/dokumenti")
    @Dozvoljeno(Uloga.STUDENT)
    public String prilozi(@RequestAttribute("korisnik") Korisnik korisnik, @PathVariable("prijavaId") long prijavaId,
                          @RequestParam("zahtjevId") String zahtjevId,
                          @RequestParam(name = "clanId", defaultValue = "") String clanId,
                          @RequestParam("datoteka") MultipartFile datoteka, RedirectAttributes poruke) throws IOException {
        dokumenti.prilozi(korisnik, prijavaId, Validacija.id(zahtjevId), Validacija.id(clanId),
                datoteka.getOriginalFilename(), datoteka.getBytes());
        poruke.addFlashAttribute("poruka", "Dokument je priložen.");
        return "redirect:/prijave/" + prijavaId + "#dokumenti";
    }

    /** GET: otvara PDF u pregledniku. */
    @GetMapping("/dokumenti/{id}")
    public ResponseEntity<byte[]> otvori(@RequestAttribute("korisnik") Korisnik korisnik, @PathVariable("id") long id) {
        Dokument dokument = dokumenti.nadji(korisnik, id);
        byte[] sadrzaj = dokumenti.sadrzaj(korisnik, dokument);
        String naziv = URLEncoder.encode(dokument.getOriginalniNaziv(), StandardCharsets.UTF_8).replace("+", "%20");
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/pdf"))
                .header("Content-Disposition", "inline; filename*=UTF-8''" + naziv)
                .header("Cache-Control", "private, no-store")
                .body(sadrzaj);
    }

    /** DELETE: uklanjanje dokumenta iz nacrta. */
    @DeleteMapping("/dokumenti/{id}")
    @Dozvoljeno(Uloga.STUDENT)
    public String ukloni(@RequestAttribute("korisnik") Korisnik korisnik, @PathVariable("id") long id,
                         RedirectAttributes poruke) {
        Dokument dokument = dokumenti.nadji(korisnik, id);
        dokumenti.ukloni(korisnik, dokument);
        poruke.addFlashAttribute("poruka", "Dokument je uklonjen.");
        return "redirect:/prijave/" + dokument.getPrijavaId() + "#dokumenti";
    }
}
