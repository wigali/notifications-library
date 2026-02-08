package com.messaging.notifications.internal.channel.sms;

import com.messaging.notifications.model.NotificationResult;
import com.messaging.notifications.model.SmsRequest;

/**
 * Internal contract for SMS sending. Implementations are simulated (no real HTTP).
 */
interface SmsProvider {

    NotificationResult send(SmsRequest request);
}
