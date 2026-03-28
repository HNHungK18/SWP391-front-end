import { Navigate } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";

export default function StudentDashboard() {
	const { user } = useAuth();

	if (!user || user.role !== "STUDENT") {
		return <Navigate to="/login" />;
	}

	if (user.isLeader || user.studentRole === "LEADER") {
		return <Navigate to="/student/leader" />;
	}

	return <Navigate to="/student/member" />;
}
