import apiClient from "./Axios";

const adminApi = {
  getSummary() {
    return apiClient.get("/api/admin/dashboard/summary");
  },

  getUsers() {
    return apiClient.get("/api/users");
  },

  createUser(data) {
    return apiClient.post("/api/admin/users", data);
  },

  updateUser(userId, data) {
    return apiClient.put(`/api/admin/users/${userId}`, data);
  },

  deleteUser(userId) {
    return apiClient.delete(`/api/admin/users/${userId}`);
  },

  getStudents() {
    return apiClient.get("/api/admin/students");
  },

  createStudent(data) {
    return apiClient.post("/api/admin/students", data);
  },

  updateStudent(studentId, data) {
    return apiClient.put(`/api/admin/students/${studentId}`, data);
  },

  getLecturers() {
    return apiClient.get("/api/admin/lecturers");
  },

  createLecturer(data) {
    return apiClient.post("/api/admin/lecturers", data);
  },

  updateLecturer(lecturerId, data) {
    return apiClient.put(`/api/admin/lecturers/${lecturerId}`, data);
  },

  getTeams() {
    return apiClient.get("/api/teams");
  },

  createTeam(data) {
    return apiClient.post("/api/teams", data);
  },

  updateTeam(teamId, data) {
    return apiClient.put(`/api/teams/${teamId}`, data);
  },

  deleteTeam(teamId) {
    return apiClient.delete(`/api/teams/${teamId}`);
  },

  getTrimesters() {
    return apiClient.get("/api/admin/trimesters");
  },

  createTrimester(data) {
    return apiClient.post("/api/admin/trimesters", data);
  },

  updateTrimester(trimesterId, data) {
    return apiClient.put(`/api/admin/trimesters/${trimesterId}`, data);
  },

  deleteTrimester(trimesterId) {
    return apiClient.delete(`/api/admin/trimesters/${trimesterId}`);
  },

  getCourses() {
    return apiClient.get("/api/admin/courses");
  },

  createCourse(data) {
    return apiClient.post("/api/admin/courses", data);
  },

  updateCourse(courseId, data) {
    return apiClient.put(`/api/admin/courses/${courseId}`, data);
  },

  deleteCourse(courseId) {
    return apiClient.delete(`/api/admin/courses/${courseId}`);
  },

  getCourseStudents(courseId) {
    return apiClient.get(`/api/admin/courses/${courseId}/students`);
  },

  assignStudent(courseId, data) {
    return apiClient.post(`/api/admin/courses/${courseId}/students`, data);
  },

  unassignStudent(courseId, studentId) {
    return apiClient.delete(`/api/admin/courses/${courseId}/students/${studentId}`);
  },

  getCourseLecturers(courseId) {
    return apiClient.get(`/api/admin/courses/${courseId}/lecturers`);
  },

  assignLecturer(courseId, data) {
    return apiClient.post(`/api/admin/courses/${courseId}/lecturers`, data);
  },

  updateLecturerAssignment(courseId, lecturerId, data) {
    return apiClient.put(
      `/api/admin/courses/${courseId}/lecturers/${lecturerId}`,
      data
    );
  },

  unassignLecturer(courseId, lecturerId) {
    return apiClient.delete(`/api/admin/courses/${courseId}/lecturers/${lecturerId}`);
  },

  upsertJiraConfig(data) {
    return apiClient.post("/api/admin/jira/config", data);
  },

  linkGithubRepository(data) {
    return apiClient.post("/api/admin/github/repos", data);
  },

  updateGithubToken(repoId, data) {
    return apiClient.put(`/api/admin/github/repos/${repoId}/token`, data);
  },
};

export default adminApi;
