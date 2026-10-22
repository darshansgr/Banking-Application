package com.banking.banking_application;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

@Service
public class TranslationService {

    private static final Logger logger =
            LoggerFactory.getLogger(TranslationService.class);

    public Map<String, String> getTranslations(Locale locale) {

        Map<String, String> translations = new HashMap<>();
        Properties properties = new Properties();

        String filename = "kn".equals(locale.getLanguage())
                ? "messages_kn"
                : "messages";

        ClassPathResource resource =
                new ClassPathResource(filename + ".properties");

        InputStream inputStream = null;
        InputStreamReader reader = null;

        try {
            inputStream = resource.getInputStream();

            reader = new InputStreamReader(
                    inputStream, StandardCharsets.UTF_8);

            properties.load(reader);

            for (String key : properties.stringPropertyNames()) {
                translations.put(key, properties.getProperty(key));
            }

            logger.info("Loaded {} translations from {}",
                    translations.size(), filename);

        } catch (IOException e) {
            logger.error(
                    "Failed to load translation properties from {}",
                    filename, e);

            throw new RuntimeException("Unable to load translations", e);

        } finally {
            try {
                if (reader != null) {
                    reader.close();
                } else if (inputStream != null) {
                    inputStream.close();
                }
            } catch (IOException e) {
                logger.error("Failed to close translation resources", e);
            }
        }

        return translations;
    }
}