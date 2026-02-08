package com.messaging.notifications.model;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutable result of a notification send or validation step.
 * <p>
 * The normal flow uses this type instead of exceptions: success, validation errors,
 * and send errors are all represented as a {@link ResultStatus} and optional message/code.
 * Exceptions are reserved for unrecoverable or configuration errors.
 * <p>
 * Validation errors ({@link ResultStatus#VALIDATION_ERROR}) can carry per-field detail
 * via {@link #getValidationErrors()}. Send errors ({@link ResultStatus#SEND_ERROR})
 * indicate that validation passed but the provider failed.
 */
public final class NotificationResult {

    private final ResultStatus status;
    private final String message;
    private final String errorCode;
    private final String externalId;
    private final List<String> validationErrors;

    private NotificationResult(ResultStatus status, String message, String errorCode, String externalId, List<String> validationErrors) {
        this.status = Objects.requireNonNull(status, "status");
        this.message = message;
        this.errorCode = errorCode;
        this.externalId = externalId;
        this.validationErrors = validationErrors == null || validationErrors.isEmpty()
                ? Collections.emptyList()
                : List.copyOf(validationErrors);
    }

    public static NotificationResult success() {
        return new NotificationResult(ResultStatus.SUCCESS, null, null, null, null);
    }

    public static NotificationResult success(String externalId) {
        return new NotificationResult(ResultStatus.SUCCESS, null, null, externalId, null);
    }

    public static NotificationResult validationError(String message) {
        return new NotificationResult(ResultStatus.VALIDATION_ERROR, message, null, null, null);
    }

    public static NotificationResult validationError(String message, String errorCode) {
        return new NotificationResult(ResultStatus.VALIDATION_ERROR, message, errorCode, null, null);
    }

    /**
     * Validation error with per-field or multiple error messages.
     * The message is set to the joined errors; {@link #getValidationErrors()} returns the full list.
     */
    public static NotificationResult validationError(List<String> errors) {
        Objects.requireNonNull(errors, "errors");
        if (errors.isEmpty()) {
            return new NotificationResult(ResultStatus.VALIDATION_ERROR, null, null, null, Collections.emptyList());
        }
        String message = String.join("; ", errors);
        return new NotificationResult(ResultStatus.VALIDATION_ERROR, message, null, null, List.copyOf(errors));
    }

    public static NotificationResult sendError(String message) {
        return new NotificationResult(ResultStatus.SEND_ERROR, message, null, null, null);
    }

    public static NotificationResult sendError(String message, String errorCode) {
        return new NotificationResult(ResultStatus.SEND_ERROR, message, errorCode, null, null);
    }

    public ResultStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getExternalId() {
        return externalId;
    }

    /**
     * Per-field or multiple validation error messages. Non-empty only when {@link #getStatus()} is {@link ResultStatus#VALIDATION_ERROR}.
     */
    public List<String> getValidationErrors() {
        return validationErrors;
    }

    public boolean isSuccess() {
        return status == ResultStatus.SUCCESS;
    }
}
