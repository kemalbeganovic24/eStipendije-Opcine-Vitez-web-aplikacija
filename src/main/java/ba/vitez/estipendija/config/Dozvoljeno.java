package ba.vitez.estipendija.config;

import ba.vitez.estipendija.model.Uloga;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Ko smije pozvati metodu kontrolera, npr. {@code @Dozvoljeno(Uloga.ADMIN)}.
 * Metoda bez ove oznake dostupna je svakom prijavljenom korisniku.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Dozvoljeno {

    Uloga[] value() default {};

    /** Stranica dostupna i bez prijave. */
    boolean svima() default false;
}
