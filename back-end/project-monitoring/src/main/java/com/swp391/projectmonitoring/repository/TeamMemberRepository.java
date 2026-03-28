package com.swp391.projectmonitoring.repository;

import com.swp391.projectmonitoring.entity.TeamMember;
import com.swp391.projectmonitoring.entity.TeamMemberId;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamMemberRepository extends JpaRepository<TeamMember, TeamMemberId> {
    Optional<TeamMember> findFirstByStudentIdAndStatusOrderByJoinedAtDesc(Long studentId, String status);
    Optional<TeamMember> findFirstByStudentIdAndStatusAndMemberRoleOrderByJoinedAtDesc(
            Long studentId,
            String status,
            String memberRole
    );
    java.util.List<TeamMember> findByTeamId(Long teamId);
    java.util.List<TeamMember> findByStudentIdAndStatus(Long studentId, String status);
    java.util.List<TeamMember> findByTeamIdAndMemberRoleAndStatus(Long teamId, String memberRole, String status);
}
