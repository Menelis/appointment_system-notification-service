package co.appointment.service;

import static co.appointment.service.AppointmentService.MAIL_NOTIFICATION_FAILED_EVENT_TYPE;
import static co.appointment.shared.constant.EmailConstants.PASSWORD_RESET_SUBJECT;
import static co.appointment.shared.constant.EmailConstants.VERIFY_EMAIL_SUBJECT;
import static co.appointment.shared.constant.SharedConstants.APPOINTMENT_SYSTEM_EMAIL_FOOTER;
import static co.appointment.shared.util.KafkaUtils.sendDLTEvent;

import co.appointment.channel.NotificationDispatcher;
import co.appointment.channel.payload.EmailNotification;
import co.appointment.config.AppConfigProperties;
import co.appointment.kafka.KafkaProducerService;
import co.appointment.service.grpc.client.GrpcAuthService;
import co.appointment.shared.event.AuthEvent;
import co.appointment.shared.event.DomainEvent;
import co.appointment.shared.record.UserSummary;
import co.appointment.shared.record.VerificationTokenSummary;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthNotificationService {

    private final JsonMapper jsonMapper;
    private final GrpcAuthService grpcAuthService;
    private final NotificationDispatcher notificationDispatcher;
    private final AppConfigProperties configProperties;
    private final KafkaProducerService kafkaProducerService;

    public void handlePasswordReset(final ConsumerRecord<String, byte[]> record, final String xCorrelationId) {
        AuthEvent authEvent = jsonMapper.readValue(record.value(), AuthEvent.class);

        if (log.isTraceEnabled()) {
            log.trace("Auth Event=[{}] with correlationId=[{}]", authEvent, xCorrelationId);
        }
        UserSummary userSummary = getUserSummary(authEvent);
        VerificationTokenSummary verificationTokenSummary = getVerificationTokenSummary(authEvent);

        String messageBody = getPasswordResetEmailBody(userSummary, verificationTokenSummary);
        if (log.isTraceEnabled()) {
            log.trace("Password Reset Email=[{}]", messageBody);
        }
        sendMailNotification(userSummary.email(), PASSWORD_RESET_SUBJECT, messageBody, record, authEvent);
    }

    private <T extends DomainEvent> void sendMailNotification(
            final String toEmailAddress,
            final String subject,
            final String messageBody,
            final ConsumerRecord<String, byte[]> record,
            final T event) {
        try {
            notificationDispatcher.sendEmail(EmailNotification.builder()
                    .to(toEmailAddress)
                    .subject(subject)
                    .body(messageBody)
                    .build());
        } catch (Exception exception) {
            log.error(exception.getMessage(), exception);
            sendDLTEvent(
                    event,
                    configProperties.getKafka().getTopic().getIncoming().getDltTopic(),
                    kafkaProducerService,
                    MAIL_NOTIFICATION_FAILED_EVENT_TYPE,
                    exception,
                    record);
        }
    }

    String getPasswordResetEmailBody(
            final UserSummary userSummary, final VerificationTokenSummary verificationTokenSummary) {
        String passwordResetEmailTemplate =
                configProperties.getMessageTemplate().getResetPasswordTemplate();
        String forgotPasswordLink = "%s/account/reset-password?email=%s&token=%s"
                .formatted(configProperties.getAppUrl(), userSummary.email(), verificationTokenSummary.token());
        return passwordResetEmailTemplate.formatted(
                userSummary.fullName(), forgotPasswordLink, APPOINTMENT_SYSTEM_EMAIL_FOOTER);
    }

    UserSummary getUserSummary(final AuthEvent authEvent) {
        UserSummary userSummary = grpcAuthService.getUserByEmail(authEvent.getEmail());
        if (log.isTraceEnabled()) {
            log.trace("Auth Server User Summary=[{}]", userSummary);
        }
        return userSummary;
    }

    VerificationTokenSummary getVerificationTokenSummary(final AuthEvent authEvent) {
        VerificationTokenSummary verificationTokenSummary =
                grpcAuthService.getVerificationTokenByEmail(authEvent.getEmail(), authEvent.getTokenType());
        if (log.isTraceEnabled()) {
            log.trace("Auth Server Verification Token Summary=[{}]", verificationTokenSummary);
        }
        return verificationTokenSummary;
    }

    public void handleVerifyEmail(final ConsumerRecord<String, byte[]> record, final String xCorrelationId) {
        AuthEvent authEvent = jsonMapper.readValue(record.value(), AuthEvent.class);

        if (log.isTraceEnabled()) {
            log.trace("Auth Event=[{}] with correlationId=[{}]", authEvent, xCorrelationId);
        }
        UserSummary userSummary = getUserSummary(authEvent);
        VerificationTokenSummary verificationTokenSummary = getVerificationTokenSummary(authEvent);

        String messageBody = getEmailVerificationEmailBody(userSummary, verificationTokenSummary);
        if (log.isTraceEnabled()) {
            log.trace("Email Body=[{}]", messageBody);
        }
        sendMailNotification(userSummary.email(), VERIFY_EMAIL_SUBJECT, messageBody, record, authEvent);
    }

    String getEmailVerificationEmailBody(
            final UserSummary userSummary, final VerificationTokenSummary verificationTokenSummary) {

        String passwordResetEmailTemplate =
                configProperties.getMessageTemplate().getVerifyTemplate();
        String registrationEmailVerificationLink = "%s/account/confirm-email?email=%s&token=%s"
                .formatted(configProperties.getAppUrl(), userSummary.email(), verificationTokenSummary.token());

        return passwordResetEmailTemplate.formatted(
                userSummary.fullName(), registrationEmailVerificationLink, APPOINTMENT_SYSTEM_EMAIL_FOOTER);
    }
}
