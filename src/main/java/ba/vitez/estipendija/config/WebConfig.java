package ba.vitez.estipendija.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.HiddenHttpMethodFilter;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Podešavanje Spring MVC-a. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final PristupInterceptor pristup;

    public WebConfig(PristupInterceptor pristup) {
        this.pristup = pristup;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registar) {
        registar.addInterceptor(pristup).excludePathPatterns("/error");
    }

    /**
     * HTML forma zna poslati samo GET i POST. Zato za izmjenu i brisanje šalje POST na adresu
     * s ?_method=PUT ili ?_method=DELETE, a ovaj filter to pretvori u pravu PUT ili DELETE metodu.
     */
    @Bean
    public HiddenHttpMethodFilter hiddenHttpMethodFilter() {
        return new HiddenHttpMethodFilter();
    }
}
