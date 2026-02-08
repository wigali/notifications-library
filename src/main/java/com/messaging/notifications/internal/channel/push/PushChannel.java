package com.messaging.notifications.internal.channel.push;

import com.messaging.notifications.channel.NotificationChannel;
import com.messaging.notifications.model.NotificationRequest;
import com.messaging.notifications.model.NotificationResult;
import com.messaging.notifications.model.PushRequest;

/**
 * Push channel implementation. Delegates to a {@link PushProvider}; assumes validated input.
 */
final class PushChannel implements NotificationChannel {

    private final PushProvider provider;

    PushChannel(PushProvider provider) {
        this.provider = provider;
    }

    @Override
    public NotificationResult send(NotificationRequest request) {
        if (!(request instanceof PushRequest pushRequest)) {
            return NotificationResult.sendError("Expected PushRequest", "INVALID_REQUEST_TYPE");
        }
        return provider.send(pushRequest);
    }
}
