package com.oaknowledgelab.backend.config;

import java.util.Arrays;
import java.util.Locale;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.EnumerablePropertySource;

public final class LabConfigurationGuard
        implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static final String LAB_PROFILE = "lab";
    private static final String LAB_IDENTITY = "isolated-lab";

    @Override
    public void initialize(ConfigurableApplicationContext context) {
        validate(context.getEnvironment());
    }

    static void validate(ConfigurableEnvironment environment) {
        if (!Arrays.equals(environment.getActiveProfiles(), new String[] {LAB_PROFILE})) {
            throw invalid("the only active profile must be lab");
        }
        require(environment, "lab.runtime.identity", LAB_IDENTITY);
        require(environment, "server.address", "127.0.0.1");
        require(environment, "server.forward-headers-strategy", "none");
        require(environment, "server.servlet.context-path", "");
        require(environment, "spring.mvc.servlet.path", "/");
        require(environment, "server.error.path", "/error");
        require(environment, "spring.web.resources.add-mappings", "false");
        require(environment, "spring.mvc.problemdetails.enabled", "false");
        validatePort(read(environment, "server.port"));
        rejectDataSourceConfiguration(environment);
    }

    private static void require(ConfigurableEnvironment environment, String name, String expected) {
        if (!expected.equals(read(environment, name))) {
            throw invalid("missing or unsupported setting: " + name);
        }
    }

    private static String read(ConfigurableEnvironment environment, String name) {
        try {
            return environment.getProperty(name);
        } catch (IllegalArgumentException exception) {
            throw invalid("could not resolve setting: " + name);
        }
    }

    private static void validatePort(String value) {
        if (value == null || !value.matches("[1-9][0-9]{0,4}") || Integer.parseInt(value) > 65535) {
            throw invalid("server.port must be an explicit TCP port from 1 to 65535");
        }
    }

    private static void rejectDataSourceConfiguration(ConfigurableEnvironment environment) {
        for (var source : environment.getPropertySources()) {
            if (source instanceof EnumerablePropertySource<?> enumerable
                    && Arrays.stream(enumerable.getPropertyNames())
                            .anyMatch(LabConfigurationGuard::isDataSourceProperty)) {
                throw invalid("data source settings are outside the A-01 scope");
            }
        }
    }

    private static boolean isDataSourceProperty(String name) {
        String normalized = name.toLowerCase(Locale.ROOT).replaceAll("[._-]", "");
        return normalized.startsWith("springdatasource");
    }

    private static IllegalStateException invalid(String reason) {
        return new IllegalStateException("Lab configuration rejected: " + reason);
    }
}
