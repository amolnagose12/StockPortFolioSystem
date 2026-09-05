package com.stockportfolio.util;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * Utility component wrapping Spring's {@link MessageSource} to resolve dynamic,
 * customizable response messages and error strings from resource bundles without hardcoding.
 */
@Component
@RequiredArgsConstructor
public class MessageUtil {

    private final MessageSource messageSource;

    /**
     * Resolves a message for the given key using the current request's locale.
     *
     * @param key the message key from messages.properties
     * @return the resolved message, or the key itself if no message is defined
     */
    public String getMessage(String key) {
        /*
         * Delegates to getMessage with null arguments
         */
        return getMessage(key, (Object[]) null);
    }

    /**
     * Resolves a message for the given key with positional arguments ({0}, {1}, etc.)
     * using the current request's locale context.
     *
     * @param key the message key from messages.properties
     * @param args arguments to replace placeholders in the message template
     * @return the formatted resolved message, or the key itself if not found
     */
    public String getMessage(String key, Object... args) {
        /*
         * Extract current request locale from LocaleContextHolder and resolve message from MessageSource
         */
        Locale locale = LocaleContextHolder.getLocale();
        return messageSource.getMessage(key, args, key, locale);
    }
}
