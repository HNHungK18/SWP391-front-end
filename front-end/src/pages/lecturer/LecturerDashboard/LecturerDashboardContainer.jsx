import { useEffect, useState } from "react";
import { lecturerApi } from "../../../api/lecturerApi";
import LecturerDashboard from "./LecturerDashboardForm";
import { useAuth } from "../../../context/AuthContext";
import { useNavigate } from "react-router-dom";
import StudentForm from "./StudentForm";
import ConfirmDeleteModal from "./ConfirmDeleteModal";

export default function LecturerDashboardContainer() {
  const { logout, user } = useAuth();
  const navigate = useNavigate();
  const [groups, setGroups] = useState([]);
  const [selectedGroup, setSelectedGroup] = useState(null);
  const [students, setStudents] = useState([]);
  const [requirements, setRequirements] = useState([]);
  const [progressReports, setProgressReports] = useState([]);
  const [commitStats, setCommitStats] = useState([]);
  const [projectId, setProjectId] = useState(null);
  const [project, setProject] = useState(null);
  const [tasks, setTasks] = useState([]);
  const [showForm, setShowForm] = useState(false);
  const [selectedStudent, setSelectedStudent] = useState(null);
  const [showDeleteModal, setShowDeleteModal] = useState(false);
  const [studentToDelete, setStudentToDelete] = useState(null);
  const [selectedTaskStatus, setSelectedTaskStatus] = useState("ALL_STATUS");

  const handleLogout = () => {
    logout();
    navigate("/login");
  };

  /* Load courses → teams */
  useEffect(() => {
    lecturerApi
      .getCourses()
      .then((res) => {
        const courses = res.data;

        if (courses.length === 0) return;

        const firstCourseId = courses[0].courseId;

        lecturerApi.getTeamsByCourse(firstCourseId).then((teamRes) => {
          setGroups(teamRes.data);

          if (teamRes.data.length > 0) {
            setSelectedGroup(teamRes.data[0]);
          }
        });
      })
      .catch((err) => console.error(err));
  }, []);

  /* When a team is selected */
  useEffect(() => {
    if (!selectedGroup) return;

    const teamId = selectedGroup.teamId;

    setStudents([]);
    setRequirements([]);
    setProgressReports([]);
    setCommitStats([]);
    setTasks([]);
    setProjectId(null);
    setProject(null);

    /* Get team members */
    lecturerApi
      .getTeamMembers(teamId)
      .then((res) => setStudents(res.data))
      .catch((err) => console.error(err));

    /* Get project of team */
    lecturerApi
      .getProjectByTeam(teamId)
      .then((res) => {
        const project = res.data;
        setProjectId(project.projectId);
        setProject(project);
      })
      .catch((err) => console.error(err));
  }, [selectedGroup]);

  /* When projectId is available */
  useEffect(() => {
    if (!projectId) return;

    /* Jira tasks */
    lecturerApi
      .getRequirements(projectId)
      .then((res) => setRequirements(res.data))
      .catch((err) => console.error(err));

    /* Progress reports */
    lecturerApi
      .getProgressReports(projectId)
      .then((res) => setProgressReports(res.data))
      .catch((err) => console.error(err));

    /* Github commits */
    lecturerApi
      .getCommits(projectId)
      .then((res) => setCommitStats(res.data))
      .catch((err) => console.error(err));
  }, [projectId]);

  useEffect(() => {
    if (!projectId) return;

    lecturerApi
      .getProjectTasks(projectId)
      .then((res) => setTasks(res.data))
      .catch((err) => console.error(err));
  }, [projectId]);

  const handleAddStudent = () => {
  setSelectedStudent(null);
  setShowForm(true);
};

const handleEditStudent = (student) => {
  setSelectedStudent(student);
  setShowForm(true);
};

const handleSubmitStudent = async (data) => {
  try {
    if (selectedStudent) {
      
      const payload = {
        status: data.status,
        memberRole: data.memberRole,
      };

      await lecturerApi.updateTeamMember(
        selectedGroup.teamId,
        selectedStudent.userId,
        payload
      );

    } else {
      const ids = (data.studentIds || "")
        .split(",")
        .map((id) => id.trim())
        .filter((id) => id !== "")
        .map(Number)
        .filter((id) => !Number.isNaN(id));

      if (ids.length === 0) {
        throw new Error("No valid student IDs provided");
      }

      const payload = {
        studentIds: ids,
      };

      await lecturerApi.addStudentsToTeam(
        selectedGroup.teamId,
        payload.studentIds
      );
    }

    
    const res = await lecturerApi.getTeamMembers(selectedGroup.teamId);
    setStudents(res.data);

    setShowForm(false);

  } catch (err) {
    console.error(err);
  }
};

  const handleOpenDelete = (student) => {
    setStudentToDelete(student);
    setShowDeleteModal(true);
  };

  const handleConfirmDelete = async () => {
    try {
      await lecturerApi.removeStudentFromTeam(
        selectedGroup.teamId,
        studentToDelete.userId,
      );

      const res = await lecturerApi.getTeamMembers(selectedGroup.teamId);
      setStudents(res.data);

      setShowDeleteModal(false);
      setStudentToDelete(null);
    } catch (err) {
      console.error(err);
    }
  };

  const handleSyncGithub = async () => {
    try {
      if (!projectId) {
        console.error("No project selected");
        return;
      }
      
      await lecturerApi.syncGithub(projectId);
      
      // Refresh commit stats after syncing
      const res = await lecturerApi.getCommits(projectId);
      setCommitStats(res.data);
    } catch (err) {
      console.error("Failed to sync GitHub:", err);
    }
  };

  return (
    <>
      <LecturerDashboard
        lecturer={user}
        project={project}
        groups={groups}
        selectedGroup={selectedGroup}
        onSelectGroup={setSelectedGroup}
        students={students}
        requirements={requirements}
        progressReports={progressReports}
        commitStats={commitStats}
        onLogout={handleLogout}
        tasks={tasks}
        onAddStudent={handleAddStudent}
        onEditStudent={handleEditStudent}
        onOpenDelete={handleOpenDelete}
        selectedTaskStatus={selectedTaskStatus}
        onTaskStatusChange={setSelectedTaskStatus}
        onSyncGithub={handleSyncGithub}
      />

      <StudentForm
        show={showForm}
        onHide={() => setShowForm(false)}
        onSubmit={handleSubmitStudent}
        initialData={selectedStudent}
      />

      <ConfirmDeleteModal
        show={showDeleteModal}
        onHide={() => setShowDeleteModal(false)}
        onConfirm={handleConfirmDelete}
        student={studentToDelete}
      />
    </>
  );
}
