import {Form, Row, Col, Button, Card, Spinner, Alert, Modal, Image} from 'react-bootstrap';
import React, {useEffect, useState} from 'react';
import {useNavigate, useParams} from "react-router-dom";
import {reservationService_url} from "../../GlobalVariables.ts";
import {getCookieValue} from "../../utils/authentication/cookiesFunc.ts";


const EditCarModelPage = () => {
    const { id } = useParams<{ id: string }>();
    const navigate = useNavigate();
    const [errors, setErrors] = useState<{ [key: string]: string }>({});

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


    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    const [showAlert, setShowAlert] = useState(false);
    const [message, setMessage] = useState('');

    const [showSuccessModal, setShowSuccessModal] = useState(false);
    const [messageSuccessModal, setMessageSuccessModal] = useState('');
    
    const [selectedImage, setSelectedImage] = useState<File | null>(null);
    const [imagePreview, setImagePreview] = useState<string>('');

    // Fetch car model data
    useEffect(() => {
        const fetchCar = async () => {
            try {
                const response = await fetch(`${reservationService_url}models/${id}`);
                const data = await response.json();
                if (data && Object.keys(data).length > 0) {
                    setFormData(data);
                    // Set image preview if image exists in database
                    if (data.image) {
                        setImagePreview(`/images/${data.image}`);
                    }
                }else{
                    setError("Car model not found");
                }
            } catch (err) {
                setError((err as Error).message);
            } finally {
                setLoading(false);
            }
        };
        fetchCar().catch((err) => {
            console.error("Unhandled error in fetchCar:", err);
        });
    }, [id]);



    // Handler for input changes
    const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement>) => {
        const { name, value } = e.target;
        const {  type } = e.target;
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
            'brand', 'model','description',  'modelYear', 'segment', 'doorNumber', 'seatingCapacity',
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

        // Validate model year
        if (formData.modelYear && (parseInt(formData.modelYear) < 1900 || parseInt(formData.modelYear) > new Date().getFullYear())) {
            newErrors.modelYear = 'Invalid model year. Must be between 1900 and the current year';
            isValid = false;
        }

        // Validate daily price to ensure it is a positive number
        if (formData.dailyPrice && parseFloat(formData.dailyPrice) <= 0) {
            newErrors.dailyPrice = 'Daily price must be a positive number';
            isValid = false;
        }

        // Validate seating capacity and luggage capacity to be positive numbers
        if (formData.seatingCapacity && parseInt(formData.seatingCapacity) <= 0) {
            newErrors.seatingCapacity = 'Seating capacity must be a positive number';
            isValid = false;
        }

        if (formData.luggageCapacity && parseInt(formData.luggageCapacity) <= 0) {
            newErrors.luggageCapacity = 'Luggage capacity must be a positive number';
            isValid = false;
        }

        if (formData.doorNumber && parseInt(formData.doorNumber) <= 0) {
            newErrors.doorNumber = 'Door number must be a positive number';
            isValid = false;
        }

        if (formData.motorDisplacement && parseInt(formData.motorDisplacement) <= 0) {
            newErrors.motorDisplacement = 'Motor displacement must be a positive number';
            isValid = false;
        }

        // Check the length of string fields
        if (formData.brand && formData.brand.length < 2) {
            newErrors.brand = 'Brand must be at least 2 characters long';
            isValid = false;
        }

        if (formData.model && formData.model.length < 2) {
            newErrors.model = 'Model must be at least 2 characters long';
            isValid = false;
        }

        if (formData.safetyFeatures && formData.safetyFeatures.length < 3) {
            newErrors.safetyFeatures = 'Safety features should be at least 3 characters long';
            isValid = false;
        }
        if (formData.description && formData.description.length < 2) {
            newErrors.description = 'Description must be at least 2 characters long';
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
            let imageName = formData.image || 'car-default.jpg'; // keep existing image or default
            
            // Use new image filename if selected
            if (selectedImage) {
                imageName = saveImageToPublic(selectedImage);
                console.log('New image name:', imageName);
            }
            
            console.log('Final image name to save:', imageName);
            
            // Update form data with the image name
            const formDataWithImage = {
                ...formData,
                image: imageName,
                drivetrain: formData?.drivetrain.toUpperCase(),
            };
            
            console.log('Data being sent:', formDataWithImage);
            
            const response = await fetch(`${reservationService_url}models/${id}`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    'X-XSRF-TOKEN': getCookieValue('XSRF-TOKEN') || '',
                },
                credentials: 'include',
                body: JSON.stringify(formDataWithImage),
            });
            if (response.ok) {
                setMessageSuccessModal('Car Model modified successfully');
                setShowSuccessModal(true);
                setTimeout(() => navigate(-1), 2000);
            } else {
                const errorData = await response.json();
                setMessage(errorData?.detail ? `Error in editing model: ${errorData.detail}` : 'Something went wrong while editing the car model');
                setShowAlert(true);
            }
        } catch (error) {
            setMessage(error ? `Error: ${error}` : 'Something went wrong');
            setShowAlert(true);
        }    };



    if (loading) return <div className="d-flex justify-content-center align-items-center" style={{ height: '60vh' }}><Spinner/></div> ;
    if (error) return <Alert variant="danger" className="text-center my-4">{error}</Alert>;
    if (!formData) return null;

    return (
        <div className="d-flex justify-content-center align-items-center">

            <Card className="p-4 shadow-lg w-75">
                <Card.Title className="text-center mb-4">
                    <h3>Edit car model</h3>
                </Card.Title>

                <Form onSubmit={handleSubmit}>
                    {/* Basic Info */}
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
                                {(imagePreview || formData.image) && (
                                    <div className="mt-3">
                                        <Image 
                                            src={imagePreview || `/images/${formData.image}`} 
                                            alt="Car preview" 
                                            thumbnail 
                                            style={{ maxHeight: '200px', maxWidth: '300px' }}
                                        />
                                    </div>
                                )}
                            </Form.Group>
                        </Col>
                    </Row>


                    <Row className="mb-4">
                        <Col md={4}>
                            <Form.Group controlId="modelYear">
                                <Form.Label>Model Year</Form.Label>
                                <Form.Control type="number" name="modelYear" value={formData.modelYear} onChange={handleChange} isInvalid={!!errors.modelYear} />
                                <Form.Control.Feedback type="invalid">{errors.modelYear}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col md={4}>
                            <Form.Group controlId="segment">
                                <Form.Label>Segment</Form.Label>
                                <Form.Control type="text" name="segment" value={formData.segment} onChange={handleChange} isInvalid={!!errors.segment} />
                                <Form.Control.Feedback type="invalid">{errors.segment}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col md={4}>
                            <Form.Group controlId="category">
                                <Form.Label>Category</Form.Label>
                                <Form.Control type="text" name="category" value={formData.category} onChange={handleChange} isInvalid={!!errors.category} />
                                <Form.Control.Feedback type="invalid">{errors.category}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                    </Row>

                    <Row className="mb-4">
                        <Col md={4}>
                            <Form.Group controlId="doorNumber">
                                <Form.Label>Doors</Form.Label>
                                <Form.Control type="number" name="doorNumber" value={formData.doorNumber} onChange={handleChange} isInvalid={!!errors.doorNumber} />
                                <Form.Control.Feedback type="invalid">{errors.doorNumber}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col md={4}>
                            <Form.Group controlId="seatingCapacity">
                                <Form.Label>Seating Capacity</Form.Label>
                                <Form.Control type="number" name="seatingCapacity" value={formData.seatingCapacity} onChange={handleChange}
                                              isInvalid={!!errors.seatingCapacity}
                                />
                                <Form.Control.Feedback type="invalid">{errors.seatingCapacity}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col md={4}>
                            <Form.Group controlId="luggageCapacity">
                                <Form.Label>Luggage Capacity</Form.Label>
                                <Form.Control type="number" name="luggageCapacity" value={formData.luggageCapacity} onChange={handleChange} isInvalid={!!errors.luggageCapacity}
                                />
                                <Form.Control.Feedback type="invalid">{errors.luggageCapacity}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                    </Row>

                    {/* Technical */}
                    <Row className="mb-4">
                        <Col md={4}>
                            <Form.Group controlId="engineType">
                                <Form.Label>Engine Type</Form.Label>
                                <Form.Select name="engineType" value={formData.engineType} onChange={handleChange}  isInvalid={!!errors.engineType}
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
                                <Form.Select name="transmissionType" value={formData.transmissionType} onChange={handleChange} isInvalid={!!errors.transmissionType}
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
                                <Form.Select name="drivetrain" value={formData.drivetrain} onChange={handleChange} isInvalid={!!errors.drivetrain}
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
                                <Form.Control type="text" name="motorDisplacement" value={formData.motorDisplacement} onChange={handleChange} isInvalid={!!errors.motorDisplacement}
                                />
                                <Form.Control.Feedback type="invalid">{errors.motorDisplacement}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col md={5}>
                            <Form.Group controlId="dailyPrice">
                                <Form.Label>Daily Price ($)</Form.Label>
                                <Form.Control type="number" name="dailyPrice" value={formData.dailyPrice} onChange={handleChange}  isInvalid={!!errors.dailyPrice}
                                />
                                <Form.Control.Feedback type="invalid">{errors.dailyPrice}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                    </Row>

                    {/* Features */}
                    <Row className="mb-4 justify-content-center">
                        <Col md={5}>
                            <Form.Group controlId="infotainmentOptions">
                                <Form.Label>Infotainment Options</Form.Label>
                                <Form.Control type="text" name="infotainmentOptions" value={formData.infotainmentOptions} onChange={handleChange} />
                            </Form.Group>
                        </Col>
                        <Col md={5} className="px-2">
                            <Form.Group controlId="safetyFeatures">
                                <Form.Label>Safety Features</Form.Label>
                                <Form.Control type="text" name="safetyFeatures" value={formData.safetyFeatures} onChange={handleChange} isInvalid={!!errors.dailyPrice}
                                />
                                <Form.Control.Feedback type="invalid">{errors.safetyFeatures}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col md={6} className="mt-4 mb-3">
                            <Form.Group controlId="airConditioning">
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


export default EditCarModelPage;
