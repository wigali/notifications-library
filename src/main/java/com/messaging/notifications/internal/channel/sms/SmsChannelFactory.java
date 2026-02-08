package com.messaging.notifications.internal.channel.sms;

import com.messaging.notifications.api.SmsChannelConfig;
import com.messaging.notifications.channel.NotificationChannel;

/**
 * Factory for the SMS channel. Used by {@link com.messaging.notifications.api.NotificationServiceBuilder}.
 */
public final class SmsChannelFactory {

    private SmsChannelFactory() {
    }

    public static NotificationChannel create(SmsChannelConfig config) {
        SmsProvider provider = new TwilioProvider(config != null ? config : SmsChannelConfig.builder().build());
        return new SmsChannel(provider);
    }
}
