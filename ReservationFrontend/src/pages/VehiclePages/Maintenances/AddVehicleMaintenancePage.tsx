import {Form, Row, Col, Button, Card, Alert, Modal} from 'react-bootstrap';
import React, { useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { reservationService_url } from '../../../GlobalVariables.ts';
import {getCookieValue} from "../../../utils/authentication/cookiesFunc.ts";
//import {useUser} from "../../../contexts/AuthProvider.tsx";





const AddVehicleMaintenancePage = () => {
    const { modelId, id } = useParams<{ modelId: string, id: string }>();
    const navigate = useNavigate();

    //const me = useUser();

    const [formData, setFormData] = useState({
        description: '',
        startDate: '',
        endDate: '',
        status: '',
    });

    const [errors, setErrors] = useState({
        description: '',
        startDate: '',
        endDate: '',
        status: '',
    });

    const [message, setMessage] = useState('');
    const [showAlert, setShowAlert] = useState(false);

    const [showSuccessModal, setShowSuccessModal] = useState(false);
    const [messageSuccessModal, setMessageSuccessModal] = useState('');


    // Handle input change
    const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement>) => {
        const { name, value } = e.target;
        setFormData(prev => ({
            ...prev,
            [name]: value,
        }));
        setErrors(prev => ({
            ...prev,
            [name]: '',
        }));
    };

    // Validate form before submitting
    const validateForm = () => {
        const newErrors = {
            description: '',
            startDate: '',
            endDate: '',
            status: '',
        };

        let isValid = true;

        if (!formData.description.trim()) {
            newErrors.description = 'Description is required.';
            isValid = false;
        }

        if (!formData.startDate) {
            newErrors.startDate = 'Start date is required.';
            isValid = false;
        }

        if (!formData.endDate && formData.status !== 'IN_PROGRESS') {
            newErrors.endDate = 'End date is required unless the status is "In Progress".';
            isValid = false;
        }

        if (!formData.status) {
            newErrors.status = 'Status is required.';
            isValid = false;
        }

        setErrors(newErrors);
        return isValid;
    };


    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();

        const isValid = validateForm();
        if(isValid) {
            const requestBody = {
                description: formData.description,
                startDate: formData.startDate + 'T00:00:00.000Z',
                endDate: formData.endDate == '' ? null : formData.endDate + 'T00:00:00.000Z',
                status: formData.status.toUpperCase(),
                vehicleId: id,
            };

            try {
                const response = await fetch(`${reservationService_url}vehicles/${id}/maintenances/`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'X-XSRF-TOKEN': getCookieValue('XSRF-TOKEN') || '',
                    },
                    credentials: 'include',
                    body: JSON.stringify(requestBody),
                });

                if (response.ok) {
                    setMessageSuccessModal('Vehicle maintenance added successfully');
                    setShowSuccessModal(true);
                    setTimeout(() => navigate(
                        `/models/${modelId}/vehicles/${id}/maintenances`
                    ), 2000);
                } else {
                    const errorData = await response.json();
                    setMessage(errorData?.detail ? `Error in adding vehicle maintenance: ${errorData.detail}` : 'Something went wrong while adding the vehicle maintenance');
                    setShowAlert(true);
                }
            } catch (error) {
                setMessage(error ? `Error: ${error}` : 'Something went wrong');
                setShowAlert(true);
            }
        }
    };


    return (
        <div className="d-flex justify-content-center align-items-center">
            <Card className="p-4 shadow-lg w-50">
                <Card.Title className="text-center mb-4">
                    <h3>Add New Maintenance</h3>
                </Card.Title>

                <Form onSubmit={handleSubmit}>
                    <Row className="mb-4 justify-content-center">
                        <Col md={8}>
                            <Form.Group controlId="description">
                                <Form.Label>Description</Form.Label>
                                <Form.Control
                                    type="text"
                                    name="description"
                                    value={formData.description}
                                    onChange={handleChange}
                                    isInvalid={!!errors.description}
                                    placeholder="Enter maintenance description"
                                />
                                <Form.Control.Feedback type="invalid">
                                    {errors.description}
                                </Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                    </Row>

                    <Row className="mb-4 justify-content-center">
                        <Col md={8}>
                            <Form.Group controlId="status">
                                <Form.Label>Status</Form.Label>
                                <Form.Select
                                    name="status"
                                    value={formData.status}
                                    onChange={handleChange}
                                    isInvalid={!!errors.status}
                                >
                                    <option value="">Select status</option>
                                    <option value="SCHEDULED">Scheduled</option>
                                    <option value="IN_PROGRESS">In Progress</option>
                                    <option value="COMPLETED">Completed</option>
                                </Form.Select>
                                <Form.Control.Feedback type="invalid">
                                    {errors.status}
                                </Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                    </Row>

                    <Row className="mb-5 justify-content-center">
                        <Col md={4}>
                            <Form.Group controlId="startDate">
                                <Form.Label>Start Date</Form.Label>
                                <Form.Control
                                    type="date"
                                    name="startDate"
                                    value={formData.startDate}
                                    onChange={handleChange}
                                    isInvalid={!!errors.startDate}
                                />
                                <Form.Control.Feedback type="invalid">
                                    {errors.startDate}
                                </Form.Control.Feedback>
                            </Form.Group>
                        </Col>

                        {formData.status != 'IN_PROGRESS' && <Col md={4}>
                            <Form.Group controlId="endDate">
                                <Form.Label>End Date</Form.Label>
                                <Form.Control
                                    type="date"
                                    name="endDate"
                                    value={formData.endDate}
                                    onChange={handleChange}
                                    isInvalid={!!errors.endDate}
                                />
                                <Form.Control.Feedback type="invalid">
                                    {errors.endDate}
                                </Form.Control.Feedback>
                            </Form.Group>
                        </Col>}
                    </Row>


                    {showAlert && message && (
                        <Row className="mb-4 justify-content-center">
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
                        <Button className="base-button px-5 mb-3" type="submit">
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

export default AddVehicleMaintenancePage;
