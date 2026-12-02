package co.appointment.channel;

import co.appointment.channel.enums.NotificationChannelType;
import co.appointment.channel.payload.NotificationBase;

public interface NotificationChannel<T extends NotificationBase> {

    NotificationChannelType channelType();

    boolean supports(T payload);

    void send(T payload);
}
