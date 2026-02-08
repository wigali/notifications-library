package com.messaging.notifications.internal.channel.push;

import com.messaging.notifications.model.NotificationResult;
import com.messaging.notifications.model.PushRequest;

/**
 * Internal contract for push notification sending. Implementations are simulated (no real HTTP).
 */
interface PushProvider {

    NotificationResult send(PushRequest request);
}
