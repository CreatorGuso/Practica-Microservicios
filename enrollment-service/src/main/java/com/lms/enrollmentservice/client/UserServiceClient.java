package com.lms.enrollmentservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import lombok.RequiredArgsConstructor;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class UserServiceClient {

    private final RestTemplate restTemplate;

    @Value("${services.user-service.url}")
    private String userServiceUrl;

    /**
     * Valida que el usuario exista en user-service vía RestTemplate (síncrono).
     * Lanza excepción si no existe.
     */
    public void validateUser(Long userId) {
        String url = userServiceUrl + "/users/" + userId;
        try {
            restTemplate.getForObject(url, Map.class);
        } catch (Exception e) {
            throw new RuntimeException("Usuario no válido o no encontrado: " + userId);
        }
    }
}
