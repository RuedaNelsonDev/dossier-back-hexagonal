package com.dunewave.dossier.infrastructure.config;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

import java.util.List;
import java.util.Locale;

/**
 * Configuración de internacionalización (i18n).
 *
 * Idiomas soportados:
 * - Español (es) - por defecto
 * - Inglés (en)
 *
 * El idioma se determina en el siguiente orden:
 * 1. Parámetro de query ?lang=es o ?lang=en
 * 2. Header Accept-Language
 * 3. Español por defecto
 */
@Configuration
public class LocaleConfig implements WebMvcConfigurer {

    private static final Locale DEFAULT_LOCALE = new Locale("es");
    private static final List<Locale> SUPPORTED_LOCALES = List.of(
            new Locale("es"),
            new Locale("en")
    );

    /**
     * Configura el resolver de locale basado en el header Accept-Language.
     */
    @Bean
    public LocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver resolver = new AcceptHeaderLocaleResolver();
        resolver.setDefaultLocale(DEFAULT_LOCALE);
        resolver.setSupportedLocales(SUPPORTED_LOCALES);
        return resolver;
    }

    /**
     * Configura el MessageSource para cargar los archivos de mensajes.
     */
    @Bean
    public MessageSource messageSource() {
        ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("i18n/messages");
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setUseCodeAsDefaultMessage(true);
        messageSource.setFallbackToSystemLocale(false);
        messageSource.setDefaultLocale(DEFAULT_LOCALE);
        return messageSource;
    }

    /**
     * Interceptor para cambiar el idioma mediante parámetro de query.
     * Ejemplo: /api/customers?lang=en
     */
    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("lang");
        return interceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(localeChangeInterceptor());
    }
}
