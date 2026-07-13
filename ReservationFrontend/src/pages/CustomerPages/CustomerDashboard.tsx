import "./../../assets/bg_dashboard.jpg";
import { Vehicle } from "../../types.tsx";
import {carImage_default_url, currency, reservationService_url} from "../../GlobalVariables.ts";
import React, { useState, useEffect } from "react";
import Select from "react-select";
import { format } from "date-fns";
import {Row, Col, Card, Form, Button, Container, Spinner, OverlayTrigger, Tooltip, Alert} from "react-bootstrap";
import {Link} from "react-router-dom";
import carImage_default from "../../assets/car-7.jpg";
import PaginationComponent from "../../components/PaginationComponent.tsx";


const CustomerDashboard: React.FC = () => {
    const [startDate, setStartDate] = useState(format(new Date(), "yyyy-MM-dd"));
    const [startTime, setStartTime] = useState(format(new Date(), "HH:mm"));
    const [endDate, setEndDate] = useState(format(new Date(), "yyyy-MM-dd"));
    const [endTime, setEndTime] = useState(format(new Date(), "HH:mm"));

    const combinedStart = startDate && startTime ? `${startDate}T${startTime}:00` : '';
    const combinedEnd = endDate && endTime ? `${endDate}T${endTime}:00` : '';

    const [modelOptions, setModelOptions] = useState<{ value: string; label: string }[]>([]);
    const [selectedModel, setSelectedModel] = useState<{ value: string; label: string } | null>(null);

    const [vehicles, setVehicles] = useState<Vehicle[]>([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);

    const [currentPage, setCurrentPage] = useState(0);
    const [totalPages, setTotalPages] = useState(1);
    const [searchClicked, setSearchClicked] = useState(false);



    // Function to handle page changes
    const handlePageChange = (page: number) => setCurrentPage(page);

    // Extract unique vehicle models for the dropdown
    useEffect(() => {
        const fetchModels = async () => {
            try {
                const response = await fetch(`${reservationService_url}models/`);

                const data = await response.json();

                const models = data.content || [];

                const formatted = models.map((m: any) => ({
                    value: m.id,
                    label: m.model,
                }));

                setModelOptions(formatted);
            } catch (err) {
                console.error("Error fetching vehicle models:", err);
            }
        };

        fetchModels();
    }, []);

    // Function to validate date and time inputs
    const isDateTimeInvalid = () => {
        const start = new Date(combinedStart);
        const end = new Date(combinedEnd);
        const now = new Date();

        // now meno 1 minuto
        const oneMinuteAgo = new Date(now.getTime() - 60 * 1000);

        return start >= end || start < oneMinuteAgo;
    };

    // Function to search available vehicles
    const handleSearch = async () => {
        setSearchClicked(true);
        setLoading(true);
        setError(null);
        setCurrentPage(0);

        try {
            let url = `${reservationService_url}vehicles/available-vehicles?from=${combinedStart}&to=${combinedEnd}`;

            // Add model filter if selected
            if (selectedModel) {
                url += `&model=${selectedModel.label}`;
            }

            const response = await fetch(url);
            const vehicleData = await response.json();

            if (vehicleData.content) {
                setVehicles(vehicleData.content);
                setTotalPages(vehicleData.totalPages);
            } else {
                setVehicles([]);
                setError(vehicleData.error);
            }
        } catch (err) {
            setError("Error fetching available vehicles.");
        } finally {
            setLoading(false);
        }
    };




    return (
        <Container fluid className="py-2 bg-light rounded-3">
            <Row className="justify-content-center gap-4">

                {/* Booking Card */}
                <Col md={4}>
                    <Card className="shadow-lg border-0" style={{ backgroundColor: "var(--primary-color)", color: "#fff" }}>
                        <Card.Body>
                            <Card.Title className="mb-4 fs-3 fw-bold">Rent a Car</Card.Title>
                            <Form>
                                <Row className="mb-3">
                                    <Col>
                                        <Form.Label>Start Date</Form.Label>
                                        <Form.Control
                                            type="date"
                                            value={startDate}
                                            onChange={(e) => setStartDate(e.target.value)}
                                        />
                                    </Col>
                                    <Col md={4}>
                                        <Form.Label>Start Time</Form.Label>
                                        <Form.Control
                                            type="time"
                                            value={startTime}
                                            onChange={(e) => setStartTime(e.target.value)}
                                        />
                                    </Col>
                                </Row>

                                <Row className="mb-4">
                                    <Col>
                                        <Form.Label>End Date</Form.Label>
                                        <Form.Control
                                            type="date"
                                            value={endDate}
                                            onChange={(e) => setEndDate(e.target.value)}
                                        />
                                    </Col>
                                    <Col md={4}>
                                        <Form.Label>End Time</Form.Label>
                                        <Form.Control
                                            type="time"
                                            value={endTime}
                                            onChange={(e) => setEndTime(e.target.value)}
                                        />
                                    </Col>
                                </Row>

                                <Form.Group className="mb-3">
                                    <Form.Label>Select Model</Form.Label>
                                    <Select
                                        options={modelOptions}
                                        value={selectedModel}
                                        onChange={(option) => setSelectedModel(option)}
                                        isClearable
                                        placeholder="All Models"
                                        styles={{
                                            control: (provided) => ({
                                                ...provided,
                                                backgroundColor: "var(--primary-color)",
                                                color: "#fff",
                                                borderColor: "#ccc",
                                            }),
                                            singleValue: (provided) => ({
                                                ...provided,
                                                color: "#fff",
                                            }),
                                            input: (provided) => ({
                                                ...provided,
                                                color: "#fff",
                                            }),
                                            placeholder: (provided) => ({
                                                ...provided,
                                                color: "#ddd",
                                            }),
                                            menu: (provided) => ({
                                                ...provided,
                                                backgroundColor: "var(--primary-color)",
                                                color: "#fff",
                                            }),
                                            option: (provided, state) => ({
                                                ...provided,
                                                backgroundColor: state.isFocused
                                                    ? "var(--secondary-color)"
                                                    : "var(--primary-color)",
                                                color: "#fff",
                                                cursor: "pointer",
                                            }),
                                        }}
                                    />
                                </Form.Group>

                                {(!startDate || !startTime || !endDate || !endTime || isDateTimeInvalid()) ? (
                                    <OverlayTrigger
                                        placement="top"
                                        overlay={
                                            <Tooltip id="tooltip-disabled">
                                                {!startDate || !startTime || !endDate || !endTime
                                                    ? "Fill in all dates and times"
                                                    : isDateTimeInvalid()
                                                        && "The date/time range is invalid"}
                                            </Tooltip>
                                        }
                                    >
                                        <span className="w-100 d-inline-block">
                                            <Button
                                                className="w-100 fw-bold base-button"
                                                variant="success"
                                                onClick={handleSearch}
                                                disabled
                                            >
                                                Search Available Vehicles
                                            </Button>
                                        </span>
                                    </OverlayTrigger>
                                ) : (
                                    <Button
                                        className="w-100 fw-bold base-button"
                                        variant="success"
                                        onClick={handleSearch}
                                    >
                                        Search Available Vehicles
                                    </Button>
                                )}
                            </Form>
                        </Card.Body>
                    </Card>
                </Col>


                {/* Vehicles List or Message*/}
                <Col md={7}>
                    {searchClicked ? (
                        <CustomerVehicleGridComponent
                            vehicles={vehicles}
                            loading={loading}
                            error={error}
                            currentPage={currentPage}
                            totalPages={totalPages}
                            combinedStart={combinedStart}
                            combinedEnd={combinedEnd}
                            handlePageChange={handlePageChange}
                        />
                    ) : (
                        <div className="text-center mt-5">
                            <h2 className="fw-bold mb-5">Better Way to Rent Your Perfect Cars</h2>
                            <Row className="text-muted gx-2">
                                <Col md={4}>
                                    <div className="icon-circle">
                                        <i className="bi bi-calendar-check"></i>
                                    </div>
                                    <p style={{ color: 'var(--secondary-color)' }}><strong>Select Start & End Date</strong></p>
                                </Col>
                                <Col md={4}>
                                    <div className="icon-circle">
                                        <i className="bi bi-car-front-fill"></i>
                                    </div>
                                    <p style={{ color: 'var(--secondary-color)' }}><strong>Browse Available Vehicles</strong></p>
                                </Col>
                                <Col md={4}>
                                    <div className="icon-circle">
                                        <i className="bi bi-bag-check-fill"></i>
                                    </div>
                                    <p style={{ color: 'var(--secondary-color)' }}><strong>Confirm Your Reservation</strong></p>
                                </Col>
                            </Row>
                        </div>
                    )}
                </Col>
            </Row>
        </Container>
    );
};


interface VehicleGridProps {
    vehicles: Vehicle[];
    loading: boolean;
    error: string | null;
    currentPage: number;
    totalPages: number;
    combinedStart?: string;
    combinedEnd?: string;
    handlePageChange: (page: number) => void;
}

const CustomerVehicleGridComponent: React.FC<VehicleGridProps> = ({
                                                                      vehicles,
                                                                      loading,
                                                                      error,
                                                                      currentPage,
                                                                      totalPages,
                                                                      combinedStart,
                                                                      combinedEnd,
                                                                      handlePageChange,
                                                                  }) => {
    return (
        <>
            {loading || error || vehicles.length === 0 ? (
                <div className="d-flex justify-content-center align-items-center w-100" style={{ height: '60vh' }}>
                    {loading ? (
                        <Spinner animation="border" />
                    ) : (
                        <Alert variant="danger" className="text-center w-50">
                            {error || "No vehicle available for the selected dates"}
                        </Alert>
                    )}
                </div>
            ) : (
                <>
                    <Row xs={1} sm={2} md={3} lg={4} className="g-4 justify-content-center">
                        {vehicles.map((vehicle) => {
                            const model = vehicle.model;

                            return (
                                <Col key={vehicle.id}>
                                    <Link
                                        to={`/reservations/vehicles/${vehicle.id}`}
                                        state={{ combinedStart, combinedEnd }}
                                        className="text-decoration-none">
                                        <Card className="h-100 grid-card">
                                            <Card.Img
                                                variant="top"
                                                src={model?.image ? `${carImage_default_url}/${model.image}` : carImage_default}
                                                alt={`Vehicle ${vehicle.licensePlate}`}
                                                className="fixed-size-image"
                                            />
                                            <Card.Body>
                                                <Card.Title className="text-center">
                                                    <strong>{model?.brand || "Unknown Brand"} {model?.model || "Unknown Model"}</strong>
                                                </Card.Title>
                                                <div className="text-center mb-2">
                                                    <h2><strong>{model?.dailyPrice}</strong> {currency == 'EUR' ? '€' : '$'}/day</h2>
                                                </div>
                                            </Card.Body>
                                        </Card>
                                    </Link>
                                </Col>
                            );
                        })}
                    </Row>

                    <PaginationComponent
                        currentPage={currentPage}
                        totalPages={totalPages}
                        handlePageChange={handlePageChange}/>
                </>
            )}
        </>
    );
};

export default CustomerDashboard;
