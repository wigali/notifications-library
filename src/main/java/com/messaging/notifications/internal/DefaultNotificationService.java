package com.messaging.notifications.internal;

import com.messaging.notifications.api.NotificationService;
import com.messaging.notifications.channel.NotificationChannel;
import com.messaging.notifications.model.EmailRequest;
import com.messaging.notifications.model.NotificationResult;
import com.messaging.notifications.model.PushRequest;
import com.messaging.notifications.model.SmsRequest;
import com.messaging.notifications.validation.ValidationResult;
import com.messaging.notifications.validation.Validator;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Default implementation of {@link NotificationService}. Internal use only.
 * <p>
 * Async methods are wrappers: {@code supplyAsync(() -> sendXxx(request))} with an optional executor.
 * No queues, schedulers, or retries.
 */
public final class DefaultNotificationService implements NotificationService {

    private static final String CHANNEL_NOT_CONFIGURED = "Channel not configured";

    private final Validator<EmailRequest> emailValidator;
    private final NotificationChannel emailChannel;
    private final Validator<SmsRequest> smsValidator;
    private final NotificationChannel smsChannel;
    private final Validator<PushRequest> pushValidator;
    private final NotificationChannel pushChannel;
    private final Executor asyncExecutor;

    public DefaultNotificationService(
            Validator<EmailRequest> emailValidator,
            NotificationChannel emailChannel,
            Validator<SmsRequest> smsValidator,
            NotificationChannel smsChannel,
            Validator<PushRequest> pushValidator,
            NotificationChannel pushChannel) {
        this(emailValidator, emailChannel, smsValidator, smsChannel, pushValidator, pushChannel, null);
    }

    public DefaultNotificationService(
            Validator<EmailRequest> emailValidator,
            NotificationChannel emailChannel,
            Validator<SmsRequest> smsValidator,
            NotificationChannel smsChannel,
            Validator<PushRequest> pushValidator,
            NotificationChannel pushChannel,
            Executor asyncExecutor) {
        this.emailValidator = emailValidator;
        this.emailChannel = emailChannel;
        this.smsValidator = smsValidator;
        this.smsChannel = smsChannel;
        this.pushValidator = pushValidator;
        this.pushChannel = pushChannel;
        this.asyncExecutor = asyncExecutor;
    }

    @Override
    public NotificationResult sendEmail(EmailRequest request) {
        if (emailChannel == null) {
            return NotificationResult.sendError(CHANNEL_NOT_CONFIGURED, "EMAIL_NOT_CONFIGURED");
        }
        ValidationResult validation = emailValidator.validate(request);
        if (!validation.isValid()) {
            return NotificationResult.validationError(validation.getErrors());
        }
        return emailChannel.send(request);
    }

    @Override
    public NotificationResult sendSms(SmsRequest request) {
        if (smsChannel == null) {
            return NotificationResult.sendError(CHANNEL_NOT_CONFIGURED, "SMS_NOT_CONFIGURED");
        }
        ValidationResult validation = smsValidator.validate(request);
        if (!validation.isValid()) {
            return NotificationResult.validationError(validation.getErrors());
        }
        return smsChannel.send(request);
    }

    @Override
    public NotificationResult sendPush(PushRequest request) {
        if (pushChannel == null) {
            return NotificationResult.sendError(CHANNEL_NOT_CONFIGURED, "PUSH_NOT_CONFIGURED");
        }
        ValidationResult validation = pushValidator.validate(request);
        if (!validation.isValid()) {
            return NotificationResult.validationError(validation.getErrors());
        }
        return pushChannel.send(request);
    }

    @Override
    public CompletableFuture<NotificationResult> sendEmailAsync(EmailRequest request) {
        return supplyAsync(() -> sendEmail(request));
    }

    @Override
    public CompletableFuture<NotificationResult> sendSmsAsync(SmsRequest request) {
        return supplyAsync(() -> sendSms(request));
    }

    @Override
    public CompletableFuture<NotificationResult> sendPushAsync(PushRequest request) {
        return supplyAsync(() -> sendPush(request));
    }

    private CompletableFuture<NotificationResult> supplyAsync(java.util.function.Supplier<NotificationResult> supplier) {
        java.util.function.Supplier<NotificationResult> safeSupplier = () -> {
            try {
                return supplier.get();
            } catch (Exception e) {
                // Async boundary; future completes with result only, never exceptionally.
                return NotificationResult.sendError("Unexpected error during async send", errorCodeFrom(e));
            }
        };
        return asyncExecutor != null
                ? CompletableFuture.supplyAsync(safeSupplier, asyncExecutor)
                : CompletableFuture.supplyAsync(safeSupplier);
    }

    private static String errorCodeFrom(Exception e) {
        return e.getClass().getSimpleName().replaceAll("\\W", "_").toUpperCase();
    }
}
