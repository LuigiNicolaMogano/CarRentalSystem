import React, { useState, useEffect } from 'react';
import { Card, Container, Row, Col, Spinner, Alert, Button, Form, Modal} from 'react-bootstrap';
import {Customer,  Staff, FleetManager, FullUser} from "../types";
import { userManagement_url } from "../GlobalVariables";
import { FaUser } from "react-icons/fa";
import { useUser } from "../contexts/AuthProvider.tsx";
import {getCookieValue} from "../utils/authentication/cookiesFunc.ts";
import {useNavigate} from "react-router-dom";


type Props = {
    userId: number;
};

const UserProfile = ({ userId }: Props) => {
    const [user, setUser] = useState<FullUser | null>(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    const [showAlert, setShowAlert] = useState(false);
    const [message, setMessage] = useState('');

    const [showSuccessModal, setShowSuccessModal] = useState(false);
    const [messageSuccessModal, setMessageSuccessModal] = useState('');

    const [editing, setEditing] = useState(false);
    const [formData, setFormData] = useState<Partial<FullUser>>({});
    const [errors, setErrors] = useState<{ firstName?: string; lastName?: string; phone?: string }>({});

    const me = useUser();
    const navigate = useNavigate();

    useEffect(() => {
        const fetchUser = async () => {
            setLoading(true);
            setError(null);

            if (!me) {
                console.log(me)
                setError("token unavailable");
                setLoading(false);
                return;
            }

            let url = `${userManagement_url}`;
            if(me.role === "CUSTOMER"){
                url += `customers/profile`;
            }else if(me.role === "STAFF"){
                url += `staff/profile`;
            }else if(me.role === "FLEET_MANAGER"){
                url += `fleetmanagers/profile`;
            }

            try {
                const response = await fetch(url, {
                    method: 'GET',
                    credentials: 'include',
                    headers: {
                        'Authorization': `Bearer ${me.csrf}`,
                        'Content-Type': 'application/json',
                    }
                });
                console.log("response", response);
                if (!response.ok) {
                    setError('User not found');
                    return;
                }

                const data: FullUser = await response.json();
                setUser(data);
                setFormData(data);

            } catch (err: any) {
                setError(err.message);
            } finally {
                setLoading(false);
            }
        };

        fetchUser();
    }, [userId]);

    const formatDate = (dateStr: string) => {
        try {
            const d = new Date(dateStr);
            return d.toLocaleDateString('it-IT', {
                day: '2-digit',
                month: 'long',
                year: 'numeric',
            });
        } catch {
            return dateStr;
        }
    };

    const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
        setFormData({ ...formData, [e.target.name]: e.target.value });
    };

    const validateForm = (): boolean => {
        const newErrors: { firstName?: string; lastName?: string; phone?: string } = {};

        if (!formData.firstName || formData.firstName.trim() === "") {
            newErrors.firstName = "Name is required";
        }
        if (!formData.lastName || formData.lastName.trim() === "") {
            newErrors.lastName = "Surname is required";
        }
        if(formData.phone?.trim() === ""){
            newErrors.phone = "Phone number is required";
        }
        if (formData.phone && !/^[0-9+\s-]{7,15}$/.test(formData.phone)) {
            newErrors.phone = "Invalid phone number format";
        }

        setErrors(newErrors);
        return Object.keys(newErrors).length === 0;
    };

    const handleSave = async (e?: React.FormEvent) => {
        e?.preventDefault();

        if (!me) return;
        if (!validateForm()) return;

        setError(null);
        setMessage("");

        try {
            const response = await fetch(`${userManagement_url}customers/${userId}`, {
                method: 'PUT',
                credentials: 'include',
                headers: {
                    'Content-Type': 'application/json',
                    'X-XSRF-TOKEN': getCookieValue('XSRF-TOKEN') || '',
                },
                body: JSON.stringify(formData),
            });

            if (response.ok) {
                const updatedUser: FullUser = await response.json();
                setUser(updatedUser);
                setFormData(updatedUser);
                setEditing(false);

                setMessageSuccessModal("Profile updated successfully!");
                setShowSuccessModal(true);
                setTimeout(() => navigate(-1), 2000);
            } else {
                const errorBody = await response.text();
                setMessage(errorBody || "Error during update");
                setShowAlert(true);

            }

        } catch (err) {
            setMessage(err instanceof Error ? err.message : "Error during update");
            setShowAlert(true);
        }
    };

    if (loading && !editing) return (
        <Container className="d-flex justify-content-center align-items-center" style={{ height: '60vh' }}>
            <Spinner animation="border" style={{ color: 'var(--primary-color)' }} />
        </Container>
    );

    if (error) return (
        <Container className="mt-4">
            <Alert variant="danger" className="text-center">{error}</Alert>
        </Container>
    );

    if (!user) return (
        <Container className="mt-4 text-center">
            <p>User not found</p>
        </Container>
    );

    return (
        <Container className="my-5">
            <Card
                className="shadow-lg rounded-4 border-0"
                style={{ maxWidth: 700, margin: '0 auto' }}
            >
                <Card.Header
                    className="text-white d-flex align-items-center p-4"
                    style={{
                        backgroundColor: 'var(--primary-color)',
                        borderTopLeftRadius: '1rem',
                        borderTopRightRadius: '1rem',
                    }}
                >
                    <FaUser
                        style={{
                            fontSize: '90px',
                            color: 'white',
                            backgroundColor: 'var(--primary-color)',
                            marginRight: 20,
                            border: '3px solid white',
                            borderRadius: '50%',
                            padding: '8px',
                            boxShadow: '0 0 15px rgba(0, 0, 0, 0.3)',
                        }}
                    />
                    <div>
                        <h2 className="mb-1">{user.firstName} {user.lastName}</h2>
                        <p className="mb-0 text-light">{user.email}</p>
                    </div>
                </Card.Header>

                <Card.Body className="p-4">
                    {showAlert && message && (
                        <Alert
                            dismissible
                            show={showAlert}
                            onClose={() => { setShowAlert(false); setMessage(""); }}
                            variant="danger"
                            className="mb-4"
                        >
                            {message}
                        </Alert>
                    )}
                    {editing && me!!.role === "CUSTOMER" ? (
                        <>
                            <Form onSubmit={handleSave}>
                                <p className="text-danger">Fields marked with * are mandatory</p>
                                <Form.Group className="mb-3">
                                    <Form.Label>Name *</Form.Label>
                                    <Form.Control
                                        type="text"
                                        name="firstName"
                                        value={formData.firstName || ""}
                                        onChange={handleChange}
                                        isInvalid={!!errors.firstName}
                                    />
                                    <Form.Control.Feedback type="invalid">{errors.firstName}</Form.Control.Feedback>
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Label>Surname *</Form.Label>
                                    <Form.Control
                                        type="text"
                                        name="lastName"
                                        value={formData.lastName || ""}
                                        onChange={handleChange}
                                        isInvalid={!!errors.lastName}
                                    />
                                    <Form.Control.Feedback type="invalid">{errors.lastName}</Form.Control.Feedback>
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Label>Phone *</Form.Label>
                                    <Form.Control
                                        type="tel"
                                        name="phone"
                                        value={formData.phone || ""}
                                        onChange={handleChange}
                                        isInvalid={!!errors.phone}
                                    />
                                    <Form.Control.Feedback type="invalid">{errors.phone}</Form.Control.Feedback>
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Label>Date of birth</Form.Label>
                                    <Form.Control
                                        type="date"
                                        name="birthDate"
                                        value={formData.birthDate ? new Date(formData.birthDate).toISOString().split('T')[0] : ""}
                                        readOnly
                                        disabled
                                    />
                                    <Form.Text className="text-muted">
                                        This field cannot be modified
                                    </Form.Text>
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Label>Reliability score</Form.Label>
                                    <Form.Control
                                        type="number"
                                        name="reliabilityScore"
                                        value={ (formData as Customer).avgReliabilityScore !== undefined ? (formData as Customer).avgReliabilityScore : "-"}
                                        readOnly
                                        disabled
                                    />
                                    <Form.Text className="text-muted">
                                        This field cannot be modified
                                    </Form.Text>
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Label>Preferences</Form.Label>
                                    <Form.Control
                                        as="textarea"
                                        rows={2}
                                        name="preferences"
                                        value={(formData as Customer).preferences || ""}
                                        onChange={handleChange}
                                    />
                                </Form.Group>
                            </Form>

                            <div className="d-flex justify-content-center gap-3 mt-4">
                                <Button className="base-button px-5 mb-4" type="submit" onClick={handleSave}>
                                    Save
                                </Button>
                                <Button
                                    className="base-button px-5 mb-4"
                                    type="button"
                                    onClick={() => {
                                        setFormData(user);
                                        setEditing(false);
                                        setErrors({});
                                        setMessage("");
                                        setShowAlert(false);
                                    }}
                                >
                                    Cancel
                                </Button>
                            </div>
                        </>
                    ) : (
                        <>
                            <Row className="mb-3">
                                <Col xs={5} className="fw-semibold text-secondary">Phone</Col>
                                <Col xs={7}>{user.phone || "-"}</Col>
                            </Row>

                            {user.birthDate && (
                                <Row className="mb-3">
                                    <Col xs={5} className="fw-semibold text-secondary">Date of birth</Col>
                                    <Col xs={7}>{formatDate(user.birthDate)}</Col>
                                </Row>
                            )}

                            {me!!.role === "CUSTOMER" && (
                                <>
                                    <Row className="mb-3">
                                        <Col xs={5} className="fw-semibold text-secondary">Reliability score</Col>
                                        <Col xs={7}>{(user as Customer).avgReliabilityScore || "-"}</Col>
                                    </Row>
                                    <Row className="mb-3">
                                        <Col xs={5} className="fw-semibold text-secondary">Preferences</Col>
                                        <Col xs={7}>{(user as Customer).preferences || "-"}</Col>
                                    </Row>
                                </>
                            )}

                            {me!!.role === "STAFF" && (
                                <>
                                    {(user as Staff).position && (
                                        <Row className="mb-3">
                                            <Col xs={5} className="fw-semibold text-secondary">Position</Col>
                                            <Col xs={7}>{(user as Staff).position}</Col>
                                        </Row>
                                    )}

                                    {(user as Staff).hiredDate && (
                                        <Row className="mb-3">
                                            <Col xs={5} className="fw-semibold text-secondary">Hired date</Col>
                                            <Col xs={7}>{formatDate((user as Staff).hiredDate || "-")}</Col>
                                        </Row>
                                    )}
                                </>
                            )}

                            {me!!.role === "FLEET_MANAGER" && (
                                <>
                                    {(user as FleetManager).position && (
                                        <Row className="mb-3">
                                            <Col xs={5} className="fw-semibold text-secondary">Position</Col>
                                            <Col xs={7}>{(user as FleetManager).position}</Col>
                                        </Row>
                                    )}

                                    {(user as FleetManager).hiredDate && (
                                        <Row className="mb-3">
                                            <Col xs={5} className="fw-semibold text-secondary">Hired date</Col>
                                            <Col xs={7}>{formatDate((user as FleetManager).hiredDate || "-")}</Col>
                                        </Row>
                                    )}
                                </>
                            )}

                            {me!!.role === "CUSTOMER" && (
                                <div className="d-flex justify-content-center mt-4">
                                    <Button
                                        className="base-button px-5 mb-4"
                                        onClick={() => {
                                            setEditing(true);
                                            setMessage("");
                                            setShowAlert(false);
                                        }}
                                    >
                                        Edit profile
                                    </Button>
                                </div>
                            )}
                        </>
                    )}
                </Card.Body>
            </Card>

            <Modal show={showSuccessModal} centered size="sm">
                <Modal.Body>
                    <p className="text-center fw-semibold text-success fs-5 m-3">
                        {messageSuccessModal}
                    </p>
                </Modal.Body>
            </Modal>
        </Container>
    );
};

export default UserProfile;
