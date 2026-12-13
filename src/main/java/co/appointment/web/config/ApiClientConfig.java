package co.appointment.web.config;

import static co.appointment.shared.web.util.ApiClientConfigUtils.keycloakAdminClient;

import co.appointment.config.AppConfigProperties;
import co.appointment.shared.web.client.KeycloakAdminClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Profile({"!test && !integration"})
@Configuration
public class ApiClientConfig {
    @Bean
    public KeycloakAdminClient keycloakClient(final AppConfigProperties configProperties) {
        return keycloakAdminClient(configProperties.getKeycloakAdmin());
    }
}
