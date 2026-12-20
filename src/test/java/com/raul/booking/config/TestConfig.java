package com.raul.booking.config;

/**
 * Single place for run-time settings.
 * Override on the command line, e.g. mvn test -DbaseUrl=http://other-host:8080
 */
public final class TestConfig {

    private static final String DEFAULT_BASE_URL = "http://localhost:8080";

    private TestConfig() {
    }

    public static String baseUrl() {
        return System.getProperty("baseUrl", DEFAULT_BASE_URL);
    }
}
