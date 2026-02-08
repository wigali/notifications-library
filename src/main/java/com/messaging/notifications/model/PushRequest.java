package com.messaging.notifications.model;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

/**
 * Request to send a notification via the Push channel.
 */
public final class PushRequest implements NotificationRequest {

    private final String deviceToken;
    private final String title;
    private final String body;
    private final Map<String, String> data;

    private PushRequest(String deviceToken, String title, String body, Map<String, String> data) {
        this.deviceToken = Objects.requireNonNull(deviceToken, "deviceToken");
        this.title = Objects.requireNonNull(title, "title");
        this.body = Objects.requireNonNull(body, "body");
        this.data = data == null ? Collections.emptyMap() : Map.copyOf(data);
    }

    public static Builder builder(String deviceToken, String title, String body) {
        return new Builder(deviceToken, title, body);
    }

    public String getDeviceToken() {
        return deviceToken;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public Map<String, String> getData() {
        return data;
    }

    public static final class Builder {
        private final String deviceToken;
        private final String title;
        private final String body;
        private Map<String, String> data;

        private Builder(String deviceToken, String title, String body) {
            this.deviceToken = deviceToken;
            this.title = title;
            this.body = body;
        }

        public Builder data(Map<String, String> data) {
            this.data = data == null ? null : Map.copyOf(data);
            return this;
        }

        public PushRequest build() {
            return new PushRequest(deviceToken, title, body, data);
        }
    }
}
