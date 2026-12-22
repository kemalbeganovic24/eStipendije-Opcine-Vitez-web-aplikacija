package ba.vitez.estipendija.service;

import ba.vitez.estipendija.dao.AuditDao;
import ba.vitez.estipendija.dao.KorisnikDao;
import ba.vitez.estipendija.dao.StudentDao;
import ba.vitez.estipendija.model.Korisnik;
import ba.vitez.estipendija.model.Student;
import ba.vitez.estipendija.model.Uloga;
import ba.vitez.estipendija.util.Lozinke;
import ba.vitez.estipendija.util.NijePronadjeno;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/** Registracija studenta i njegov profil. */
@Service
public class StudentService {

    private final StudentDao studenti;
    private final KorisnikDao korisnici;
    private final AuditDao audit;

    public StudentService(StudentDao studenti, KorisnikDao korisnici, AuditDao audit) {
        this.studenti = studenti;
        this.korisnici = korisnici;
        this.audit = audit;
    }

    /** Račun i profil nastaju u istoj transakciji, pa nikad ne ostane jedno bez drugog. */
    @Transactional
    public void registruj(Map<String, String> unos) {
        Korisnik racun = RacunValidacija.noviRacun(unos);
        Student student = StudentValidacija.noviStudent(unos);
        long id = korisnici.kreiraj(racun, Lozinke.hashiraj(unos.get("lozinka")), Uloga.STUDENT);
        studenti.kreiraj(id, student);
        audit.zapisi(id, "INSERT", "korisnici", id, "Registrovan studentski račun");
    }

    /** Profil prijavljenog studenta. ID se nikad ne uzima iz adrese, pa tuđi profil nije dostupan. */
    public Student profil(Korisnik korisnik) {
        Student student = studenti.nadjiPoKorisniku(korisnik.getId());
        if (student == null) {
            throw new NijePronadjeno("Račun još nema studentski profil. Kreirajte ga u desktop aplikaciji.");
        }
        return student;
    }

    @Transactional
    public void izmijeniProfil(Korisnik korisnik, Map<String, String> unos) {
        Student postojeci = profil(korisnik);
        studenti.izmijeni(postojeci.getId(), StudentValidacija.profil(unos, postojeci));
        audit.zapisi(korisnik.getId(), "UPDATE", "studenti", postojeci.getId(), "Ažuriran studentski profil");
    }
}
