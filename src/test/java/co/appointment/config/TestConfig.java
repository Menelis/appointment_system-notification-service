package co.appointment.config;

import co.appointment.shared.web.client.KeycloakAdminClient;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

@TestConfiguration
@Profile({"test", "integration"})
public class TestConfig {
    @Bean
    public KeycloakAdminClient keycloakClient() {
        return Mockito.mock(KeycloakAdminClient.class);
    }
}
