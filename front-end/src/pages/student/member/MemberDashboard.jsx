import { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import {
  Container,
  Row,
  Col,
  Card,
  Table,
  Badge,
  ProgressBar,
  Nav,
  Tab,
  Form,
  Alert,
  Button,
} from "react-bootstrap";
import { FaTasks, FaCodeBranch, FaUserCircle } from "react-icons/fa";
import { useAuth } from "../../../context/AuthContext";
import studentApi from "../../../api/studentApi";
import "./MemberDashboard.css";

export default function MemberDashboard() {
  const navigate = useNavigate();
  const { user } = useAuth();
  const [activeTab, setActiveTab] = useState("tasks");
  const [statusFilter, setStatusFilter] = useState("ALL");
  const [tasks, setTasks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [statusEdits, setStatusEdits] = useState({});
  const [commits, setCommits] = useState([]);

  const loadData = async () => {
    setLoading(true);
    setError("");
    try {
      const [taskRes, commitRes] = await Promise.all([
      studentApi.getMyTasks(),
      studentApi.getMyCommits(),
    ]);

      setTasks(taskRes.data || []);
      setCommits(commitRes.data || []);
    } catch (err) {
      setError("Unable to load tasks or commits. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const assignedTasks = tasks;

  const filteredTasks =
    statusFilter === "ALL"
      ? assignedTasks
      : assignedTasks.filter((t) => t.status === statusFilter);

  const summary = useMemo(() => {
    const done = assignedTasks.filter((t) => t.status === "DONE").length;
    const total = assignedTasks.length;
    const inProgress = assignedTasks.filter(
      (t) => t.status === "IN_PROGRESS"
    ).length;
    return { done, total, inProgress };
  }, [assignedTasks]);

  const getStatusBadge = (status) => {
    const map = {
      DONE: "success",
      IN_PROGRESS: "primary",
      TODO: "secondary",
    };
    return <Badge bg={map[status] || "secondary"}>{status}</Badge>;
  };

  const getProgressValue = (status) => {
    const map = {
      DONE: 100,
      IN_PROGRESS: 60,
      TODO: 10,
    };
    return map[status] ?? 0;
  };

  const handleStatusChange = (taskId, value) => {
    setStatusEdits((prev) => ({ ...prev, [taskId]: value }));
  };

  const handleStatusSave = async (task) => {
    const nextStatus = statusEdits[task.taskId] || task.status;
    setError("");
    try {
      await studentApi.updateTask(task.taskId, {
        taskId: task.taskId,
        title: task.title,
        status: nextStatus,
        projectId: task.projectId ?? null,
        assigneeStudentId: task.assigneeStudentId ?? null,
      });
      await loadData();
    } catch (err) {
      setError("Unable to update task status.");
    }
  };

  return (
    <div className="member-dashboard">
      <Container fluid className="py-4">
        <Row className="align-items-center mb-4">
          <Col>
            <div className="md-title">
              <div className="md-title__badge">Member</div>
              <h1>Personal Dashboard</h1>
              <p>Assigned tasks and personal progress.</p>
            </div>
          </Col>
          <Col xs="auto" className="d-flex gap-2 align-items-start">
            <Button
              variant="outline-secondary"
              onClick={() => navigate("/login")}
            >
              Back to Login
            </Button>
            <Card className="md-profile">
              <Card.Body>
                <div className="md-profile__row">
                  <FaUserCircle />
                  <div>
                    <div className="md-profile__name">{user?.fullName}</div>
                    <div className="md-profile__meta">
                      {user?.studentRole || "MEMBER"} • STUDENT
                    </div>
                  </div>
                </div>
              </Card.Body>
            </Card>
          </Col>
        </Row>

        <Row className="g-3 mb-4">
          <Col md={4}>
            <Card className="md-card">
              <Card.Body>
                <div className="md-card__header">
                  <span className="md-icon tasks">
                    <FaTasks />
                  </span>
                  <div>
                    <div className="md-card__title">Tasks Completed</div>
                    <div className="md-card__value">
                      {summary.done}/{summary.total}
                    </div>
                  </div>
                </div>
                <ProgressBar
                  className="md-progress"
                  now={summary.total > 0 ? (summary.done / summary.total) * 100 : 0}
                  label={`${summary.total > 0 ? Math.round((summary.done / summary.total) * 100) : 0}%`}
                />
              </Card.Body>
            </Card>
          </Col>

          <Col md={4}>
            <Card className="md-card">
              <Card.Body>
                <div className="md-card__header">
                  <span className="md-icon focus">
                    <FaTasks />
                  </span>
                  <div>
                    <div className="md-card__title">In Progress</div>
                    <div className="md-card__value">{summary.inProgress}</div>
                  </div>
                </div>
                <div className="md-subtext">
                  Jira tasks currently assigned to you
                </div>
              </Card.Body>
            </Card>
          </Col>

          <Col md={4}>
            <Card className="md-card">
              <Card.Body>
                <div className="md-card__header">
                  <span className="md-icon commits">
                    <FaCodeBranch />
                  </span>
                  <div>
                    <div className="md-card__title">Commits</div>
                    <div className="md-card__value">{commits.length}</div>
                  </div>
                </div>
                <div className="md-subtext">
                  Commit stats API not available yet
                </div>
              </Card.Body>
            </Card>
          </Col>
        </Row>

        {error && <Alert variant="danger">{error}</Alert>}

        <Card className="md-surface">
          <Card.Body>
            <Row className="align-items-center mb-3">
              <Col md={8}>
                <h2 className="md-section-title">Your Work Status</h2>
                <div className="md-section-subtitle">
                  Filter assigned tasks and update status.
                </div>
              </Col>
              <Col md={4}>
                <Form.Select
                  className="md-select"
                  value={statusFilter}
                  onChange={(e) => setStatusFilter(e.target.value)}
                >
                  <option value="ALL">All statuses</option>
                  <option value="TODO">TODO</option>
                  <option value="IN_PROGRESS">In Progress</option>
                  <option value="DONE">Done</option>
                </Form.Select>
              </Col>
            </Row>

            <Tab.Container activeKey={activeTab} onSelect={setActiveTab}>
              <Nav className="md-tabs" variant="pills">
                <Nav.Item>
                  <Nav.Link eventKey="tasks">Assigned Tasks</Nav.Link>
                </Nav.Item>
                <Nav.Item>
                  <Nav.Link eventKey="commits">Personal Commits</Nav.Link>
                </Nav.Item>
              </Nav>

              <Tab.Content className="mt-3">
                <Tab.Pane eventKey="tasks">
                  <Table hover responsive className="md-table">
                    <thead>
                      <tr>
                        <th>Key</th>
                        <th>Title</th>
                        <th>Status</th>
                        <th>Progress</th>
                        <th>Update</th>
                      </tr>
                    </thead>
                    <tbody>
                      {loading ? (
                        <tr>
                          <td colSpan={5}>Loading tasks...</td>
                        </tr>
                      ) : (
                        filteredTasks.map((t) => {
                          const progress = getProgressValue(t.status);
                          return (
                            <tr key={t.taskId}>
                              <td>{t.taskId}</td>
                              <td>{t.title}</td>
                              <td>{getStatusBadge(t.status)}</td>
                              <td style={{ minWidth: 140 }}>
                                <ProgressBar
                                  now={progress}
                                  label={`${progress}%`}
                                  className="md-progress-small"
                                />
                              </td>
                              <td>
                                <div className="d-flex gap-2 align-items-center">
                                  <Form.Select
                                    size="sm"
                                    value={statusEdits[t.taskId] || t.status}
                                    onChange={(e) =>
                                      handleStatusChange(t.taskId, e.target.value)
                                    }
                                  >
                                    <option value="TODO">TODO</option>
                                    <option value="IN_PROGRESS">IN_PROGRESS</option>
                                    <option value="DONE">DONE</option>
                                  </Form.Select>
                                  <Button
                                    size="sm"
                                    onClick={() => handleStatusSave(t)}
                                  >
                                    Save
                                  </Button>
                                </div>
                              </td>
                            </tr>
                          );
                        })
                      )}
                    </tbody>
                  </Table>
                </Tab.Pane>

                <Tab.Pane eventKey="commits">
                  <Alert variant="info" className="mb-0">
                    Commit statistics are not available yet (backend pending).
                  </Alert>
                </Tab.Pane>
              </Tab.Content>
            </Tab.Container>
          </Card.Body>
        </Card>
      </Container>
    </div>
  );
}
