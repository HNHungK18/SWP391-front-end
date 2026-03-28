import { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import {
  Alert,
  Badge,
  Button,
  Card,
  Col,
  Container,
  Form,
  Nav,
  ProgressBar,
  Row,
  Tab,
  Table,
} from "react-bootstrap";
import {
  FaCodeBranch,
  FaFileExport,
  FaProjectDiagram,
  FaTasks,
  FaUsers,
} from "react-icons/fa";
import studentApi from "../../../api/studentApi";
import "./LeaderDashboard.css";

const emptyRequirementForm = {
  title: "",
  description: "",
  priority: "MEDIUM",
  status: "TODO",
};

const emptyReportForm = {
  weekNo: "",
  summary: "",
  nextPlan: "",
  risks: "",
};

export default function LeaderDashboard() {
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState("team");
  const [team, setTeam] = useState(null);
  const [members, setMembers] = useState([]);
  const [project, setProject] = useState(null);
  const [tasks, setTasks] = useState([]);
  const [requirements, setRequirements] = useState([]);
  const [jiraIssues, setJiraIssues] = useState([]);
  const [githubCommits, setGithubCommits] = useState([]);
  const [githubStats, setGithubStats] = useState(null);
  const [repoId, setRepoId] = useState("");
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const [requirementForm, setRequirementForm] = useState(emptyRequirementForm);
  const [editingRequirementId, setEditingRequirementId] = useState(null);
  const [reportForm, setReportForm] = useState(emptyReportForm);

  const projectId = project?.projectId;

  const loadDashboard = async () => {
    setLoading(true);
    setError("");
    try {
      const [teamRes, membersRes, projectRes, tasksRes] = await Promise.all([
        studentApi.getLeaderTeam(),
        studentApi.getLeaderTeamMembers(),
        studentApi.getLeaderAssignedProject(),
        studentApi.getTasks(),
      ]);

      const loadedTeam = teamRes.data || null;
      const loadedMembers = membersRes.data || [];
      const loadedProject = projectRes.data || null;

      setTeam(loadedTeam);
      setMembers(loadedMembers);
      setProject(loadedProject);

      const allTasks = tasksRes.data || [];
      const filteredTasks = loadedProject?.projectId
        ? allTasks.filter((item) => item.projectId === loadedProject.projectId)
        : allTasks;
      setTasks(filteredTasks);

      if (loadedProject?.projectId) {
        const requirementsRes = await studentApi.getLeaderRequirements(
          loadedProject.projectId
        );
        setRequirements(requirementsRes.data || []);
      } else {
        setRequirements([]);
      }
    } catch (err) {
      setError("Unable to load leader dashboard data.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadDashboard();
  }, []);

  const summary = useMemo(() => {
    const totalTasks = tasks.length;
    const doneTasks = tasks.filter((item) => item.status === "DONE").length;
    const inProgressTasks = tasks.filter(
      (item) => item.status === "IN_PROGRESS"
    ).length;
    const completionPercent =
      totalTasks > 0 ? Math.round((doneTasks / totalTasks) * 100) : 0;

    return {
      totalTasks,
      doneTasks,
      inProgressTasks,
      completionPercent,
      totalMembers: members.length,
      totalRequirements: requirements.length,
      totalCommits: githubCommits.length,
    };
  }, [tasks, members, requirements, githubCommits]);

  const contributionRows = useMemo(() => {
    const commitsByAuthor = githubStats?.commitsByAuthor || {};

    return members.map((member) => {
      const memberTasks = tasks.filter(
        (task) => String(task.assigneeStudentId) === String(member.studentId)
      );
      const completedTasks = memberTasks.filter(
        (task) => task.status === "DONE"
      ).length;
      const commitCount =
        Number(
          commitsByAuthor[member.email] ||
            commitsByAuthor[member.fullName] ||
            commitsByAuthor[member.studentId]
        ) || 0;
      return {
        studentId: member.studentId,
        fullName: member.fullName,
        email: member.email,
        completedTasks,
        assignedTasks: memberTasks.length,
        commitCount,
      };
    });
  }, [members, tasks, githubStats]);

  const handleRequirementChange = (event) => {
    const { name, value } = event.target;
    setRequirementForm((prev) => ({ ...prev, [name]: value }));
  };

  const resetRequirementForm = () => {
    setRequirementForm(emptyRequirementForm);
    setEditingRequirementId(null);
  };

  const handleRequirementSubmit = async (event) => {
    event.preventDefault();
    if (!projectId || !requirementForm.title.trim()) {
      setError("Project and requirement title are required.");
      return;
    }

    setBusy(true);
    setError("");
    setSuccess("");
    try {
      const payload = {
        projectId,
        title: requirementForm.title.trim(),
        description: requirementForm.description.trim(),
        priority: requirementForm.priority,
        status: requirementForm.status,
      };

      if (editingRequirementId) {
        await studentApi.updateLeaderRequirement(editingRequirementId, payload);
      } else {
        await studentApi.createLeaderRequirement(payload);
      }

      resetRequirementForm();
      const requirementsRes = await studentApi.getLeaderRequirements(projectId);
      setRequirements(requirementsRes.data || []);
      setSuccess("Requirement saved successfully.");
    } catch (err) {
      setError("Unable to save requirement.");
    } finally {
      setBusy(false);
    }
  };

  const handleRequirementEdit = (item) => {
    setEditingRequirementId(item.requirementId);
    setRequirementForm({
      title: item.title || "",
      description: item.description || "",
      priority: item.priority || "MEDIUM",
      status: item.status || "TODO",
    });
  };

  const handleRequirementDelete = async (requirementId) => {
    setBusy(true);
    setError("");
    setSuccess("");
    try {
      await studentApi.deleteLeaderRequirement(requirementId);
      if (projectId) {
        const requirementsRes = await studentApi.getLeaderRequirements(projectId);
        setRequirements(requirementsRes.data || []);
      }
      setSuccess("Requirement deleted.");
    } catch (err) {
      setError("Unable to delete requirement.");
    } finally {
      setBusy(false);
    }
  };

  const loadJiraIssues = async () => {
    if (!projectId) {
      setError("No project assigned to this team.");
      return;
    }
    setBusy(true);
    setError("");
    try {
      const res = await studentApi.getLeaderJiraTasks(projectId);
      setJiraIssues(res.data || []);
    } catch (err) {
      setError("Unable to load Jira issues.");
    } finally {
      setBusy(false);
    }
  };

  const handleJiraSync = async () => {
    if (!projectId) {
      setError("No project assigned to this team.");
      return;
    }
    setBusy(true);
    setError("");
    setSuccess("");
    try {
      await studentApi.syncLeaderJiraTasks(projectId);
      await loadJiraIssues();
      setSuccess("Jira issues synced successfully.");
    } catch (err) {
      setError("Unable to sync Jira issues.");
    } finally {
      setBusy(false);
    }
  };

  const handleJiraSyncAll = async () => {
    if (!projectId) {
      setError("No project assigned to this team.");
      return;
    }
    setBusy(true);
    setError("");
    setSuccess("");
    try {
      await studentApi.syncAllLeaderJiraTasks(projectId);
      await loadJiraIssues();
      setSuccess("All Jira issues synced successfully.");
    } catch (err) {
      setError("Unable to sync all Jira issues.");
    } finally {
      setBusy(false);
    }
  };

  const loadGithubData = async () => {
    if (!repoId) {
      setError("Please enter Repo ID.");
      return;
    }
    setBusy(true);
    setError("");
    try {
      const [statsRes, commitsRes] = await Promise.all([
        studentApi.getLeaderGithubStats(repoId),
        studentApi.getLeaderGithubCommits(repoId),
      ]);
      setGithubStats(statsRes.data || null);
      setGithubCommits(commitsRes.data || []);
    } catch (err) {
      setError("Unable to load GitHub data.");
    } finally {
      setBusy(false);
    }
  };

  const handleGithubSync = async () => {
    if (!repoId) {
      setError("Please enter Repo ID.");
      return;
    }
    setBusy(true);
    setError("");
    setSuccess("");
    try {
      await studentApi.syncLeaderGithubCommits(repoId);
      await loadGithubData();
      setSuccess("GitHub commits synced successfully.");
    } catch (err) {
      setError("Unable to sync GitHub commits.");
    } finally {
      setBusy(false);
    }
  };

  const handleReportChange = (event) => {
    const { name, value } = event.target;
    setReportForm((prev) => ({ ...prev, [name]: value }));
  };

  const handleSubmitReport = (event) => {
    event.preventDefault();
    if (!reportForm.weekNo || !reportForm.summary.trim()) {
      setError("Week number and summary are required.");
      return;
    }

    const content = [
      `Team Weekly Progress Report`,
      `Team: ${team?.teamName || "N/A"}`,
      `Project ID: ${projectId || "N/A"}`,
      `Week: ${reportForm.weekNo}`,
      "",
      "Summary",
      reportForm.summary,
      "",
      "Next Plan",
      reportForm.nextPlan || "-",
      "",
      "Risks",
      reportForm.risks || "-",
      "",
      `Task Completion: ${summary.completionPercent}%`,
      `Total Tasks: ${summary.totalTasks}`,
      `Total Requirements: ${summary.totalRequirements}`,
    ].join("\n");

    const blob = new Blob([content], { type: "text/plain;charset=utf-8" });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = `weekly-report-week-${reportForm.weekNo}.txt`;
    document.body.appendChild(link);
    link.click();
    link.remove();
    URL.revokeObjectURL(url);

    setSuccess(
      "Progress report exported locally."
    );
    setReportForm(emptyReportForm);
  };

  const handleExportSrs = async () => {
    if (!projectId) {
      setError("No project assigned to this team.");
      return;
    }
    setBusy(true);
    setError("");
    setSuccess("");
    try {
      const response = await studentApi.exportLeaderSrs(projectId);
      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement("a");
      link.href = url;
      link.setAttribute("download", `Project_${projectId}_SRS.md`);
      document.body.appendChild(link);
      link.click();
      link.parentNode.removeChild(link);
      window.URL.revokeObjectURL(url);
      setSuccess("SRS document exported successfully.");
    } catch (err) {
      setError("Unable to export SRS document.");
    } finally {
      setBusy(false);
    }
  };

  const getTaskStatusBadge = (status) => {
    const variants = {
      DONE: "success",
      IN_PROGRESS: "primary",
      TODO: "secondary",
    };
    return <Badge bg={variants[status] || "secondary"}>{status || "N/A"}</Badge>;
  };

  const getRequirementPriorityBadge = (priority) => {
    const variants = {
      CRITICAL: "danger",
      HIGH: "warning",
      MEDIUM: "info",
      LOW: "secondary",
    };
    return <Badge bg={variants[priority] || "secondary"}>{priority || "N/A"}</Badge>;
  };

  return (
    <div className="leader-dashboard">
      <Container fluid className="py-4">
        <Row className="align-items-center mb-4">
          <Col xs={12}>
            <div className="ld-title" style={{ display: 'flex', flexDirection: 'column', alignItems: 'center' }}>
              <div className="ld-title__badge">Leader</div>
              <h1>Team Leader Dashboard</h1>
            </div>
            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 12, marginTop: 8 }}>
              <Button variant="outline-secondary" onClick={() => navigate("/login")}> 
                Back to Login
              </Button>
              <Button className="ld-export-btn" onClick={loadDashboard} disabled={busy}>
                Refresh
              </Button>
            </div>
          </Col>
        </Row>

        <Row className="g-3 mb-4">
          <Col md={3}>
            <Card className="ld-card">
              <Card.Body>
                <div className="ld-card__header">
                  <span className="ld-icon people"><FaUsers /></span>
                  <div>
                    <div className="ld-card__title">Team Members</div>
                    <div className="ld-card__value">{summary.totalMembers}</div>
                  </div>
                </div>
              </Card.Body>
            </Card>
          </Col>
          <Col md={3}>
            <Card className="ld-card">
              <Card.Body>
                <div className="ld-card__header">
                  <span className="ld-icon tasks"><FaTasks /></span>
                  <div>
                    <div className="ld-card__title">Task Progress</div>
                    <div className="ld-card__value">{summary.completionPercent}%</div>
                  </div>
                </div>
                <ProgressBar className="ld-progress" now={summary.completionPercent} />
              </Card.Body>
            </Card>
          </Col>
          <Col md={3}>
            <Card className="ld-card">
              <Card.Body>
                <div className="ld-card__header">
                  <span className="ld-icon tasks"><FaProjectDiagram /></span>
                  <div>
                    <div className="ld-card__title">Requirements</div>
                    <div className="ld-card__value">{summary.totalRequirements}</div>
                  </div>
                </div>
              </Card.Body>
            </Card>
          </Col>
          <Col md={3}>
            <Card className="ld-card">
              <Card.Body>
                <div className="ld-card__header">
                  <span className="ld-icon commits"><FaCodeBranch /></span>
                  <div>
                    <div className="ld-card__title">Commits</div>
                    <div className="ld-card__value">{summary.totalCommits}</div>
                  </div>
                </div>
              </Card.Body>
            </Card>
          </Col>
        </Row>

        {error && <Alert variant="danger">{error}</Alert>}
        {success && <Alert variant="success">{success}</Alert>}

        <Card className="ld-surface">
          <Card.Body>
            <Tab.Container activeKey={activeTab} onSelect={(key) => setActiveTab(key || "team")}>
              <Nav className="ld-tabs" variant="pills">
                <Nav.Item><Nav.Link eventKey="team">1. Team Management</Nav.Link></Nav.Item>
                <Nav.Item><Nav.Link eventKey="requirements">2. Requirement Management</Nav.Link></Nav.Item>
                <Nav.Item><Nav.Link eventKey="progress">3. Progress Tracking</Nav.Link></Nav.Item>
                <Nav.Item><Nav.Link eventKey="contributions">4. Contribution Monitoring</Nav.Link></Nav.Item>
                <Nav.Item><Nav.Link eventKey="jira">5. Jira Integration</Nav.Link></Nav.Item>
                <Nav.Item><Nav.Link eventKey="github">6. GitHub Monitoring</Nav.Link></Nav.Item>
                <Nav.Item><Nav.Link eventKey="reporting">7. Reporting</Nav.Link></Nav.Item>
              </Nav>

              <Tab.Content className="mt-3">
                <Tab.Pane eventKey="team">
                  <Row className="g-3 mb-3">
                    <Col md={6}>
                      <Card className="ld-card h-100">
                        <Card.Body>
                          <h4 className="ld-section-title">Team Overview</h4>
                          <p className="ld-section-subtitle mb-2">View team and members.</p>
                          <div><strong>Team ID:</strong> {team?.teamId || "-"}</div>
                          <div><strong>Team Name:</strong> {team?.teamName || "-"}</div>
                          <div><strong>Course ID:</strong> {team?.courseId || "-"}</div>
                          <div><strong>Project ID:</strong> {projectId || "-"}</div>
                        </Card.Body>
                      </Card>
                    </Col>
                    <Col md={6}>
                      <Card className="ld-card h-100">
                        <Card.Body>
                          <h4 className="ld-section-title">Member Stats</h4>
                          <p className="ld-section-subtitle mb-2">Active members and roles.</p>
                          <div><strong>Total Members:</strong> {members.length}</div>
                          <div>
                            <strong>Leaders:</strong>{" "}
                            {members.filter((m) => m.memberRole === "LEADER").length}
                          </div>
                        </Card.Body>
                      </Card>
                    </Col>
                  </Row>

                  <div className="ld-table-center">
                    <Table hover responsive className="ld-table" style={{ width: '80%', tableLayout: 'fixed', margin: 0 }}>
                      <colgroup>
                        <col style={{ width: '15%' }} />
                        <col style={{ width: '25%' }} />
                        <col style={{ width: '30%' }} />
                        <col style={{ width: '15%' }} />
                        <col style={{ width: '15%' }} />
                      </colgroup>
                      <thead>
                        <tr>
                          <th>Student ID</th>
                          <th>Name</th>
                          <th>Email</th>
                          <th>Role</th>
                          <th>Status</th>
                        </tr>
                      </thead>
                      <tbody>
                        {loading ? (
                          <tr><td colSpan={5}>Loading team members...</td></tr>
                        ) : (
                          members.map((member) => (
                            <tr key={member.studentId}>
                              <td>{member.studentId}</td>
                              <td>{member.fullName}</td>
                              <td>{member.email}</td>
                              <td>{member.memberRole || "MEMBER"}</td>
                              <td>{member.status || "ACTIVE"}</td>
                            </tr>
                          ))
                        )}
                      </tbody>
                    </Table>
                  </div>
                </Tab.Pane>

                <Tab.Pane eventKey="requirements">
                  <h4 className="ld-section-title">View And Break Down Requirements</h4>
                  <Form className="mb-3" onSubmit={handleRequirementSubmit}>
                    <Row className="g-3">
                      <Col md={3}>
                        <Form.Label>Title</Form.Label>
                        <Form.Control
                          name="title"
                          value={requirementForm.title}
                          onChange={handleRequirementChange}
                          placeholder="Build task board"
                        />
                      </Col>
                      <Col md={3}>
                        <Form.Label>Description</Form.Label>
                        <Form.Control
                          name="description"
                          value={requirementForm.description}
                          onChange={handleRequirementChange}
                          placeholder="Break requirement into small tasks"
                        />
                      </Col>
                      <Col md={2}>
                        <Form.Label>Priority</Form.Label>
                        <Form.Select
                          name="priority"
                          value={requirementForm.priority}
                          onChange={handleRequirementChange}
                        >
                          <option value="CRITICAL">CRITICAL</option>
                          <option value="HIGH">HIGH</option>
                          <option value="MEDIUM">MEDIUM</option>
                          <option value="LOW">LOW</option>
                        </Form.Select>
                      </Col>
                      <Col md={2}>
                        <Form.Label>Status</Form.Label>
                        <Form.Select
                          name="status"
                          value={requirementForm.status}
                          onChange={handleRequirementChange}
                        >
                          <option value="TODO">TODO</option>
                          <option value="IN_PROGRESS">IN_PROGRESS</option>
                          <option value="DONE">DONE</option>
                        </Form.Select>
                      </Col>
                      <Col md={2} className="d-flex align-items-end gap-2">
                        <Button type="submit" className="w-100" disabled={busy}>
                          {editingRequirementId ? "Save" : "Add"}
                        </Button>
                        {editingRequirementId && (
                          <Button variant="light" onClick={resetRequirementForm} type="button">
                            Cancel
                          </Button>
                        )}
                      </Col>
                    </Row>
                  </Form>

                  <Table hover responsive className="ld-table">
                    <thead>
                      <tr>
                        <th>ID</th>
                        <th>Title</th>
                        <th>Description</th>
                        <th>Priority</th>
                        <th>Status</th>
                        <th>Actions</th>
                      </tr>
                    </thead>
                    <tbody>
                      {requirements.map((item) => (
                        <tr key={item.requirementId}>
                          <td>{item.requirementId}</td>
                          <td>{item.title}</td>
                          <td>{item.description}</td>
                          <td>{getRequirementPriorityBadge(item.priority)}</td>
                          <td>{getTaskStatusBadge(item.status)}</td>
                          <td>
                            <Button
                              variant="link"
                              className="p-0 me-2"
                              onClick={() => handleRequirementEdit(item)}
                            >
                              Edit
                            </Button>
                            <Button
                              variant="link"
                              className="p-0 text-danger"
                              onClick={() => handleRequirementDelete(item.requirementId)}
                            >
                              Delete
                            </Button>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </Table>
                </Tab.Pane>

                <Tab.Pane eventKey="progress">
                  <h4 className="ld-section-title">Monitor Team Progress</h4>
                  <Row className="g-3 mb-3">
                    <Col md={6}>
                      <Card className="ld-card h-100">
                        <Card.Body>
                          <div className="ld-card__title">Task Completion</div>
                          <div className="ld-card__value">{summary.completionPercent}%</div>
                          <ProgressBar className="ld-progress" now={summary.completionPercent} />
                          <div className="ld-subtext mt-2">
                            Done: {summary.doneTasks} / {summary.totalTasks}
                          </div>
                        </Card.Body>
                      </Card>
                    </Col>
                    <Col md={6}>
                      <Card className="ld-card h-100">
                        <Card.Body>
                          <div className="ld-card__title">Active Work</div>
                          <div className="ld-card__value">{summary.inProgressTasks}</div>
                          <div className="ld-subtext">Tasks currently in progress</div>
                        </Card.Body>
                      </Card>
                    </Col>
                  </Row>

                  <Table hover responsive className="ld-table">
                    <thead>
                      <tr>
                        <th>Task ID</th>
                        <th>Title</th>
                        <th>Assignee</th>
                        <th>Status</th>
                        <th>Due Date</th>
                      </tr>
                    </thead>
                    <tbody>
                      {tasks.map((task) => {
                        const assignee = members.find(
                          (item) => String(item.studentId) === String(task.assigneeStudentId)
                        );
                        return (
                          <tr key={task.taskId}>
                            <td>{task.taskId}</td>
                            <td>{task.title}</td>
                            <td>{assignee?.fullName || "Unassigned"}</td>
                            <td>{getTaskStatusBadge(task.status)}</td>
                            <td>{task.dueDate || "-"}</td>
                          </tr>
                        );
                      })}
                    </tbody>
                  </Table>
                </Tab.Pane>

                <Tab.Pane eventKey="contributions">
                  <h4 className="ld-section-title">Analyze Member Contributions</h4>
                  <Table hover responsive className="ld-table">
                    <thead>
                      <tr>
                        <th>Student</th>
                        <th>Email</th>
                        <th>Completed Tasks</th>
                        <th>Assigned Tasks</th>
                        <th>Commits</th>
                      </tr>
                    </thead>
                    <tbody>
                      {contributionRows.map((row) => (
                        <tr key={row.studentId}>
                          <td>{row.fullName}</td>
                          <td>{row.email}</td>
                          <td>{row.completedTasks}</td>
                          <td>{row.assignedTasks}</td>
                          <td>{row.commitCount}</td>
                        </tr>
                      ))}
                    </tbody>
                  </Table>
                </Tab.Pane>

                <Tab.Pane eventKey="jira">
                  <h4 className="ld-section-title">Sync And Track Jira Issues</h4>
                  <div className="d-flex gap-2 mb-3">
                    <Button onClick={loadJiraIssues} variant="outline-primary" disabled={busy || !projectId}>
                      Load Issues
                    </Button>
                    <Button onClick={handleJiraSync} disabled={busy || !projectId}>
                      Sync Jira
                    </Button>
                    <Button onClick={handleJiraSyncAll} variant="secondary" disabled={busy || !projectId}>
                      Sync All Jira
                    </Button>
                  </div>
                  <Table hover responsive className="ld-table">
                    <thead>
                      <tr>
                        <th>Key</th>
                        <th>Summary</th>
                        <th>Status</th>
                        <th>Assignee</th>
                        <th>Due Date</th>
                      </tr>
                    </thead>
                    <tbody>
                      {jiraIssues.length === 0 ? (
                        <tr><td colSpan={5}>No Jira issues loaded.</td></tr>
                      ) : (
                        jiraIssues.map((issue) => (
                          <tr key={issue.key || issue.id}>
                            <td>{issue.key}</td>
                            <td>{issue.summary}</td>
                            <td>{issue.status}</td>
                            <td>{issue.assignee || "-"}</td>
                            <td>{issue.dueDate || "-"}</td>
                          </tr>
                        ))
                      )}
                    </tbody>
                  </Table>
                </Tab.Pane>

                <Tab.Pane eventKey="github">
                  <h4 className="ld-section-title">View GitHub Commit Activity</h4>
                  <Row className="g-2 mb-3 align-items-end">
                    <Col md={3}>
                      <Form.Label>Repo ID</Form.Label>
                      <Form.Control
                        value={repoId}
                        onChange={(event) => setRepoId(event.target.value)}
                        placeholder="Enter linked repo id"
                      />
                    </Col>
                    <Col md={3}>
                      <Button variant="outline-primary" onClick={loadGithubData} disabled={busy}>
                        Load GitHub Data
                      </Button>
                    </Col>
                    <Col md={3}>
                      <Button onClick={handleGithubSync} disabled={busy}>
                        Sync GitHub
                      </Button>
                    </Col>
                  </Row>

                  <Row className="g-3 mb-3">
                    <Col md={3}><Card className="ld-card"><Card.Body><div className="ld-card__title">Total Commits</div><div className="ld-card__value">{githubStats?.totalCommits || 0}</div></Card.Body></Card></Col>
                    <Col md={3}><Card className="ld-card"><Card.Body><div className="ld-card__title">Additions</div><div className="ld-card__value">{githubStats?.totalAdditions || 0}</div></Card.Body></Card></Col>
                    <Col md={3}><Card className="ld-card"><Card.Body><div className="ld-card__title">Deletions</div><div className="ld-card__value">{githubStats?.totalDeletions || 0}</div></Card.Body></Card></Col>
                    <Col md={3}><Card className="ld-card"><Card.Body><div className="ld-card__title">Files Changed</div><div className="ld-card__value">{githubStats?.totalFilesChanged || 0}</div></Card.Body></Card></Col>
                  </Row>

                  <Table hover responsive className="ld-table">
                    <thead>
                      <tr>
                        <th>Author</th>
                        <th>Message</th>
                        <th>Date</th>
                        <th>Additions</th>
                        <th>Deletions</th>
                        <th>Files</th>
                      </tr>
                    </thead>
                    <tbody>
                      {githubCommits.length === 0 ? (
                        <tr><td colSpan={6}>No commit data loaded.</td></tr>
                      ) : (
                        githubCommits.map((commit) => (
                          <tr key={commit.commitId || commit.sha}>
                            <td>{commit.authorName}</td>
                            <td>{commit.commitMessage}</td>
                            <td>
                              {commit.committedAt
                                ? new Date(commit.committedAt).toLocaleString()
                                : "-"}
                            </td>
                            <td>{commit.additions}</td>
                            <td>{commit.deletions}</td>
                            <td>{commit.filesChanged}</td>
                          </tr>
                        ))
                      )}
                    </tbody>
                  </Table>
                </Tab.Pane>

                <Tab.Pane eventKey="reporting">
                  <h4 className="ld-section-title">Submit Progress Reports</h4>
                  
                  <Form onSubmit={handleSubmitReport}>
                    <Row className="g-3">
                      <Col md={2}>
                        <Form.Label>Week No</Form.Label>
                        <Form.Control
                          name="weekNo"
                          value={reportForm.weekNo}
                          onChange={handleReportChange}
                          placeholder="7"
                        />
                      </Col>
                      <Col md={10}>
                        <Form.Label>Summary</Form.Label>
                        <Form.Control
                          name="summary"
                          value={reportForm.summary}
                          onChange={handleReportChange}
                          placeholder="Completed login and requirement breakdown"
                        />
                      </Col>
                      <Col md={6}>
                        <Form.Label>Next Plan</Form.Label>
                        <Form.Control
                          name="nextPlan"
                          value={reportForm.nextPlan}
                          onChange={handleReportChange}
                          placeholder="Finish Jira sync and test cases"
                        />
                      </Col>
                      <Col md={6}>
                        <Form.Label>Risks</Form.Label>
                        <Form.Control
                          name="risks"
                          value={reportForm.risks}
                          onChange={handleReportChange}
                          placeholder="Dependency delays"
                        />
                      </Col>
                    </Row>
                    <div className="mt-3 d-flex gap-2">
                      <Button type="submit" disabled={busy}>
                        <FaFileExport className="me-2" />
                        Export Progress Report
                      </Button>
                      <Button type="button" variant="warning" onClick={handleExportSrs} disabled={busy || !projectId}>
                        <FaFileExport className="me-2" />
                        Export System SRS Document
                      </Button>
                    </div>
                  </Form>
                </Tab.Pane>
              </Tab.Content>
            </Tab.Container>
          </Card.Body>
        </Card>
      </Container>
    </div>
  );
}
