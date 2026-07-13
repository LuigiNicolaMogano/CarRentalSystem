import {Form, Row, Col, Button, Card, Spinner, Alert, Modal} from 'react-bootstrap';
import React, {useEffect, useState} from 'react';
import {useNavigate, useParams} from "react-router-dom";
import {reservationService_url} from "../../../GlobalVariables.ts";
import {getCookieValue} from "../../../utils/authentication/cookiesFunc.ts";


const EditVehicleMaintenancePage = () => {
    const { modelId, id, maintenanceId } = useParams<{ modelId: string, id: string, maintenanceId: string }>();
    const navigate = useNavigate();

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



    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);


    const [showAlert, setShowAlert] = useState(false);
    const [message, setMessage] = useState('');

    const [showSuccessModal, setShowSuccessModal] = useState(false);
    const [messageSuccessModal, setMessageSuccessModal] = useState('');

    // Fetch maintenance data when the component mounts or when the ID changes
    useEffect(() => {
        const fetchMaintenance = async () => {
            setLoading(true);
            try {
                const response = await fetch(`${reservationService_url}vehicles/${id}/maintenances/${maintenanceId}`);
                const data = await response.json();

                if (data && Object.keys(data).length > 0) {
                    setFormData(data);
                }else{
                    setError("Maintenance not found");
                }

            } catch (error) {
                setError('Failed to load vehicle details');
            } finally {
                setLoading(false);
            }
        };

        fetchMaintenance().catch((err) => {
            console.error("Unhandled error in fetchMaintenance:", err);
        });
    }, [id, maintenanceId]); //Refresh when id or maintenanceId changes



    // Handler for input changes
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

        if (!formData.status) {
            newErrors.status = 'Status is required.';
            isValid = false;
        }

        setErrors(newErrors);
        return isValid;
    };

    // Handler for form submission
    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        if (!validateForm()) return;
        try {
            const fixedMaintenance = {
                ...formData,
                status: formData?.status.toUpperCase(),
            };
            const response = await fetch(`${reservationService_url}vehicles/${id}/maintenances/${maintenanceId}`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    'X-XSRF-TOKEN': getCookieValue('XSRF-TOKEN') || '',
                },
                credentials: 'include',
                body: JSON.stringify(fixedMaintenance),
            });
            if (response.ok) {
                setMessageSuccessModal('Maintenance modified successfully');
                setShowSuccessModal(true);
                setTimeout(() => navigate(
                    `/models/${modelId}/vehicles/${id}/maintenances/${maintenanceId}`
                ), 2000);
            } else {
                const errorData = await response.json();
                setMessage(errorData?.detail ? `Error in editing maintenance: ${errorData.detail}` : 'Something went wrong while editing the maintenance');
                setShowAlert(true);
            }
        } catch (error) {
            setMessage(error ? `Error: ${error}` : 'Something went wrong');
            setShowAlert(true);
        }
    };



    if (loading) return <div className="d-flex justify-content-center align-items-center" style={{ height: '60vh' }}><Spinner/></div> ;
    if (error) return <Alert variant="danger">{error}</Alert>;

    if (!formData) return <p>No maintenance found</p>;


    return (
        <div className="d-flex justify-content-center align-items-center">

            <Card className="p-4 shadow-lg w-50">
                <Card.Title className="text-center mb-4">
                    <h3>Edit Maintenance</h3>
                </Card.Title>

                <Form onSubmit={handleSubmit}>
                    {/* Basic Info */}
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
                                    onClose={()=> {
                                        setShowAlert(false)
                                        setMessage("")
                                    }}
                                    variant="danger">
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

export default EditVehicleMaintenancePage;
