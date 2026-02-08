package com.messaging.notifications.model;

import java.util.Objects;

/**
 * Request to send a notification via the SMS channel.
 */
public final class SmsRequest implements NotificationRequest {

    private final String to;
    private final String body;

    public SmsRequest(String to, String body) {
        this.to = Objects.requireNonNull(to, "to");
        this.body = Objects.requireNonNull(body, "body");
    }

    public String getTo() {
        return to;
    }

    public String getBody() {
        return body;
    }
}
