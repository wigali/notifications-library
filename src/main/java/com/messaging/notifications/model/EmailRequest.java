package com.messaging.notifications.model;

import java.util.Objects;

/**
 * Request to send a notification via the Email channel.
 */
public final class EmailRequest implements NotificationRequest {

    private final String to;
    private final String subject;
    private final String body;
    private final String from;
    private final String cc;
    private final String bcc;

    private EmailRequest(String to, String subject, String body, String from, String cc, String bcc) {
        this.to = Objects.requireNonNull(to, "to");
        this.subject = Objects.requireNonNull(subject, "subject");
        this.body = Objects.requireNonNull(body, "body");
        this.from = from;
        this.cc = cc;
        this.bcc = bcc;
    }

    public static Builder builder(String to, String subject, String body) {
        return new Builder(to, subject, body);
    }

    public String getTo() {
        return to;
    }

    public String getSubject() {
        return subject;
    }

    public String getBody() {
        return body;
    }

    public String getFrom() {
        return from;
    }

    public String getCc() {
        return cc;
    }

    public String getBcc() {
        return bcc;
    }

    public static final class Builder {
        private final String to;
        private final String subject;
        private final String body;
        private String from;
        private String cc;
        private String bcc;

        private Builder(String to, String subject, String body) {
            this.to = to;
            this.subject = subject;
            this.body = body;
        }

        public Builder from(String from) {
            this.from = from;
            return this;
        }

        public Builder cc(String cc) {
            this.cc = cc;
            return this;
        }

        public Builder bcc(String bcc) {
            this.bcc = bcc;
            return this;
        }

        public EmailRequest build() {
            return new EmailRequest(to, subject, body, from, cc, bcc);
        }
    }
}
