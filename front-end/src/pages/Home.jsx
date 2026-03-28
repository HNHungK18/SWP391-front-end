import React from "react";
import { Navbar, Container, Nav, Button, Row, Col } from "react-bootstrap";
import { useNavigate } from "react-router-dom";
import {
	FaGithub,
	FaJira,
	FaTasks,
	FaFileAlt,
	FaUserShield,
	FaChalkboardTeacher,
	FaUserTie,
	FaUserGraduate,
	FaChartLine,
	FaLaptopCode,
	FaArrowRight,
	FaCheckCircle,
	FaClock
} from "react-icons/fa";
import "./Home.css";

export default function Home() {
	const navigate = useNavigate();

	return (
		<div className="home-container">
			{/* Navbar */}
			<Navbar className="home-navbar" expand="lg">
				<Container>
					<Navbar.Brand className="home-brand" href="#home" onClick={(e) => { e.preventDefault(); navigate("/"); }}>
						<div className="brand-logo-wrapper">
							<FaLaptopCode size={20} color="white" />
						</div>
						<span className="brand-text">SWP391 Hub</span>
					</Navbar.Brand>
					<Navbar.Toggle aria-controls="basic-navbar-nav" />
					<Navbar.Collapse id="basic-navbar-nav" className="justify-content-end">
						<Nav>
							<Button
								variant="primary"
								className="btn-login-nav"
								onClick={() => navigate("/login")}
							>
								Sign In <FaArrowRight style={{ marginLeft: "6px", fontSize: "14px" }} />
							</Button>
						</Nav>
					</Navbar.Collapse>
				</Container>
			</Navbar>

			{/* Hero Section */}
			<section className="home-hero">
				<Container>
					<Row className="align-items-center g-5">
						<Col lg={6}>
							<div className="hero-content">
								<div className="hero-badge">Course SWP391</div>
								<h1 className="hero-title">
									Modernize your <br />
									<span className="text-gradient">Project Management</span>
								</h1>
								<p className="hero-subtitle">
									A Supporting Tool for Requirements and Project Progress Management
									in Software Project Course using Jira and GitHub. Synchronize
									tasks, generate SRS documents natively, and consolidate team
									contributions in one pristine platform.
								</p>
								<div className="hero-actions">
									<Button
										className="btn-hero-primary"
										onClick={() => navigate("/login")}
									>
										Get Started Now
									</Button>
									<Button
										className="btn-hero-secondary"
										onClick={() => {
											document
												.getElementById("features")
												.scrollIntoView({ behavior: "smooth" });
										}}
									>
										Explore Features
									</Button>
								</div>
								
								<div className="integration-badge">
									<span className="integration-text">Natively integrated with</span>
									<div className="integration-icons">
										<FaJira size={24} style={{ color: "#2563eb" }} title="Jira" />
										<FaGithub size={24} style={{ color: "#111827" }} title="GitHub" />
									</div>
								</div>
							</div>
						</Col>
						<Col lg={6} className="d-none d-lg-block">
							{/* Floating Abstract UI to replace the "AI" looking massive gradients */}
							<div className="hero-visual">
								<div className="floating-card-1">
									<div className="mock-ui-header">
										<div className="mock-ui-icon" style={{ background: "rgba(37, 99, 235, 0.1)" }}>
											<FaJira size={18} color="#2563eb" />
										</div>
										<div>
											<div className="mock-ui-title">Sprint 1 Planning</div>
											<div className="mock-ui-subtitle">4 Epics • 12 Assigned Stories</div>
										</div>
									</div>
									<div className="mock-ui-progress" />
									<div className="mock-ui-bar" />
									<div style={{ display: "flex", justifyContent: "space-between", marginTop: "12px", fontSize: "0.8rem", color: "#64748b" }}>
										<span style={{ display: "flex", alignItems: "center", gap: "6px" }}><FaCheckCircle color="#22c55e" /> 70% Completed</span>
										<span>3 days left</span>
									</div>
								</div>

								<div className="floating-card-2">
									<div className="mock-ui-header">
										<div className="mock-ui-icon" style={{ background: "rgba(17, 24, 39, 0.1)" }}>
											<FaGithub size={18} color="#111827" />
										</div>
										<div>
											<div className="mock-ui-title">Pull Request Merged</div>
											<div className="mock-ui-subtitle">#42 Frontend Auth Integration</div>
										</div>
									</div>
									<div style={{ padding: "12px", background: "#f8fafc", borderRadius: "8px", fontSize: "0.875rem", color: "#334155", display: "flex", alignItems: "center", gap: "10px" }}>
										<FaClock color="#64748b" /> 2 hours ago by @luanpm
									</div>
								</div>

								<div className="floating-card-3">
									<div className="mock-ui-header">
										<div className="mock-ui-icon" style={{ background: "rgba(124, 58, 237, 0.1)" }}>
											<FaFileAlt size={18} color="#7c3aed" />
										</div>
										<div>
											<div className="mock-ui-title">SRS Document Generated</div>
											<div className="mock-ui-subtitle">Automated export completed</div>
										</div>
									</div>
									<Button variant="outline-primary" size="sm" className="w-100" style={{ fontWeight: 600 }}>Download PDF</Button>
								</div>
							</div>
						</Col>
					</Row>
				</Container>
			</section>

			{/* Features Section */}
			<section id="features" className="features-section">
				<Container>
					<div className="section-header">
						<div className="section-subtitle">Core Capabilities</div>
						<h2 className="section-title">
							Bridging the gap between tracking and academic reporting
						</h2>
					</div>
					<Row className="g-4">
						<Col md={6} lg={3}>
							<div className="feature-card">
								<div className="feature-icon-wrapper icon-blue">
									<FaTasks />
								</div>
								<h3>Jira Synchronization</h3>
								<p>
									Map epics, users stories, and tasks directly connected with your
									Jira boards. Trace project velocity seamlessly.
								</p>
							</div>
						</Col>
						<Col md={6} lg={3}>
							<div className="feature-card">
								<div className="feature-icon-wrapper icon-purple">
									<FaGithub />
								</div>
								<h3>GitHub Commit Analytics</h3>
								<p>
									Fetch branch updates, calculate individual commits, and score the
									source code contribution footprint per member.
								</p>
							</div>
						</Col>
						<Col md={6} lg={3}>
							<div className="feature-card">
								<div className="feature-icon-wrapper icon-orange">
									<FaFileAlt />
								</div>
								<h3>Automated SRS Export</h3>
								<p>
									Convert your Jira requirements mechanically into a pristine
									standardized Software Requirement Specification document.
								</p>
							</div>
						</Col>
						<Col md={6} lg={3}>
							<div className="feature-card">
								<div className="feature-icon-wrapper icon-green">
									<FaChartLine />
								</div>
								<h3>Progress Tracking</h3>
								<p>
									Submit weekly progress, mitigate risks, and aggregate academic
									evidence seamlessly for Lecturers to review.
								</p>
							</div>
						</Col>
					</Row>
				</Container>
			</section>

			{/* Roles Section */}
			<section className="roles-section">
				<Container>
					<div className="section-header">
						<div className="section-subtitle">Built For Everyone</div>
						<h2 className="section-title">One Platform, Multiple Perspectives</h2>
					</div>
					<Row className="g-4">
						<Col lg={3} md={6}>
							<div className="role-card">
								<div className="role-header">
									<div className="role-icon">
										<FaUserShield />
									</div>
									<h4>Admin</h4>
								</div>
								<ul>
									<li>Manage student cohorts</li>
									<li>Onboard university lecturers</li>
									<li>Assign lecturers to courses</li>
									<li>Global integrations configuration</li>
								</ul>
							</div>
						</Col>
						<Col lg={3} md={6}>
							<div className="role-card">
								<div className="role-header">
									<div className="role-icon" style={{ background: "#dc2626" }}>
										<FaChalkboardTeacher />
									</div>
									<h4>Lecturer</h4>
								</div>
								<ul>
									<li>Supervise group trajectories</li>
									<li>Analyze team Jira activity</li>
									<li>Audit weekly risk reports</li>
									<li>Assess Git commit health</li>
								</ul>
							</div>
						</Col>
						<Col lg={3} md={6}>
							<div className="role-card">
								<div className="role-header">
									<div className="role-icon" style={{ background: "#2563eb" }}>
										<FaUserTie />
									</div>
									<h4>Team Leader</h4>
								</div>
								<ul>
									<li>Sync Jira & GitHub metrics</li>
									<li>Generate automated SRS documents</li>
									<li>Deploy team progress reports</li>
									<li>Monitor member impact</li>
								</ul>
							</div>
						</Col>
						<Col lg={3} md={6}>
							<div className="role-card">
								<div className="role-header">
									<div className="role-icon" style={{ background: "#9333ea" }}>
										<FaUserGraduate />
									</div>
									<h4>Member</h4>
								</div>
								<ul>
									<li>Interact with assigned tasks</li>
									<li>Push GitHub commits</li>
									<li>Review contribution analytics</li>
									<li>Participate in sprint execution</li>
								</ul>
							</div>
						</Col>
					</Row>
				</Container>
			</section>

			{/* CTA Section */}
			<section className="cta-section">
				<Container>
					<h2>Ready to transform your SWP391 project?</h2>
					<p>
						Join the platform to streamline your software development lifecycle,
						reduce documentation overhead, and focus on writing great code.
					</p>
					<Button className="btn-cta" onClick={() => navigate("/login")}>
						Access the Platform
					</Button>
				</Container>
			</section>
		</div>
	);
}
