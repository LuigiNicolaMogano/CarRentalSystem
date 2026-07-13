import {
    Row, Col, Button, Form, Spinner, Badge, Alert, Card
} from 'react-bootstrap';
import { Link, useParams } from 'react-router-dom';
import React, { useEffect, useState } from "react";
import {carImage_default_url, currency, reservationService_url} from "../../GlobalVariables.ts";
import './../../App.css';
import { FaChevronDown, FaChevronUp, FaFilter, FaPlus, FaUndo } from "react-icons/fa";
import {Vehicle} from "../../types.tsx";
import PaginationComponent from "../../components/PaginationComponent.tsx";
import {useUser} from "../../contexts/AuthProvider.tsx";




const VehicleCatalog = () => {
    const me = useUser();
    const { id } = useParams<{ id: string }>(); //model id
    const [vehicles, setVehicles] = useState<Vehicle[]>([]);
    const [showFilters, setShowFilters] = useState(false);

    const [filters, setFilters] = useState({
        availability: '',
        kilometersTravelledMax: '',
        remainingFuelMin: '',
        totalFuel: '',
    });

    const [currentPage, setCurrentPage] = useState(0);
    const [totalPages, setTotalPages] = useState(1);
    const [itemsPerPage, setItemsPerPage] = useState(10);

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    const [vehicleStatuses, setVehicleStatuses] = useState<Record<number, string>>({});

    useEffect(() => {
        if (id) {
            localStorage.setItem("id", id);
        }
        console.log("Model ID from params:", id);
    }, [id]);

    useEffect(() => {
        if (!id) return;

        const fetchVehicles = async () => {
            setLoading(true);
            setError(null);
            try {
                const queryParams = new URLSearchParams();
                queryParams.append('page', currentPage.toString());
                queryParams.append('size', itemsPerPage.toString());

                if (filters.availability) queryParams.append("availability", filters.availability);
                if (filters.kilometersTravelledMax) queryParams.append("kilometersTravelled", filters.kilometersTravelledMax);
                if (filters.remainingFuelMin) queryParams.append("remainingFuel", filters.remainingFuelMin);
                if (filters.totalFuel) queryParams.append("totalFuel", filters.totalFuel);
                queryParams.append("modelId", id);

                const response = await fetch(`${reservationService_url}vehicles/?${queryParams.toString()}`);
                const data = await response.json();

                if (data.content && Array.isArray(data.content)) {
                    setVehicles(data.content);
                    setTotalPages(data.totalPages);
                    setItemsPerPage(data.size);


                    const statusesArray = await Promise.all(
                        data.content.map(async (vehicle: Vehicle) => {
                            try {
                                const statusRes = await fetch(`${reservationService_url}vehicles/${vehicle.id}/status`);
                                if (!statusRes.ok) throw new Error("Status fetch failed");
                                const statusData = await statusRes.json();
                                return { id: vehicle.id, status: statusData };
                            } catch {
                                return { id: vehicle.id, status: "UNKNOWN" };
                            }
                        })
                    );

                    const statusesMap: Record<number, string> = {};
                    statusesArray.forEach(({ id, status }) => {
                        statusesMap[id] = status;
                    });
                    setVehicleStatuses(statusesMap);

                } else {
                    setError(data.detail || "Error retrieving vehicle records");
                    setVehicleStatuses({});
                }
            } catch (error) {
                setError("Error retrieving vehicle records");
                setVehicleStatuses({});
            } finally {
                setLoading(false);
            }
        };

        fetchVehicles().catch(err => console.error("Unhandled error in fetchVehicles:", err));
    }, [currentPage, filters, itemsPerPage]);









    const handleFilterChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement>) => {
        const { name, value } = e.target;
        setFilters(prev => ({ ...prev, [name]: value }));
        setCurrentPage(0);
    };

    const resetFilters = () => {
        setFilters({
            availability: '',
            kilometersTravelledMax: '',
            remainingFuelMin: '',
            totalFuel: '',
        });
        setCurrentPage(0);
        setError(null);
    };

    const handlePageChange = (page: number) => {
        setCurrentPage(page);
    };

    return (
        <div className="container my-4">
            {/* Header */}
            <div className="d-flex justify-content-between align-items-center">
                <h2 className="fw-bold">Vehicle Catalog</h2>
                {me!!.role == 'FLEET_MANAGER' && <Link to={`/models/${id}/vehicles/add`} className="text-decoration-none">
                    <Button className="base-button d-flex align-items-center gap-2 px-3 py-2 rounded-3 shadow-sm">
                        <FaPlus size={16} />
                        <span>Add Vehicle</span>
                    </Button>
                </Link>}
            </div>

            {/* Filter Toggle Button */}
            <div className="mb-2 text-end mt-3">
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

            {/* Filters */}
            {showFilters && (
                <Form className="mb-4">
                    <Row className="g-3">
                        <Col md={3}>
                            <Form.Label>Availability</Form.Label>
                            <Form.Select
                                name="availability"
                                value={filters.availability}
                                onChange={handleFilterChange}
                            >
                                <option value="">Select Availability</option>
                                <option value="AVAILABLE">Available</option>
                                <option value="RENTED">Rented</option>
                                <option value="MAINTENANCE">Maintenance</option>
                            </Form.Select>
                        </Col>

                        <Col md={3}>
                            <Form.Label>Kilometers Travelled</Form.Label>
                            <Form.Control
                                type="number"
                                min={0}
                                placeholder="Max Kilometers"
                                name="kilometersTravelledMax"
                                value={filters.kilometersTravelledMax}
                                onChange={handleFilterChange}
                            />
                        </Col>

                        <Col md={3}>
                            <Form.Label>Remaining Fuel</Form.Label>
                            <Form.Control
                                type="number"
                                min={0}
                                placeholder="Min Remaining Fuel"
                                name="remainingFuelMin"
                                value={filters.remainingFuelMin}
                                onChange={handleFilterChange}
                            />
                        </Col>

                        <Col md={3}>
                            <Form.Label>Total Fuel</Form.Label>
                            <Form.Control
                                type="number"
                                min={0}
                                placeholder="Total Fuel"
                                name="totalFuel"
                                value={filters.totalFuel}
                                onChange={handleFilterChange}
                            />
                        </Col>

                        <Col xs={12} className="d-flex justify-content-end mt-3">
                            <Button
                                size="sm"
                                className="filter-button d-inline-flex align-items-center gap-2 py-1 px-3"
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

            {/* Vehicle Grid */}
            <VehicleGridComponent
                vehicles={vehicles}
                vehicleStatuses={vehicleStatuses}
                loading={loading}
                error={error}
                currentPage={currentPage}
                totalPages={totalPages}
                handlePageChange={handlePageChange}
            />
        </div>
    );
};

export default VehicleCatalog;




interface VehicleGridProps {
    vehicles: Vehicle[];
    vehicleStatuses: Record<number, string>;
    loading: boolean;
    error: string | null;
    currentPage: number;
    totalPages: number;
    startDate?: string;
    endDate?: string;
    handlePageChange: (page: number) => void;
}

const VehicleGridComponent: React.FC<VehicleGridProps> = ({
                                                              vehicles,
                                                              vehicleStatuses,
                                                              loading,
                                                              error,
                                                              currentPage,
                                                              totalPages,
                                                              startDate,
                                                              endDate,
                                                              handlePageChange,
                                                          }) => {

    const me = useUser();

    return (
        <>
            <Row xs={1} sm={2} md={3} lg={4} className="g-4 justify-content-center">
                {loading ? (
                    <div className="d-flex justify-content-center align-items-center" style={{ height: '60vh' }}>
                        <Spinner />
                    </div>
                ) : error ? (
                    <Alert variant="danger" className="text-center">{error}</Alert>
                ) : vehicles.length === 0 ? (
                    <Alert variant="warning" className="text-center">No vehicle found.</Alert>
                ) : (
                    vehicles.map((vehicle) => {
                        const model = vehicle.model;

                        return (
                            <Col key={vehicle.id}>
                                <Link
                                    to={me!!.role != 'CUSTOMER' ?
                                        `/models/${vehicle.model.id}/vehicles/${vehicle.id}` :
                                        `/reservations/vehicles/${vehicle.id}`
                                    }
                                    state={{
                                        startDate,
                                        endDate,
                                    }}
                                    className="text-decoration-none">

                                    <Card className="h-100 grid-card">
                                        <Card.Img
                                            variant="top"
                                            className="fixed-size-image"
                                            src={model?.image ? `${carImage_default_url}/${model.image}` : `${carImage_default_url}/car-7.jpg`}
                                            alt={`Vehicle ${vehicle.licensePlate}`}
                                        />
                                        <Card.Body>
                                            <Card.Title className="text-center">
                                                <strong>{model?.brand || "Unknown Brand"} {model?.model || "Unknown Model"}</strong>
                                            </Card.Title>
                                            <div className="text-center mb-1">
                                                <small className="text-muted">
                                                    License plate: <strong>{vehicle.licensePlate}</strong>
                                                </small>
                                            </div>
                                            <div className="text-center mb-3">
                                                <h1><strong>{model?.dailyPrice}</strong> {currency == 'EUR' ? '€' : '$'}/day</h1>
                                            </div>

                                            {me!!.role !== 'CUSTOMER' && vehicleStatuses && vehicleStatuses[vehicle.id] && (
                                                <div className="text-center my-0">
                                                    <Badge bg={
                                                        (vehicleStatuses && vehicleStatuses[vehicle.id]) ? (
                                                            vehicleStatuses[vehicle.id] === 'AVAILABLE' ? 'success' :
                                                                vehicleStatuses[vehicle.id] === 'RENTED' ? 'warning' :
                                                                    vehicleStatuses[vehicle.id] === 'MAINTENANCE' ? 'danger' : 'secondary'
                                                        ) : 'secondary'
                                                    }>
                                                        {vehicleStatuses[vehicle.id].replace('_', ' ')}
                                                    </Badge>
                                                </div>
                                            )}

                                        </Card.Body>
                                    </Card>
                                </Link>
                            </Col>
                        );
                    })
                )}
            </Row>

            {/* Pagination */}
            <PaginationComponent
                currentPage={currentPage}
                totalPages={totalPages}
                handlePageChange={handlePageChange}
            />
        </>
    );
};


