import {Form, Row, Col, Button, Card, Alert, Modal} from 'react-bootstrap';
import React, { useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { reservationService_url } from '../../../GlobalVariables.ts';
import {getCookieValue} from "../../../utils/authentication/cookiesFunc.ts";

const AddVehicleNotesPage = () => {
    const { modelId, id } = useParams<{ modelId: string, id: string }>();
    const navigate = useNavigate();

    const [showAlert, setShowAlert] = useState(false);
    const [message, setMessage] = useState('');

    const [showSuccessModal, setShowSuccessModal] = useState(false);
    const [messageSuccessModal, setMessageSuccessModal] = useState('');

    const [formData, setFormData] = useState({
        content: '',
        author: '',
    });

    const [errors, setErrors] = useState({
        content: '',
        author: '',
        date: '',
    });

    // Handle input field changes and reset individual errors
    const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
        const { name, value } = e.target;
        setFormData({
            ...formData,
            [name]: value,
        });
        setErrors({
            ...errors,
            [name]: '',
        });
    };

    // Validate form fields before submission
    const validateForm = () => {
        const newErrors = {
            content: '',
            author: '',
            date: '',
        };
        let isValid = true;

        if (!formData.content.trim()) {
            newErrors.content = 'Content is required';
            isValid = false;
        }

        if (!formData.author.trim()) {
            newErrors.author = 'Author is required';
            isValid = false;
        }


        setErrors(newErrors);
        return isValid;
    };

    // Handle form submission
    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();

        const isValid = validateForm();
        if (isValid) {
            try {
                const requestBody = {
                    content: formData.content,
                    author: formData.author,
                    date:  getFormattedDate(), // Local date
                    vehicleId: id,
                };

                const response = await fetch(`${reservationService_url}vehicles/${id}/notes/`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'X-XSRF-TOKEN': getCookieValue('XSRF-TOKEN') || '',
                    },
                    credentials: 'include',
                    body: JSON.stringify(requestBody),
                });

                if (response.ok) {
                    setMessageSuccessModal('Note added successfully');
                    setShowSuccessModal(true);
                    setTimeout(() => navigate(
                        `/models/${modelId}/vehicles/${id}/notes`
                    ), 2000);
                } else {
                    const errorData = await response.json();
                    setMessage(errorData?.detail ? `Error in adding vehicle notes: ${errorData.detail}` : 'Something went wrong while adding the vehicle notes');
                    setShowAlert(true);
                }
            } catch (error) {
                setMessage(error ? `Error: ${error}` : 'Something went wrong');
                setShowAlert(true);
            }
        }
    };


    const getFormattedDate = (): string => {
        const now = new Date();
        const year = now.getFullYear();
        const month = String(now.getMonth() + 1).padStart(2, '0'); // Months are 0-based
        const day = String(now.getDate()).padStart(2, '0');
        return `${year}-${month}-${day}T00:00:00`;
    };

    return (
        <div className="d-flex justify-content-center align-items-center">
            <Card className="p-4 shadow-lg w-50">
                <Card.Title className="text-center mb-4">
                    <h3>Add New Note</h3>
                </Card.Title>

                <Form onSubmit={handleSubmit}>
                    <Row className="mb-4 justify-content-center">
                        <Col md={12}>
                            <Form.Group controlId="content">
                                <Form.Label>Content</Form.Label>
                                <Form.Control
                                    as="textarea"
                                    rows={4}
                                    name="content"
                                    value={formData.content}
                                    onChange={handleChange}
                                    isInvalid={!!errors.content}
                                    placeholder="Enter note content"
                                />
                                <Form.Control.Feedback type="invalid">
                                    {errors.content}
                                </Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                    </Row>

                    <Row className="mb-5 justify-content-center">
                        <Col md={8}>
                            <Form.Group controlId="author">
                                <Form.Label>Author</Form.Label>
                                <Form.Control
                                    type="text"
                                    name="author"
                                    value={formData.author}
                                    onChange={handleChange}
                                    isInvalid={!!errors.author}
                                    placeholder="Enter name"
                                />
                                <Form.Control.Feedback type="invalid">
                                    {errors.author}
                                </Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                    </Row>

                    {showAlert && message && (
                        <Row className="mb-4">
                            <Col>
                                <Alert
                                    dismissible
                                    show={showAlert}
                                    onClose={() => {
                                        setShowAlert(false);
                                        setMessage('');
                                    }}
                                    variant={message.includes('successfully') ? 'success' : 'danger'}
                                >
                                    {message}
                                </Alert>
                            </Col>
                        </Row>
                    )}

                    <div className="text-center">
                        <Button className="base-button px-5 mb-4" type="submit">
                            Save
                        </Button>
                    </div>
                </Form>
            </Card>


            {/* Success Modal */}
            <Modal
                show={showSuccessModal}
                centered
                size="sm"
            >
                <Modal.Body>
                    <p className="text-center fw-semibold text-success fs-5 m-3">
                        {messageSuccessModal}
                    </p>
                </Modal.Body>
            </Modal>
        </div>
    );
};

export default AddVehicleNotesPage;
