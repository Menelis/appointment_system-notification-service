package co.appointment.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@Data
@ConfigurationProperties(prefix = "app")
public class AppConfigProperties {

    private KafkaSettings kafka;
    private MailSettings mail;
    private MessageTemplateSetting messageTemplate;
    private String appUrl;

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
