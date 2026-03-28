package com.swp391.projectmonitoring.entity;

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
@Table(name = "TeamMember")
@IdClass(TeamMemberId.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamMember {

    @Id
    private Long teamId;

    @Id
    private Long studentId;

    private String memberRole;

    private LocalDateTime joinedAt;

    private String status;
}
