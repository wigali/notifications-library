package com.messaging.notifications.model;

/**
 * Status of a notification send or validation attempt.
 * <p>
 * Used by {@link NotificationResult}; the normal flow distinguishes these outcomes
 * without relying on exceptions.
 */
public enum ResultStatus {
    /** Notification was sent successfully (by the provider). */
    SUCCESS,

    /** Request failed validation before sending. Invalid data; see {@link NotificationResult#getValidationErrors()}. */
    VALIDATION_ERROR,

    /** Validation passed but the provider failed to send. */
    SEND_ERROR
}
