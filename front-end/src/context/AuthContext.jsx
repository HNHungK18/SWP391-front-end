import { createContext, useContext, useEffect, useState } from "react";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  /* Load user from localStorage when refresh */
  useEffect(() => {
    const storedUser = localStorage.getItem("user");
    if (storedUser) {
      const parsedUser = JSON.parse(storedUser);
      setUser({
        ...parsedUser,
        isLeader: parsedUser?.isLeader ?? parsedUser?.studentRole === "LEADER",
      });
    }
    setLoading(false);
  }, []);

  /* Login */
  const login = (userData) => {
    const { accessToken, ...rest } = userData || {};
    const normalizedUser = {
      ...rest,
      isLeader: rest?.studentRole === "LEADER",
    };

    setUser(normalizedUser);
    localStorage.setItem("user", JSON.stringify(normalizedUser));
    if (accessToken) {
      localStorage.setItem("token", accessToken);
    }
  };

  /* Logout */
  const logout = () => {
    setUser(null);
    localStorage.removeItem("user");
    localStorage.removeItem("token");
  };

  /* Helpers */
  const isAuthenticated = !!user;
  const isAdmin = user?.role === "ADMIN";
  const isLecturer = user?.role === "LECTURER";
  const isStudent = user?.role === "STUDENT";

  if (loading) return null;

  return (
    <AuthContext.Provider
      value={{
        user,
        login,
        logout,
        isAuthenticated,
        isAdmin,
        isLecturer,
        isStudent,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

/* Custom hook */
export const useAuth = () => useContext(AuthContext);
