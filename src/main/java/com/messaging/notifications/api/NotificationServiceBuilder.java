package com.messaging.notifications.api;

import com.messaging.notifications.channel.NotificationChannel;
import com.messaging.notifications.internal.DefaultNotificationService;
import com.messaging.notifications.internal.channel.email.EmailChannelFactory;
import com.messaging.notifications.internal.channel.push.PushChannelFactory;
import com.messaging.notifications.internal.channel.sms.SmsChannelFactory;
import com.messaging.notifications.internal.validation.EmailValidator;
import com.messaging.notifications.internal.validation.PushValidator;
import com.messaging.notifications.internal.validation.SmsValidator;
import com.messaging.notifications.model.EmailRequest;
import com.messaging.notifications.model.PushRequest;
import com.messaging.notifications.model.SmsRequest;
import com.messaging.notifications.validation.Validator;

import java.util.concurrent.Executor;

/**
 * Fluent builder for configuring and creating a {@link NotificationService}.
 * All configuration is done in code; no external config files.
 * <p>
 * Example:
 * <pre>
 * NotificationService service = NotificationServiceBuilder.create()
 *     .emailChannel(EmailChannelConfig.builder().apiKey("key").build())
 *     .smsChannel(SmsChannelConfig.builder().accountSid("sid").authToken("token").build())
 *     .pushChannel(PushChannelConfig.builder().serverKey("key").build())
 *     .build();
 * </pre>
 */
public final class NotificationServiceBuilder {

    private EmailChannelConfig emailChannelConfig;
    private SmsChannelConfig smsChannelConfig;
    private PushChannelConfig pushChannelConfig;
    private Executor asyncExecutor;

    private NotificationServiceBuilder() {
    }

    /**
     * Starts a new builder. Prefer this over constructors.
     *
     * @return a new builder instance
     */
    public static NotificationServiceBuilder create() {
        return new NotificationServiceBuilder();
    }

    /**
     * Registers the Email channel with the given provider configuration.
     *
     * @param config email channel configuration (e.g. API key, simulation options)
     * @return this builder for chaining
     */
    public NotificationServiceBuilder emailChannel(EmailChannelConfig config) {
        this.emailChannelConfig = config;
        return this;
    }

    /**
     * Registers the SMS channel with the given provider configuration.
     *
     * @param config SMS channel configuration (e.g. account SID, auth token)
     * @return this builder for chaining
     */
    public NotificationServiceBuilder smsChannel(SmsChannelConfig config) {
        this.smsChannelConfig = config;
        return this;
    }

    /**
     * Registers the Push channel with the given provider configuration.
     *
     * @param config Push channel configuration (e.g. server key)
     * @return this builder for chaining
     */
    public NotificationServiceBuilder pushChannel(PushChannelConfig config) {
        this.pushChannelConfig = config;
        return this;
    }

    /**
     * Optional executor for async sends ({@code *Async} methods). If not set, the default
     * fork-join pool is used. This is not a scheduler or queue; it only defines which thread runs the sync send.
     *
     * @param executor executor for async operations; may be null to use default
     * @return this builder for chaining
     */
    public NotificationServiceBuilder executor(Executor executor) {
        this.asyncExecutor = executor;
        return this;
    }

    /**
     * Builds the notification service with the configured channels.
     * At least one channel (email, SMS, or push) must be configured.
     *
     * @return the configured NotificationService
     * @throws IllegalStateException if no channel is configured
     */
    public NotificationService build() {
        if (emailChannelConfig == null && smsChannelConfig == null && pushChannelConfig == null) {
            throw new IllegalStateException("At least one channel must be configured (emailChannel, smsChannel, or pushChannel)");
        }
        Validator<EmailRequest> emailValidator = emailChannelConfig != null ? new EmailValidator() : null;
        NotificationChannel emailChannel = emailChannelConfig != null ? EmailChannelFactory.create(emailChannelConfig) : null;
        Validator<SmsRequest> smsValidator = smsChannelConfig != null ? new SmsValidator() : null;
        NotificationChannel smsChannel = smsChannelConfig != null ? SmsChannelFactory.create(smsChannelConfig) : null;
        Validator<PushRequest> pushValidator = pushChannelConfig != null ? new PushValidator() : null;
        NotificationChannel pushChannel = pushChannelConfig != null ? PushChannelFactory.create(pushChannelConfig) : null;
        return new DefaultNotificationService(emailValidator, emailChannel, smsValidator, smsChannel, pushValidator, pushChannel, asyncExecutor);
    }
}
