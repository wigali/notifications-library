package com.messaging.notifications.api;

/**
 * Configuration for the SMS channel (e.g. Twilio-style provider).
 */
public final class SmsChannelConfig {

    private final String accountSid;
    private final String authToken;
    private final boolean simulateSendFailure;

    private SmsChannelConfig(String accountSid, String authToken, boolean simulateSendFailure) {
        this.accountSid = accountSid;
        this.authToken = authToken;
        this.simulateSendFailure = simulateSendFailure;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getAccountSid() {
        return accountSid;
    }

    public String getAuthToken() {
        return authToken;
    }

    public boolean isSimulateSendFailure() {
        return simulateSendFailure;
    }

    public static final class Builder {
        private String accountSid;
        private String authToken;
        private boolean simulateSendFailure;

        private Builder() {
        }

        public Builder accountSid(String accountSid) {
            this.accountSid = accountSid;
            return this;
        }

        public Builder authToken(String authToken) {
            this.authToken = authToken;
            return this;
        }

        public Builder simulateSendFailure(boolean simulateSendFailure) {
            this.simulateSendFailure = simulateSendFailure;
            return this;
        }

        public SmsChannelConfig build() {
            return new SmsChannelConfig(accountSid, authToken, simulateSendFailure);
        }
    }
}
