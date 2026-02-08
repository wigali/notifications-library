package com.messaging.notifications.model;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

/**
 * Domain object representing the message to be sent: content, recipient, and optional metadata.
 * Channel-specific requests ({@link EmailRequest}, {@link SmsRequest}, {@link PushRequest})
 * are the API input; this type can represent a normalized view for internal use or logging.
 */
public final class Notification {

    private final String id;
    private final String content;
    private final String recipient;
    private final Map<String, String> metadata;

    private Notification(String id, String content, String recipient, Map<String, String> metadata) {
        this.id = id;
        this.content = Objects.requireNonNull(content, "content");
        this.recipient = Objects.requireNonNull(recipient, "recipient");
        this.metadata = metadata == null ? Collections.emptyMap() : Map.copyOf(metadata);
    }

    public static Builder builder(String content, String recipient) {
        return new Builder(content, recipient);
    }

    public String getId() {
        return id;
    }

    public String getContent() {
        return content;
    }

    public String getRecipient() {
        return recipient;
    }

    public Map<String, String> getMetadata() {
        return metadata;
    }

    public static final class Builder {
        private final String content;
        private final String recipient;
        private String id;
        private Map<String, String> metadata;

        private Builder(String content, String recipient) {
            this.content = content;
            this.recipient = recipient;
        }

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder metadata(Map<String, String> metadata) {
            this.metadata = metadata == null ? null : Map.copyOf(metadata);
            return this;
        }

        public Notification build() {
            return new Notification(id, content, recipient, metadata);
        }
    }
}
