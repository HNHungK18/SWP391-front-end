package com.swp391.projectmonitoring.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "CourseEnrollment", schema = "dbo")
@IdClass(CourseEnrollmentId.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseEnrollment {

    @Id
    @Column(name = "CourseId")
    private Long courseId;

    @Id
    @Column(name = "StudentId")
    private Long studentId;

    @Column(name = "EnrollStatus")
    private String enrollStatus;

    @Column(name = "EnrolledAt")
    private LocalDateTime enrolledAt;
}
