import { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import adminApi from "../../api/adminApi";
import { Modal } from "react-bootstrap";
import {
	FaChartPie,
	FaUsers,
	FaGraduationCap,
	FaClipboardList,
	FaPlug,
	FaLayerGroup,
	FaChalkboardTeacher,
	FaBook
} from "react-icons/fa";
import "./Dashboard.css";

const emptyTeamForm = {
	teamName: "",
	courseId: "",
};

const emptyUserForm = {
	email: "",
	fullName: "",
	role: "STUDENT",
	status: "ACTIVE",
	password: "",
	code: "",
};

const emptyTrimesterForm = {
	name: "",
	startDate: "",
	endDate: "",
	status: "ACTIVE",
};

const emptyCourseForm = {
	trimesterId: "",
	subjectId: "",
	code: "",
	name: "",
	status: "ACTIVE",
};

const emptyAssignStudentForm = {
	studentId: "",
	enrollStatus: "ENROLLED",
};

const emptyAssignLecturerForm = {
	lecturerId: "",
	roleInCourse: "MAIN",
};

const emptyJiraForm = {
	projectId: "",
	jiraBaseUrl: "",
	jiraProjectKey: "",
	email: "",
	apiToken: "",
	status: "ACTIVE",
};

const emptyGithubRepoForm = {
	projectId: "",
	repoUrl: "",
	defaultBranch: "main",
	apiToken: "",
};

const emptyGithubTokenForm = {
	repoId: "",
	apiToken: "",
};

export default function AdminDashboard() {
	const navigate = useNavigate();
	const [activeSection, setActiveSection] = useState("dashboard");
	const [summary, setSummary] = useState(null);
	const [users, setUsers] = useState([]);
	const [teams, setTeams] = useState([]);
	const [trimesters, setTrimesters] = useState([]);
	const [courses, setCourses] = useState([]);
	const [loading, setLoading] = useState(true);
	const [error, setError] = useState("");

	const [teamForm, setTeamForm] = useState(emptyTeamForm);
	const [editingTeamId, setEditingTeamId] = useState(null);
	const [teamBusy, setTeamBusy] = useState(false);
	const [isTeamFormVisible, setIsTeamFormVisible] = useState(false);

	const [userForm, setUserForm] = useState(emptyUserForm);
	const [editingUserId, setEditingUserId] = useState(null);
	const [userBusy, setUserBusy] = useState(false);
	const [userRoleFilter, setUserRoleFilter] = useState("ALL");
	const [userSearch, setUserSearch] = useState("");
	const [isUserFormVisible, setIsUserFormVisible] = useState(false);

	const [trimesterForm, setTrimesterForm] = useState(emptyTrimesterForm);
	const [editingTrimesterId, setEditingTrimesterId] = useState(null);
	const [trimesterBusy, setTrimesterBusy] = useState(false);
	const [isTrimesterFormVisible, setIsTrimesterFormVisible] = useState(false);

	const [courseForm, setCourseForm] = useState(emptyCourseForm);
	const [editingCourseId, setEditingCourseId] = useState(null);
	const [courseBusy, setCourseBusy] = useState(false);
	const [isCourseFormVisible, setIsCourseFormVisible] = useState(false);

	const [selectedCourseId, setSelectedCourseId] = useState("");
	const [courseStudents, setCourseStudents] = useState([]);
	const [courseLecturers, setCourseLecturers] = useState([]);
	const [assignmentBusy, setAssignmentBusy] = useState(false);
	const [assignStudentForm, setAssignStudentForm] = useState(
		emptyAssignStudentForm
	);
	const [assignLecturerForm, setAssignLecturerForm] = useState(
		emptyAssignLecturerForm
	);
	const [jiraForm, setJiraForm] = useState(emptyJiraForm);
	const [githubRepoForm, setGithubRepoForm] = useState(emptyGithubRepoForm);
	const [githubTokenForm, setGithubTokenForm] = useState(emptyGithubTokenForm);
	const [integrationBusy, setIntegrationBusy] = useState(false);
	const [integrationMessage, setIntegrationMessage] = useState("");

	const lecturers = useMemo(
		() => users.filter((user) => user.role === "LECTURER"),
		[users]
	);

	const students = useMemo(
		() => users.filter((user) => user.role === "STUDENT"),
		[users]
	);

	const filteredUsers = useMemo(() => {
		const normalizedSearch = userSearch.trim().toLowerCase();

		return users.filter((user) => {
			const matchesRole =
				userRoleFilter === "ALL" || user.role === userRoleFilter;

			if (!matchesRole) {
				return false;
			}

			if (!normalizedSearch) {
				return true;
			}

			const emailValue = (user.email || "").toLowerCase();
			const codeValue = (user.code || "").toLowerCase();

			return (
				emailValue.includes(normalizedSearch) ||
				codeValue.includes(normalizedSearch)
			);
		});
	}, [users, userRoleFilter, userSearch]);

	const studentById = useMemo(() => {
		return new Map(students.map((student) => [student.userId, student]));
	}, [students]);

	const loadData = async () => {
		setLoading(true);
		setError("");
		try {
			const [summaryRes, usersRes, teamsRes, trimestersRes, coursesRes] =
				await Promise.all([
					adminApi.getSummary(),
					adminApi.getUsers(),
					adminApi.getTeams(),
					adminApi.getTrimesters(),
					adminApi.getCourses(),
				]);
			setSummary(summaryRes.data || null);
			setUsers(usersRes.data || []);
			setTeams(teamsRes.data || []);
			setTrimesters(trimestersRes.data || []);
			setCourses(coursesRes.data || []);
		} catch (err) {
			setError("Failed to load admin data. Please try again.");
		} finally {
			setLoading(false);
		}
	};

	const loadAssignments = async (courseId) => {
		if (!courseId) {
			setCourseStudents([]);
			setCourseLecturers([]);
			return;
		}
		setAssignmentBusy(true);
		setError("");
		try {
			const [studentsRes, lecturersRes] = await Promise.all([
				adminApi.getCourseStudents(courseId),
				adminApi.getCourseLecturers(courseId),
			]);
			setCourseStudents(studentsRes.data || []);
			setCourseLecturers(lecturersRes.data || []);
		} catch (err) {
			setError("Failed to load course assignments.");
		} finally {
			setAssignmentBusy(false);
		}
	};

	useEffect(() => {
		loadData();
	}, []);

	useEffect(() => {
		loadAssignments(selectedCourseId);
	}, [selectedCourseId]);

	const handleTeamChange = (event) => {
		const { name, value } = event.target;
		setTeamForm((prev) => ({ ...prev, [name]: value }));
	};

	const handleUserChange = (event) => {
		const { name, value } = event.target;
		setUserForm((prev) => ({ ...prev, [name]: value }));
	};

	const handleTrimesterChange = (event) => {
		const { name, value } = event.target;
		setTrimesterForm((prev) => ({ ...prev, [name]: value }));
	};

	const handleCourseChange = (event) => {
		const { name, value } = event.target;
		setCourseForm((prev) => ({ ...prev, [name]: value }));
	};

	const handleAssignStudentChange = (event) => {
		const { name, value } = event.target;
		setAssignStudentForm((prev) => ({ ...prev, [name]: value }));
	};

	const handleAssignLecturerChange = (event) => {
		const { name, value } = event.target;
		setAssignLecturerForm((prev) => ({ ...prev, [name]: value }));
	};

	const handleJiraChange = (event) => {
		const { name, value } = event.target;
		setJiraForm((prev) => ({ ...prev, [name]: value }));
	};

	const handleGithubRepoChange = (event) => {
		const { name, value } = event.target;
		setGithubRepoForm((prev) => ({ ...prev, [name]: value }));
	};

	const handleGithubTokenChange = (event) => {
		const { name, value } = event.target;
		setGithubTokenForm((prev) => ({ ...prev, [name]: value }));
	};

	const resetTeamForm = () => {
		setTeamForm(emptyTeamForm);
		setEditingTeamId(null);
		setIsTeamFormVisible(false);
	};

	const resetUserForm = () => {
		setUserForm(emptyUserForm);
		setEditingUserId(null);
		setIsUserFormVisible(false);
	};

	const resetTrimesterForm = () => {
		setTrimesterForm(emptyTrimesterForm);
		setEditingTrimesterId(null);
		setIsTrimesterFormVisible(false);
	};

	const resetCourseForm = () => {
		setCourseForm(emptyCourseForm);
		setEditingCourseId(null);
		setIsCourseFormVisible(false);
	};

	const resetJiraForm = () => {
		setJiraForm(emptyJiraForm);
	};

	const resetGithubRepoForm = () => {
		setGithubRepoForm(emptyGithubRepoForm);
	};

	const resetGithubTokenForm = () => {
		setGithubTokenForm(emptyGithubTokenForm);
	};

	const handleTeamSubmit = async (event) => {
		event.preventDefault();
		if (!teamForm.teamName.trim()) {
			return;
		}

		setTeamBusy(true);
		setError("");
		try {
			const payload = {
				teamName: teamForm.teamName.trim(),
				courseId: teamForm.courseId ? Number(teamForm.courseId) : null,
			};

			if (editingTeamId) {
				await adminApi.updateTeam(editingTeamId, {
					teamId: editingTeamId,
					...payload,
				});
			} else {
				await adminApi.createTeam(payload);
			}

			resetTeamForm();
			await loadData();
		} catch (err) {
			setError("Unable to save team. Please check the data.");
		} finally {
			setTeamBusy(false);
		}
	};

	const handleTeamEdit = (team) => {
		setEditingTeamId(team.teamId);
		setTeamForm({
			teamName: team.teamName || "",
			courseId: team.courseId ? String(team.courseId) : "",
		});
		setIsTeamFormVisible(true);
	};

	const handleTeamDelete = async (teamId) => {
		setTeamBusy(true);
		setError("");
		try {
			await adminApi.deleteTeam(teamId);
			await loadData();
		} catch (err) {
			setError("Unable to delete team.");
		} finally {
			setTeamBusy(false);
		}
	};

	const handleUserSubmit = async (event) => {
		event.preventDefault();
		if (!userForm.email.trim() || !userForm.fullName.trim()) {
			return;
		}
		if (!editingUserId && !userForm.password.trim()) {
			setError("Password is required when creating a user.");
			return;
		}
		if (!editingUserId && userForm.role === "STUDENT") {
			const normalizedCode = userForm.code.trim().toUpperCase();
			if (!normalizedCode) {
				setError("Student code is required (format SE######). ");
				return;
			}
			if (!/^SE\d{6}$/.test(normalizedCode)) {
				setError("Student code must match format SE######.");
				return;
			}
		}

		setUserBusy(true);
		setError("");
		try {
			const payload = {
				email: userForm.email.trim(),
				fullName: userForm.fullName.trim(),
				role: userForm.role,
				status: userForm.status,
			};

			if (userForm.code.trim()) {
				payload.code = userForm.code.trim().toUpperCase();
			}

			if (userForm.password.trim()) {
				payload.password = userForm.password.trim();
			}

			if (editingUserId) {
				await adminApi.updateUser(editingUserId, payload);
			} else {
				await adminApi.createUser(payload);
			}

			resetUserForm();
			await loadData();
		} catch (err) {
			setError("Unable to save user.");
		} finally {
			setUserBusy(false);
		}
	};

	const handleUserEdit = (user) => {
		setEditingUserId(user.userId);
		setUserForm({
			email: user.email || "",
			fullName: user.fullName || "",
			role: user.role || "STUDENT",
			status: user.status || "ACTIVE",
			password: "",
			code: "",
		});
		setIsUserFormVisible(true);
	};

	const handleUserDelete = async (userId) => {
		setUserBusy(true);
		setError("");
		try {
			await adminApi.deleteUser(userId);
			await loadData();
		} catch (err) {
			setError("Unable to delete user.");
		} finally {
			setUserBusy(false);
		}
	};

	const handleUserStatusToggle = async (user) => {
		setUserBusy(true);
		setError("");
		try {
			await adminApi.updateUser(user.userId, {
				email: user.email,
				fullName: user.fullName,
				role: user.role,
				status: user.status === "ACTIVE" ? "INACTIVE" : "ACTIVE",
			});
			await loadData();
		} catch (err) {
			setError("Unable to update user status.");
		} finally {
			setUserBusy(false);
		}
	};


	const handleTrimesterSubmit = async (event) => {
		event.preventDefault();
		if (!trimesterForm.name.trim()) {
			return;
		}
		setTrimesterBusy(true);
		setError("");
		try {
			const payload = {
				name: trimesterForm.name.trim(),
				startDate: trimesterForm.startDate || null,
				endDate: trimesterForm.endDate || null,
				status: trimesterForm.status,
			};
			if (editingTrimesterId) {
				await adminApi.updateTrimester(editingTrimesterId, payload);
			} else {
				await adminApi.createTrimester(payload);
			}
			resetTrimesterForm();
			await loadData();
		} catch (err) {
			setError("Unable to save trimester.");
		} finally {
			setTrimesterBusy(false);
		}
	};

	const handleTrimesterEdit = (trimester) => {
		setEditingTrimesterId(trimester.trimesterId);
		setTrimesterForm({
			name: trimester.name || "",
			startDate: trimester.startDate || "",
			endDate: trimester.endDate || "",
			status: trimester.status || "ACTIVE",
		});
		setIsTrimesterFormVisible(true);
	};

	const handleTrimesterDelete = async (trimesterId) => {
		setTrimesterBusy(true);
		setError("");
		try {
			await adminApi.deleteTrimester(trimesterId);
			await loadData();
		} catch (err) {
			setError("Unable to delete trimester.");
		} finally {
			setTrimesterBusy(false);
		}
	};

	const handleCourseSubmit = async (event) => {
		event.preventDefault();
		if (!courseForm.code.trim() || !courseForm.name.trim()) {
			return;
		}
		setCourseBusy(true);
		setError("");
		try {
			const payload = {
				trimesterId: courseForm.trimesterId
					? Number(courseForm.trimesterId)
					: null,
				subjectId: courseForm.subjectId
					? Number(courseForm.subjectId)
					: null,
				code: courseForm.code.trim(),
				name: courseForm.name.trim(),
				status: courseForm.status,
			};
			if (editingCourseId) {
				await adminApi.updateCourse(editingCourseId, payload);
			} else {
				await adminApi.createCourse(payload);
			}
			resetCourseForm();
			await loadData();
		} catch (err) {
			setError("Unable to save course.");
		} finally {
			setCourseBusy(false);
		}
	};

	const handleCourseEdit = (course) => {
		setEditingCourseId(course.courseId);
		setCourseForm({
			trimesterId: course.trimesterId ? String(course.trimesterId) : "",
			subjectId: course.subjectId ? String(course.subjectId) : "",
			code: course.code || "",
			name: course.name || "",
			status: course.status || "ACTIVE",
		});
		setIsCourseFormVisible(true);
	};

	const handleCourseDelete = async (courseId) => {
		setCourseBusy(true);
		setError("");
		try {
			await adminApi.deleteCourse(courseId);
			await loadData();
		} catch (err) {
			setError("Unable to delete course.");
		} finally {
			setCourseBusy(false);
		}
	};

	const handleAssignStudent = async (event) => {
		event.preventDefault();
		if (!selectedCourseId || !assignStudentForm.studentId) {
			return;
		}
		setAssignmentBusy(true);
		setError("");
		try {
			await adminApi.assignStudent(selectedCourseId, {
				studentId: Number(assignStudentForm.studentId),
				enrollStatus: assignStudentForm.enrollStatus,
			});
			setAssignStudentForm(emptyAssignStudentForm);
			await loadAssignments(selectedCourseId);
		} catch (err) {
			setError("Unable to assign student.");
		} finally {
			setAssignmentBusy(false);
		}
	};

	const handleUnassignStudent = async (studentId) => {
		setAssignmentBusy(true);
		setError("");
		try {
			await adminApi.unassignStudent(selectedCourseId, studentId);
			await loadAssignments(selectedCourseId);
		} catch (err) {
			setError("Unable to unassign student.");
		} finally {
			setAssignmentBusy(false);
		}
	};

	const handleAssignLecturer = async (event) => {
		event.preventDefault();
		if (!selectedCourseId || !assignLecturerForm.lecturerId) {
			return;
		}
		setAssignmentBusy(true);
		setError("");
		try {
			await adminApi.assignLecturer(selectedCourseId, {
				lecturerId: Number(assignLecturerForm.lecturerId),
				roleInCourse: assignLecturerForm.roleInCourse,
			});
			setAssignLecturerForm(emptyAssignLecturerForm);
			await loadAssignments(selectedCourseId);
		} catch (err) {
			setError("Unable to assign lecturer.");
		} finally {
			setAssignmentBusy(false);
		}
	};

	const handleUnassignLecturer = async (lecturerId) => {
		setAssignmentBusy(true);
		setError("");
		try {
			await adminApi.unassignLecturer(selectedCourseId, lecturerId);
			await loadAssignments(selectedCourseId);
		} catch (err) {
			setError("Unable to unassign lecturer.");
		} finally {
			setAssignmentBusy(false);
		}
	};

	const handleJiraSubmit = async (event) => {
		event.preventDefault();
		if (
			!jiraForm.projectId ||
			!jiraForm.jiraBaseUrl.trim() ||
			!jiraForm.jiraProjectKey.trim() ||
			!jiraForm.email.trim() ||
			!jiraForm.apiToken.trim()
		) {
			setError("Please fill all Jira config fields.");
			return;
		}

		setIntegrationBusy(true);
		setError("");
		setIntegrationMessage("");
		try {
			await adminApi.upsertJiraConfig({
				projectId: Number(jiraForm.projectId),
				jiraBaseUrl: jiraForm.jiraBaseUrl.trim(),
				jiraProjectKey: jiraForm.jiraProjectKey.trim(),
				email: jiraForm.email.trim(),
				apiToken: jiraForm.apiToken.trim(),
				status: jiraForm.status,
			});
			setIntegrationMessage("Jira config saved successfully.");
		} catch (err) {
			setError("Unable to save Jira config.");
		} finally {
			setIntegrationBusy(false);
		}
	};

	const handleGithubRepoSubmit = async (event) => {
		event.preventDefault();
		if (
			!githubRepoForm.projectId ||
			!githubRepoForm.repoUrl.trim() ||
			!githubRepoForm.defaultBranch.trim() ||
			!githubRepoForm.apiToken.trim()
		) {
			setError("Please fill all GitHub repository fields.");
			return;
		}

		setIntegrationBusy(true);
		setError("");
		setIntegrationMessage("");
		try {
			await adminApi.linkGithubRepository({
				projectId: Number(githubRepoForm.projectId),
				repoUrl: githubRepoForm.repoUrl.trim(),
				defaultBranch: githubRepoForm.defaultBranch.trim(),
				apiToken: githubRepoForm.apiToken.trim(),
			});
			setIntegrationMessage("GitHub repository linked successfully.");
		} catch (err) {
			setError("Unable to link GitHub repository.");
		} finally {
			setIntegrationBusy(false);
		}
	};

	const handleGithubTokenSubmit = async (event) => {
		event.preventDefault();
		if (!githubTokenForm.repoId || !githubTokenForm.apiToken.trim()) {
			setError("Repo ID and token are required.");
			return;
		}

		setIntegrationBusy(true);
		setError("");
		setIntegrationMessage("");
		try {
			await adminApi.updateGithubToken(Number(githubTokenForm.repoId), {
				apiToken: githubTokenForm.apiToken.trim(),
			});
			setIntegrationMessage("GitHub token updated successfully.");
		} catch (err) {
			setError("Unable to update GitHub token.");
		} finally {
			setIntegrationBusy(false);
		}
	};

	return (
		<div className="admin-shell">
			<aside className="admin-sidebar">
				<div className="brand">
					<span className="brand-mark">ARC</span>
					<span className="brand-name">Admin Console</span>
				</div>
				<nav className="nav">
					<button
						className={`nav-item ${
							activeSection === "dashboard" ? "active" : ""
						}`}
						onClick={() => setActiveSection("dashboard")}
						type="button"
					>
						<FaChartPie /> Dashboard
					</button>
					<button
						className={`nav-item ${
							activeSection === "users" ? "active" : ""
						}`}
						onClick={() => setActiveSection("users")}
						type="button"
					>
						<FaUsers /> User Management
					</button>
					<button
						className={`nav-item ${
							activeSection === "academic" ? "active" : ""
						}`}
						onClick={() => setActiveSection("academic")}
						type="button"
					>
						<FaGraduationCap /> Academic Management
					</button>
					<button
						className={`nav-item ${
							activeSection === "assignments" ? "active" : ""
						}`}
						onClick={() => setActiveSection("assignments")}
						type="button"
					>
						<FaClipboardList /> Course Assignment
					</button>
					<button
						className={`nav-item ${
							activeSection === "integrations" ? "active" : ""
						}`}
						onClick={() => setActiveSection("integrations")}
						type="button"
					>
						<FaPlug /> Integration Config
					</button>
					<button
						className={`nav-item ${
							activeSection === "groups" ? "active" : ""
						}`}
						onClick={() => setActiveSection("groups")}
						type="button"
					>
						<FaLayerGroup /> Student Groups
					</button>
				</nav>
				<div className="sidebar-footer">
					<p className="muted">Spring 2026</p>
					<button className="btn btn-outline" type="button">
						Upgrade
					</button>
				</div>
			</aside>

			<main className="admin-main">
				   <header className="admin-topbar">
					   <div className="topbar-actions">
						   <button
							   className="btn btn-light"
							   type="button"
							   onClick={() => navigate("/login")}
						   >
							   Back to Login
						   </button>
						   <button className="btn btn-light" type="button" onClick={loadData}>
							   Refresh
						   </button>
						   <div className="avatar">AD</div>
					   </div>
				   </header>

				<section className="admin-hero">
					<div>
						<h1>Admin Console</h1>
						
					</div>
					
				</section>

				{error && <div className="alert">{error}</div>}

				{activeSection === "dashboard" && (
					<section className="admin-sections">
						<div className="panel panel-wide">
							<div className="panel-header">
								<h2>System Summary</h2>
								<div className="panel-actions">
									<button className="btn btn-light" type="button" onClick={loadData}>
										Refresh
									</button>
								</div>
							</div>
							
							<div className="stat-cards">
								<div className="stat-card card-blue">
									<p><FaUsers style={{ marginRight: "6px" }}/> Total Users</p>
									<h3>{summary?.totalUsers ?? 0}</h3>
									<span>All roles</span>
								</div>
								<div className="stat-card card-purple">
									<p><FaGraduationCap style={{ marginRight: "6px" }}/> Total Students</p>
									<h3>{summary?.totalStudents ?? 0}</h3>
									<span>Role: STUDENT</span>
								</div>
								<div className="stat-card card-green">
									<p><FaChalkboardTeacher style={{ marginRight: "6px" }}/> Total Lecturers</p>
									<h3>{summary?.totalLecturers ?? 0}</h3>
									<span>Role: LECTURER</span>
								</div>
								<div className="stat-card card-orange">
									<p><FaBook style={{ marginRight: "6px" }}/> Total Courses</p>
									<h3>{summary?.totalCourses ?? 0}</h3>
									<span>Active & planned</span>
								</div>
							</div>
						</div>
					</section>
				)}

				{activeSection === "users" && (
					<section className="admin-sections">
						<div className="panel panel-wide">
							<div className="panel-header">
								<h2>User Management</h2>
								<div className="panel-actions">
									<button className="btn btn-light" type="button" onClick={resetUserForm}>
										Clear
									</button>
								</div>
							</div>
							<div className="panel-actions" style={{ marginBottom: 20, display: "flex", justifyContent: "space-between", width: "100%" }}>
								<div style={{ display: "flex", gap: "12px" }}>
									<select
										value={userRoleFilter}
										onChange={(event) => setUserRoleFilter(event.target.value)}
									>
										<option value="ALL">All roles</option>
										<option value="ADMIN">ADMIN</option>
										<option value="LECTURER">LECTURER</option>
										<option value="STUDENT">STUDENT</option>
									</select>
									<input
										type="text"
										value={userSearch}
										onChange={(event) => setUserSearch(event.target.value)}
										placeholder="Search by code or email"
									/>
								</div>
								<button 
									className="btn btn-primary" 
									type="button" 
									onClick={() => {
										if (isUserFormVisible && !editingUserId) {
											setIsUserFormVisible(false);
										} else {
											resetUserForm();
											setIsUserFormVisible(true);
										}
									}}
								>
									{isUserFormVisible && !editingUserId ? "Close Form" : "Create user"}
								</button>
							</div>
							
							<Modal show={isUserFormVisible} onHide={resetUserForm} centered>
								<Modal.Header closeButton>
									<Modal.Title style={{ fontSize: "16px", fontWeight: 600, color: "#0f172a" }}>
										{editingUserId ? "Edit User" : "Create New User"}
									</Modal.Title>
								</Modal.Header>
								<Modal.Body>
									<form className="form-grid" id="userForm" onSubmit={handleUserSubmit}>
										<div className="form-inline">
											<label>
												Email
												<input
													name="email"
													value={userForm.email}
													onChange={handleUserChange}
													placeholder="user@fpt.edu.vn"
												/>
											</label>
											<label>
												Full name
												<input
													name="fullName"
													value={userForm.fullName}
													onChange={handleUserChange}
													placeholder="Nguyen Van A"
												/>
											</label>
										</div>
										<div className="form-inline" style={{ marginTop: "12px" }}>
											<label>
												Role
												<select name="role" value={userForm.role} onChange={handleUserChange}>
													<option value="ADMIN">ADMIN</option>
													<option value="LECTURER">LECTURER</option>
													<option value="STUDENT">STUDENT</option>
												</select>
											</label>
											<label>
												Code
												<input
													name="code"
													value={userForm.code}
													onChange={handleUserChange}
													placeholder="SE123456 (for STUDENT)"
												/>
											</label>
										</div>
										<div className="form-inline" style={{ marginTop: "12px" }}>
											<label>
												Status
												<select name="status" value={userForm.status} onChange={handleUserChange}>
													<option value="ACTIVE">ACTIVE</option>
													<option value="INACTIVE">INACTIVE</option>
												</select>
											</label>
											<label>
												Password
												<input
													name="password"
													value={userForm.password}
													onChange={handleUserChange}
													placeholder="Reset or set"
													type="password"
												/>
											</label>
										</div>
									</form>
								</Modal.Body>
								<Modal.Footer>
									<button className="btn btn-light" type="button" onClick={resetUserForm}>
										Cancel
									</button>
									<button className="btn btn-primary" type="submit" form="userForm" disabled={userBusy}>
										{editingUserId ? "Update user" : "Create user"}
									</button>
								</Modal.Footer>
							</Modal>

							<div className="table-responsive">
								<table className="data-table">
									<thead>
										<tr>
											<th>User ID</th>
											<th>Name</th>
											<th>Email</th>
											<th>Code</th>
											<th>Role</th>
											<th>Status</th>
											<th>Actions</th>
										</tr>
									</thead>
									<tbody>
										{loading ? (
											<tr>
												<td colSpan={7}>Loading users...</td>
											</tr>
										) : (
											filteredUsers.map((user) => (
												<tr key={user.userId}>
													<td>{user.userId}</td>
													<td>{user.fullName}</td>
													<td>{user.email}</td>
													<td>{user.code || "-"}</td>
													<td>{user.role}</td>
													<td>
														<span
															className={`status-pill ${
																user.status === "ACTIVE" ? "ok" : "warn"
															}`}
														>
															{user.status || "ACTIVE"}
														</span>
													</td>
													<td>
														<button
															className="link-btn"
															type="button"
															onClick={() => handleUserEdit(user)}
														>
															Edit
														</button>
														<button
															className="link-btn"
															type="button"
															onClick={() => handleUserStatusToggle(user)}
														>
															{user.status === "ACTIVE" ? "Deactivate" : "Activate"}
														</button>
														<button
															className="link-btn"
															type="button"
															onClick={() => handleUserDelete(user.userId)}
														>
															Delete
														</button>
													</td>
												</tr>
											))
										)}
									</tbody>
								</table>
							</div>
						</div>
					</section>
				)}


				   {activeSection === "academic" && (
					   <section className="admin-sections">
						   <div className="panel panel-wide">
							   <div className="panel-header">
								   <h2>Academic Management</h2>
								   <div className="panel-actions">
								   </div>
							   </div>
							   <div style={{ display: "flex", flexDirection: "column", gap: "40px" }}>
								   <div>
									   <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "16px" }}>
										   <h3 className="panel-subtitle" style={{ margin: 0, borderBottom: "none" }}>Trimesters</h3>
										   <button 
											   className="btn btn-primary" 
											   type="button" 
											   onClick={() => {
												   resetTrimesterForm();
												   setIsTrimesterFormVisible(true);
											   }}
										   >
											   Create Trimester
										   </button>
									   </div>
									   
									   <Modal show={isTrimesterFormVisible} onHide={resetTrimesterForm} centered>
										   <Modal.Header closeButton>
											   <Modal.Title style={{ fontSize: "16px", fontWeight: 600, color: "#0f172a" }}>
												   {editingTrimesterId ? "Edit Trimester" : "Create New Trimester"}
											   </Modal.Title>
										   </Modal.Header>
										   <Modal.Body>
											   <form className="form-grid" id="trimesterForm" onSubmit={handleTrimesterSubmit}>
												   <label>
													   Name
													   <input
														   name="name"
														   value={trimesterForm.name}
														   onChange={handleTrimesterChange}
														   placeholder="Spring 2026"
													   />
												   </label>
												   <label>
													   Start date
													   <input
														   name="startDate"
														   value={trimesterForm.startDate}
														   onChange={handleTrimesterChange}
														   type="date"
													   />
												   </label>
												   <label>
													   End date
													   <input
														   name="endDate"
														   value={trimesterForm.endDate}
														   onChange={handleTrimesterChange}
														   type="date"
													   />
												   </label>
												   <label>
													   Status
													   <select name="status" value={trimesterForm.status} onChange={handleTrimesterChange}>
														   <option value="ACTIVE">ACTIVE</option>
														   <option value="INACTIVE">INACTIVE</option>
													   </select>
												   </label>
											   </form>
										   </Modal.Body>
										   <Modal.Footer>
											   <button className="btn btn-light" type="button" onClick={resetTrimesterForm}>
												   Cancel
											   </button>
											   <button className="btn btn-primary" type="submit" form="trimesterForm" disabled={trimesterBusy}>
												   {editingTrimesterId ? "Update" : "Create"}
											   </button>
										   </Modal.Footer>
									   </Modal>
									   <div className="table-responsive">
										   <table className="data-table">
											   <thead>
												   <tr>
													   <th>Name</th>
													   <th>Start</th>
													   <th>End</th>
													   <th>Status</th>
													   <th>Actions</th>
												   </tr>
											   </thead>
											   <tbody>
												   {loading ? (
													   <tr>
														   <td colSpan={5}>Loading trimesters...</td>
													   </tr>
												   ) : (
													   trimesters.map((trimester) => (
														   <tr key={trimester.trimesterId}>
															   <td>{trimester.name}</td>
															   <td>{trimester.startDate || "-"}</td>
															   <td>{trimester.endDate || "-"}</td>
															   <td>
																	<span className={`status-pill ${trimester.status === "ACTIVE" ? "ok" : "warn"}`}>
																		{trimester.status || "ACTIVE"}
																	</span>
															   </td>
															   <td>
																   <button
																	   className="link-btn"
																	   type="button"
																	   onClick={() => handleTrimesterEdit(trimester)}
																   >
																	   Edit
																   </button>
																   <button
																	   className="link-btn"
																	   type="button"
																	   onClick={() => handleTrimesterDelete(trimester.trimesterId)}
																   >
																	   Delete
																   </button>
															   </td>
														   </tr>
													   ))
												   )}
											   </tbody>
										   </table>
									   </div>
								   </div>
								   
								   <div>
									   <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "16px", paddingTop: "8px", borderTop: "1px solid #e2e8f0" }}>
										   <h3 className="panel-subtitle" style={{ margin: 0, borderBottom: "none", marginTop: "16px" }}>Courses</h3>
										   <button 
											   className="btn btn-primary" 
											   type="button" 
											   onClick={() => {
												   resetCourseForm();
												   setIsCourseFormVisible(true);
											   }}
										   >
											   Create Course
										   </button>
									   </div>

									   <Modal show={isCourseFormVisible} onHide={resetCourseForm} centered>
										   <Modal.Header closeButton>
											   <Modal.Title style={{ fontSize: "16px", fontWeight: 600, color: "#0f172a" }}>
												   {editingCourseId ? "Edit Course" : "Create New Course"}
											   </Modal.Title>
										   </Modal.Header>
										   <Modal.Body>
											   <form className="form-grid" id="courseForm" onSubmit={handleCourseSubmit}>
												   <label>
													   Trimester ID
													   <input
														   name="trimesterId"
														   value={courseForm.trimesterId}
														   onChange={handleCourseChange}
														   placeholder="1"
													   />
												   </label>
												   <label>
													   Subject ID
													   <input
														   name="subjectId"
														   value={courseForm.subjectId}
														   onChange={handleCourseChange}
														   placeholder="1"
													   />
												   </label>
												   <label>
													   Code
													   <input
														   name="code"
														   value={courseForm.code}
														   onChange={handleCourseChange}
														   placeholder="SE1801"
													   />
												   </label>
												   <label>
													   Name
													   <input
														   name="name"
														   value={courseForm.name}
														   onChange={handleCourseChange}
														   placeholder="SWP391 Class"
													   />
												   </label>
												   <label>
													   Status
													   <select name="status" value={courseForm.status} onChange={handleCourseChange}>
														   <option value="ACTIVE">ACTIVE</option>
														   <option value="INACTIVE">INACTIVE</option>
													   </select>
												   </label>
											   </form>
										   </Modal.Body>
										   <Modal.Footer>
											   <button className="btn btn-light" type="button" onClick={resetCourseForm}>
												   Cancel
											   </button>
											   <button className="btn btn-primary" type="submit" form="courseForm" disabled={courseBusy}>
												   {editingCourseId ? "Update" : "Create"}
											   </button>
										   </Modal.Footer>
									   </Modal>
									   <div className="table-responsive">
										   <table className="data-table">
											   <thead>
												   <tr>
													   <th>Code</th>
													   <th>Name</th>
													   <th>Trimester</th>
													   <th>Status</th>
													   <th>Actions</th>
												   </tr>
											   </thead>
											   <tbody>
												   {loading ? (
													   <tr>
														   <td colSpan={5}>Loading courses...</td>
													   </tr>
												   ) : (
													   courses.map((course) => (
														   <tr key={course.courseId}>
															   <td>{course.code}</td>
															   <td>{course.name}</td>
															   <td>{course.trimesterId ?? "-"}</td>
															   <td>
																	<span className={`status-pill ${course.status === "ACTIVE" ? "ok" : "warn"}`}>
																		{course.status || "ACTIVE"}
																	</span>
															   </td>
															   <td>
																   <button
																	   className="link-btn"
																	   type="button"
																	   onClick={() => handleCourseEdit(course)}
																   >
																	   Edit
																   </button>
																   <button
																	   className="link-btn"
																	   type="button"
																	   onClick={() => handleCourseDelete(course.courseId)}
																   >
																	   Delete
																   </button>
															   </td>
														   </tr>
													   ))
												   )}
											   </tbody>
										   </table>
									   </div>
								   </div>
							   </div>
							   
						   </div>
					   </section>
				   )}

				{activeSection === "assignments" && (
					<section className="admin-sections">
						<div className="panel panel-wide">
							<div className="panel-header">
								<h2>Course Assignment</h2>
								<div className="panel-actions">
									<select
										value={selectedCourseId}
										onChange={(event) => setSelectedCourseId(event.target.value)}
									>
										<option value="">Select course</option>
										{courses.map((course) => (
											<option key={course.courseId} value={course.courseId}>
												{course.code} - {course.name}
											</option>
										))}
									</select>
								</div>
							</div>
							
							<div style={{ display: "flex", flexDirection: "column", gap: "40px" }}>
								<div>
									<h3 className="panel-subtitle">Enroll Student</h3>
									<form className="form-inline" onSubmit={handleAssignStudent}>
										<label>
											Student
											<select
												name="studentId"
												value={assignStudentForm.studentId}
												onChange={handleAssignStudentChange}
												disabled={!selectedCourseId}
											>
												<option value="">Select student</option>
												{students.map((student) => (
													<option key={student.userId} value={student.userId}>
														{student.fullName}
													</option>
												))}
											</select>
										</label>
										<label>
											Enroll status
											<select
												name="enrollStatus"
												value={assignStudentForm.enrollStatus}
												onChange={handleAssignStudentChange}
												disabled={!selectedCourseId}
											>
												<option value="ENROLLED">ENROLLED</option>
												<option value="DROPPED">DROPPED</option>
												<option value="COMPLETED">COMPLETED</option>
											</select>
										</label>
										<div className="form-actions">
											<button className="btn btn-primary" type="submit" disabled={!selectedCourseId || assignmentBusy}>
												Assign
											</button>
										</div>
									</form>
									<div className="table-responsive">
										<table className="data-table">
											<thead>
												<tr>
													<th>Student</th>
													<th>Status</th>
													<th>Actions</th>
												</tr>
											</thead>
											<tbody>
												{assignmentBusy ? (
													<tr>
														<td colSpan={3}>Loading students...</td>
													</tr>
												) : (
													courseStudents.map((item) => (
														<tr key={`${item.courseId}-${item.studentId}`}>
															<td>
																{studentById.get(item.studentId)?.fullName ?? item.studentId}
															</td>
															<td>{item.enrollStatus}</td>
															<td>
																<button
																	className="link-btn"
																	type="button"
																	onClick={() => handleUnassignStudent(item.studentId)}
																>
																	Unassign
																</button>
															</td>
														</tr>
													))
												)}
											</tbody>
										</table>
									</div>
								</div>

								<div>
									<h3 className="panel-subtitle" style={{ paddingTop: "8px", borderTop: "1px solid #e2e8f0" }}>Assign Lecturer</h3>
									<form className="form-inline" onSubmit={handleAssignLecturer}>
										<label>
											Lecturer
											<select
												name="lecturerId"
												value={assignLecturerForm.lecturerId}
												onChange={handleAssignLecturerChange}
												disabled={!selectedCourseId}
											>
												<option value="">Select lecturer</option>
												{lecturers.map((lecturer) => (
													<option key={lecturer.userId} value={lecturer.userId}>
														{lecturer.fullName}
													</option>
												))}
											</select>
										</label>
										<label>
											Role
											<select
												name="roleInCourse"
												value={assignLecturerForm.roleInCourse}
												onChange={handleAssignLecturerChange}
												disabled={!selectedCourseId}
											>
												<option value="MAIN">MAIN</option>
												<option value="ASSIST">ASSIST</option>
											</select>
										</label>
										<div className="form-actions">
											<button className="btn btn-primary" type="submit" disabled={!selectedCourseId || assignmentBusy}>
												Assign
											</button>
										</div>
									</form>
									<div className="table-responsive">
										<table className="data-table">
											<thead>
												<tr>
													<th>Lecturer ID</th>
													<th>Role</th>
													<th>Actions</th>
												</tr>
											</thead>
											<tbody>
												{assignmentBusy ? (
													<tr>
														<td colSpan={3}>Loading lecturers...</td>
													</tr>
												) : (
													courseLecturers.map((item) => (
														<tr key={`${item.courseId}-${item.lecturerId}`}>
															<td>{item.lecturerId}</td>
															<td>{item.roleInCourse}</td>
															<td>
																<button
																	className="link-btn"
																	type="button"
																	onClick={() => handleUnassignLecturer(item.lecturerId)}
																>
																	Unassign
																</button>
															</td>
														</tr>
													))
												)}
											</tbody>
										</table>
									</div>
								</div>
							</div>
						</div>
					</section>
				)}

				{activeSection === "groups" && (
					<section className="admin-sections">
						<div className="panel panel-wide">
							<div className="panel-header">
								<h2>Manage Student Groups</h2>
								<div className="panel-actions">
									<button 
										className="btn btn-primary" 
										type="button" 
										onClick={() => {
											resetTeamForm();
											setIsTeamFormVisible(true);
										}}
									>
										Create Team
									</button>
								</div>
							</div>

							<Modal show={isTeamFormVisible} onHide={resetTeamForm} centered>
								<Modal.Header closeButton>
									<Modal.Title style={{ fontSize: "16px", fontWeight: 600, color: "#0f172a" }}>
										{editingTeamId ? "Edit Team" : "Create New Team"}
									</Modal.Title>
								</Modal.Header>
								<Modal.Body>
									<form className="form-grid" id="teamForm" onSubmit={handleTeamSubmit}>
										<label>
											Team name
											<input
												name="teamName"
												value={teamForm.teamName}
												onChange={handleTeamChange}
												placeholder="Group A - Capstone"
											/>
										</label>
										<label>
											Course ID
											<input
												name="courseId"
												value={teamForm.courseId}
												onChange={handleTeamChange}
												placeholder="1"
											/>
										</label>
									</form>
								</Modal.Body>
								<Modal.Footer>
									<button className="btn btn-light" type="button" onClick={resetTeamForm}>
										Cancel
									</button>
									<button className="btn btn-primary" type="submit" form="teamForm" disabled={teamBusy}>
										{editingTeamId ? "Update team" : "Create team"}
									</button>
								</Modal.Footer>
							</Modal>

							<div className="table-responsive">
								<table className="data-table">
									<thead>
										<tr>
											<th>Team</th>
											<th>Course ID</th>
											<th>Actions</th>
										</tr>
									</thead>
									<tbody>
										{loading ? (
											<tr>
												<td colSpan={3}>Loading teams...</td>
											</tr>
										) : (
											teams.map((team) => (
												<tr key={team.teamId}>
													<td>{team.teamName}</td>
													<td>{team.courseId ?? "-"}</td>
													<td>
														<button
															className="link-btn"
															type="button"
															onClick={() => handleTeamEdit(team)}
														>
															Edit
														</button>
														<button
															className="link-btn"
															type="button"
															onClick={() => handleTeamDelete(team.teamId)}
														>
															Delete
														</button>
													</td>
												</tr>
											))
										)}
									</tbody>
								</table>
							</div>
						</div>
					</section>
				)}

				   {activeSection === "integrations" && (
					   <section className="admin-sections">
						   <div className="panel panel-wide">
							   <div className="panel-header">
								   <h2>Integration Configuration</h2>
							   </div>
							   
							   {integrationMessage && (
								   <div className="panel-note">{integrationMessage}</div>
							   )}
							   <div className="integration-split">
								   <div className="integration-col">
									   <h3 className="panel-subtitle">Jira Config</h3>
									   <form className="form-inline" onSubmit={handleJiraSubmit}>
										   <label>
											   Project ID
											   <input
												   name="projectId"
												   value={jiraForm.projectId}
												   onChange={handleJiraChange}
												   placeholder="1"
											   />
										   </label>
										   <label>
											   Jira Base URL
											   <input
												   name="jiraBaseUrl"
												   value={jiraForm.jiraBaseUrl}
												   onChange={handleJiraChange}
												   placeholder="https://your-domain.atlassian.net"
											   />
										   </label>
										   <label>
											   Project Key
											   <input
												   name="jiraProjectKey"
												   value={jiraForm.jiraProjectKey}
												   onChange={handleJiraChange}
												   placeholder="SWP"
											   />
										   </label>
										   <label>
											   Email
											   <input
												   name="email"
												   value={jiraForm.email}
												   onChange={handleJiraChange}
												   placeholder="admin@company.com"
											   />
										   </label>
										   <label>
											   API Token
											   <input
												   name="apiToken"
												   type="password"
												   value={jiraForm.apiToken}
												   onChange={handleJiraChange}
												   placeholder="Jira token"
											   />
										   </label>
										   <label>
											   Status
											   <select
												   name="status"
												   value={jiraForm.status}
												   onChange={handleJiraChange}
											   >
												   <option value="ACTIVE">ACTIVE</option>
												   <option value="INACTIVE">INACTIVE</option>
											   </select>
										   </label>
										   <div className="form-actions">
											   <button
												   className="btn btn-primary"
												   type="submit"
												   disabled={integrationBusy}
											   >
												   Save Jira Config
											   </button>
											   <button
												   className="btn btn-light"
												   type="button"
												   onClick={resetJiraForm}
											   >
												   Clear
											   </button>
										   </div>
									   </form>
								   </div>
								   <div className="integration-divider" />
								   <div className="integration-col">
									   <h3 className="panel-subtitle">GitHub Repository</h3>
									   <form className="form-inline" onSubmit={handleGithubRepoSubmit}>
										   <label>
											   Project ID
											   <input
												   name="projectId"
												   value={githubRepoForm.projectId}
												   onChange={handleGithubRepoChange}
												   placeholder="1"
											   />
										   </label>
										   <label>
											   Repo URL
											   <input
												   name="repoUrl"
												   value={githubRepoForm.repoUrl}
												   onChange={handleGithubRepoChange}
												   placeholder="https://github.com/org/repo"
											   />
										   </label>
										   <label>
											   Default Branch
											   <input
												   name="defaultBranch"
												   value={githubRepoForm.defaultBranch}
												   onChange={handleGithubRepoChange}
												   placeholder="main"
											   />
										   </label>
										   <label>
											   API Token
											   <input
												   name="apiToken"
												   type="password"
												   value={githubRepoForm.apiToken}
												   onChange={handleGithubRepoChange}
												   placeholder="GitHub token"
											   />
										   </label>
										   <div className="form-actions">
											   <button
												   className="btn btn-primary"
												   type="submit"
												   disabled={integrationBusy}
											   >
												   Link Repository
											   </button>
											   <button
												   className="btn btn-light"
												   type="button"
												   onClick={resetGithubRepoForm}
											   >
												   Clear
											   </button>
										   </div>
									   </form>

									   <h3 className="panel-subtitle" style={{ marginTop: 20 }}>
										   Update GitHub Token
									   </h3>
									   <form className="form-inline" onSubmit={handleGithubTokenSubmit}>
										   <label>
											   Repo ID
											   <input
												   name="repoId"
												   value={githubTokenForm.repoId}
												   onChange={handleGithubTokenChange}
												   placeholder="1"
											   />
										   </label>
										   <label>
											   New API Token
											   <input
												   name="apiToken"
												   type="password"
												   value={githubTokenForm.apiToken}
												   onChange={handleGithubTokenChange}
												   placeholder="New token"
											   />
										   </label>
										   <div className="form-actions">
											   <button
												   className="btn btn-primary"
												   type="submit"
												   disabled={integrationBusy}
											   >
												   Update Token
											   </button>
											   <button
												   className="btn btn-light"
												   type="button"
												   onClick={resetGithubTokenForm}
											   >
												   Clear
											   </button>
										   </div>
									   </form>
								   </div>
							   </div>
						   </div>
					   </section>
				   )}
			</main>
		</div>
	);
}
