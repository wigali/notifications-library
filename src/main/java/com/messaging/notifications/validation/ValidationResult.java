package com.messaging.notifications.validation;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Result of validating a notification request before it is sent.
 * Valid requests have no errors; invalid requests expose a list of error messages
 * (e.g. per-field detail). Used by validators only; channels do not validate.
 * Validation failures are reflected as {@link com.messaging.notifications.model.ResultStatus#VALIDATION_ERROR}
 * in {@link com.messaging.notifications.model.NotificationResult} by the service.
 */
public final class ValidationResult {

    private final boolean valid;
    private final List<String> errors;

    private ValidationResult(boolean valid, List<String> errors) {
        this.valid = valid;
        this.errors = errors == null ? Collections.emptyList() : List.copyOf(errors);
    }

    public static ValidationResult valid() {
        return new ValidationResult(true, Collections.emptyList());
    }

    public static ValidationResult invalid(List<String> errors) {
        Objects.requireNonNull(errors, "errors");
        return new ValidationResult(false, List.copyOf(errors));
    }

    public static ValidationResult invalid(String singleError) {
        return new ValidationResult(false, List.of(singleError));
    }

    public boolean isValid() {
        return valid;
    }

    public List<String> getErrors() {
        return errors;
    }
}
