package co.appointment.channel;

import co.appointment.channel.enums.NotificationChannelType;
import co.appointment.channel.payload.EmailNotification;
import co.appointment.channel.payload.NotificationBase;
import co.appointment.channel.payload.SMSNotification;
import co.appointment.channel.payload.WhatsAppNotification;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class NotificationDispatcher {

    private final Map<NotificationChannelType, NotificationChannel<?>> channelsByType;

    public NotificationDispatcher(final List<NotificationChannel<?>> notificationChannels) {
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
            throw new IllegalArgumentException(
                    "No NotificationChannel registered for type=[%s]".formatted(channelType));
        }
        if (!payloadType.isInstance(payload)) {
            throw new IllegalArgumentException("Invalid payload type for channel=[%s]".formatted(channelType));
        }
        if (!channel.supports(payload)) {
            throw new IllegalArgumentException(
                    "Skipped channel=[%s] because payload lacks required fields. Payload=[%s]"
                            .formatted(channelType, payload));
        }
        channel.send(payload);
    }
}
