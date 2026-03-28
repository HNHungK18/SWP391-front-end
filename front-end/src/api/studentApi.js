import apiClient from "./Axios";

const studentApi = {
  getUsers() {
    return apiClient.get("/api/users");
  },

  getTasks() {
    return apiClient.get("/api/tasks");
  },

  createTask(data) {
    return apiClient.post("/api/tasks", data);
  },

  updateTask(taskId, data) {
    return apiClient.put(`/api/tasks/${taskId}`, data);
  },

  deleteTask(taskId) {
    return apiClient.delete(`/api/tasks/${taskId}`);
  },

  getLeaderTeam() {
    return apiClient.get("/api/leader/team");
  },

  getLeaderTeamMembers() {
    return apiClient.get("/api/leader/team/members");
  },

  getLeaderAssignedProject() {
    return apiClient.get("/api/leader/team/project");
  },

  getLeaderRequirements(projectId) {
    const config = projectId ? { params: { projectId } } : undefined;
    return apiClient.get("/api/leader/requirements", config);
  },

  createLeaderRequirement(data) {
    return apiClient.post("/api/leader/requirements", data);
  },

  updateLeaderRequirement(requirementId, data) {
    return apiClient.put(`/api/leader/requirements/${requirementId}`, data);
  },

  deleteLeaderRequirement(requirementId) {
    return apiClient.delete(`/api/leader/requirements/${requirementId}`);
  },

  getLeaderJiraTasks(projectId) {
    return apiClient.get(`/api/leader/jira/${projectId}/tasks`);
  },

  syncLeaderJiraTasks(projectId) {
    return apiClient.post(`/api/leader/jira/${projectId}/sync`);
  },

  getLeaderGithubStats(repoId) {
    return apiClient.get(`/api/leader/github/repos/${repoId}/stats`);
  },

  getLeaderGithubCommits(repoId) {
    return apiClient.get(`/api/leader/github/repos/${repoId}/commits`);
  },

  syncLeaderGithubCommits(repoId) {
    return apiClient.post(`/api/leader/github/repos/${repoId}/sync`);
  },

  exportLeaderSrs(projectId) {
    return apiClient.get(`/api/leader/projects/${projectId}/srs/export`, {
      responseType: "blob",
    });
  },

  syncAllLeaderJiraTasks(projectId) {
    return apiClient.post(`/api/leader/jira/${projectId}/sync-all`);
  },


  getMyTasks(){
  return apiClient.get("/api/student/project/tasks/me");
},

  getMyCommits(){
  return apiClient.get("/api/student/project/commits/me");
},

};

export default studentApi;
