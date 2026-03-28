import apiClient from "./Axios";

const authApi = {
  login: (data) => apiClient.post("/api/auth/login", data),
};

export default authApi;

