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
@Table(name = "LecturerProfile", schema = "dbo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LecturerProfile {

    // PK = FK to User.UserId — NOT an IDENTITY column.
    // Value must be supplied explicitly (same as the UserId it belongs to).
    // No @GeneratedValue here.
    @Id
    @Column(name = "LecturerId")
    private Long lecturerId;

    @Column(name = "LecturerCode")
    private String lecturerCode;

    @Column(name = "Department")
    private String department;
}
