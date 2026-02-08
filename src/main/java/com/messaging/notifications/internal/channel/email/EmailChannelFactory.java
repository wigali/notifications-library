package com.messaging.notifications.internal.channel.email;

import com.messaging.notifications.api.EmailChannelConfig;
import com.messaging.notifications.channel.NotificationChannel;

/**
 * Factory for the email channel. Used by {@link com.messaging.notifications.api.NotificationServiceBuilder}.
 */
public final class EmailChannelFactory {

    private EmailChannelFactory() {
    }

    public static NotificationChannel create(EmailChannelConfig config) {
        EmailProvider provider = new SendGridProvider(config != null ? config : EmailChannelConfig.builder().build());
        return new EmailChannel(provider);
    }
}
