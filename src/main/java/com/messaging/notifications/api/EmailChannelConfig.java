package com.messaging.notifications.api;

/**
 * Configuration for the Email channel (e.g. SendGrid-style provider).
 * Credentials are held in code as configuration objects, not hardcoded in libraries.
 */
public final class EmailChannelConfig {

    private final String apiKey;
    private final boolean simulateSendFailure;

    private EmailChannelConfig(String apiKey, boolean simulateSendFailure) {
        this.apiKey = apiKey;
        this.simulateSendFailure = simulateSendFailure;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getApiKey() {
        return apiKey;
    }

    public boolean isSimulateSendFailure() {
        return simulateSendFailure;
    }

    public static final class Builder {
        private String apiKey;
        private boolean simulateSendFailure;

        private Builder() {
        }

        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        /**
         * When true, the simulated provider will return a send error (for testing).
         */
        public Builder simulateSendFailure(boolean simulateSendFailure) {
            this.simulateSendFailure = simulateSendFailure;
            return this;
        }

        public EmailChannelConfig build() {
            return new EmailChannelConfig(apiKey, simulateSendFailure);
        }
    }
}
