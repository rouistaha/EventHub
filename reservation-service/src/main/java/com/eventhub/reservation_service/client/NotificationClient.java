
package com.eventhub.reservation_service.client;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class NotificationClient {

    private final RestClient restClient;
    private final HttpServletRequest request;

    public NotificationClient(
            @Value("${notification.service.url}") String notificationServiceUrl,
            HttpServletRequest request) {

        this.restClient = RestClient.builder()
                .baseUrl(notificationServiceUrl)
                .build();

        this.request = request;
    }

    private String getAuthorizationHeader() {
        return request.getHeader("Authorization");
    }

    public List<Map<String, Object>> getAllNotifications() {
        return restClient.get()
                .uri("/api/notifications")
                .header("Authorization", getAuthorizationHeader())
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public List<Map<String, Object>> getNotificationsByParticipant(
            String participantId) {

        return restClient.get()
                .uri("/api/notifications/participant/{participantId}", participantId)
                .header("Authorization", getAuthorizationHeader())
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }
}
