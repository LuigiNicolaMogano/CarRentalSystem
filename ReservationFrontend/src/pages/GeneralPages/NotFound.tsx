import React from "react";
import { Link } from "react-router-dom";
import { Button, Container } from "react-bootstrap";
import { FaExclamationTriangle } from 'react-icons/fa';

const NotFound: React.FC = () => {
    return (
        <Container
            className="d-flex flex-column justify-content-center align-items-center text-center"
            style={{ minHeight: "80vh" }}
        >
            <div className="mb-4 animate-pulse">
                <FaExclamationTriangle size={120} color="#dc3545" />
            </div>

            <h1 className="display-4 text-danger fw-bold mb-3">Oops! 404</h1>
            <p className="lead text-muted mb-4 px-3" style={{ maxWidth: '600px' }}>
                The page you're looking for doesn't exist or may have been moved. Let's get you back on track.
            </p>

            <Link to="/" className="text-decoration-none">
                <Button className="base-button px-3" size="lg">
                    Back to Home
                </Button>
            </Link>
        </Container>
    );
};

export default NotFound;
