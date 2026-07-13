import {Form, Row, Col, Button, Card, Spinner, Alert, Modal} from 'react-bootstrap';
import React, {useEffect, useState} from 'react';
import {useNavigate, useParams} from "react-router-dom";
import {reservationService_url} from "../../GlobalVariables.ts";
import {getCookieValue} from "../../utils/authentication/cookiesFunc.ts";


const EditVehiclePage = () => {
    const { modelId, id } = useParams<{ modelId: string, id: string }>(); // id = Vehicle ID
    const navigate = useNavigate();


    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    const [showAlert, setShowAlert] = useState(false);
    const [message, setMessage] = useState('');

    const [showSuccessModal, setShowSuccessModal] = useState(false);
    const [messageSuccessModal, setMessageSuccessModal] = useState('');

    // Form labels
    const [formData, setFormData] = useState({
        licensePlate: '',
        vin: '',
        kilometersTravelled: '',
        totalFuel: '',
    });

    // Errors for Form fields
    const [errors, setErrors] = useState({
        licensePlate: '',
        vin: '',
        kilometersTravelled: '',
        totalFuel: '',
    });

    useEffect(() => {
        const fetchVehicle = async () => {
            setLoading(true);
            try {
                const response = await fetch(`${reservationService_url}vehicles/${id}`);
                const data = await response.json();
                if (data && Object.keys(data).length > 0) {
                    setFormData(data);
                }else{
                    setError("Vehicle not found");
                }
            } catch (error) {
                setError('Failed to load vehicle details');
            } finally {
                setLoading(false);
            }
        };

        fetchVehicle().catch((err) => {
            console.error("Unhandled error in fetchVehicle:", err);
        });
    }, [id]);  //Refresh when id changes



    // Handler for input changes
    const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement>) => {
        const { name, value } = e.target;

        setFormData(prevData => ({
            ...prevData,
            [name]: value,
        }));
        setErrors({
            ...errors,
            [name]: '',
        });
    };

    const validateForm = () => {
        let formErrors = { ...errors };
        let isValid = true;

        // License Plate: required, must match a simple pattern
        const licensePlateRegex = /^[A-Z0-9]{2,10}$/i;
        if (!formData.licensePlate.trim()) {
            formErrors.licensePlate = 'License plate is required';
            isValid = false;
        } else if (!licensePlateRegex.test(formData.licensePlate)) {
            formErrors.licensePlate = 'Invalid license plate format';
            isValid = false;
        } else {
            formErrors.licensePlate = '';
        }

        // VIN: required, exactly 17 alphanumeric characters (excluding I, O, Q)
        const vinRegex = /^[A-HJ-NPR-Z0-9]{17}$/i;
        if (!formData.vin.trim()) {
            formErrors.vin = 'VIN is required';
            isValid = false;
        } else if (!vinRegex.test(formData.vin)) {
            formErrors.vin = 'VIN must be 17 characters (no I, O, Q)';
            isValid = false;
        } else {
            formErrors.vin = '';
        }


        // Kilometers Travelled: must be greater than 0 and realistic (e.g., < 2 million)
        const km = Number(formData.kilometersTravelled);
        if (!km || km <= -1) {
            formErrors.kilometersTravelled = 'Kilometers must be greater than -1';
            isValid = false;
        } else if (km > 2_000_000) {
            formErrors.kilometersTravelled = 'Kilometers seems too high';
            isValid = false;
        } else {
            formErrors.kilometersTravelled = '';
        }

        // Total Fuel: must be greater than 0 and within a realistic range
        const fuel = Number(formData.totalFuel);
        if (!fuel || fuel <= 0) {
            formErrors.totalFuel = 'Total fuel must be greater than 0';
            isValid = false;
        } else if (fuel > 500) {
            formErrors.totalFuel = 'Fuel value too high (max 500)';
            isValid = false;
        } else {
            formErrors.totalFuel = '';
        }
        setErrors(formErrors);
        return isValid;
    };

    //Handler for form submission
    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        setMessage("");

        const isValid = validateForm();
        if (isValid) {
            try {
                const fixedVehicle = {
                    ...formData
                };
                const response = await fetch(`${reservationService_url}vehicles/${id}`, {
                    method: 'PUT',
                    headers: {
                        'Content-Type': 'application/json',
                        'X-XSRF-TOKEN': getCookieValue('XSRF-TOKEN') || '',
                    },
                    credentials: 'include',
                    body: JSON.stringify(fixedVehicle),
                });
                if (response.ok) {
                    setMessageSuccessModal('Vehicle modified successfully');
                    setShowSuccessModal(true);
                    setTimeout(() => navigate(
                        `/models/${modelId}/vehicles/${id}`
                    ), 2000);
                } else {
                    const contentType = response.headers.get("content-type");
                    if (contentType && contentType.includes("application/json")) {
                        const errorData = await response.json();
                        setMessage(errorData?.detail ? `${errorData.detail}` : 'Failed to add vehicle');
                    } else {
                        const errorText = await response.text();
                        setMessage(`${errorText}`);
                    }
                    setShowAlert(true);
                }
            } catch (error) {
                setMessage(error ? `Error: ${error}` : 'Something went wrong');
                setShowAlert(true);
            }
        }
    };


    if (loading) return <div className="d-flex justify-content-center align-items-center" style={{ height: '60vh' }}><Spinner/></div> ;
    if (error) return <Alert variant="danger">{error}</Alert>;
    if (!formData) return <p>No Vehicle found</p>;


    return (
        <div className="d-flex justify-content-center align-items-center">
            <Card className="p-4 shadow-lg w-50">
                <Card.Title className="text-center mb-4">
                    <h3>Edit Vehicle</h3>
                </Card.Title>

                <Form onSubmit={handleSubmit}>
                    {/* Basic Info */}
                    <Row className="mb-5 justify-content-center">
                        <Col md={10} className="mb-4">
                            <Form.Group controlId="licensePlate">
                                <Form.Label>License Plate</Form.Label>
                                <Form.Control
                                    type="text"
                                    name="licensePlate"
                                    value={formData.licensePlate}
                                    onChange={handleChange}
                                    isInvalid={!!errors.licensePlate}
                                    required
                                />
                                <Form.Control.Feedback type="invalid">{errors.licensePlate}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>

                        <Col md={10}>
                            <Form.Group controlId="vin">
                                <Form.Label>VIN</Form.Label>
                                <Form.Control
                                    type="text"
                                    name="vin"
                                    value={formData.vin}
                                    onChange={handleChange}
                                    isInvalid={!!errors.vin}
                                    required
                                />
                                <Form.Control.Feedback type="invalid">{errors.vin}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                    </Row>
                    <Row className="mb-4 justify-content-center">
                        <Col md={5}>
                            <Form.Group controlId="totalFuel">
                                <Form.Label>Total Fuel</Form.Label>
                                <Form.Control
                                    type="number"
                                    min={0}
                                    name="totalFuel"
                                    value={formData.totalFuel}
                                    onChange={handleChange}
                                    isInvalid={!!errors.totalFuel}
                                    required
                                />
                                <Form.Control.Feedback type="invalid">{errors.totalFuel}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col md={5}>
                            <Form.Group controlId="kilometersTravelled">
                                <Form.Label>Kilometers Travelled</Form.Label>
                                <Form.Control
                                    type="number"
                                    min={0}
                                    name="kilometersTravelled"
                                    value={formData.kilometersTravelled}
                                    onChange={handleChange}
                                    isInvalid={!!errors.kilometersTravelled}
                                    required
                                />
                                <Form.Control.Feedback type="invalid">{errors.kilometersTravelled}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                    </Row>

                    {showAlert && message && (
                        <Row className="mb-4">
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

                </Form>

                <div className="text-center">
                    <Button className="base-button px-5 mb-4" type="submit" onClick={handleSubmit}>
                        Save
                    </Button>
                </div>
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
export default EditVehiclePage;
