package com.messaging.notifications.internal.channel.email;

import com.messaging.notifications.channel.NotificationChannel;
import com.messaging.notifications.model.EmailRequest;
import com.messaging.notifications.model.NotificationRequest;
import com.messaging.notifications.model.NotificationResult;

/**
 * Email channel implementation. Delegates to an {@link EmailProvider}; assumes validated input.
 */
final class EmailChannel implements NotificationChannel {

    private final EmailProvider provider;

    EmailChannel(EmailProvider provider) {
        this.provider = provider;
    }

    @Override
    public NotificationResult send(NotificationRequest request) {
        if (!(request instanceof EmailRequest emailRequest)) {
            return NotificationResult.sendError("Expected EmailRequest", "INVALID_REQUEST_TYPE");
        }
        return provider.send(emailRequest);
    }
}
