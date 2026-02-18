package com.lms.courseservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CourseDto {

    @NotBlank(message = "El título es obligatorio")
    private String title;

    private String description;
}
