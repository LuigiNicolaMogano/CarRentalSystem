import {Card, Row, Col, Button, Form, Spinner, Alert, Badge} from 'react-bootstrap';
import {FaFilter, FaChevronUp, FaChevronDown, FaUndo, FaPlus} from "react-icons/fa";
import {Link} from 'react-router-dom';
import React, { useEffect, useState } from "react";
import {currency, reservationService_url} from "../../GlobalVariables.ts";
import PaginationComponent from "../../components/PaginationComponent.tsx";

import {CarModel} from "../../types.tsx";
import {useUser} from "../../contexts/AuthProvider.tsx";



const CarModelCatalog = () => {
    const me = useUser()
    const [carModels, setCarModels] = useState<CarModel[]>([]);


    const [showFilters, setShowFilters] = useState(false);
    const [filters, setFilters] = useState({
        airConditioning: '',
        brand: '',
        category: '',
        dailyPrice: '',
        doorNumber: '',
        drivetrain: '',
        engineType: '',
        infotainmentOptions: '',
        luggageCapacity: '',
        model: '',
        modelYear: '',
        motorDisplacement: '',
        safetyFeatures: '',
        seatingCapacity: '',
        segment: '',
        transmissionType: '',
    });

    // Pagination state
    const [currentPage, setCurrentPage] = useState(0);  // Track current page
    const [totalPages, setTotalPages] = useState(1); // Total pages for pagination
    const [itemsPerPage, setItemsPerPage] = useState(10);  // Items per page

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);


    useEffect(() => {
        // Fetch car models from the API
        const fetchCars = async () => {
            setLoading(true);
            try {
                const queryParams = new URLSearchParams({
                    ...Object.fromEntries(Object.entries(filters).filter(([_, v]) => v !== "")),
                    page: currentPage.toString(),
                    size: itemsPerPage.toString()
                });

                const response = await fetch(`${reservationService_url}models/?${queryParams}`);
                const data = await response.json();

                if (data.content && Array.isArray(data.content)) {
                    setCarModels(data.content);
                    // Set info paging based on response
                    setTotalPages(data.totalPages);
                    setItemsPerPage(data.size)
                }else{
                    setError(data.detail || "Error retrieving car model records");
                }
            } catch (error) {
                setError("Error retrieving car model records");
            } finally {
                setLoading(false);
            }
        };

        fetchCars().catch((err) => {
            console.error("Unhandled error in fetchCars:", err);
        });
    }, [currentPage, filters, itemsPerPage]);




    // Handle filter changes
    const handleFilterChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement>) => {
        const { name, value } = e.target;

        let normalized: any = value;

        // Normalizza SOLO se è una stringa non vuota
        if (typeof value === "string" && value.trim().length > 0) {
            const trimmed = value.trim();

            if(name == 'model') {
                normalized = trimmed.charAt(0).toUpperCase() + trimmed.slice(1).toLowerCase();
            } else if(name == 'category') {
                normalized = trimmed.toLowerCase();
            }
        }

        setFilters(prev => ({
            ...prev,
            [name]: normalized
        }));
        setCurrentPage(0); // reset to first page when filters change
    };

    const resetFilters = () => {
        setFilters({
            airConditioning: '',
            brand: '',
            category: '',
            dailyPrice: '',
            doorNumber: '',
            drivetrain: '',
            engineType: '',
            infotainmentOptions: '',
            luggageCapacity: '',
            model: '',
            modelYear: '',
            motorDisplacement: '',
            safetyFeatures: '',
            seatingCapacity: '',
            segment: '',
            transmissionType: '',
        });
        setCurrentPage(0);
        setError(null);
    };

    const handlePageChange = (newPage: number) => {
        if (newPage >= 0 && newPage < totalPages) {
            setCurrentPage(newPage);
        }
    };




    return (
        <div className="container my-4">
            <div className="d-flex justify-content-between align-items-center">
                <h2 className="fw-bold">Car model Catalog</h2>
                {me!!.role == 'FLEET_MANAGER' && <Link to="/carModels/add" className="text-decoration-none">
                    <Button className="base-button d-flex align-items-center gap-2 px-3 py-2 rounded-3 shadow-sm">
                        <FaPlus size={16} />
                        <span>Add Car Model</span>
                    </Button>
                </Link>}
            </div>


            <div className="mb-2 mt-1 text-end">
                <Button
                    size="sm"
                    variant="outline"
                    className="filter-button d-inline-flex align-items-center gap-2 rounded py-0"
                    onClick={() => setShowFilters(prev => !prev)}
                >
                    <FaFilter size={10}/>
                    {showFilters ? "Hide Filters" : "Show Filters"}
                    {showFilters ? <FaChevronUp /> : <FaChevronDown />}
                </Button>
            </div>


            {showFilters && (
                <Form className="mb-4">
                    <Row className="g-3">
                        {[
                            { label: "Brand", name: "brand", type: "text", placeholder: "e.g. Toyota", pattern: "^[A-Za-z ]+$" },
                            { label: "Model", name: "model", type: "text", placeholder: "e.g. Corolla", pattern: "^[A-Za-z ]+$" },
                            { label: "Category", name: "category", type: "text", placeholder: "e.g. economic", pattern: "^[A-Za-z ]+$" },
                            { label: "Segment", name: "segment", type: "text", placeholder: "e.g. SUV", pattern: "^[A-Za-z ]+$" },
                            { label: "Model Year", name: "modelYear", type: "number", placeholder: "e.g. 2022" },
                            { label: "Door Number", name: "doorNumber", type: "number", placeholder: "e.g. 4" },
                            { label: "Seating Capacity", name: "seatingCapacity", type: "number", placeholder: "e.g. 5" },
                            { label: "Daily Price", name: "dailyPrice", type: "number", placeholder: "Max price" },
                            { label: "Motor Displacement", name: "motorDisplacement", type: "number", placeholder: "cc" },
                            { label: "Luggage Capacity", name: "luggageCapacity", type: "number", placeholder: "Liters" },
                            { label: "Infotainment Options", name: "infotainmentOptions", type: "text", placeholder: "e.g. radio", pattern: "^[A-Za-z ]+$" },
                            { label: "Safety Features", name: "safetyFeatures", type: "text", placeholder: "e.g. ABS", pattern: "^[A-Za-z ]+$" },
                        ].map(({ label, name, type, placeholder }) => (
                            <Col md={3} key={name}>
                                <Form.Label>{label}</Form.Label>
                                <Form.Control
                                    type={type}
                                    min = {0}
                                    name={name}
                                    placeholder={placeholder}
                                    value={(filters as any)[name]}
                                    onChange={handleFilterChange}
                                />
                            </Col>
                        ))}

                        <Col md={3}>
                            <Form.Label>Air Conditioning</Form.Label>
                            <Form.Select name="airConditioning" value={filters.airConditioning} onChange={handleFilterChange}>
                                <option value="">Select</option>
                                <option value="true">Yes</option>
                                <option value="false">No</option>
                            </Form.Select>
                        </Col>

                        <Col md={3}>
                            <Form.Label>Engine Type</Form.Label>
                            <Form.Select name="engineType" value={filters.engineType} onChange={handleFilterChange}>
                                <option value="">Select</option>
                                <option value="Petrol">Petrol</option>
                                <option value="Diesel">Diesel</option>
                                <option value="Electric">Electric</option>
                                <option value="Hybrid">Hybrid</option>
                            </Form.Select>
                        </Col>

                        <Col md={3}>
                            <Form.Label>Transmission Type</Form.Label>
                            <Form.Select name="transmissionType" value={filters.transmissionType} onChange={handleFilterChange}>
                                <option value="">Select</option>
                                <option value="Manual">Manual</option>
                                <option value="Automatic">Automatic</option>
                            </Form.Select>
                        </Col>

                        <Col md={3}>
                            <Form.Label>Drivetrain</Form.Label>
                            <Form.Select name="drivetrain" value={filters.drivetrain} onChange={handleFilterChange}>
                                <option value="">Select</option>
                                <option value="FWD">FWD</option>
                                <option value="RWD">RWD</option>
                                <option value="AWD">AWD</option>
                            </Form.Select>
                        </Col>

                        <Col xs={12} className="d-flex justify-content-end mt-3">
                            <Button
                                className="filter-button d-inline-flex align-items-center gap-2 py-1 px-3"
                                size="sm"
                                variant="outline"
                                onClick={resetFilters}
                            >
                                <FaUndo size={16} />
                                Reset Filters
                            </Button>
                        </Col>

                    </Row>
                </Form>
            )}

            {/* Catalog Grid */}
            <Row xs={1} sm={2} md={3} lg={4} className="g-4 justify-content-center">
                {loading ?
                    <div className="d-flex justify-content-center align-items-center" style={{ height: '60vh' }}>
                        <Spinner/>
                    </div> : error ? (
                        <Alert variant="danger">{error}</Alert>
                    ) : carModels.length === 0 ? (
                        <Alert variant="warning" className="text-center">No Car Model found.</Alert>
                    ) : (
                    carModels.map((carModel) => (
                        <Col key={carModel.id}>
                            <Link to={`/carModels/${carModel.id}`} className="text-decoration-none">
                                <Card className="h-100 grid-card">
                                    <Card.Img
                                        variant="top"
                                        className="fixed-size-image"
                                        src={carModel?.image
                                            ? `/images/${carModel.image}`
                                            : `/images/car-7.jpg`}
                                        alt={`${carModel.brand} ${carModel.model}`}
                                    />
                                    <Card.Body>
                                        <Card.Title className="text-center">
                                            <strong>{carModel.brand} {carModel.model}</strong> ({carModel.modelYear})
                                        </Card.Title>
                                        <div className="text-center">
                                            <p><strong>Price:</strong> {currency == 'EUR' ? '€' : '$'}{carModel.dailyPrice}/day</p>
                                            <p>
                                                <Badge bg="var(--secondary-color)" className="badge-custom">{carModel.category.toUpperCase()}</Badge> |{' '}
                                                <Badge bg="var(--secondary-color)" className="badge-custom">{carModel.segment.toUpperCase()}</Badge> |{' '}
                                                <Badge bg="var(--secondary-color)" className="badge-custom">{carModel.engineType.toUpperCase()}</Badge> |{' '}
                                                <Badge bg="var(--secondary-color)" className="badge-custom">{carModel.transmissionType.toUpperCase()}</Badge> |{' '}
                                                <Badge bg="var(--secondary-color)" className="badge-custom">{carModel.drivetrain.toUpperCase()}</Badge>
                                            </p>
                                        </div>
                                    </Card.Body>
                                </Card>
                            </Link>
                        </Col>
                    ))
                )}
            </Row>

            {/* Pagination */}
            <PaginationComponent
                currentPage={currentPage}
                totalPages={totalPages}
                handlePageChange={handlePageChange}
            />

        </div>
    );
};

export default CarModelCatalog;
