package com.alikhaled.qaframework.core;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * FrameworkConfig
 * ----------------
 * Single, centralised source of every configurable value the test
 * framework needs: the base URL of the API under test, the static API
 * key used by the Place mock endpoints, and the OAuth2 client_credentials
 * pair used by the secured course-details endpoint.
 *
 * Why this exists:
 * Without a class like this, every test (or every helper class) would end
 * up hardcoding its own copy of the API key, the base URL, or the OAuth2
 * credentials. That duplication is exactly what makes a framework brittle -
 * if the key rotates, or you need to point the suite at a staging
 * environment, you'd have to hunt through every file that hardcoded a
 * value instead of editing one property file.
 *
 * Value resolution order (checked in this order for every key):
 *   1. A JVM system property passed on the command line, e.g.
 *      mvn test -Doauth.client.id=abc123
 *   2. A value defined in framework.properties on the test classpath.
 *   3. A hardcoded fallback default, where one makes sense.
 *
 * This class is implemented as a thread-safe lazy singleton: the
 * properties file is only read from disk once, the first time
 * getInstance() is called, and every subsequent call reuses the same
 * in-memory Properties object.
 */
public final class FrameworkConfig {

    /** Name of the properties file we expect to find on src/test/resources. */
    private static final String PROPERTIES_FILE_NAME = "framework.properties";

    /**
     * volatile so that once the singleton is fully constructed on one
     * thread, that update is immediately visible to every other thread -
     * this matters because TestNG can run test classes/methods on
     * different threads when parallel execution is enabled.
     */
    private static volatile FrameworkConfig singletonInstance;

    /** Backing store for every key/value pair loaded from framework.properties. */
    private final Properties loadedProperties = new Properties();

    /**
     * Private constructor - the only way to get an instance of this class
     * is through getInstance(), which guarantees there is ever only one
     * FrameworkConfig object alive for the whole test run.
     */
    private FrameworkConfig() {
        loadPropertiesFromClasspath();
    }

    /**
     * Returns the single shared FrameworkConfig instance, creating it on
     * first use. Double-checked locking keeps this cheap on every call
     * after the first (no lock is taken once singletonInstance is set),
     * while still being safe if multiple threads call this concurrently
     * before the instance exists.
     */
    public static FrameworkConfig getInstance() {
        if (singletonInstance == null) {
            synchronized (FrameworkConfig.class) {
                if (singletonInstance == null) {
                    singletonInstance = new FrameworkConfig();
                }
            }
        }
        return singletonInstance;
    }

    /**
     * Reads framework.properties from the test classpath (Maven puts
     * everything under src/test/resources onto the classpath automatically)
     * and loads every key/value pair into memory. Fails loudly and early
     * if the file is missing, since a misconfigured framework should never
     * silently limp along with no settings at all.
     */
    private void loadPropertiesFromClasspath() {
        try (InputStream propertiesStream =
                     getClass().getClassLoader().getResourceAsStream(PROPERTIES_FILE_NAME)) {

            if (propertiesStream == null) {
                throw new IllegalStateException(
                        PROPERTIES_FILE_NAME + " could not be found on the test classpath. " +
                        "Make sure it lives under src/test/resources.");
            }

            loadedProperties.load(propertiesStream);

        } catch (IOException ioException) {
            throw new IllegalStateException(
                    "Failed while reading " + PROPERTIES_FILE_NAME, ioException);
        }
    }

    /**
     * Core lookup used by every other getter in this class. Checks a JVM
     * system property first (so anyone can override any setting from the
     * command line without touching a file), then falls back to whatever
     * was loaded from framework.properties, and finally to the supplied
     * default if neither source has a value.
     */
    public String getValue(String propertyKey, String fallbackDefault) {
        String systemPropertyOverride = System.getProperty(propertyKey);
        if (systemPropertyOverride != null && !systemPropertyOverride.isEmpty()) {
            return systemPropertyOverride;
        }
        return loadedProperties.getProperty(propertyKey, fallbackDefault);
    }

    public String getValue(String propertyKey) {
        return getValue(propertyKey, null);
    }

    /** The root URL every API call in this framework is built against. */
    public String getBaseUrl() {
        return getValue("base.url", "https://rahulshettyacademy.com");
    }

    /** Static API key required by the Place add/get/update/delete mock endpoints. */
    public String getPlaceApiKey() {
        return getValue("place.api.key", "qaclick123");
    }

    /**
     * OAuth2 client_credentials client_id. May legitimately return null if
     * the student running this suite hasn't supplied one yet - callers
     * must check OAuthTokenManager.areCredentialsConfigured() before
     * assuming this is usable.
     */
    public String getOAuthClientId() {
        return getValue("oauth.client.id", System.getenv("CLIENT_ID"));
    }

    /** OAuth2 client_credentials client_secret. Same null-safety note as getOAuthClientId(). */
    public String getOAuthClientSecret() {
        return getValue("oauth.client.secret", System.getenv("CLIENT_SECRET"));
    }
}
