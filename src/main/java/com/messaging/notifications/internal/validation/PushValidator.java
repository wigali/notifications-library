package com.messaging.notifications.internal.validation;

import com.messaging.notifications.model.PushRequest;
import com.messaging.notifications.validation.ValidationResult;
import com.messaging.notifications.validation.Validator;

import java.util.ArrayList;
import java.util.List;

/**
 * Validates push requests: non-empty deviceToken, title, and body.
 */
public final class PushValidator implements Validator<PushRequest> {

    @Override
    public ValidationResult validate(PushRequest request) {
        List<String> errors = new ArrayList<>();
        if (request.getDeviceToken() == null || request.getDeviceToken().isBlank()) {
            errors.add("Device token is required");
        }
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            errors.add("Title is required");
        }
        if (request.getBody() == null || request.getBody().isBlank()) {
            errors.add("Body is required");
        }
        if (errors.isEmpty()) {
            return ValidationResult.valid();
        }
        return ValidationResult.invalid(errors);
    }
}
