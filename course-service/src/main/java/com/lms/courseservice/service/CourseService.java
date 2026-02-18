package com.lms.courseservice.service;

import com.lms.courseservice.dto.CourseDto;
import com.lms.courseservice.dto.CoursePublishedEvent;
import com.lms.courseservice.model.Course;
import com.lms.courseservice.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String TOPIC = "lms.course.events";

    public Course createCourse(CourseDto dto) {
        Course course = Course.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .build();
        return courseRepository.save(course);
    }

    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Curso no encontrado: " + id));
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public Course publishCourse(Long id) {
        Course course = getCourseById(id);
        course.setPublished(true);
        Course saved = courseRepository.save(course);

        // Publicar evento Kafka (opcional según el enunciado)
        CoursePublishedEvent event = new CoursePublishedEvent(saved.getId(), saved.getTitle());
        kafkaTemplate.send(TOPIC, event);

        return saved;
    }
}
