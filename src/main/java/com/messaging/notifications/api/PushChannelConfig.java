package com.messaging.notifications.api;

/**
 * Configuration for the Push channel (e.g. FCM-style provider).
 */
public final class PushChannelConfig {

    private final String serverKey;
    private final boolean simulateSendFailure;

    private PushChannelConfig(String serverKey, boolean simulateSendFailure) {
        this.serverKey = serverKey;
        this.simulateSendFailure = simulateSendFailure;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getServerKey() {
        return serverKey;
    }

    public boolean isSimulateSendFailure() {
        return simulateSendFailure;
    }

    public static final class Builder {
        private String serverKey;
        private boolean simulateSendFailure;

        private Builder() {
        }

        public Builder serverKey(String serverKey) {
            this.serverKey = serverKey;
            return this;
        }

        public Builder simulateSendFailure(boolean simulateSendFailure) {
            this.simulateSendFailure = simulateSendFailure;
            return this;
        }

        public PushChannelConfig build() {
            return new PushChannelConfig(serverKey, simulateSendFailure);
        }
    }
}
