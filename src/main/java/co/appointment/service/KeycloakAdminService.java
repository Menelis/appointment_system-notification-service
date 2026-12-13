package co.appointment.service;

import co.appointment.shared.service.AbstractKeycloakAdminService;
import co.appointment.shared.web.client.KeycloakAdminClient;
import org.springframework.stereotype.Service;

@Service
public class KeycloakAdminService extends AbstractKeycloakAdminService {

    public KeycloakAdminService(final KeycloakAdminClient keycloakAdminClient) {
        super(keycloakAdminClient);
    }
}
