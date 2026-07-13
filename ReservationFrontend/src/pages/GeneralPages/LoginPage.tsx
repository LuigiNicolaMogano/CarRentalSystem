import React, {useEffect, useState} from "react";
import {Container, Row, Col, Card, Button, Spinner} from "react-bootstrap";
import { FaCar, FaLock, FaArrowRight, FaCheckCircle } from "react-icons/fa";
import bgDashboard from "./../../assets/bg_dashboard.jpg";
import {useUser} from "../../contexts/AuthProvider.tsx";
import {useNavigate} from "react-router-dom";

const LoginPage: React.FC = () => {
    const user = useUser();
    const navigate = useNavigate();

    const [isLoading, setIsLoading] = useState(false);

    useEffect(() => {
        console.log("LoginPage redirect:", user);
        if (user !== null) navigate("/home");
    }, [user, navigate]);

    const unauthError = new URLSearchParams(location.search).get('error') === 'unauthenticated';

    const handleLogin = () => {
        setIsLoading(true);
        window.location.href = '/serverLogin';
    };

    const handleRegister = () => {
        setIsLoading(true);
        window.location.href = '/api/v1/profile/register';
    };

    return (
        <div
            style={{
                position: "fixed",
                top: "64px",                    // altezza navbar
                left: 0,
                right: 0,
                bottom: 0,
                width: "100vw",
                height: "calc(100vh - 64px)",
                overflow: "hidden",
                backgroundImage: `url(${bgDashboard})`,
                backgroundSize: "cover",
                backgroundPosition: "center",
                backgroundRepeat: "no-repeat",
                zIndex: 0,
            }}
        >
            {/* overlay */}
            <div
                style={{
                    position: "absolute",
                    inset: 0,
                    background: "linear-gradient(135deg, rgba(0,0,0,0.7) 0%, rgba(0,0,0,0.4) 100%)",
                    zIndex: 0,
                }}
            />

            <Container
                className="position-relative"
                style={{
                    zIndex: 1,
                    paddingTop: "5rem",
                }}
            >
                {unauthError && (
                    <div className="text-center mb-4">
                        <div className="alert alert-danger d-inline-flex align-items-center" style={{ backgroundColor: 'rgba(220, 53, 69, 0.9)', border: 'none' }}>
                            <FaLock className="me-2" />
                            You must be logged in to access that page.
                        </div>
                    </div>
                )}
                
                <Row className="justify-content-center">
                    <Col md={8} lg={6} xl={5}>
                        <Card 
                            className="rounded-4 p-3 shadow-lg text-dark text-center border-0"
                            style={{
                                background: "rgba(255, 255, 255, 0.95)",
                                backdropFilter: "blur(10px)",
                                transform: "translateY(0)",
                                transition: "all 0.3s ease"
                            }}
                        >
                            <Card.Body>
                                <div className="mb-4">
                                    <div 
                                        className="d-inline-flex align-items-center justify-content-center rounded-circle mb-3"
                                        style={{
                                            width: "80px",
                                            height: "80px",
                                            background: "linear-gradient(135deg, var(--secondary-color), var(--primary-color))",
                                            animation: "pulse 2s infinite"
                                        }}
                                    >
                                        <FaCar size={40} color="white" />
                                    </div>
                                </div>
                                
                                <h1 className="fw-bold mb-3" style={{ color: "var(--primary-color)" }}>
                                    Welcome to Car Service
                                </h1>
                                
                                <p className="lead mb-4 text-muted">
                                    Your premium platform for perfect vehicles — all in one place.
                                </p>

                                <div className="d-grid gap-3 mb-4">
                                    <Button 
                                        className="base-button rounded-pill py-3 fw-semibold"
                                        onClick={handleLogin}
                                        disabled={isLoading}
                                        style={{
                                            border: "none",
                                            fontSize: "1.1rem",
                                            transition: "all 0.3s ease"
                                        }}
                                    >
                                        {isLoading ? (
                                            <>
                                                <Spinner as="span" animation="border" size="sm" role="status" aria-hidden="true" className="me-2" />
                                                Redirecting...
                                            </>
                                        ) : (
                                            <>
                                                <FaArrowRight className="me-2" />
                                                Login to Continue
                                            </>
                                        )}
                                    </Button>
                                </div>

                                <div className="text-center">
                                    <p className="mb-0 text-muted">
                                        Not registered yet?{" "}
                                        <Button 
                                            variant="link" 
                                            className="p-0 text-decoration-none fw-semibold"
                                            onClick={handleRegister}
                                            style={{ color: "var(--secondary-color)" }}
                                        >
                                            <FaCheckCircle className="me-1" />
                                            Sign up here
                                        </Button>
                                    </p>
                                </div>

                                <div className="mt-4 pt-3 border-top">
                                    <div className="d-flex justify-content-center gap-4">
                                        <div className="text-center">
                                            <div className="fw-bold text-primary">24/7</div>
                                            <div className="small text-muted">Support</div>
                                        </div>
                                        <div className="text-center">
                                            <div className="fw-bold text-primary">Secure</div>
                                            <div className="small text-muted">Payment</div>
                                        </div>
                                        <div className="text-center">
                                            <div className="fw-bold text-primary">Fast</div>
                                            <div className="small text-muted">Booking</div>
                                        </div>
                                    </div>
                                </div>
                            </Card.Body>
                        </Card>
                    </Col>
                </Row>
            </Container>

            <style>{`
                @keyframes pulse {
                    0% { transform: scale(1); }
                    50% { transform: scale(1.05); }
                    100% { transform: scale(1); }
                }
                
                .base-button:hover {
                    transform: translateY(-2px);
                    box-shadow: 0 8px 25px rgba(0,0,0,0.15);
                }
            `}</style>
        </div>
    );
};

export default LoginPage;
