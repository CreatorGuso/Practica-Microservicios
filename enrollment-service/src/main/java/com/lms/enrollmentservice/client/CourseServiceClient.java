package com.lms.enrollmentservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import lombok.RequiredArgsConstructor;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class CourseServiceClient {

    private final RestTemplate restTemplate;

    @Value("${services.course-service.url}")
    private String courseServiceUrl;

    /**
     * Valida que el curso exista y esté publicado en course-service vía RestTemplate (síncrono).
     * Lanza excepción si no existe o no está publicado.
     */
    public void validateCourse(Long courseId) {
        String url = courseServiceUrl + "/courses/" + courseId;
        try {
            Map<?, ?> course = restTemplate.getForObject(url, Map.class);
            if (course == null) {
                throw new RuntimeException("Curso no encontrado: " + courseId);
            }
            Boolean published = (Boolean) course.get("published");
            if (published == null || !published) {
                throw new RuntimeException("El curso " + courseId + " no está publicado.");
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Curso no válido o no encontrado: " + courseId);
        }
    }
}
