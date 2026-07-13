import { Row, Col, Card } from "react-bootstrap";
import { FaCar, FaRegListAlt, FaListUl, FaMapMarkerAlt } from "react-icons/fa";
import { LuLogs } from "react-icons/lu";
import { IoAnalyticsOutline } from "react-icons/io5";
import { Link } from "react-router-dom";
import "./../../assets/bg_dashboard.jpg";
import CustomerDashboard from "../CustomerPages/CustomerDashboard.tsx";
import React from "react";
import {useUser} from "../../contexts/AuthProvider.tsx";
//import {getCookieValue} from "../../utils/authentication/cookiesFunc.ts";
//import {gpsService_url} from "../../GlobalVariables.ts";





const Dashboard: React.FC = () => {
    const me = useUser();

    if (!me) {
        return (
            <div className="d-flex justify-content-center align-items-center vh-100">
                <div className="text-center">
                    <div className="spinner-border text-primary mb-3" role="status"></div>
                    <h5>Loading ...</h5>
                </div>
            </div>
        );
    }

    return (
        <div>
            <div className="welcome-banner text-white d-flex align-items-center justify-content-center">
                <h1 className="text-center fw-bold">
                    <i>{me.role === "FLEET_MANAGER" ? "Welcome Fleet Manager!" : `Welcome ${me.role}!`}</i>
                </h1>
            </div>

            {/* Render different dashboards based on the userType */}
            {me.role === "CUSTOMER" ? <CustomerDashboard /> : <AdminDashboard/>}
        </div>
    );
};

// Fleet Manager/Staff/Manager Dashboard Component
const AdminDashboard: React.FC = () => {
    const me = useUser();
    return (
        <>
            {me!!.role !== "MANAGER" ? (
                <>
                    <Row className="justify-content-center">
                        <Col md={4} sm={6} className="mb-4">
                            <Link to="/carModels" className="text-decoration-none">
                                <Card className="grid-card rounded-4 p-2" style={{ maxWidth: "500px", margin: "0 auto" }}>
                                    <Card.Body className="d-flex flex-column align-items-center">
                                        <FaRegListAlt size={50} color="var(--secondary-color)" />
                                        <Card.Title className="mt-3">
                                            <b>Car models catalog</b>
                                        </Card.Title>
                                        <Card.Text>Manage and view all available car models</Card.Text>
                                    </Card.Body>
                                </Card>
                            </Link>
                        </Col>

                        <Col md={4} sm={6} className="mb-4">
                            <Link to="/models" className="text-decoration-none">
                                <Card className="grid-card rounded-4 p-2" style={{ maxWidth: "500px", margin: "0 auto" }}>
                                    <Card.Body className="d-flex flex-column align-items-center">
                                        <FaCar size={50} color="var(--secondary-color)" />
                                        <Card.Title className="mt-3">
                                            <b>Vehicles catalog</b>
                                        </Card.Title>
                                        <Card.Text>Manage and view your fleet of vehicles</Card.Text>
                                    </Card.Body>
                                </Card>
                            </Link>
                        </Col>
                        {/*<button*/}
                        {/*    className="btn btn-primary"*/}
                        {/*    onClick={async () => {*/}
                        {/*        try {*/}
                        {/*            const response = await fetch(`${gpsService_url}gps/1`, {*/}
                        {/*                method: 'GET',*/}
                        {/*                headers: {*/}
                        {/*                    'Content-Type': 'application/json',*/}
                        {/*                    'X-XSRF-TOKEN': getCookieValue('XSRF-TOKEN') || '',*/}
                        {/*                },*/}
                        {/*                credentials: 'include',*/}
                        {/*            });*/}

                        {/*            if (!response.ok) {*/}
                        {/*                throw new Error('Error in response');*/}
                        {/*            }*/}

                        {/*            const data = await response.json();*/}
                        {/*            console.log(data);*/}
                        {/*        } catch (error) {*/}
                        {/*            console.error('Error:', error);*/}
                        {/*        }*/}
                        {/*    }}*/}
                        {/*>*/}
                        {/*    Fetch Data*/}
                        {/*</button>*/}

                    </Row>

                    <Row className="justify-content-center">
                        {me!!.role === "STAFF" && (
                            <>
                                <Col md={4} sm={6} className="mb-4">
                                    <Link to="/reservations" className="text-decoration-none">
                                        <Card className="grid-card rounded-4 p-2" style={{ maxWidth: "600px", margin: "0 auto" }}>
                                            <Card.Body className="d-flex flex-column align-items-center">
                                                <FaListUl size={50} color="var(--secondary-color)" />
                                                <Card.Title className="mt-3">
                                                    <b>Reservation Management</b>
                                                </Card.Title>
                                                <Card.Text>View and manage reservations</Card.Text>
                                            </Card.Body>
                                        </Card>
                                    </Link>
                                </Col>
                                <Col md={4} sm={6} className="mb-4">
                                    <Link to="/tracking" className="text-decoration-none">
                                        <Card className="grid-card rounded-4 p-2" style={{ maxWidth: "600px", margin: "0 auto" }}>
                                            <Card.Body className="d-flex flex-column align-items-center">
                                                <FaListUl size={50} color="var(--secondary-color)" />
                                                <Card.Title className="mt-3">
                                                    <b>Tracking cars</b>
                                                </Card.Title>
                                                <Card.Text>View and track cars</Card.Text>
                                            </Card.Body>
                                        </Card>
                                    </Link>
                                </Col>
                            </>
                        )}
                    </Row>
                </>
            ) : (
                // <p className="text-center fw-bold"><i>To be implemented. Work in progress!</i></p>
                <Row className="justify-content-center">
                    {me!!.role === "MANAGER" && (
                        <>
                            <Col md={4} sm={6} className="mb-4">
                                <Link to="/analytics" className="text-decoration-none">
                                    <Card className="grid-card rounded-4 p-2" style={{ maxWidth: "600px", margin: "0 auto" }}>
                                        <Card.Body className="d-flex flex-column align-items-center">
                                            <IoAnalyticsOutline size={50} color="var(--secondary-color)" />
                                            <Card.Title className="mt-3">
                                                <b>Analytics</b>
                                            </Card.Title>
                                            <Card.Text>Monitor system performance</Card.Text>
                                        </Card.Body>
                                    </Card>
                                </Link>
                            </Col>
                            <Col md={4} sm={6} className="mb-4">
                                <Link to="/tracking" className="text-decoration-none">
                                    <Card className="grid-card rounded-4 p-2" style={{ maxWidth: "600px", margin: "0 auto" }}>
                                        <Card.Body className="d-flex flex-column align-items-center">
                                            <FaMapMarkerAlt size={50} color="var(--secondary-color)" />
                                            <Card.Title className="mt-3">
                                                <b>Tracking cars</b>
                                            </Card.Title>
                                            <Card.Text>Track cars movement and monitor their routes in real-time</Card.Text>
                                        </Card.Body>
                                    </Card>
                                </Link>
                            </Col>
                            <Col md={4} sm={6} className="mb-4">
                                <Link to="/logs" className="text-decoration-none">
                                    <Card className="grid-card rounded-4 p-2" style={{ maxWidth: "600px", margin: "0 auto" }}>
                                        <Card.Body className="d-flex flex-column align-items-center">
                                            <LuLogs size={50} color="var(--secondary-color)" />
                                            <Card.Title className="mt-3">
                                                <b>Access Logs</b>
                                            </Card.Title>
                                            <Card.Text>Inspect system and user access logs</Card.Text>
                                        </Card.Body>
                                    </Card>
                                </Link>
                            </Col>
                        </>
                    )}
                </Row>
            )}
        </>
    );
};

export default Dashboard;