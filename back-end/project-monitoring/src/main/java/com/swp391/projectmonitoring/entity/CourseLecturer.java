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
@Table(name = "CourseLecturer", schema = "dbo")
@IdClass(CourseLecturerId.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseLecturer {

    @Id
    @Column(name = "CourseId")
    private Long courseId;

    @Id
    @Column(name = "LecturerId")
    private Long lecturerId;

    @Column(name = "RoleInCourse")
    private String roleInCourse;

    @Column(name = "AssignedAt")
    private LocalDateTime assignedAt;
}
