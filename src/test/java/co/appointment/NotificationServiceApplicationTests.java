package co.appointment;

import co.appointment.config.TestConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@SpringBootTest
@Import({TestConfig.class})
class NotificationServiceApplicationTests {

    @Test
    void contextLoads() {}
}
