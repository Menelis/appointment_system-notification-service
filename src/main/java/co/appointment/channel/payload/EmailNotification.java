package co.appointment.channel.payload;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.SuperBuilder;

@EqualsAndHashCode(callSuper = true)
@Data
@SuperBuilder
public class EmailNotification extends NotificationBase {
    private String subject;
}
