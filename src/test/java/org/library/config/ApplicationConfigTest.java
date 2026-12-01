package org.library.config;

import org.junit.jupiter.api.Test;
import org.library.exception.ConfigurationException;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ApplicationConfigTest {

    @Test
    void validConfigurationIsLoaded() {
        ApplicationConfig config = new ApplicationConfig(properties("dev", "3", "5"));

        assertEquals("dev", config.getEnvironment());
        assertEquals(3, config.getMaxBooksPerReader());
        assertEquals(5, config.getLoanPeriodDays());
    }

    @Test
    void missingRequiredParameterIsRejected() {
        Properties properties = properties("dev", "", "5");

        assertThrows(ConfigurationException.class, () -> new ApplicationConfig(properties),
                "a missing max.books.per.reader must be rejected");
    }

    @Test
    void nonNumericLimitIsRejected() {
        Properties properties = properties("dev", "many", "5");

        assertThrows(ConfigurationException.class, () -> new ApplicationConfig(properties),
                "a non-numeric max.books.per.reader must be rejected");
    }

    @Test
    void nonPositiveLoanPeriodIsRejected() {
        Properties properties = properties("dev", "3", "0");

        assertThrows(ConfigurationException.class, () -> new ApplicationConfig(properties),
                "loan.period.days must be positive");
    }

    @Test
    void unsupportedEnvironmentIsRejected() {
        Properties properties = properties("prod", "3", "5");

        assertThrows(ConfigurationException.class, () -> new ApplicationConfig(properties),
                "only dev and test environments are supported");
    }

    @Test
    void missingConfigurationFileIsReported() {
        assertThrows(ConfigurationException.class, () -> ApplicationConfig.load("config/missing.properties"),
                "a missing configuration file must be reported");
    }

    private static Properties properties(String environment, String maxBooks, String loanDays) {
        Properties properties = new Properties();
        properties.setProperty("app.environment", environment);
        properties.setProperty("max.books.per.reader", maxBooks);
        properties.setProperty("loan.period.days", loanDays);
        return properties;
    }
}
