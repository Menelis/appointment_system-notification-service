package co.appointment.channel.payload;

import lombok.Data;
import lombok.SuperBuilder;

@Data
@SuperBuilder
public abstract class NotificationBase {
    private String to;
    private String body;
    private String xCorrelationId;
}
