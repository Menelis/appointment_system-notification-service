package co.appointment.service;

import co.appointment.config.AppConfigProperties;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@Slf4j
public class EmailService {

    private final JavaMailSender javaMailSender;
    private final AppConfigProperties.MailSettings mailSettings;

    public EmailService(final JavaMailSender mailSender, final AppConfigProperties appConfigProperties) {
        this.javaMailSender = mailSender;
        this.mailSettings = appConfigProperties.getMail();
    }

    public void sendMail(final String toEmailAddress, final String subject, final String body) {
        try {
            MimeMessage mimeMessage = getMimeMessage(toEmailAddress, subject, body);
            javaMailSender.send(mimeMessage);
        } catch (MessagingException exception) {
            log.error(exception.getMessage(), exception);
        }
    }

    private MimeMessage getMimeMessage(final String toEmailAddress, final String subject, final String body)
            throws MessagingException {
        if (!StringUtils.hasText(mailSettings.getFromAddress())) {
            throw new IllegalArgumentException("From email address cannot be null or empty or blank");
        }
        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setFrom(mailSettings.getFromAddress());
        helper.setTo(toEmailAddress);
        helper.setSubject(subject);
        helper.setText(body, true);
        return message;
    }
}
