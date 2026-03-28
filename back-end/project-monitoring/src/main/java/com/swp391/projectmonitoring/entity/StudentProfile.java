package com.swp391.projectmonitoring.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "StudentProfile", schema = "dbo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentProfile {

    @Id
    @Column(name = "StudentId")
    private Long studentId;

    @Column(name = "StudentCode")
    private String studentCode;

    @Column(name = "Campus")
    private String campus;

    @Column(name = "Major")
    private String major;
}
