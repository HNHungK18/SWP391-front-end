import { useState } from "react";
import {
  Container,
  Row,
  Col,
  Card,
  Nav,
  Tab,
  Table,
  Badge,
  Button,
  ProgressBar,
  Dropdown,
} from "react-bootstrap";
import {
  FaUsers,
  FaListAlt,
  FaClipboardList,
  FaChartLine,
  FaGithub,
} from "react-icons/fa";
import "./LecturerDashboard.css";

export default function LecturerDashboard({
  lecturer,
  groups,
  selectedGroup,
  onSelectGroup,
  students,
  requirements,
  progressReports,
  commitStats,
  onLogout,
  tasks,
  onAddStudent,
  onEditStudent,
  onOpenDelete,
  selectedTaskStatus,
  onTaskStatusChange,
  project,
  onSyncGithub,
}) {
  const getPriorityBadge = (priority) => {
    const map = {
      CRITICAL: "danger",
      HIGH: "warning",
      MEDIUM: "info",
      LOW: "secondary",
    };
    return <Badge bg={map[priority] || "secondary"}>{priority}</Badge>;
  };

  const getStatusBadge = (status) => {
    const map = {
      DONE: "success",
      IN_PROGRESS: "primary",
      TODO: "secondary",
    };
    return <Badge bg={map[status] || "secondary"}>{status}</Badge>;
  };

  const [showGitHubStats, setShowGitHubStats] = useState(false);

  const aggregatedGitHubStats = () => {
    // { authorName: { commits, additions, deletions, lastCommit } }
    const map = {};

    (commitStats || []).forEach((commit) => {
      const author = commit.authorName || "Unknown";
      const additions = Number(commit.additions) || 0;
      const deletions = Number(commit.deletions) || 0;
      const created = commit.committedAt ? new Date(commit.committedAt) : null;

      if (!map[author]) {
        map[author] = {
          author,
          commits: 0,
          additions: 0,
          deletions: 0,
          lastCommit: created,
        };
      }

      map[author].commits += 1;
      map[author].additions += additions;
      map[author].deletions += deletions;

      if (created && (!map[author].lastCommit || created > map[author].lastCommit)) {
        map[author].lastCommit = created;
      }
    });

    return Object.values(map);
  };

  const githubStatistics = aggregatedGitHubStats();
  const maxCommits = githubStatistics.reduce((m, item) => Math.max(m, item.commits), 0);

  return (
    <Container fluid className="py-4 lecturer-dashboard-bg">
      {/* ===== HEADER ===== */}
      <Row className="mb-4 align-items-center">
        <Col>
          <h1 className="mb-1">SWP391 Lecturer Dashboard</h1>
          <p className="text-muted mb-0">
            Requirements & Project Progress Management
          </p>
        </Col>

        <Col xs="auto">
          <Dropdown align="end">
            <Dropdown.Toggle variant="light" className="border">
              <strong>{lecturer.fullName || "Lecturer"}</strong>
            </Dropdown.Toggle>
            <Dropdown.Menu>
              <Dropdown.Item onClick={onLogout} className="text-danger">
                Logout
              </Dropdown.Item>
            </Dropdown.Menu>
          </Dropdown>
        </Col>
      </Row>

      {/* ===== GROUPS ===== */}
      <Row className="mb-4">
        {groups?.map((group, index) => (
          <Col md={3} key={group.teamId}>
            <Card
              className={`group-card team-color-${index % 8} ${
                selectedGroup?.teamId === group.teamId ? "selected" : ""
              }`}
              onClick={() => onSelectGroup(group)}
            >
              <Card.Body>
                <Card.Title>{group.teamName}</Card.Title>
                <Card.Subtitle className="text-muted mb-2">
                  {selectedGroup?.teamId === group.teamId
                    ? project?.description || ""
                    : ""}
                </Card.Subtitle>
              </Card.Body>
            </Card>
          </Col>
        ))}
      </Row>

      {/* ===== TABS ===== */}
      <Tab.Container defaultActiveKey="students">
        <Card>
          <Card.Header>
            <Nav variant="tabs" className="custom-tabs">
              <Nav.Item>
                <Nav.Link eventKey="students">
                  <FaUsers style={{ marginRight: "8px" }} /> Students
                </Nav.Link>
              </Nav.Item>
              <Nav.Item>
                <Nav.Link eventKey="requirements">
                  <FaListAlt style={{ marginRight: "8px" }} /> Requirements
                </Nav.Link>
              </Nav.Item>
              <Nav.Item>
                <Nav.Link eventKey="tasks">
                  <FaClipboardList style={{ marginRight: "8px" }} /> Tasks
                </Nav.Link>
              </Nav.Item>
              <Nav.Item>
                <Nav.Link eventKey="progress">
                  <FaChartLine style={{ marginRight: "8px" }} /> Progress
                  Reports
                </Nav.Link>
              </Nav.Item>
              <Nav.Item>
                <Nav.Link eventKey="github">
                  <FaGithub style={{ marginRight: "8px" }} /> GitHub
                </Nav.Link>
              </Nav.Item>
            </Nav>
          </Card.Header>

          <Card.Body>
            <Tab.Content>
              {/* ===== STUDENTS ===== */}
              <Tab.Pane eventKey="students">
                <div className="d-flex justify-content-between align-items-center mb-3">
                  <h5 className="mb-0">
                    Students in {selectedGroup?.teamName}
                  </h5>
                  <Button variant="outline-primary" onClick={onAddStudent}>
                    Add Student
                  </Button>
                </div>
                <Table
                  striped
                  bordered
                  hover
                  responsive
                  className=" align-middle lecturer-table"
                >
                  <thead>
                    <tr>
                      <th>#</th>
                      <th>Student ID</th>
                      <th>Name</th>
                      <th>Email</th>
                      <th>Role</th>
                      <th>Status</th>
                      <th>Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {students?.map((s, i) => (
                      <tr key={s.userId}>
                        <td>{i + 1}</td>
                        <td>{s.userId}</td>
                        <td>{s.fullName}</td>
                        <td>{s.email}</td>
                        <td>
                          <Badge
                            bg={s.memberRole === "LEADER" ? "primary" : "info"}
                          >
                            {s.memberRole}
                          </Badge>
                        </td>
                        <td>
                          <Badge
                            bg={s.status === "ACTIVE" ? "success" : "secondary"}
                          >
                            {s.status}
                          </Badge>
                        </td>
                        <td>
                          <Dropdown>
                            <Dropdown.Toggle
                              variant="outline-secondary"
                              size="sm"
                            >
                              Actions
                            </Dropdown.Toggle>
                            <Dropdown.Menu>
                              <Dropdown.Item>View Details</Dropdown.Item>
                              <Dropdown.Item onClick={() => onEditStudent(s)}>
                                Change Role/Status
                              </Dropdown.Item>
                              <Dropdown.Item onClick={() => onOpenDelete(s)}>
                                Delete Student
                              </Dropdown.Item>
                            </Dropdown.Menu>
                          </Dropdown>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </Table>
              </Tab.Pane>

              {/* ===== TASKS ===== */}
              <Tab.Pane eventKey="tasks">
                <div className="d-flex justify-content-end mb-3">
                  <select
                    className="form-select"
                    value={selectedTaskStatus}
                    onChange={(e) => onTaskStatusChange(e.target.value)}
                    style={{ maxWidth: "200px" }}
                  >
                    <option value="ALL_STATUS">All Status</option>
                    <option value="TODO">TODO</option>
                    <option value="IN_PROGRESS">IN_PROGRESS</option>
                    <option value="DONE">DONE</option>
                  </select>
                </div>
                <Table bordered hover responsive className="lecturer-table">
                  <thead>
                    <tr>
                      <th>Title</th>
                      <th>Description</th>
                      <th>Story Points</th>
                      <th>Assignee</th>
                      <th>Status</th>
                      <th>Start Date</th>
                      <th>Due Date</th>
                    </tr>
                  </thead>

                  <tbody>
                    {tasks
                      ?.filter((t) =>
                        selectedTaskStatus === "ALL_STATUS"
                          ? true
                          : t.status === selectedTaskStatus,
                      )
                      .map((t) => (
                        <tr key={t.taskId}>
                          <td>{t.title}</td>
                          <td>{t.description}</td>
                          <td>{t.storyPoint}</td>
                          <td>{t.assigneeStudentId}</td>
                          <td>{t.status}</td>
                          <td>{t.startDate}</td>
                          <td>{t.dueDate}</td>
                        </tr>
                      ))}
                  </tbody>
                </Table>
              </Tab.Pane>

              {/* ===== REQUIREMENTS ===== */}
              <Tab.Pane eventKey="requirements">
                <Table bordered hover responsive className="lecturer-table">
                  <thead>
                    <tr>
                      <th>ID</th>
                      <th>Title</th>
                      <th>Description</th>
                      <th>Priority</th>
                      <th>Status</th>
                      <th>Assignee</th>
                    </tr>
                  </thead>
                  <tbody>
                    {requirements?.map((r) => (
                      <tr key={r.requirementId}>
                        <td>{r.requirementId}</td>
                        <td>{r.title}</td>
                        <td>{r.description}</td>
                        <td>{getPriorityBadge(r.priority)}</td>
                        <td>{getStatusBadge(r.status)}</td>
                        <td>{r.createdByUserName}</td>
                      </tr>
                    ))}
                  </tbody>
                </Table>
              </Tab.Pane>

              {/* ===== PROGRESS ===== */}
              <Tab.Pane eventKey="progress">
                {progressReports && progressReports.length > 0 ? (
                  <div>
                    {progressReports.map((p, index) => (
                      <Card key={p.reportId || index} className="mb-3">
                        <Card.Header>
                          <div className="d-flex justify-content-between align-items-center">
                            <div>
                              <strong>Week: {p.weekNo}</strong> - <span>{new Date(p.createdAt).toLocaleDateString()}</span>
                            </div>
                            <Badge bg="primary">{Math.round((p.completed / p.total) * 100)}%</Badge>
                          </div>
                        </Card.Header>
                        <Card.Body>
                          <div className="mb-3">
                            <div className="d-flex justify-content-between mb-2">
                              <span>Progress</span>
                              <span>{p.completed}/{p.total} completed</span>
                            </div>
                            <ProgressBar
                              now={p.total ? (p.completed / p.total) * 100 : 0}
                              label={`${Math.round((p.completed / p.total) * 100)}%`}
                            />
                          </div>
                          {p.summary && (
                            <div>
                              <p className="text-muted mb-0">
                                <strong>Summary:</strong> {p.summary}
                              </p>
                            </div>
                          )}
                        </Card.Body>
                      </Card>
                    ))}
                  </div>
                ) : (
                  <div className="text-center text-muted py-5">
                    <p>No progress reports available</p>
                  </div>
                )}
              </Tab.Pane>

              {/* ===== GITHUB ===== */}
              <Tab.Pane eventKey="github">
                <div className="d-flex justify-content-between align-items-center mb-3">
                  <div>
                    <Button
                      variant={showGitHubStats ? "outline-secondary" : "primary"}
                      size="sm"
                      onClick={() => setShowGitHubStats(false)}
                      className="me-2"
                    >
                      Commit List
                    </Button>
                    <Button
                      variant={showGitHubStats ? "primary" : "outline-secondary"}
                      size="sm"
                      onClick={() => setShowGitHubStats(true)}
                    >
                      Member Statistics
                    </Button>
                  </div>
                  <Button variant="outline-success" onClick={onSyncGithub}>
                    <FaGithub style={{ marginRight: "8px" }} /> Sync GitHub
                  </Button>
                </div>

                {showGitHubStats ? (
                  <Table bordered hover responsive className="lecturer-table">
                    <thead>
                      <tr>
                        <th>Member</th>
                        <th>Total Commits</th>
                        <th>Total Additions</th>
                        <th>Total Deletions</th>
                        <th>Latest Commit</th>
                        <th>Activity</th>
                      </tr>
                    </thead>
                    <tbody>
                      {githubStatistics.length > 0 ? (
                        githubStatistics.map((m) => {
                          const percent = maxCommits > 0 ? Math.round((m.commits / maxCommits) * 100) : 0;

                          return (
                            <tr key={m.author}>
                              <td>{m.author}</td>
                              <td>{m.commits}</td>
                              <td>{m.additions}</td>
                              <td>{m.deletions}</td>
                              <td>{m.lastCommit ? m.lastCommit.toLocaleString() : "-"}</td>
                              <td style={{ minWidth: 160 }}>
                                <ProgressBar now={percent} label={`${percent}%`} />
                              </td>
                            </tr>
                          );
                        })
                      ) : (
                        <tr>
                          <td colSpan={6} className="text-center text-muted">
                            No GitHub commits available.
                          </td>
                        </tr>
                      )}
                    </tbody>
                  </Table>
                ) : (
                  <Table bordered hover responsive className="lecturer-table">
                    <thead>
                      <tr>
                        <th>Author</th>
                        <th>Message</th>
                        <th>Date</th>
                        <th>Additions</th>
                        <th>Deletions</th>
                        <th>Files Changed</th>
                      </tr>
                    </thead>
                    <tbody>
                      {commitStats?.map((c) => (
                        <tr key={c.commitId}>
                          <td>{c.authorName}</td>
                          <td>{c.commitMessage}</td>
                          <td>{c.committedAt ? new Date(c.committedAt).toLocaleString() : "-"}</td>
                          <td>{c.additions}</td>
                          <td>{c.deletions}</td>
                          <td>{c.filesChanged}</td>
                        </tr>
                      ))}
                    </tbody>
                  </Table>
                )}
              </Tab.Pane>
            </Tab.Content>
          </Card.Body>
        </Card>
      </Tab.Container>
    </Container>
  );
}
