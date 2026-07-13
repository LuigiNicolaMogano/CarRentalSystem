import React, { useState, useEffect } from 'react';
import {
    Button, Form, Row, Col, Container, Card,
    ListGroup, Badge, Spinner, Alert, Modal, OverlayTrigger, Tooltip
} from 'react-bootstrap';
import {
    FaCalendarCheck, FaCalendarTimes, FaClock,
    FaFilter, FaChevronUp, FaChevronDown, FaUndo, FaDoorOpen
} from 'react-icons/fa';
import PaginationComponent from "../../components/PaginationComponent.tsx";
import { reservationService_url } from "../../GlobalVariables.ts";
import { Reservation } from "../../types.tsx";
import {isToday} from "date-fns";
import {getCookieValue} from "../../utils/authentication/cookiesFunc.ts";

const VehicleReservations = () => {
    const [reservations, setReservations] = useState<Reservation[]>([]);
    const [currentPage, setCurrentPage] = useState(0);
    const [totalPages, setTotalPages] = useState(1);
    const [itemsPerPage, setItemsPerPage] = useState(20);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);

    const [showFilters, setShowFilters] = useState(false);
    const [filters, setFilters] = useState({
        status: '',
        startDate: '',
        endDate: '',
        vehicleId: '',
        customerId: ''
    });

    const [message, setMessage] = useState<string | null>(null);
    const [success, setSuccess] = useState<boolean>(false);
    const [showHandoverModal, setShowHandoverModal] = useState(false);

    const [showDropoffModal, setShowDropoffModal] = useState(false);

    const [selectedReservation, setSelectedReservation] = useState<Reservation | null>(null);

    const [kmTravelled, setKmTravelled] = useState<number>(0);
    const [remainingFuel, setRemainingFuel] = useState<number>(0);
    const [customerReliabilityScore, setCustomerReliabilityScore] = useState(0);
    const [hoverRating, setHoverRating] = useState(0);
    const [hasIssues, setHasIssues] = useState(false);
    const [maintenanceDescription, setMaintenanceDescription] = useState("");
    const [maintenanceStartDate, setMaintenanceStartDate] = useState(new Date().toISOString().split("T")[0]); // default today's date
    const [maintenanceEndDate, setMaintenanceEndDate] = useState("");
    const [maintenanceStatus, setMaintenanceStatus] = useState("SCHEDULED");
    const [errors, setErrors] = useState<{ kmTravelled?: string; remainingFuel?: string; customerReliabilityScore?: string; maintenanceDescription?: string; cleanliness?: string; damageDescription?: string }>({});

    const [cleanliness, setCleanliness] = useState("");
    const [hasDamages, setHasDamages] = useState(false);
    const [damageDescription, setDamageDescription] = useState("");


    // Fetch reservations from the API with filters
    const fetchReservations = async () => {
        setLoading(true);
        setError(null);

        try {
            const queryParams = new URLSearchParams({
                page: currentPage.toString(),
                size: itemsPerPage.toString(),
            });

            const convertToISOString = (date: string) => {
                if (date) {
                    return `${date}T00:00:00`;
                }
                return '';
            };

            if (filters.status) queryParams.append("status", filters.status);
            if (filters.startDate) queryParams.append("startDate", convertToISOString(filters.startDate));
            if (filters.endDate) queryParams.append("endDate", convertToISOString(filters.endDate));
            if (filters.vehicleId) queryParams.append("vehicleId", filters.vehicleId);
            if (filters.customerId) queryParams.append("customerId", filters.customerId);

            const response = await fetch(`${reservationService_url}reservations/?${queryParams.toString()}`);
            const data = await response.json();

            if (Array.isArray(data.content)) {
                setReservations(data.content.sort((a: Reservation, b: Reservation) =>
                    new Date(b.updatedAt || 0).getTime() - new Date(a.updatedAt || 0).getTime()
                ));
                setTotalPages(data.totalPages);
                setItemsPerPage(data.size);
            } else {
                setError(data.detail || "Error retrieving reservations.");
            }
        } catch (err) {
            setError("Error retrieving reservations.");
        } finally {
            setLoading(false);
        }
    };
    useEffect(() => {
        fetchReservations();
    }, [filters, currentPage]);

    const handlePageChange = (page: number) => {
        setCurrentPage(page);
    };


    // Filter handling
    const handleFilterChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement>) => {
        const { name, value } = e.target;
        setFilters(prev => ({ ...prev, [name]: value }));
        setCurrentPage(0);
    };
    const handleResetFilters = () => {
        setFilters({ status: '', startDate: '', endDate: '', vehicleId: '', customerId: '' });
        setCurrentPage(0);
    };


    // Pick-up vehicle operation
    const handleHandoverModalShow = (reservation: Reservation) => {
        setSelectedReservation(reservation);
        setShowHandoverModal(true);
    };
    const handleHandoverModalClose = () => {
        setShowHandoverModal(false);
        setMessage(null);
        setSuccess(false);
        setSelectedReservation(null);
    };
    const handleHandoverVehicle = async (e: React.FormEvent) => {
        e.preventDefault();

        if (selectedReservation === null) return;

        const reservation = reservations.find(r => r.id === selectedReservation.id);
        if (!reservation) return;

        try {
            const response = await fetch(
                `${reservationService_url}reservations/${reservation.id}/handover?vehicleId=${reservation.vehicle.id}`,{
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'X-XSRF-TOKEN': getCookieValue('XSRF-TOKEN') || '',
                    },
                    credentials: 'include',
                }
            );

            if (response.ok) {
                setSuccess(true);
                setMessage("Vehicle successfully set as deliverable");
                fetchReservations();
            } else {
                const errorData = await response.json();
                setError(errorData.detail || "Error set vehicle as deliverable");
            }
        } catch (err) {
            setSuccess(false);
            setMessage(err instanceof Error ? err.message : "Network error during handover");
        } finally {
            setTimeout(handleHandoverModalClose, 2000);
        }

    };

    // Drop-off vehicle operation
    const handleDropoffModalShow = (reservation: Reservation) => {
        setSelectedReservation(reservation);
        setShowDropoffModal(true);
    };

    const handleDropoffModalClose = () => {
        setShowDropoffModal(false);
        setKmTravelled(0);
        setRemainingFuel(0);
        setCustomerReliabilityScore(0);
        setHasIssues(false);
        setMaintenanceDescription("");
        setMaintenanceStartDate(new Date().toISOString().split("T")[0]);
        setMaintenanceEndDate("");
        setMaintenanceStatus("SCHEDULED");
        setMessage(null);
        setSuccess(false);
        setSelectedReservation(null);
        setErrors({});
        setHasDamages(false);
        setDamageDescription("");
        setCleanliness("");
    };

    const handleDropoffSubmit = async () => {
        if (selectedReservation === null) return;
        const isValid = validateDropoffForm();

        if (isValid) {
            const dropoffData = {
                kilometersTravelled: kmTravelled,
                remainingFuel: remainingFuel,
                customerReliabilityScore: customerReliabilityScore,
                cleanliness: cleanliness,
                damageDescription: hasDamages ? damageDescription : "",
                maintenance: hasIssues
                    ? {
                        status: maintenanceStatus,
                        description: maintenanceDescription,
                        vehicleId: selectedReservation.vehicle.id,
                        startDate: maintenanceStartDate,
                        endDate: maintenanceEndDate || null
                    }
                    : null
            };

            try {
                const response = await fetch(
                    `${reservationService_url}reservations/${selectedReservation.id}/return?vehicleId=${selectedReservation.vehicle.id}`,
                    {
                        method: 'POST',
                        headers: {
                            'Content-Type': 'application/json',
                            'X-XSRF-TOKEN': getCookieValue('XSRF-TOKEN') || '',
                        },
                        credentials: 'include',
                        body: JSON.stringify(dropoffData),
                    }
                );

                if (response.ok) {
                    fetchReservations();
                    setSuccess(true);
                    setMessage("Vehicle successfully set as returned");
                } else {
                    setSuccess(false);
                    const data = await response.json();
                    setMessage(data.detail || "Error submitting drop-off data.");
                }
            } catch (err) {
                setSuccess(false);
                setMessage("Error submitting drop-off data");
            } finally {
                setTimeout(handleDropoffModalClose, 2000);
            }
        }
    };


    const validateDropoffForm = (): boolean => {
        const newErrors: {
            kmTravelled?: string;
            remainingFuel?: string;
            customerReliabilityScore?: string;
            maintenanceDescription?: string;
            cleanliness?: string;
            damageDescription?: string;
        } = {};

        if (kmTravelled < 0 || kmTravelled == 0) {
            newErrors.kmTravelled = "Please enter a positive value";
        }

        if (remainingFuel < 0 || remainingFuel > (selectedReservation?.vehicle.totalFuel ?? 0)) {
            newErrors.remainingFuel = `The value must be between 0 and ${selectedReservation?.vehicle.totalFuel}`;
        } else if (remainingFuel > (selectedReservation?.vehicle.remainingFuel ?? 0)) {
            newErrors.remainingFuel = `The value cannot exceed the current remaining fuel (${selectedReservation?.vehicle.remainingFuel})`;
        }

        if (customerReliabilityScore < 0 || customerReliabilityScore > 5) {
            newErrors.customerReliabilityScore = "Score must be between 0 and 5";
        }

        if (hasIssues) {
            if (!maintenanceDescription.trim()) {
                newErrors.maintenanceDescription = "Please provide a description for the issue";
            }
            if (maintenanceEndDate && maintenanceEndDate < maintenanceStartDate) {
                newErrors.maintenanceDescription = "End date cannot be before start date";
            }
        }

        if (!cleanliness) {
            newErrors.cleanliness = "Please select cleanliness level";
        }

        if (hasDamages && !damageDescription.trim()) {
            newErrors.damageDescription = "Please describe the damages";
        }

        setErrors(newErrors);
        return Object.keys(newErrors).length === 0;
    };







    return (
        <Container className="my-4">
            <div className="d-flex justify-content-between align-items-center mb-2">
                <h2 className="fw-bold">Reservations</h2>
                <Button
                    size="sm"
                    variant="outline"
                    className="filter-button d-inline-flex align-items-center gap-2 rounded py-0"
                    onClick={() => setShowFilters(prev => !prev)}
                >
                    <FaFilter size={10} />
                    {showFilters ? "Hide Filters" : "Show Filters"}
                    {showFilters ? <FaChevronUp /> : <FaChevronDown />}
                </Button>
            </div>

            {showFilters && (
                <Form className="mb-4">
                    <Row className="gy-2">
                        <Col md={3}>
                            <Form.Group controlId="statusFilter">
                                <Form.Label>Status</Form.Label>
                                <Form.Select name="status" value={filters.status} onChange={handleFilterChange}>
                                    <option value="">All</option>
                                    <option value="CREATED">Created</option>
                                    <option value="PICKED_UP">Picked Up</option>
                                    <option value="RETURNED">Returned</option>
                                    <option value="CANCELLED">Cancelled</option>
                                </Form.Select>
                            </Form.Group>
                        </Col>
                        <Col md={3}>
                            <Form.Group controlId="vehicleIdFilter">
                                <Form.Label>Vehicle ID</Form.Label>
                                <Form.Control
                                    type="number"
                                    name="vehicleId"
                                    value={filters.vehicleId}
                                    onChange={handleFilterChange}
                                    placeholder="Enter Vehicle ID"
                                />
                            </Form.Group>
                        </Col>
                        <Col md={3}>
                            <Form.Group controlId="vehicleIdFilter">
                                <Form.Label>Customer ID</Form.Label>
                                <Form.Control
                                    type="number"
                                    name="customerId"
                                    value={filters.customerId}
                                    onChange={handleFilterChange}
                                    placeholder="Enter Customer ID"
                                />
                            </Form.Group>
                        </Col>
                        <Col md={3}>
                            <Form.Group controlId="startDateFilter">
                                <Form.Label>Start Date</Form.Label>
                                <Form.Control
                                    type="date"
                                    name="startDate"
                                    value={filters.startDate}
                                    onChange={handleFilterChange}
                                />
                            </Form.Group>
                        </Col>
                        <Col md={3}>
                            <Form.Group controlId="endDateFilter">
                                <Form.Label>End Date</Form.Label>
                                <Form.Control
                                    type="date"
                                    name="endDate"
                                    value={filters.endDate}
                                    onChange={handleFilterChange}
                                />
                            </Form.Group>
                        </Col>
                    </Row>
                    <div className="d-flex justify-content-end mt-3">
                        <Button
                            size="sm"
                            variant="outline"
                            className="filter-button d-inline-flex align-items-center gap-2 py-1 px-3"
                            onClick={handleResetFilters}
                        >
                            <FaUndo size={16} />
                            Reset Filters
                        </Button>
                    </div>
                </Form>
            )}

            {loading ? (
                <div className="d-flex justify-content-center align-items-center" style={{ height: '60vh' }}>
                    <Spinner />
                </div>
            ) : error ? (
                <Alert variant="danger">{error}</Alert>
            ) : reservations.length === 0 ? (
                <Alert variant="warning" className="text-center">No reservations found.</Alert>
            ) : (
                reservations.map(reservation => (
                    <Card key={reservation.id} className="mb-4 shadow-sm">
                        <Card.Body>
                            <div className="d-flex align-items-center gap-2 mb-3">
                                {reservation.status === 'CREATED' && <FaClock color="blue" />}
                                {reservation.status === 'DELIVERABLE' && <FaDoorOpen color="#dd9712" />}
                                {reservation.status === 'PICKED_UP' && <FaCalendarCheck color="green" />}
                                {reservation.status === 'RETURNED' && <FaCalendarCheck color="grey" />}
                                {reservation.status === 'CANCELLED' && <FaCalendarTimes color="red" />}
                                <Badge bg={
                                    reservation.status === 'CREATED' ? 'primary' :
                                    reservation.status === 'DELIVERABLE' ? 'warning' :
                                        reservation.status === 'PICKED_UP' ? 'success' :
                                            reservation.status === 'RETURNED' ? 'secondary' : 'danger'
                                }>
                                    {reservation.status.replace('_', ' ')}
                                </Badge>
                            </div>
                            <Card.Text><strong>Customer ID:</strong> {reservation.customerId} <br/> <strong>Vehicle ID:</strong> {reservation.vehicle.id}</Card.Text>

                            <ListGroup variant="flush">
                                <ListGroup.Item><strong>Start:</strong> {new Date(reservation.startDate).toLocaleString()}</ListGroup.Item>
                                <ListGroup.Item><strong>End:</strong> {new Date(reservation.endDate).toLocaleString()}</ListGroup.Item>
                                <ListGroup.Item><strong>Created At:</strong> {new Date(reservation.createdAt).toLocaleString()}</ListGroup.Item>
                                {reservation.updatedAt && (
                                    <ListGroup.Item><strong>Updated At:</strong> {new Date(reservation.updatedAt).toLocaleString()}</ListGroup.Item>
                                )}
                            </ListGroup>
                        </Card.Body>
                        <Card.Footer className="d-flex justify-content-end">
                            {reservation.status === 'CREATED' && (
                                <OverlayTrigger
                                    placement="top"
                                    overlay={
                                        !isToday(new Date(reservation.startDate)) ? (
                                            <Tooltip id={`tooltip-pickup-${reservation.id}`}>
                                                Pick-up allowed only on the reservation start date
                                            </Tooltip>
                                        ) : <></>
                                    }
                                >
                                <span className="d-inline-block">
                                    <Button
                                        size="sm"
                                        className="me-2 base-button"
                                        onClick={() => handleHandoverModalShow(reservation)}
                                        disabled={!isToday(new Date(reservation.startDate)) || Date.now() < new Date(reservation.startDate).getTime()}
                                        style={!isToday(new Date(reservation.startDate)) ? { pointerEvents: 'none' } : {}}
                                    >
                                        Handover vehicle
                                    </Button>
                                </span>
                                </OverlayTrigger>
                            )}


                            {reservation.status === 'PICKED_UP' && (
                                <Button size="sm" className="base-secondary-button" onClick={() => handleDropoffModalShow(reservation)}>
                                    Drop-off vehicle
                                </Button>
                            )}
                        </Card.Footer>
                    </Card>
                ))
            )}

            <PaginationComponent
                currentPage={currentPage}
                totalPages={totalPages}
                handlePageChange={handlePageChange}
            />

            {/* Handover Confirmation Modal */}
            <Modal show={showHandoverModal} onHide={handleHandoverModalClose}>
                <Modal.Header closeButton>
                    <Modal.Title>Confirm Vehicle Handover</Modal.Title>
                </Modal.Header>
                        <Modal.Body>
                            {message ? (
                                <Alert variant={success ? "success" : "danger"}>{message}</Alert>
                            ) : (
                            <p>Are you sure you want to set the vehicle as deliverable?</p>
                            )}
                        </Modal.Body>
                        <Modal.Footer>
                            {!message && (
                                <>
                            <Button variant="outline" className="details-button" onClick={handleHandoverModalClose}>
                                Cancel
                            </Button>
                            <Button className="base-button" onClick={handleHandoverVehicle}>
                                Confirm
                            </Button>
                                </>
                            )}
                        </Modal.Footer>
            </Modal>

            {/* Dropoff Modal with form MaintenanceDTO */}
            <Modal show={showDropoffModal} onHide={handleDropoffModalClose}>
                <Modal.Header closeButton>
                    <Modal.Title>Drop-off Vehicle</Modal.Title>
                </Modal.Header>

                <Modal.Body>
                    {message ? (
                        <Alert variant={success ? "success" : "danger"}>{message}</Alert>
                    ) : (
                        <Form style={{ maxWidth: '700px', margin: '0 auto' }}>
                            <p className="text-danger">Fields marked with * are mandatory</p>

                            <Row className="mb-3">
                                <Col>
                                    <Form.Group className="mb-3">
                                        <Form.Label>Kilometers Travelled *</Form.Label>
                                        <Form.Control
                                            type="number"
                                            min={0}
                                            placeholder="0"
                                            value={kmTravelled}
                                            isInvalid={!!errors.kmTravelled}
                                            onChange={(e) => setKmTravelled(parseInt(e.target.value))}
                                        />
                                        <Form.Control.Feedback type="invalid">{errors.kmTravelled}</Form.Control.Feedback>
                                    </Form.Group>
                                </Col>
                                <Col>
                                    <Form.Group className="mb-3">
                                        <Form.Label>Remaining Fuel *</Form.Label>
                                        <Form.Control
                                            type="number"
                                            min={0}
                                            step={0.1}
                                            placeholder="0.0"
                                            value={remainingFuel}
                                            isInvalid={!!errors.remainingFuel}
                                            onChange={(e) => setRemainingFuel(parseFloat(e.target.value))}
                                        />
                                        <Form.Control.Feedback type="invalid">{errors.remainingFuel}</Form.Control.Feedback>
                                    </Form.Group>
                                </Col>
                            </Row>

                            {/* Cleanliness Assessment */}
                            <Form.Group className="mb-3">
                                <Form.Label>Cleanliness *</Form.Label>
                                <Form.Select
                                    value={cleanliness}
                                    onChange={(e) => setCleanliness(e.target.value)}
                                >
                                    <option value="">Select cleanliness level</option>
                                    <option value="EXCELLENT">Excellent</option>
                                    <option value="GOOD">Good</option>
                                    <option value="FAIR">Fair</option>
                                    <option value="POOR">Poor</option>
                                </Form.Select>
                                {errors.cleanliness && (
                                    <div className="invalid-feedback d-block">{errors.cleanliness}</div>
                                )}
                            </Form.Group>

                            <Form.Group className="mb-3">
                                <Form.Label>Customer Reliability Score *</Form.Label>
                                <div style={{ fontSize: "1.5rem", cursor: "pointer" }}>
                                    {[1, 2, 3, 4, 5].map((star) => (
                                        <span
                                            key={star}
                                            onClick={() => setCustomerReliabilityScore(star)}
                                            onMouseOver={() => setHoverRating(star)}
                                            onMouseLeave={() => setHoverRating(0)}
                                            style={{
                                                color: (hoverRating || customerReliabilityScore) >= star ? "#ffc107" : "#e4e5e9",
                                                transition: "color 0.2s"
                                            }}
                                        >
                                    ★
                                </span>
                                    ))}
                                </div>
                                {errors.customerReliabilityScore && (
                                    <div className="invalid-feedback d-block">{errors.customerReliabilityScore}</div>
                                )}
                            </Form.Group>

                            {/* Damage Assessment */}
                            <Form.Group className="mb-3">
                                <Form.Check
                                    type="checkbox"
                                    label="Car has damages?"
                                    checked={hasDamages}
                                    onChange={(e) => setHasDamages(e.target.checked)}
                                />
                            </Form.Group>
                            {hasDamages && (
                                <Form.Group className="mb-3">
                                    <Form.Label>Damage description</Form.Label>
                                    <Form.Control
                                        type="text"
                                        placeholder="Describe the damages"
                                        value={damageDescription}
                                        isInvalid={!!errors.damageDescription}
                                        onChange={(e) => setDamageDescription(e.target.value)}
                                    />
                                    <Form.Control.Feedback type="invalid">{errors.damageDescription}</Form.Control.Feedback>
                                </Form.Group>
                            )}


                            <Form.Group className="mb-3">
                                <Form.Check
                                    type="checkbox"
                                    label="Does the car have any issues?"
                                    checked={hasIssues}
                                    onChange={(e) => setHasIssues(e.target.checked)}
                                />
                            </Form.Group>

                            {/* Maintenance Form*/}
                            {hasIssues && (
                                <>
                                    <Form.Group className="mb-3">
                                        <Form.Label>Issue description</Form.Label>
                                        <Form.Control
                                            type="text"
                                            placeholder="Describe the problem"
                                            value={maintenanceDescription}
                                            isInvalid={!!errors.maintenanceDescription}
                                            onChange={(e) => setMaintenanceDescription(e.target.value)}
                                        />
                                        <Form.Control.Feedback type="invalid">{errors.maintenanceDescription}</Form.Control.Feedback>
                                    </Form.Group>
                                    <Form.Group className="mb-3">
                                        <Form.Label>Maintenance Status</Form.Label>
                                        <Form.Select
                                            value={maintenanceStatus}
                                            onChange={(e) => setMaintenanceStatus(e.target.value)}
                                        >
                                            <option value="SCHEDULED">Scheduled</option>
                                            <option value="IN_PROGRESS">In Progress</option>
                                            <option value="COMPLETED">Completed</option>
                                        </Form.Select>
                                    </Form.Group>

                                    <Form.Group className="mb-3">
                                        <Form.Label>Maintenance Start Date</Form.Label>
                                        <Form.Control
                                            type="date"
                                            value={maintenanceStartDate}
                                            onChange={(e) => setMaintenanceStartDate(e.target.value)}
                                        />
                                    </Form.Group>
                                    <Form.Group className="mb-3">
                                        <Form.Label>Maintenance End Date</Form.Label>
                                        <Form.Control
                                            type="date"
                                            value={maintenanceEndDate}
                                            onChange={(e) => setMaintenanceEndDate(e.target.value)}
                                        />
                                    </Form.Group>


                                </>
                            )}
                        </Form>
                    )}
                </Modal.Body>

                <Modal.Footer>
                    {!message && (
                        <>
                            <Button variant="outline" className="details-button" onClick={handleDropoffModalClose}>
                                Cancel
                            </Button>
                            <Button className="base-button" onClick={handleDropoffSubmit}>
                                Confirm
                            </Button>
                        </>
                    )}
                </Modal.Footer>
            </Modal>



        </Container>
    );
};

export default VehicleReservations;
