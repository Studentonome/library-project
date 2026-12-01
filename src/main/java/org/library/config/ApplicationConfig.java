package org.library.config;

import org.library.exception.ConfigurationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class ApplicationConfig {

    private static final Logger LOG = LoggerFactory.getLogger(ApplicationConfig.class);

    private static final String CONFIG_PATH_PROPERTY = "app.config";
    private static final String EXTENSION_SECRET_ENV = "LIBRARY_EXTENSION_SECRET";

    private final String environment;
    private final int maxBooksPerReader;
    private final int loanPeriodDays;

    public ApplicationConfig(Properties properties) {
        this.environment = required(properties, "app.environment");
        if (!"dev".equals(environment) && !"test".equals(environment)) {
            throw new ConfigurationException(
                    "Unsupported environment '" + environment + "'; expected dev or test");
        }
        this.maxBooksPerReader = positiveInt(properties, "max.books.per.reader");
        this.loanPeriodDays = positiveInt(properties, "loan.period.days");
        LOG.info("Configuration loaded: environment={}, max.books.per.reader={}, loan.period.days={}",
                environment, maxBooksPerReader, loanPeriodDays);
    }

    public static ApplicationConfig load() {
        String path = System.getProperty(CONFIG_PATH_PROPERTY);
        if (path == null || path.isBlank()) {
            throw new ConfigurationException("Configuration file is not set. Use -Dapp.config=<path>");
        }
        return load(path);
    }

    public static ApplicationConfig load(String path) {
        Path file = Path.of(path);
        if (!Files.isRegularFile(file)) {
            throw new ConfigurationException("Configuration file not found: " + path);
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(file)) {
            properties.load(input);
        } catch (IOException e) {
            throw new ConfigurationException("Cannot read configuration file " + path + ": " + e.getMessage());
        }

        LOG.info("Configuration file: {}", file.toAbsolutePath());
        return new ApplicationConfig(properties);
    }

    public static void main(String[] args) {
        try {
            ApplicationConfig config = load();
            System.out.println("Configuration is valid: environment=" + config.environment
                    + ", max.books.per.reader=" + config.maxBooksPerReader
                    + ", loan.period.days=" + config.loanPeriodDays);
            String secret = config.getExtensionSecret();
            System.out.println("Extension access key: " + (secret == null || secret.isBlank() ? "not set" : "set"));
        } catch (ConfigurationException e) {
            System.err.println("Configuration error: " + e.getMessage());
            System.exit(1);
        }
    }

    public String getEnvironment() {
        return environment;
    }

    public int getMaxBooksPerReader() {
        return maxBooksPerReader;
    }

    public int getLoanPeriodDays() {
        return loanPeriodDays;
    }

    public String getExtensionSecret() {
        String secret = System.getenv(EXTENSION_SECRET_ENV);
        return secret == null ? System.getProperty("library.extension.secret") : secret;
    }

    private static String required(Properties properties, String name) {
        String value = properties.getProperty(name);
        if (value == null || value.isBlank()) {
            throw new ConfigurationException("Required configuration parameter is missing: " + name);
        }
        return value.trim();
    }

    private static int positiveInt(Properties properties, String name) {
        String value = required(properties, name);
        int number;
        try {
            number = Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new ConfigurationException(
                    "Configuration parameter " + name + " must be an integer, but was '" + value + "'");
        }
        if (number <= 0) {
            throw new ConfigurationException(
                    "Configuration parameter " + name + " must be positive, but was " + number);
        }
        return number;
    }
}
