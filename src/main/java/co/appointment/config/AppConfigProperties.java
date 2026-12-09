package co.appointment.config;

import co.appointment.shared.dto.WebClient;
import java.util.List;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "app")
public class AppConfigProperties {

    private KafkaSettings kafka;
    private MailSettings mail;
    private MessageTemplateSetting messageTemplate;
    private String appUrl;
    private WebClient keycloakAdmin;

    @Data
    public static class KafkaSettings {
        private TopicConfig topic;
    }

    @Data
    public static class TopicConfig {
        private IncomingTopicConfig incoming;
    }

    @Data
    public static class IncomingTopicConfig {
        private String topicName;
        private String dltTopic;
        private TopicHeaderFilter topicHeaderFilter;
    }

    @Data
    public static class TopicHeaderFilter {
        private String headerKey;
        private List<String> headerValues;
    }

    @Data
    public static class MailSettings {
        private String fromAddress;
    }

    @Data
    public static class MessageTemplateSetting {
        private String verifyTemplate;
        private String resetPasswordTemplate;
        private String pendingConfirmationTemplate;
        private String confirmedTemplate;
        private String cancellationTemplate;
    }
}
