import {Form, Row, Col, Button, Card, Alert, Modal, Image} from 'react-bootstrap';
import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {reservationService_url} from "../../GlobalVariables.ts";
import {getCookieValue} from "../../utils/authentication/cookiesFunc.ts";


const AddCarModelPage = () => {
    const navigate = useNavigate();

    const [formData, setFormData] = useState({
        brand: '',
        model: '',
        modelYear: '',
        segment: '',
        doorNumber: '',
        seatingCapacity: '',
        luggageCapacity: '',
        category: '',
        engineType: '',
        transmissionType: '',
        drivetrain: '',
        motorDisplacement: '',
        airConditioning: false,
        infotainmentOptions: '',
        safetyFeatures: '',
        dailyPrice: '',
        description: '',
        image: '' // Initially empty, will be set after image upload
    });

    const [errors, setErrors] = useState<{ [key: string]: string }>({});
    const [showAlert, setShowAlert] = useState(false);
    const [message, setMessage] = useState('');

    const [showSuccessModal, setShowSuccessModal] = useState(false);
    const [messageSuccessModal, setMessageSuccessModal] = useState('');
    
    const [selectedImage, setSelectedImage] = useState<File | null>(null);
    const [imagePreview, setImagePreview] = useState<string>('');

    const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement>) => {
        const { name, value, type } = e.target;
        const checked = type === 'checkbox' ? (e.target as HTMLInputElement).checked : undefined;

        setFormData({
            ...formData,
            [name]: type === 'checkbox' ? checked : value,
        });
        setErrors((prev) => ({ ...prev, [name]: '' }));
    };

    const handleImageChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const file = e.target.files?.[0];
        if (file) {
            setSelectedImage(file);
            const reader = new FileReader();
            reader.onloadend = () => {
                setImagePreview(reader.result as string);
            };
            reader.readAsDataURL(file);
        }
    };

    const saveImageToPublic = (file: File): string => {
        // For simplicity, we'll just use the original filename
        // In a real deployment, you'd save to a server
        return file.name;
    };

    const validateForm = () => {
        const newErrors: { [key: string]: string } = {};
        let isValid = true;

        const requiredFields = [
            'brand', 'model', 'description', 'modelYear', 'segment', 'doorNumber', 'seatingCapacity',
            'luggageCapacity', 'category', 'engineType', 'transmissionType',
            'drivetrain', 'motorDisplacement', 'dailyPrice', 'safetyFeatures'
        ];

        requiredFields.forEach((field) => {
            if (!formData[field as keyof typeof formData]?.toString().trim()) {
                newErrors[field] = 'Required field';
                isValid = false;
            }
        });

        // Additional Validations



// Validate model year (Min: 1886, Max: current year)
        if (formData.modelYear == null || parseInt(formData.modelYear) < 1886 || parseInt(formData.modelYear) > new Date().getFullYear()) {
            newErrors.modelYear = 'Model year must be between 1886 and the current year';
            isValid = false;
        }

// Daily price (NotNull, >= 0)
        if (formData.dailyPrice == null || parseFloat(formData.dailyPrice) < 0) {
            newErrors.dailyPrice = 'Daily price must be a non-negative number';
            isValid = false;
        }

// Seating capacity (Min: 2, Max: 8)
        if (formData.seatingCapacity == null || parseInt(formData.seatingCapacity) < 2 || parseInt(formData.seatingCapacity) > 8) {
            newErrors.seatingCapacity = 'Seating capacity must be between 2 and 8';
            isValid = false;
        }

// Luggage capacity (Min: 0)
        if (formData.luggageCapacity == null || parseInt(formData.luggageCapacity) < 0) {
            newErrors.luggageCapacity = 'Luggage capacity cannot be negative';
            isValid = false;
        }

// Door number (Min: 2, Max: 5)
        if (formData.doorNumber == null || parseInt(formData.doorNumber) < 2 || parseInt(formData.doorNumber) > 5) {
            newErrors.doorNumber = 'Door number must be between 2 and 5';
            isValid = false;
        }

// Motor displacement (NotNull, > 0)
        if (formData.motorDisplacement == null || parseInt(formData.motorDisplacement) <= 0) {
            newErrors.motorDisplacement = 'Motor displacement must be a positive number';
            isValid = false;
        }

        // Brand (NotBlank, Size 2–50)
        if (!formData.brand || formData.brand.trim().length < 2 || formData.brand.trim().length > 50) {
            newErrors.brand = 'Brand must be between 2 and 50 characters';
            isValid = false;
        }

// Model (NotBlank, Size 2–50)
        if (!formData.model || formData.model.trim().length < 2 || formData.model.trim().length > 50) {
            newErrors.model = 'Model must be between 2 and 50 characters';
            isValid = false;
        }

// Description (NotBlank, Size 2–700)
        if (!formData.description || formData.description.trim().length < 2 || formData.description.trim().length > 700) {
            newErrors.description = 'Description must be between 2 and 700 characters';
            isValid = false;
        }

// Safety features (NotBlank, Max 500)
        if (!formData.safetyFeatures || formData.safetyFeatures.trim().length < 3 || formData.safetyFeatures.trim().length > 500) {
            newErrors.safetyFeatures = 'Safety features must be between 3 and 500 characters';
            isValid = false;
        }

// Infotainment options (Optional, Max 500)
        if (formData.infotainmentOptions && formData.infotainmentOptions.length > 500) {
            newErrors.infotainmentOptions = 'Infotainment options must be 500 characters or less';
            isValid = false;
        }

// Category (NotBlank)
        if (!formData.category || formData.category.trim().length === 0) {
            newErrors.category = 'Category is required';
            isValid = false;
        }

// Segment (NotBlank)
        if (!formData.segment || formData.segment.trim().length === 0) {
            newErrors.segment = 'Segment is required';
            isValid = false;
        }

// Engine type (NotNull, enum)
        if (!formData.engineType) {
            newErrors.engineType = 'Engine type is required';
            isValid = false;
        }

// Transmission type (NotNull, enum)
        if (!formData.transmissionType) {
            newErrors.transmissionType = 'Transmission type is required';
            isValid = false;
        }

// Drivetrain (NotNull, enum)
        if (!formData.drivetrain) {
            newErrors.drivetrain = 'Drivetrain is required';
            isValid = false;
        }

// Air conditioning (NotNull, boolean)
        if (formData.airConditioning === null || formData.airConditioning === undefined) {
            newErrors.airConditioning = 'Air conditioning value is required';
            isValid = false;
        }



        setErrors(newErrors);
        return isValid;
    };


    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        if (!validateForm()) return;

        try {
            let imageName = 'car-default.jpg'; // default image
            
            // Just use the filename if an image is selected
            if (selectedImage) {
                imageName = saveImageToPublic(selectedImage);
            }
            
            // Update form data with the image name
            const formDataWithImage = {
                ...formData,
                image: imageName
            };

            const response = await fetch(`${reservationService_url}models/`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'X-XSRF-TOKEN': getCookieValue('XSRF-TOKEN') || '',
                },
                credentials: 'include',
                body: JSON.stringify(formDataWithImage),
            });

            if (response.ok) {
                setMessageSuccessModal('Car Model added successfully');
                setShowSuccessModal(true);
                setTimeout(() => navigate(-1), 2000);
            } else {
                const errorData = await response.json();
                setMessage(errorData?.detail ? `Error in adding car model: ${errorData.detail}` : 'Something went wrong while adding the car model');
                setShowAlert(true);
            }
        } catch (error) {
            setMessage(error ? `Error: ${error}` : 'Something went wrong');
            setShowAlert(true);
        }
    };


    return (

        <div className="d-flex justify-content-center align-items-center">
            <Card className="p-4 shadow-lg w-75">
                <Card.Title className="text-center mb-4">
                    <h3>Add New Car Model</h3>
                </Card.Title>

                <Form onSubmit={handleSubmit}>
                    <Row className="mb-4 justify-content-center">
                        <Col md={5}>
                            <Form.Group controlId="brand">
                                <Form.Label>Brand</Form.Label>
                                <Form.Control
                                    type="text"
                                    name="brand"
                                    value={formData.brand}
                                    onChange={handleChange}
                                    isInvalid={!!errors.brand}
                                />
                                <Form.Control.Feedback type="invalid">{errors.brand}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col md={5}>
                            <Form.Group controlId="model">
                                <Form.Label>Model</Form.Label>
                                <Form.Control
                                    type="text"
                                    name="model"
                                    value={formData.model}
                                    onChange={handleChange}
                                    isInvalid={!!errors.model}
                                />
                                <Form.Control.Feedback type="invalid">{errors.model}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                    </Row>


                    <Row className="mb-4 justify-content-center">
                        <Col md={10}>
                            <Form.Group controlId="description">
                                <Form.Label>Description</Form.Label>
                                <Form.Control
                                    as="textarea"
                                    rows={4}
                                    name="description"
                                    value={formData.description}
                                    onChange={handleChange}
                                    isInvalid={!!errors.description}
                                    placeholder="Enter description"
                                />
                                <Form.Control.Feedback type="invalid">
                                    {errors.description}
                                </Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                    </Row>

                    <Row className="mb-4 justify-content-center">
                        <Col md={10}>
                            <Form.Group controlId="image">
                                <Form.Label>Car Image</Form.Label>
                                <Form.Control
                                    type="file"
                                    accept="image/*"
                                    onChange={handleImageChange}
                                />
                                {imagePreview && (
                                    <div className="mt-3">
                                        <Image 
                                            src={imagePreview} 
                                            alt="Car preview" 
                                            thumbnail 
                                            style={{ maxHeight: '200px', maxWidth: '300px' }}
                                        />
                                    </div>
                                )}
                            </Form.Group>
                        </Col>
                    </Row>

                    <Row className="mb-3">
                        <Col md={4}>
                            <Form.Group controlId="modelYear">
                                <Form.Label>Model Year</Form.Label>
                                <Form.Control
                                    type="number"
                                    name="modelYear"
                                    value={formData.modelYear}
                                    onChange={handleChange}
                                    isInvalid={!!errors.modelYear}
                                />
                                <Form.Control.Feedback type="invalid">{errors.modelYear}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col md={4}>
                            <Form.Group controlId="segment">
                                <Form.Label>Segment</Form.Label>
                                <Form.Control
                                    type="text"
                                    name="segment"
                                    value={formData.segment}
                                    onChange={handleChange}
                                    isInvalid={!!errors.segment}
                                />
                                <Form.Control.Feedback type="invalid">{errors.segment}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col md={4}>
                            <Form.Group controlId="category">
                                <Form.Label>Category</Form.Label>
                                <Form.Control
                                    type="text"
                                    name="category"
                                    value={formData.category}
                                    onChange={handleChange}
                                    isInvalid={!!errors.category}
                                />
                                <Form.Control.Feedback type="invalid">{errors.category}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                    </Row>

                    <Row className="mb-3">
                        <Col md={4}>
                            <Form.Group controlId="doorNumber">
                                <Form.Label>Doors</Form.Label>
                                <Form.Control
                                    type="number"
                                    name="doorNumber"
                                    value={formData.doorNumber}
                                    onChange={handleChange}
                                    isInvalid={!!errors.doorNumber}
                                />
                                <Form.Control.Feedback type="invalid">{errors.doorNumber}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col md={4}>
                            <Form.Group controlId="seatingCapacity">
                                <Form.Label>Seating Capacity</Form.Label>
                                <Form.Control
                                    type="number"
                                    name="seatingCapacity"
                                    value={formData.seatingCapacity}
                                    onChange={handleChange}
                                    isInvalid={!!errors.seatingCapacity}
                                />
                                <Form.Control.Feedback type="invalid">{errors.seatingCapacity}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col md={4}>
                            <Form.Group controlId="luggageCapacity">
                                <Form.Label>Luggage Capacity</Form.Label>
                                <Form.Control
                                    type="number"
                                    name="luggageCapacity"
                                    value={formData.luggageCapacity}
                                    onChange={handleChange}
                                    isInvalid={!!errors.luggageCapacity}
                                />
                                <Form.Control.Feedback type="invalid">{errors.luggageCapacity}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                    </Row>

                    <Row className="mb-3">
                        <Col md={4}>
                            <Form.Group controlId="engineType">
                                <Form.Label>Engine Type</Form.Label>
                                <Form.Select
                                    name="engineType"
                                    value={formData.engineType}
                                    onChange={handleChange}
                                    isInvalid={!!errors.engineType}
                                >
                                    <option value="">Select...</option>
                                    <option value="Petrol">Petrol</option>
                                    <option value="Diesel">Diesel</option>
                                    <option value="Electric">Electric</option>
                                    <option value="Hybrid">Hybrid</option>
                                </Form.Select>
                                <Form.Control.Feedback type="invalid">{errors.engineType}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col md={4}>
                            <Form.Group controlId="transmissionType">
                                <Form.Label>Transmission</Form.Label>
                                <Form.Select
                                    name="transmissionType"
                                    value={formData.transmissionType}
                                    onChange={handleChange}
                                    isInvalid={!!errors.transmissionType}
                                >
                                    <option value="">Select...</option>
                                    <option value="Manual">Manual</option>
                                    <option value="Automatic">Automatic</option>
                                </Form.Select>
                                <Form.Control.Feedback type="invalid">{errors.transmissionType}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col md={4}>
                            <Form.Group controlId="drivetrain">
                                <Form.Label>Drivetrain</Form.Label>
                                <Form.Select
                                    name="drivetrain"
                                    value={formData.drivetrain}
                                    onChange={handleChange}
                                    isInvalid={!!errors.drivetrain}
                                >
                                    <option value="">Select...</option>
                                    <option value="FWD">FWD</option>
                                    <option value="RWD">RWD</option>
                                    <option value="AWD">AWD</option>
                                </Form.Select>
                                <Form.Control.Feedback type="invalid">{errors.drivetrain}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                    </Row>

                    <Row className="mb-4 justify-content-center">
                        <Col md={5}>
                            <Form.Group controlId="motorDisplacement">
                                <Form.Label>Motor Displacement</Form.Label>
                                <Form.Control
                                    type="text"
                                    name="motorDisplacement"
                                    value={formData.motorDisplacement}
                                    onChange={handleChange}
                                    isInvalid={!!errors.motorDisplacement}
                                />
                                <Form.Control.Feedback type="invalid">{errors.motorDisplacement}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col md={5}>
                            <Form.Group controlId="dailyPrice">
                                <Form.Label>Daily Price ($)</Form.Label>
                                <Form.Control
                                    type="number"
                                    name="dailyPrice"
                                    value={formData.dailyPrice}
                                    onChange={handleChange}
                                    isInvalid={!!errors.dailyPrice}
                                />
                                <Form.Control.Feedback type="invalid">{errors.dailyPrice}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                    </Row>

                    <Row className="mb-4 justify-content-center">
                        <Col md={5}>
                            <Form.Group controlId="infotainmentOptions">
                                <Form.Label>Infotainment Options</Form.Label>
                                <Form.Control
                                    type="text"
                                    name="infotainmentOptions"
                                    value={formData.infotainmentOptions}
                                    onChange={handleChange}
                                />
                            </Form.Group>
                        </Col>
                        <Col md={5}>
                            <Form.Group controlId="safetyFeatures">
                                <Form.Label>Safety Features</Form.Label>
                                <Form.Control
                                    type="text"
                                    name="safetyFeatures"
                                    value={formData.safetyFeatures}
                                    onChange={handleChange}
                                    isInvalid={!!errors.dailyPrice}
                                />
                                <Form.Control.Feedback type="invalid">{errors.safetyFeatures}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col md={6} className="mt-4 mb-3">
                            <Form.Group controlId="airConditioning" >
                                <Form.Check
                                    type="checkbox"
                                    label="Air Conditioning"
                                    name="airConditioning"
                                    checked={formData.airConditioning}
                                    onChange={handleChange}
                                />
                            </Form.Group>
                        </Col>
                    </Row>



                    {showAlert && message && (
                        <Row className="mb-4">
                            <Col>
                                <Alert
                                    dismissible
                                    show={showAlert}
                                    onClose={() => setShowAlert(false)}
                                    variant={message.includes('successfully') ? 'success' : 'danger'}
                                >
                                    {message}
                                </Alert>
                            </Col>
                        </Row>
                    )}

                    <div className="text-center">
                        <Button type="submit" className="base-button px-5 mb-4">Save</Button>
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

export default AddCarModelPage;
