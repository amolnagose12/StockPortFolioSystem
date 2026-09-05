package com.stockportfolio.config;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

/**
 * Configuration class for Spring {@link MessageSource}.
 * <p>
 * Configures resource bundles for dynamic custom response messages, validation errors,
 * and exceptions with UTF-8 character encoding and caching support.
 * </p>
 */
@Configuration
public class MessageConfig {

    /**
     * Configures the {@link MessageSource} bean with UTF-8 encoding and classpath:messages basename.
     *
     * @return configured {@link MessageSource}
     */
    @Bean
    public MessageSource messageSource() {
        /*
         * 1. Create ReloadableResourceBundleMessageSource for classpath:messages
         * 2. Configure UTF-8 encoding and use message code as default fallback
         */
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:messages");
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setUseCodeAsDefaultMessage(true);
        messageSource.setCacheSeconds(3600);
        return messageSource;
    }

    /**
     * Integrates the custom {@link MessageSource} with Spring Bean Validation for @Valid annotations.
     *
     * @return {@link LocalValidatorFactoryBean}
     */
    @Bean
    public LocalValidatorFactoryBean getValidator() {
        LocalValidatorFactoryBean bean = new LocalValidatorFactoryBean();
        bean.setValidationMessageSource(messageSource());
        return bean;
    }
}
