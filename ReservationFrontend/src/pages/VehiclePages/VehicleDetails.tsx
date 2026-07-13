import './../../App.css';
import { useState, useEffect } from 'react';
import {useParams, Link, useNavigate} from 'react-router-dom';
import {Card, Row, Col, Button, ListGroup, Spinner, Alert, Modal, Badge} from 'react-bootstrap';
import {carImage_default_url, reservationService_url} from "../../GlobalVariables";
import {CarModel, Vehicle} from "../../types.tsx";
import {getCookieValue} from "../../utils/authentication/cookiesFunc.ts";
import {useUser} from "../../contexts/AuthProvider.tsx";



const VehicleDetail = () => {
    const me = useUser()
    const navigate = useNavigate();
    const { id } = useParams<{ id: string }>();
    const [vehicle, setVehicle] = useState<Vehicle | null>(null);
    const [model, setModel] = useState<CarModel | null>(null);
    const [vehicleStatus, setVehicleStatus] = useState<any | null>(null);
    const [vehicleCleanliness, setVehicleCleanliness] = useState<any | null>(null);

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    const [showModal, setShowModal] = useState(false);  // Modal State
    const [modalMessage, setModalMessage] = useState(""); // Modal Message
    const [deleteAction, setDeleteAction] = useState(false);

    useEffect(() => {
        const fetchVehicle = async () => {
            setLoading(true);
            setError(null);

            if(!id) return;
            try {
                const response = await fetch(`${reservationService_url}vehicles/${id}`);
                const data = await response.json();

                if (!response.ok) {
                    setError(data.detail || 'Failed to fetch vehicle details');
                    setVehicle(null);
                    setModel(null);
                    setVehicleStatus(null);
                } else {
                    setVehicle(data);
                    if (data.model) {
                        setModel(data.model);
                    }

                    // --- FETCH STATUS ---
                    try {
                        const statusResponse = await fetch(`${reservationService_url}vehicles/${id}/status`);
                        if (!statusResponse.ok) throw new Error('Failed to fetch vehicle status');
                        const statusData = await statusResponse.json();
                        setVehicleStatus(statusData);
                    } catch (statusError) {
                        setVehicleStatus(null);
                    }

                    // --- QUERY PARAMS PER CLEANLINESS ---
                    const queryParams = new URLSearchParams();

                    const convertToISOString = (date: string) => {
                        if (date) {
                            return `${date}T00:00:00`;
                        }
                        return '';
                    };

                    queryParams.append("status", "RETURNED");
                    queryParams.append("endDate", convertToISOString(new Date().toISOString().split("T")[0])); //data di oggi
                    queryParams.append("vehicleId", id);

                    try {
                        const response = await fetch(`${reservationService_url}reservations/?${queryParams.toString()}`);
                        const dataCli = await response.json();

                        let selectedReservation = null;

                        if(Array.isArray(dataCli.content)){
                            if (dataCli.content.length > 1) {
                                // Prendo l'elemento con id maggiore
                                selectedReservation = dataCli.content.reduce((max: { id: number; }, item: { id: number; }) =>
                                    item.id > max.id ? item : max
                                );
                            } else if (dataCli.content.length === 1) {
                                // Solo un elemento
                                selectedReservation = dataCli.content[0];
                            }
                        }

                        if (selectedReservation) {
                            setVehicleCleanliness(selectedReservation.cleanliness);
                        } else {
                            setVehicleCleanliness("EXCELLENT"); //mai stata prenotata quindi è rimasta perfettamente pulita
                        }

                    } catch {
                        setVehicleCleanliness(null);
                    }
                }
            } catch (error) {
                setError('Failed to load vehicle details');
                setVehicle(null);
                setModel(null);
                setVehicleStatus(null);
                setVehicleCleanliness(null);
            } finally {
                setLoading(false);
            }
        };

        fetchVehicle().catch((err) => {
            console.error("Unhandled error in fetchVehicle:", err);
        });
    }, [id]);



    // Delete vehicle logic
    const handleDelete = async () => {
        if(!vehicle) return;

        try {
            const response = await fetch(`${reservationService_url}vehicles/${id}`, {
                method: 'DELETE',
                headers: {
                    'Content-Type': 'application/json',
                    'X-XSRF-TOKEN': getCookieValue('XSRF-TOKEN') || '',
                },
                credentials: 'include',
            });

            if (response.ok) {
                setModalMessage("The vehicle has been successfully deleted!");
            } else {
                const errorData = await response.json();
                setModalMessage(`There was an error deleting the vehicle: ${errorData.detail}`);
            }
        } catch (error) {
            setModalMessage("Network error while deleting the vehicle.");
        } finally {
            setDeleteAction(true)
            setTimeout(() => {
                setShowModal(false);
                navigate(`/models/${vehicle.model.id}/vehicles`);
            }, 2000);
        }
    };


    if (loading) return <div className="d-flex justify-content-center align-items-center" style={{ height: '60vh' }}><Spinner/></div>;
    if (error) return <Alert variant="danger">{error}</Alert>;
    if (!vehicle) return <p>No vehicle found</p>;

    return (
        <div className="container my-4">

            <div className="d-flex justify-content-between mb-4">
                <h1>{model?.brand} {model?.model} ({model?.modelYear})</h1>
                <div className="d-flex justify-content-end mb-4">
                    {me!!.role == 'FLEET_MANAGER' && <Link to={`/models/${vehicle.model.id}/vehicles/${id}/edit/`}>
                    <Button variant="secondary me-2" className="edit-button">Edit</Button>
                </Link>}
                <Link to="/vehicles">
                    {me!!.role == 'FLEET_MANAGER' && <Button
                        className="delete-button"
                            onClick={(e) => {
                                e.preventDefault();
                                setShowModal(true);
                                setModalMessage("Are you sure you want to delete this vehicle?");
                            }}>
                        Delete
                    </Button>}
                </Link>
                </div>
            </div>

            <Row className="mb-4">
                <Col md={4}>
                    <Card>
                        {/* Placeholder image, replace with actual image */}
                        <Card.Img variant="top" src={`${carImage_default_url}/${model?.image}`} alt={`${model?.brand} ${model?.model}`} />
                        <Card.Body>
                            <Card.Title>{vehicle.licensePlate}</Card.Title>
                            <Card.Text>
                                <strong>Availability:  </strong>
                                <Badge bg={
                                    (vehicleStatus) ? (
                                        vehicleStatus === 'AVAILABLE' ? 'success' :
                                            vehicleStatus === 'RENTED' ? 'warning' :
                                                vehicleStatus === 'MAINTENANCE' ? 'danger' : 'secondary'
                                    ) : 'secondary'
                                }>
                                    {(vehicleStatus) ? vehicleStatus.replace('_', ' ') : vehicleStatus.replace('_', ' ')}
                                </Badge>
                            </Card.Text>
                            <Card.Text>
                                <strong>Kilometers:</strong> {vehicle.kilometersTravelled} km
                            </Card.Text>
                            <Card.Text>
                                <strong>Fuel Remaining:</strong> {vehicle.remainingFuel}L / {vehicle.totalFuel}L
                            </Card.Text>
                            <Card.Text>
                                <strong>Cleanliness:</strong> {vehicleCleanliness}
                            </Card.Text>
                        </Card.Body>
                    </Card>
                </Col>
                <Col md={8}>
                    <Card>
                        <Card.Body>
                            <h4>Model Specifications</h4>
                            <ListGroup variant="flush">
                                <ListGroup.Item><strong>Identification number:</strong> {vehicle.vin}</ListGroup.Item>
                                <ListGroup.Item><strong>Engine Type:</strong> {model?.engineType}</ListGroup.Item>
                                <ListGroup.Item><strong>Transmission Type:</strong> {model?.transmissionType}</ListGroup.Item>
                                <ListGroup.Item><strong>Drivetrain:</strong> {model?.drivetrain}</ListGroup.Item>
                                <ListGroup.Item><strong>Motor Displacement:</strong> {model?.motorDisplacement}</ListGroup.Item>
                                <ListGroup.Item><strong>Air Conditioning:</strong> {model?.airConditioning ? "Yes" : "No"}</ListGroup.Item>
                                <ListGroup.Item><strong>Infotainment:</strong> {model?.infotainmentOptions}</ListGroup.Item>
                                <ListGroup.Item><strong>Safety Features:</strong> {model?.safetyFeatures}</ListGroup.Item>
                                <ListGroup.Item><strong>Price Per Day:</strong> ${model?.dailyPrice}</ListGroup.Item>
                            </ListGroup>
                        </Card.Body>
                    </Card>
                </Col>
            </Row>


            <Row className="d-flex justify-content-end mb-4">
                <div className="d-flex gap-3">
                    <Link to={`/models/${vehicle.model.id}/vehicles/${id}/maintenances`}>
                        <Button className="details-button mb-3" variant="outline">View Maintenance History</Button>
                    </Link>
                    <Link to={`/models/${vehicle.model.id}/vehicles/${id}/notes/`}>
                        <Button className="details-button mb-3" variant="outline">View Vehicle notes</Button>
                    </Link>
                </div>
            </Row>


            {/* Delete Modal */}
            <Modal
                show={showModal}
                onHide={() => {
                    if(deleteAction) {
                        setShowModal(false);
                        navigate(`/models/${vehicle.model.id}/vehicles`);
                        setDeleteAction(false);
                        setModalMessage("");
                    }else{
                        setShowModal(false);
                    }
                }}
                aria-labelledby="contained-modal-title-vcenter"
                centered
            >
                <Modal.Header closeButton>
                    <Modal.Title>Delete vehicle</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    {!deleteAction ?  (<p className="text-center">{modalMessage}</p>) : (<p className="text-center fw-semibold text-success fs-5 m-3">
                        {modalMessage}
                    </p>)}
                </Modal.Body>
                {!deleteAction && (
                    <Modal.Footer>
                        <div className="text-center">
                            <Button
                                className="base-button px-3"
                                onClick={() => handleDelete()}
                            >
                                Confirm
                            </Button>
                        </div>
                    </Modal.Footer>
                )}
            </Modal>
        </div>
    );
};

export default VehicleDetail;
