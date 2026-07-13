import React, { useState, useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import {
    Card,
    ListGroup,
    Button,
    Spinner,
    Alert,
    Form,
    Row,
    Col,
    Badge,
    Container
} from 'react-bootstrap';
import {
    FaWrench,
    FaCheckCircle,
    FaExclamationCircle,
    FaPlus,
    FaFilter,
    FaChevronUp,
    FaChevronDown, FaUndo
} from 'react-icons/fa';
import { reservationService_url } from "../../../GlobalVariables.ts";
import PaginationComponent from "../../../components/PaginationComponent.tsx";
import {Maintenance} from "../../../types.tsx";
import {useUser} from "../../../contexts/AuthProvider.tsx";



const VehicleMaintenance = () => {
    const me = useUser()
    // Extract vehicle ID and maintenance ID from URL parameters
    const { modelId, id } = useParams<{ modelId: string, id: string}>();

    const [maintenances, setMaintenances] = useState<Maintenance[]>([]);

    const [showFilters, setShowFilters] = useState(false);
    const [filters, setFilters] = useState({
        status: '',
        startDate: '',
        endDate: ''
    });

    const [currentPage, setCurrentPage] = useState(0);  // Track current page
    const [totalPages, setTotalPages] = useState(1);    // Total pages for pagination
    const [itemsPerPage, setItemsPerPage] = useState(10);  // Items per page

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);



    // Fetch maintenances from the API
    useEffect(() => {
        const fetchMaintenances = async () => {
            setLoading(true);
            setError(null);

            const queryParams = new URLSearchParams();
            if (filters.status) queryParams.append("status", filters.status);
            if (filters.startDate) queryParams.append("startDate", filters.startDate);
            if (filters.endDate) queryParams.append("endDate", filters.endDate);

            queryParams.append("page", currentPage.toString());
            queryParams.append("size", itemsPerPage.toString());

            try {
                const response = await fetch(`${reservationService_url}vehicles/${id}/maintenances/?${queryParams.toString()}`);
                const data = await response.json();

                if (data.content && Array.isArray(data.content)){
                    setMaintenances(data.content);
                    // Set info paging based on response
                    setTotalPages(data.totalPages);
                    setItemsPerPage(data.size)
                } else {
                    const errorData = await response.json();
                    setError(errorData.detail || "Error retrieving maintenance records");
                }
            } catch (err) {
                setError("Error retrieving maintenance records");
            } finally {
                setLoading(false);
            }
        };


        fetchMaintenances().catch((err) => {
            console.error("Unhandled error in fetchMaintenances:", err);
        });
    }, [filters, currentPage, itemsPerPage]);



    const handleFilterChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement>) => {
        const { name, value } = e.target;
        setFilters(prev => ({ ...prev, [name]: value }));
        setCurrentPage(0);
    };

    const handleResetFilters = () => {
        setFilters({ status: '', startDate: '', endDate: '' });
        setCurrentPage(0);
    };



    // Handle page change for pagination
    const handlePageChange = (page: number) => {
        setCurrentPage(page);  // Set current page for pagination
    };



    return (
        <Container className="my-4">
            <div className="d-flex justify-content-between align-items-center">
                <div>
                    <h2 className="mb-1 fw-bold">Maintenance History</h2>
                    <p className="text-muted fw-medium">Vehicle ID: {id}</p>
                </div>
                {me!!.role == 'FLEET_MANAGER' && <Link to={`/models/${modelId}/vehicles/${id}/maintenances/add`} className="text-decoration-none">
                    <Button className="base-button d-flex align-items-center gap-2 px-3 py-2 rounded-3 shadow-sm">
                        <FaPlus size={16} />
                        <span>Add Maintenance</span>
                    </Button>
                </Link>}
            </div>

            <div className="mb-2 text-end">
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
                    <Row className="gy-2">
                        <Col md={4}>
                            <Form.Group controlId="statusFilter">
                                <Form.Label>Status</Form.Label>
                                <Form.Select name="status" value={filters.status} onChange={handleFilterChange}>
                                    <option value="">All</option>
                                    <option value="SCHEDULED">Scheduled</option>
                                    <option value="IN_PROGRESS">In Progress</option>
                                    <option value="COMPLETED">Completed</option>
                                </Form.Select>
                            </Form.Group>
                        </Col>
                        <Col md={4}>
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
                        <Col md={4}>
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
                    <Col xs={12} className="d-flex justify-content-end mt-3">
                        <Button
                            className="filter-button d-inline-flex align-items-center gap-2 py-1 px-3"
                            size="sm"
                            variant="outline"
                            onClick={handleResetFilters}
                        >
                            <FaUndo size={16} />
                            Reset Filters
                        </Button>
                    </Col>
                </Form>
            )}

            {loading ?
                <div className="d-flex justify-content-center align-items-center" style={{ height: '60vh' }}>
                    <Spinner/>
                </div>
                 : error ? (
                <Alert variant="danger">{error}</Alert>
            ) : maintenances.length === 0 ? (
                <Alert variant="warning" className="text-center">No maintenance records found.</Alert>
            ) : (
                maintenances.map((maintenance) => (
                    <Card key={maintenance.id} className="mb-4 shadow-sm">
                        <Card.Body>
                            <div className="d-flex align-items-center gap-2 mb-3">
                                {maintenance.status === 'COMPLETED' && <FaCheckCircle color="green" />}
                                {maintenance.status === 'IN_PROGRESS' && <FaWrench color="orange" />}
                                {maintenance.status === 'SCHEDULED' && <FaExclamationCircle color="red" />}
                                <Badge bg={
                                    maintenance.status === 'COMPLETED' ? 'success' :
                                        maintenance.status === 'IN_PROGRESS' ? 'warning' : 'danger'
                                }>
                                    {maintenance.status.replace('_', ' ')}
                                </Badge>
                            </div>
                            <div className="d-flex align-items-center mb-2 mx-3">
                                <Card.Title className="mb-0">Maintenance #{maintenance.id}</Card.Title>
                            </div>
                            <Card.Text className="mb-2 mx-3">
                                <strong>Description:</strong> {maintenance.description}
                            </Card.Text>
                            <ListGroup variant="flush" className="mx-3">
                                <ListGroup.Item>
                                    <strong>Start:</strong> {new Date(maintenance.startDate).toLocaleDateString()}
                                </ListGroup.Item>
                                {maintenance.endDate && (
                                    <ListGroup.Item>
                                        <strong>End:</strong> {new Date(maintenance.endDate).toLocaleDateString()}
                                    </ListGroup.Item>
                                )}
                            </ListGroup>
                            {me!!.role == 'FLEET_MANAGER' && <div className="text-end my-0">
                                <Link to={`/vehicles/${id}/maintenances/${maintenance.id}/edit/`}>
                                    <Button className="edit-button">Edit</Button>
                                </Link>
                            </div>}
                        </Card.Body>
                    </Card>
                ))
            )}

            {/* Pagination */}
            <PaginationComponent
                currentPage={currentPage}
                totalPages={totalPages}
                handlePageChange={handlePageChange}
            />
        </Container>
    );
};

export default VehicleMaintenance;
