package co.appointment.channel;

import co.appointment.channel.enums.NotificationChannelType;
import co.appointment.channel.payload.EmailNotification;
import co.appointment.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@RequiredArgsConstructor
@Component
@Slf4j
public class EmailNotificationChannel implements NotificationChannel<EmailNotification> {

    private final EmailService emailService;

    @Override
    public NotificationChannelType channelType() {
        return NotificationChannelType.EMAIL;
    }

    @Override
    public boolean supports(final EmailNotification payload) {
        return StringUtils.hasText(payload.getTo())
                && StringUtils.hasText(payload.getBody())
                && StringUtils.hasText(payload.getSubject());
    }

    @Override
    public void send(final EmailNotification payload) {
        if (log.isTraceEnabled()) {
            log.trace("Sending email to=[{}]", payload.getTo());
        }
        emailService.sendMail(payload.getTo(), payload.getSubject(), payload.getBody());
    }
}
