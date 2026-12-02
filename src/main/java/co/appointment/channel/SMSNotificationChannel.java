package co.appointment.channel;

import co.appointment.channel.enums.NotificationChannelType;
import co.appointment.channel.payload.SMSNotification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
@Slf4j
public class SMSNotificationChannel implements NotificationChannel<SMSNotification> {

    // Inject SMS Service here
    @Override
    public NotificationChannelType channelType() {
        return NotificationChannelType.SMS;
    }

    @Override
    public boolean supports(final SMSNotification payload) {
        return StringUtils.hasText(payload.getTo()) && StringUtils.hasText(payload.getBody());
    }

    @Override
    public void send(final SMSNotification payload) {
        // Wire to your SMS provider client (e.g., Twilio, AWS SNS, Vonage, Infobip)
        if (log.isTraceEnabled()) {
            log.trace("Sending SMS to=[{}]", payload.getTo());
        }
    }
}
