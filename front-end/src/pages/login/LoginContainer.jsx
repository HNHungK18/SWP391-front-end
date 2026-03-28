import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";
import authApi from "../../api/authApi";
import LoginForm from "./LoginForm";

export default function LoginContainer() {
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [show, setShow] = useState(true);
  const navigate = useNavigate();
  const { login } = useAuth();

  const handleLogin = async (data) => {
    setLoading(true);
    setError("");

    try {
      
      const res = await authApi.login(data);

      console.log(res.data);

        const userData = {
          ...res.data.user,
          accessToken: res.data.accessToken,
        };
      login(userData);

      switch (userData.role) {
        case "ADMIN":
          navigate("/admin");
          break;
        case "LECTURER":
          navigate("/lecturer");
          break;
        case "STUDENT":
          navigate("/student");
          break;
        default:
          navigate("/login");
      }

      setShow(false);
    } catch {
      setError("Email or password is incorrect");
    } finally {
      setLoading(false);
    }
  };

  return (
    <LoginForm
      show={show}
      onClose={() => setShow(false)}
      onSubmit={handleLogin}
      loading={loading}
      error={error}
    />
  );
}
