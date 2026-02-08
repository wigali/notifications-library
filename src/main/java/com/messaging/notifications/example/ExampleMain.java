package com.messaging.notifications.example;

import com.messaging.notifications.api.EmailChannelConfig;
import com.messaging.notifications.api.NotificationService;
import com.messaging.notifications.api.NotificationServiceBuilder;
import com.messaging.notifications.model.EmailRequest;
import com.messaging.notifications.model.NotificationResult;

/**
 * Minimal example: build the service, send one email (simulated), print result.
 * Used by the Dockerfile to run an example without local setup.
 */
public final class ExampleMain {

    public static void main(String[] args) {
        NotificationService service = NotificationServiceBuilder.create()
                .emailChannel(EmailChannelConfig.builder().build())
                .build();

        EmailRequest request = EmailRequest.builder("user@example.com", "Hello", "This is a simulated email.").build();
        NotificationResult result = service.sendEmail(request);

        System.out.println("Result: " + result.getStatus() + (result.isSuccess() ? " (id: " + result.getExternalId() + ")" : " - " + result.getMessage()));
    }
}
