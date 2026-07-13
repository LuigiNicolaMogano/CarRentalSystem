import {Form, Row, Col, Button, Card, Alert, Modal} from 'react-bootstrap';
import React, { useState, useEffect } from 'react';
import {useNavigate, useParams} from 'react-router-dom';
import { reservationService_url } from './../../GlobalVariables.ts';
import {getCookieValue} from "../../utils/authentication/cookiesFunc.ts";

const AddVehiclePage = () => {
    const navigate = useNavigate();
    const { id } = useParams<{ id: string }>(); //model id
    const isModelContext = !!id; // per capire se arriviamo al form da un modello specifico

    // List of available brands
    const [brands, setBrands] = useState<string[]>([]);
    // Models based on selected brand
    const [models, setModels] = useState<{ modelId: number, model: string }[]>([]);
    // Mapping of brands and models -> { [brand]: { modelId, model}[] }
    const [brandMap, setBrandMap] = useState<{ [key: string]: { modelId: number, model: string }[] }>({});
    // Selected id car model
    const [selectedIDModel, setSelectedIDModel] = useState<number | undefined>();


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
        model: '',
        brand: '',
    });

    // Errors for Form fields
    const [errors, setErrors] = useState({
        licensePlate: '',
        vin: '',
        kilometersTravelled: '',
        totalFuel: '',
        model: '',
        brand: '',
    });




    // Fetch brands and models
    useEffect(() => {
        const fetchBrandsAndModels = async () => {
            try {
                const response = await fetch(`${reservationService_url}models/`);
                const data = await response.json();

                const newBrandMap: { [key: string]: { modelId: number, model: string }[] } = {};
                data.content.forEach((item: any) => {
                    if (!newBrandMap[item.brand]) {
                        newBrandMap[item.brand] = [];
                    }
                    newBrandMap[item.brand].push({
                        modelId: item.id,
                        model: item.model
                    });
                });

                // Set the map
                setBrandMap(newBrandMap);
                // Set the available(unique) brands
                setBrands(Object.keys(newBrandMap));

            } catch (error) {
                setMessage('Error fetching brands and models');
                setShowAlert(true);
            }
        };

        fetchBrandsAndModels().catch((err) => {
            console.error("Unhandled error in fetchBrandAndModels:", err);
        });
    }, []);

    useEffect(() => {
        if (!id) return;
        if (Object.keys(brandMap).length === 0) return;

        const modelId = Number(id);

        // cerco il modello dentro la mappa brand → models
        for (const [brand, models] of Object.entries(brandMap)) {
            const found = models.find(m => m.modelId === modelId);
            if (found) {
                setFormData(prev => ({
                    ...prev,
                    brand,
                    model: found.model
                }));

                setModels(models);              // popola la select model
                setSelectedIDModel(found.modelId);
                break;
            }
        }
    }, [id, brandMap]);


    const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement>) => {
        const { name, value } = e.target;

        if (name === 'model' && value) { // If model is selected, set the modelId in the form data
            const selectedModelInfo = brandMap[formData.brand]?.find(model => model.model === value);

            if (selectedModelInfo) {
                // Set id model selected essential later for post request
                setSelectedIDModel(selectedModelInfo.modelId)

                setFormData(prevData => ({
                    ...prevData,
                    model: value,
                }));
            }
        } else if (name === 'brand') {
            // Update models list based on selected brand
            const selectedListModels = brandMap[value] || [];
            setModels(selectedListModels);
            setSelectedIDModel(undefined)
            setFormData(prevData => ({
                ...prevData,
                brand: value,
                model: ''  // reset model when brand changes
            }));

        } else {
            //Update form data fields
            setFormData(prevData => ({
                ...prevData,
                [name]: value,
            }));
        }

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

        // Brand: required and cannot be just whitespace
        if (!formData.brand.trim()) {
            formErrors.brand = 'Brand is required';
            isValid = false;
        } else {
            formErrors.brand = '';
        }

        // Model: required and cannot be just whitespace
        if (!formData.model.trim()) {
            formErrors.model = 'Model is required';
            isValid = false;
        } else {
            formErrors.model = '';
        }

        setErrors(formErrors);
        return isValid;
    };


    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        setMessage("");

        const isValid = validateForm();
        if (isValid) {
            //POST request
            try {
                const modelResponse = await fetch(`${reservationService_url}models/${selectedIDModel}`);
                if (!modelResponse.ok) {
                    throw new Error("Failed to fetch model details");
                }
                const fullModel = await modelResponse.json();

                const response = await fetch(`${reservationService_url}vehicles/`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'X-XSRF-TOKEN': getCookieValue('XSRF-TOKEN') || '',
                    },
                    credentials: 'include',
                    body: JSON.stringify({
                        licensePlate: formData.licensePlate,
                        vin: formData.vin,
                        kilometersTravelled: formData.kilometersTravelled,
                        remainingFuel: 0,
                        totalFuel: formData.totalFuel,
                        model: fullModel
                    }),
                });


                if (response.ok) {
                    setMessageSuccessModal('Vehicle added successfully');
                    setShowSuccessModal(true);
                    setTimeout(() => navigate(
                        id ? `/models/${id}/vehicles` : '/models'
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



    return (
        <div className="d-flex justify-content-center align-items-center">
            <Card className="p-4 shadow-lg w-50">
                <Card.Title className="text-center mb-4">
                    <h3>Add New Vehicle</h3>
                </Card.Title>

                <Form>
                    {/* Basic Info */}
                    <Row className="mb-4 me-0 justify-content-center">
                        <Col md={10} className="mb-2">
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
                        <Col md={10} className="mb-4">
                            <Form.Group controlId="brand">
                                <Form.Label>Brand</Form.Label>
                                <Form.Select
                                    name="brand"
                                    value={formData.brand}
                                    onChange={handleChange}
                                    isInvalid={!!errors.brand}
                                    disabled={isModelContext}
                                    required={!isModelContext}
                                >
                                    <option value="">Select Brand...</option>
                                    {brands.map((brand, index) => (
                                        <option key={index} value={brand}>{brand}</option>
                                    ))}
                                </Form.Select>
                                <Form.Control.Feedback type="invalid">{errors.brand}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>

                        <Col md={10}>
                            <Form.Group controlId="model">
                                <Form.Label>Model</Form.Label>
                                <Form.Select
                                    name="model"
                                    value={formData.model}
                                    onChange={handleChange}
                                    isInvalid={!!errors.model}
                                    disabled={isModelContext}
                                    required={!isModelContext}
                                >
                                    <option value="">Select Model...</option>
                                    {models.map(model => (
                                        <option key={model.modelId} value={model.model}>{model.model}</option>
                                    ))}
                                </Form.Select>

                                <Form.Control.Feedback type="invalid">{errors.model}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                    </Row>

                    <Row className="mb-5 justify-content-center">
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
                    <Button className="base-button px-5 mb-3" type="submit" onClick={handleSubmit}>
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

export default AddVehiclePage;
