package com.messaging.notifications.validation;

/**
 * Contract for validating a notification request before it is sent.
 * Validators are separate from channels; channels do not validate and assume validated input.
 * Validation errors are reflected in {@link com.messaging.notifications.model.NotificationResult}
 * with {@link com.messaging.notifications.model.ResultStatus#VALIDATION_ERROR} by the service.
 */
public interface Validator<T> {

    /**
     * Validates the request.
     *
     * @param request the request to validate (e.g. {@link com.messaging.notifications.model.EmailRequest})
     * @return validation result with errors if invalid; never null
     */
    ValidationResult validate(T request);
}
