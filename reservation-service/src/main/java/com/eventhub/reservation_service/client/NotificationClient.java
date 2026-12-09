
package com.eventhub.reservation_service.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class NotificationClient {

    private final RestClient restClient;

    public NotificationClient(
            @Value("${notification.service.url}") String notificationServiceUrl) {

        this.restClient = RestClient.builder()
                .baseUrl(notificationServiceUrl)
                .build();
    }

    public List<Map<String, Object>> getAllNotifications() {
        return restClient.get()
                .uri("/api/notifications")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public List<Map<String, Object>> getNotificationsByParticipant(
            String participantId) {

        return restClient.get()
                .uri("/api/notifications/participant/{participantId}", participantId)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }
}
