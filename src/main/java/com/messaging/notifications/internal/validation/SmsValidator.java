package com.messaging.notifications.internal.validation;

import com.messaging.notifications.model.SmsRequest;
import com.messaging.notifications.validation.ValidationResult;
import com.messaging.notifications.validation.Validator;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Validates SMS requests: E.164-like phone number and non-empty body.
 */
public final class SmsValidator implements Validator<SmsRequest> {

    /** Minimal E.164: optional +, then digits (10–15). */
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9]{10,15}$");

    @Override
    public ValidationResult validate(SmsRequest request) {
        List<String> errors = new ArrayList<>();
        if (request.getTo() == null || request.getTo().isBlank()) {
            errors.add("Recipient (to) is required");
        } else if (!PHONE_PATTERN.matcher(request.getTo().trim()).matches()) {
            errors.add("Invalid phone number: " + request.getTo());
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
