package com.messaging.notifications.internal.channel.email;

import com.messaging.notifications.model.EmailRequest;
import com.messaging.notifications.model.NotificationResult;

/**
 * Internal contract for email sending. Implementations are simulated (no real HTTP).
 */
interface EmailProvider {

    NotificationResult send(EmailRequest request);
}
