package co.appointment.channel;

import co.appointment.channel.enums.NotificationChannelType;
import co.appointment.channel.payload.EmailNotification;
import co.appointment.channel.payload.NotificationBase;
import co.appointment.channel.payload.SMSNotification;
import co.appointment.channel.payload.WhatsAppNotification;
import co.appointment.config.AppConfigProperties;
import co.appointment.kafka.KafkaProducerService;
import co.appointment.shared.event.DomainEventMessage;
import co.appointment.shared.event.ErrorEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
public class NotificationDispatcher {

    private final Map<NotificationChannelType, NotificationChannel<?>> channelsByType;
    private final KafkaProducerService kafkaProducerService;
    private final String notificationDltTopic;
    private static final Map<String, Object> EMPTY_KAFKA_TOPIC_HEADER = Map.of();

    public NotificationDispatcher(
            final List<NotificationChannel<?>> notificationChannels,
            final KafkaProducerService producerService,
            final AppConfigProperties configProperties) {
        this.kafkaProducerService = producerService;
        this.notificationDltTopic =
                configProperties.getKafka().getTopic().getIncoming().getDltTopic();
        this.channelsByType = new EnumMap<>(NotificationChannelType.class);
        for (final NotificationChannel<?> channel : notificationChannels) {
            this.channelsByType.putIfAbsent(channel.channelType(), channel);
        }
    }

    public void sendEmail(final EmailNotification payload) {
        sendTyped(NotificationChannelType.EMAIL, payload, EmailNotification.class);
    }

    public void sendSms(final SMSNotification payload) {
        sendTyped(NotificationChannelType.SMS, payload, SMSNotification.class);
    }

    public void sendWhatsApp(final WhatsAppNotification payload) {
        sendTyped(NotificationChannelType.WHATSAPP, payload, WhatsAppNotification.class);
    }

    private <T extends NotificationBase> void sendTyped(
            final NotificationChannelType channelType, final T payload, final Class<T> payloadType) {

        @SuppressWarnings("unchecked")
        NotificationChannel<T> channel = (NotificationChannel<T>) channelsByType.get(channelType);

        if (channel == null) {
            log.warn("No NotificationChannel registered for type=[{}]", channelType);
            return;
        }
        if (!payloadType.isInstance(payload)) {
            log.warn("Invalid payload type for channel=[{}]", channelType);
            return;
        }
        if (!channel.supports(payload)) {
            if (log.isTraceEnabled()) {
                log.trace(
                        "Skipping channel=[{}] because payload lacks required fields. Payload=[{}]",
                        channelType,
                        payload);
            }
            return;
        }
        try {
            channel.send(payload);
        } catch (final Exception exception) {
            publishErrorEvent(payload, exception, channelType);
            log.error("Failed to send notification via channel=[{}]", channelType, exception);
        }
    }

    private <T extends NotificationBase> void publishErrorEvent(
            final T payload, final Exception exception, final NotificationChannelType notificationChannelType) {

        DomainEventMessage<ErrorEvent> domainEventMessage = DomainEventMessage.<ErrorEvent>builder()
                .event(ErrorEvent.builder()
                        .eventId(UUID.randomUUID())
                        .errorMessage("Could not send notification=[%s] to=[%s] with error=[%s]"
                                .formatted(notificationChannelType.name(), payload.getTo(), exception.getMessage()))
                        .build())
                .correlationId(Optional.ofNullable(payload.getXCorrelationId())
                        .orElse(UUID.randomUUID().toString()))
                .eventType("notificationFailed")
                .build();
        kafkaProducerService.publish(notificationDltTopic, domainEventMessage, EMPTY_KAFKA_TOPIC_HEADER);
    }
}
