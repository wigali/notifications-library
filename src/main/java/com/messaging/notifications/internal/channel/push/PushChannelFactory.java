package com.messaging.notifications.internal.channel.push;

import com.messaging.notifications.api.PushChannelConfig;
import com.messaging.notifications.channel.NotificationChannel;

/**
 * Factory for the Push channel. Used by {@link com.messaging.notifications.api.NotificationServiceBuilder}.
 */
public final class PushChannelFactory {

    private PushChannelFactory() {
    }

    public static NotificationChannel create(PushChannelConfig config) {
        PushProvider provider = new FcmProvider(config != null ? config : PushChannelConfig.builder().build());
        return new PushChannel(provider);
    }
}
