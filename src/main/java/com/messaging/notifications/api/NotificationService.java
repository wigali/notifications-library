package com.messaging.notifications.api;

import com.messaging.notifications.model.EmailRequest;
import com.messaging.notifications.model.NotificationResult;
import com.messaging.notifications.model.PushRequest;
import com.messaging.notifications.model.SmsRequest;

import java.util.concurrent.CompletableFuture;

/**
 * Main facade for sending notifications. Clients use this interface only;
 * channels and providers are configured via {@link NotificationServiceBuilder}.
 * <p>
 * This service always validates the request before sending. Channels are never
 * asked to validate; they assume validated input. The returned {@link com.messaging.notifications.model.NotificationResult}
 * distinguishes {@link com.messaging.notifications.model.ResultStatus#VALIDATION_ERROR} (invalid data)
 * from {@link com.messaging.notifications.model.ResultStatus#SEND_ERROR} (provider failure).
 * The normal flow does not rely on exceptions; only result status and optional message/code.
 * <p>
 * <strong>Asynchronous API:</strong> The {@code *Async} methods are thin wrappers over the synchronous
 * send: they run the same validation-and-send flow in another thread and return a {@link CompletableFuture}.
 * There are no queues, schedulers, or retries; the async API is solely a wrapper over the sync API.
 */
public interface NotificationService {

    /**
     * Validates and sends an email notification. Validation is performed before send;
     * on validation failure a result with {@link com.messaging.notifications.model.ResultStatus#VALIDATION_ERROR} is returned.
     *
     * @param request email request (to, subject, body, optional from/cc/bcc)
     * @return result indicating success, validation error, or send error; never null
     */
    NotificationResult sendEmail(EmailRequest request);

    /**
     * Validates and sends an SMS notification. Validation is performed before send.
     *
     * @param request SMS request (to, body)
     * @return result indicating success, validation error, or send error; never null
     */
    NotificationResult sendSms(SmsRequest request);

    /**
     * Validates and sends a push notification. Validation is performed before send.
     *
     * @param request push request (deviceToken, title, body, optional data)
     * @return result indicating success, validation error, or send error; never null
     */
    NotificationResult sendPush(PushRequest request);

    /**
     * Asynchronous send for email. Runs {@link #sendEmail(EmailRequest)} in another thread; no queues or retries.
     *
     * @param request email request
     * @return future with the notification result
     */
    CompletableFuture<NotificationResult> sendEmailAsync(EmailRequest request);

    /**
     * Asynchronous send for SMS. Runs {@link #sendSms(SmsRequest)} in another thread; no queues or retries.
     *
     * @param request SMS request
     * @return future with the notification result
     */
    CompletableFuture<NotificationResult> sendSmsAsync(SmsRequest request);

    /**
     * Asynchronous send for push. Runs {@link #sendPush(PushRequest)} in another thread; no queues or retries.
     *
     * @param request push request
     * @return future with the notification result
     */
    CompletableFuture<NotificationResult> sendPushAsync(PushRequest request);
}
