package co.appointment.channel;

import co.appointment.channel.enums.NotificationChannelType;
import co.appointment.channel.payload.WhatsAppNotification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@RequiredArgsConstructor
@Component
@Slf4j
public class WhatsAppNotificationChannel implements NotificationChannel<WhatsAppNotification> {

    // Inject WhatsApp service here
    @Override
    public NotificationChannelType channelType() {
        return NotificationChannelType.WHATSAPP;
    }

    @Override
    public boolean supports(final WhatsAppNotification payload) {
        return StringUtils.hasText(payload.getTo()) && StringUtils.hasText(payload.getBody());
    }

    @Override
    public void send(final WhatsAppNotification payload) {
        // Wire to WhatsApp Cloud API or provider SDK using templateName/templateParams or plainTextBody
        if (log.isTraceEnabled()) {
            log.trace("Sending WhatsApp to=[{}] template=[{}]", payload.getTo(), payload.getBody());
        }
    }
}
