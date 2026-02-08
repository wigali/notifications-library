package com.messaging.notifications.internal.validation;

import com.messaging.notifications.model.EmailRequest;
import com.messaging.notifications.validation.ValidationResult;
import com.messaging.notifications.validation.Validator;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Validates email requests: format of "to", non-empty subject and body.
 */
public final class EmailValidator implements Validator<EmailRequest> {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,}$");

    @Override
    public ValidationResult validate(EmailRequest request) {
        List<String> errors = new ArrayList<>();
        if (request.getTo() == null || request.getTo().isBlank()) {
            errors.add("Recipient (to) is required");
        } else if (!EMAIL_PATTERN.matcher(request.getTo().trim()).matches()) {
            errors.add("Invalid email address: " + request.getTo());
        }
        if (request.getSubject() == null || request.getSubject().isBlank()) {
            errors.add("Subject is required");
        }
        if (request.getBody() == null || request.getBody().isBlank()) {
            errors.add("Body is required");
        }
        if (request.getFrom() != null && !request.getFrom().isBlank() && !EMAIL_PATTERN.matcher(request.getFrom().trim()).matches()) {
            errors.add("Invalid from address: " + request.getFrom());
        }
        if (errors.isEmpty()) {
            return ValidationResult.valid();
        }
        return ValidationResult.invalid(errors);
    }
}
