package com.oaknowledgelab.backend.config;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.env.MockEnvironment;

class LabConfigurationGuardTest {

    @Test
    void acceptsExplicitLabConfiguration() {
        assertThatCode(() -> LabConfigurationGuard.validate(labEnvironment())).doesNotThrowAnyException();
    }

    @Test
    void rejectsImplicitProfileAndMixedProfiles() {
        var environment = labEnvironment();
        environment.setActiveProfiles();
        assertThatThrownBy(() -> LabConfigurationGuard.validate(environment)).hasMessageContaining("active profile");
        environment.setActiveProfiles("lab", "other");
        assertThatThrownBy(() -> LabConfigurationGuard.validate(environment)).hasMessageContaining("active profile");
    }

    @Test
    void rejectsUnconfirmedIdentityWithoutExposingItsValue() {
        var environment = labEnvironment().withProperty("lab.runtime.identity", "synthetic-invalid-marker");
        assertThatThrownBy(() -> LabConfigurationGuard.validate(environment))
                .hasMessageContaining("lab.runtime.identity")
                .hasMessageNotContaining("synthetic-invalid-marker");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "0", "-1", "65536", "123456", " 18080", "18x80"})
    void rejectsMissingRandomOrInvalidPort(String port) {
        var environment = labEnvironment().withProperty("server.port", port);
        assertThatThrownBy(() -> LabConfigurationGuard.validate(environment)).hasMessageContaining("server.port");
    }

    @Test
    void rejectsNonLoopbackAndChangedApiBase() {
        var environment = labEnvironment().withProperty("server.address", "0.0.0.0");
        assertThatThrownBy(() -> LabConfigurationGuard.validate(environment)).hasMessageContaining("server.address");

        var alteredPath = labEnvironment().withProperty("server.servlet.context-path", "/other");
        assertThatThrownBy(() -> LabConfigurationGuard.validate(alteredPath))
                .hasMessageContaining("server.servlet.context-path");
    }

    @ParameterizedTest
    @ValueSource(strings = {"spring.datasource.url", "SPRING_DATASOURCE_URL"})
    void rejectsDatasourceConfigurationWithoutExposingItsValue(String property) {
        var environment = labEnvironment().withProperty(property, "synthetic-sensitive-value");
        assertThatThrownBy(() -> LabConfigurationGuard.validate(environment))
                .hasMessageContaining("data source")
                .hasMessageNotContaining("synthetic-sensitive-value");
    }

    private static MockEnvironment labEnvironment() {
        var environment = new MockEnvironment()
                .withProperty("lab.runtime.identity", "isolated-lab")
                .withProperty("server.address", "127.0.0.1")
                .withProperty("server.port", "18080")
                .withProperty("server.forward-headers-strategy", "none")
                .withProperty("server.servlet.context-path", "")
                .withProperty("spring.mvc.servlet.path", "/")
                .withProperty("server.error.path", "/error")
                .withProperty("spring.web.resources.add-mappings", "false")
                .withProperty("spring.mvc.problemdetails.enabled", "false");
        environment.setActiveProfiles("lab");
        return environment;
    }
}
