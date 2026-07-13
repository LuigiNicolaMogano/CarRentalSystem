import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {Form, Row, Col, Button, Spinner, Alert, Container, Card} from 'react-bootstrap';
import { reservationService_url } from "../../GlobalVariables";
import { parseISO, format, isBefore } from 'date-fns';
import {getCookieValue} from "../../utils/authentication/cookiesFunc.ts";

const EditReservation = ({ reservationId }: { reservationId: string }) => {
    const navigate = useNavigate();

    const [formData, setFormData] = useState({
        startDate: '',
        startTime: '',
        endDate: '',
        endTime: ''
    });

    const [errors, setErrors] = useState({
        startDate: '',
        startTime: '',
        endDate: '',
        endTime: ''
    });

    const [loading, setLoading] = useState(false);
    const [submitting, setSubmitting] = useState(false);
    const [error, setError] = useState<string | null>(null);


    // Fetch reservation details
    useEffect(() => {
        const fetchReservation = async () => {
            setLoading(true);
            setError(null);

            try {
                const res = await fetch(`${reservationService_url}reservations/${reservationId}`);
                const data = await res.json();
                if (!res.ok) {
                    setError(data.detail || 'Failed to fetch reservation data');
                }

                const start = parseISO(data.startDate);
                const end = parseISO(data.endDate);

                setFormData({
                    startDate: format(start, 'yyyy-MM-dd'),
                    startTime: format(start, 'HH:mm'),
                    endDate: format(end, 'yyyy-MM-dd'),
                    endTime: format(end, 'HH:mm'),
                });

            } catch (err) {
                if (err instanceof Error) {
                    setError(err.message);
                } else {
                    setError('Unknown error occurred.');
                }
            } finally {
                setLoading(false);
            }
        };

        fetchReservation();
    }, [reservationId]);


    // Handle input changes
    const handleInputChange = (field: string, value: string) => {
        setFormData(prev => ({
            ...prev,
            [field]: value
        }));

        setErrors(prev => ({
            ...prev,
            [field]: ''
        }));
    };


    // Validate form inputs
    const validateForm = () => {
        const newErrors: typeof errors = {
            startDate: '',
            startTime: '',
            endDate: '',
            endTime: ''
        };
        let isValid = true;

        if (!formData.startDate) {
            newErrors.startDate = 'Start date is required';
            isValid = false;
        }
        if (!formData.startTime) {
            newErrors.startTime = 'Start time is required';
            isValid = false;
        }
        if (!formData.endDate) {
            newErrors.endDate = 'End date is required';
            isValid = false;
        }
        if (!formData.endTime) {
            newErrors.endTime = 'End time is required';
            isValid = false;
        }

        if (isValid) {
            const startDateTime = parseISO(`${formData.startDate}T${formData.startTime}`);
            const endDateTime = parseISO(`${formData.endDate}T${formData.endTime}`);

            if (!isBefore(startDateTime, endDateTime)) {
                newErrors.endDate = 'End date/time must be after start date/time';
                newErrors.endTime = 'End date/time must be after start date/time';
                isValid = false;
            }
        }

        setErrors(newErrors);
        return isValid;
    };


    // Handle submission
    const handleSave = async () => {
        if (!validateForm()) {
            return;
        }

        const updatedReservation = {
            startDate: `${formData.startDate}T${formData.startTime}:00Z`,
            endDate: `${formData.endDate}T${formData.endTime}:00Z`,
        };

        setSubmitting(true);
        setError(null);

        try {
            const res = await fetch(`${reservationService_url}reservations/${reservationId}`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    'X-XSRF-TOKEN': getCookieValue('XSRF-TOKEN') || '',
                },
                credentials: 'include',
                body: JSON.stringify(updatedReservation),
            });

            const data = await res.json();

            if (!res.ok) {
                setError(data.detail || 'Failed to update reservation');
            } else {
                // Success -> Redirect to ReservationDetails page with a success state
                navigate(`/reservations/${reservationId}`, {
                    state: { success: true }
                });
            }
        } catch (err) {
            if (err instanceof Error) {
                setError(err.message);
            } else {
                setError('Unknown error occurred while updating reservation.');
            }
        } finally {
            setSubmitting(false);
        }
    };

    const handleClose = () => {
        navigate(`/reservations/${reservationId}`, {
            state: { success: false }
        });
    };


    if (loading || submitting) {
        return (
            <div className="d-flex justify-content-center align-items-center" style={{ height: '40vh' }}>
                <Spinner animation="border" style={{ color: 'var(--primary-color)' }} />
            </div>
        );
    }

    return (
        <Container className="my-1 justify-content-center">
            <hr />
            <Card className="p-4 w-50 mx-auto mt-4">
                <Card.Title className="text-center mb-4" style={{color: 'var(--primary-color)'}}>
                    <h3>Edit Reservation</h3>
                </Card.Title>

                {error && (
                    <Alert variant="danger" className="text-center fw-bold">
                        {error}
                    </Alert>
                )}

                <Form>
                    <Row className="mb-3 justify-content-center">
                        <Col md={5}>
                            <Form.Label>Start Date</Form.Label>
                            <Form.Control
                                type="date"
                                value={formData.startDate}
                                onChange={(e) => handleInputChange('startDate', e.target.value)}
                                isInvalid={!!errors.startDate}
                            />
                            <Form.Control.Feedback type="invalid">{errors.startDate}</Form.Control.Feedback>
                        </Col>
                        <Col md={3}>
                            <Form.Label>Start Time</Form.Label>
                            <Form.Control
                                type="time"
                                value={formData.startTime}
                                onChange={(e) => handleInputChange('startTime', e.target.value)}
                                isInvalid={!!errors.startTime}
                            />
                            <Form.Control.Feedback type="invalid">{errors.startTime}</Form.Control.Feedback>
                        </Col>
                    </Row>

                    <Row className="mb-5 justify-content-center">
                        <Col md={5}>
                            <Form.Label>End Date</Form.Label>
                            <Form.Control
                                type="date"
                                value={formData.endDate}
                                onChange={(e) => handleInputChange('endDate', e.target.value)}
                                isInvalid={!!errors.endDate}
                            />
                            <Form.Control.Feedback type="invalid">{errors.endDate}</Form.Control.Feedback>
                        </Col>
                        <Col md={3}>
                            <Form.Label>End Time</Form.Label>
                            <Form.Control
                                type="time"
                                value={formData.endTime}
                                onChange={(e) => handleInputChange('endTime', e.target.value)}
                                isInvalid={!!errors.endTime}
                            />
                            <Form.Control.Feedback type="invalid">{errors.endTime}</Form.Control.Feedback>
                        </Col>
                    </Row>

                    <div className="text-center">
                        <Button
                            variant="outline"
                            className="me-2 details-button"
                            onClick={handleClose}
                            disabled={submitting}
                        >
                            Cancel
                        </Button>
                        <Button
                            className="base-button"
                            onClick={handleSave}
                            disabled={submitting}
                        >
                            Check vehicle availability
                        </Button>
                    </div>
                </Form>
            </Card>
        </Container>
    );
};

export default EditReservation;
