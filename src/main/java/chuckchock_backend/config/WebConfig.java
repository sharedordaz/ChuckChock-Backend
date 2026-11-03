// config/WebConfig.java
package chuckchock_backend.config;

import chuckchock_backend.common.enums.VerificacionStatus;
import java.util.Locale;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(String.class, VerificacionStatus.class,
                s -> VerificacionStatus.valueOf(s.trim().toUpperCase(Locale.ROOT)));
    }
}
