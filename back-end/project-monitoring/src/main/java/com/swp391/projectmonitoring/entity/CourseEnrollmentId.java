package com.swp391.projectmonitoring.entity;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseEnrollmentId implements Serializable {
    private Long courseId;
    private Long studentId;
}
