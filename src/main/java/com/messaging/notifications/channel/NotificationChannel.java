package com.messaging.notifications.channel;

import com.messaging.notifications.model.NotificationRequest;
import com.messaging.notifications.model.NotificationResult;

/**
 * Common contract for all notification channels (Email, SMS, Push).
 * Implementations are internal; clients use {@link com.messaging.notifications.api.NotificationService}.
 * <p>
 * Channels assume they receive already-validated requests. Implementations must not perform
 * validation; validation is the responsibility of the service and validators. Channels only send.
 */
public interface NotificationChannel {

    /**
     * Sends the notification request. Callers (the service) validate the request before invoking this method.
     * Implementations must not validate; they assume valid input.
     *
     * @param request the channel-specific request (e.g. {@link com.messaging.notifications.model.EmailRequest})
     * @return result of the send attempt (success or send error); never null
     */
    NotificationResult send(NotificationRequest request);
}
