import apiClient from "./Axios";

export const lecturerApi = {
  /* ===== COURSES ===== */

  // Get all courses that the lecturer is teaching
  getCourses() {
    return apiClient.get("/api/lecturer/courses");
  },

  // Get all teams in a specific course
  getTeamsByCourse(courseId) {
    return apiClient.get(`/api/lecturer/courses/${courseId}/teams`);
  },

  /* ===== TEAM ===== */

  // Get the project that belongs to a specific team
  getProjectByTeam(teamId) {
    return apiClient.get(`/api/lecturer/teams/${teamId}/project`);
  },

  // Get all members of a team
  getTeamMembers(teamId) {
    return apiClient.get(`/api/lecturer/teams/${teamId}/members`);
  },

  /* ===== PROJECT ===== */

  // Get all tasks of a project
  getProjectTasks(projectId) {
    return apiClient.get(`/api/lecturer/projects/${projectId}/tasks`);
  },

  // Get requirements of a project
  getRequirements(projectId) {
    return apiClient.get(`/api/lecturer/projects/${projectId}/requirements`);
  },

  // Get weekly progress reports of a project
  getProgressReports(projectId) {
    return apiClient.get(
      `/api/lecturer/projects/${projectId}/progress-reports`,
    );
  },

  // Get SRS documents of a project
  getSRS(projectId) {
    return apiClient.get(`/api/lecturer/projects/${projectId}/srs`);
  },

  // Get Jira issues related to a project
  getJiraTasks(projectId) {
    return apiClient.get(`/api/lecturer/projects/${projectId}/jira`);
  },

  // Get GitHub commit statistics of project members
  getCommits(projectId) {
    return apiClient.get(`/api/lecturer/projects/${projectId}/commits`);
  },

  // Sync GitHub commits for a specific project
  syncGithub(projectId) {
    return apiClient.post(`/api/lecturer/projects/${projectId}/sync-github`);
  },

  /* ===== SRS COMMENT ===== */

  // Add comment to an SRS document
  commentSRS(srsId, data) {
    return apiClient.put(`/api/lecturer/srs/${srsId}/comment`, data);
  },

  addStudentToTeam(teamId, data) {
    return apiClient.post(`/api/lecturer/teams/${teamId}/members`, data);
  },

  updateTeamMember(teamId, studentId, data) {
    return apiClient.put(`/api/lecturer/teams/${teamId}/members/${studentId}`, data);
  },

  removeStudentFromTeam(teamId, studentId) {
    return apiClient.delete(`/api/lecturer/teams/${teamId}/members/${studentId}`);
  },

};
