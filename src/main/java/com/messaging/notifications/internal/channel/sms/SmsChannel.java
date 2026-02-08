package com.messaging.notifications.internal.channel.sms;

import com.messaging.notifications.channel.NotificationChannel;
import com.messaging.notifications.model.NotificationRequest;
import com.messaging.notifications.model.NotificationResult;
import com.messaging.notifications.model.SmsRequest;

/**
 * SMS channel implementation. Delegates to an {@link SmsProvider}; assumes validated input.
 */
final class SmsChannel implements NotificationChannel {

    private final SmsProvider provider;

    SmsChannel(SmsProvider provider) {
        this.provider = provider;
    }

    @Override
    public NotificationResult send(NotificationRequest request) {
        if (!(request instanceof SmsRequest smsRequest)) {
            return NotificationResult.sendError("Expected SmsRequest", "INVALID_REQUEST_TYPE");
        }
        return provider.send(smsRequest);
    }
}
