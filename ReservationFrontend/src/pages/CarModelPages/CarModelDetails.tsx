import { useEffect, useState } from 'react';
import {useNavigate, useParams} from 'react-router-dom';
import {Card, Button, Row, Col, Spinner, Alert, Modal} from 'react-bootstrap';
import { Link } from "react-router-dom";
import {reservationService_url} from "../../GlobalVariables.ts";
import {CarModel} from "../../types.tsx";
import {getCookieValue} from "../../utils/authentication/cookiesFunc.ts";
import {useUser} from "../../contexts/AuthProvider.tsx";


const CarModelDetails = () => {
    const me = useUser()
    const navigate = useNavigate()
    const { id } = useParams<{ id: string }>();
    const [car, setCar] = useState<CarModel | null>(null);

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    const [showModal, setShowModal] = useState(false);  // Modal State
    const [modalMessage, setModalMessage] = useState(""); // Modal Message
    const [deleteAction, setDeleteAction] = useState(false);

    useEffect(() => {
        if (id) {
            localStorage.setItem("id", id);
        }
    }, [id]);

    useEffect(() => {
        const fetchCar = async () => {
            try {
                const response = await fetch(`${reservationService_url}models/${id}`);
                if (!response.ok) {
                    setError("Could not fetch car model");
                    return;
                }
                const data = await response.json();
                setCar(data);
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


    // Delete car model logic
    const handleDelete = async () => {
        try {
            const response = await fetch(`${reservationService_url}models/${id}`, {
                method: 'DELETE',
                headers: {
                    'Content-Type': 'application/json',
                    'X-XSRF-TOKEN': getCookieValue('XSRF-TOKEN') || '',
                },
                credentials: 'include',
            });

            if (response.ok) {
                setModalMessage("The car model has been successfully deleted!");
            } else {
                const errorData = await response.json();
                setModalMessage(`There was an error deleting the car model: ${errorData.detail}`);
            }
        } catch (error) {
            setModalMessage("Network error while deleting the car model.");
        } finally {
            setDeleteAction(true)
            setTimeout(() => {
                setShowModal(false);
                navigate(`/carModels`);
            }, 2000);
        }
    };


    if (loading) return <div className="text-center my-4"><Spinner animation="border" /></div>;
    if (error) return <Alert variant="danger" className="text-center my-4">{error}</Alert>;
    if (!car) return null;

    return (
        <div className="container my-1">
            <h1 className="text-center mb-4 fw-bold text-dark">{car.brand} {car.model} ({car.modelYear})</h1>

            <div className="d-flex justify-content-center">
                <Card className="shadow rounded-4 p-4" style={{ maxWidth: '700px', width: '100%', backgroundColor: '#fefefe' }}>
                    <Card.Body>
                        <div className="d-flex justify-content-between align-items-center mb-3">
                            <h4 className="fw-semibold mb-0">{car.brand} {car.model}</h4>
                            <div className="d-flex gap-2">
                                {me!!.role == 'FLEET_MANAGER' && <Link to={`/carModels/${id}/edit/`}>
                                    <Button className="edit-button">Edit</Button>
                                </Link>}
                                {me!!.role == 'FLEET_MANAGER' && <Button
                                    className="delete-button"
                                    onClick={(e) => {
                                        e.preventDefault();
                                        setShowModal(true);
                                        setModalMessage("Are you sure you want to delete this car model?");
                                    }}
                                >Delete</Button>}
                            </div>
                        </div>

                        <p className="text-muted">{car.description}</p>
                        <hr />

                        <Row className="mb-3">
                            <Col sm={6}><strong>Price:</strong> ${car.dailyPrice} / day</Col>
                            <Col sm={6}><strong>Engine:</strong> {car.engineType}</Col>
                        </Row>
                        <Row className="mb-3">
                            <Col sm={6}><strong>Transmission:</strong> {car.transmissionType}</Col>
                            <Col sm={6}><strong>Drivetrain:</strong> {car.drivetrain}</Col>
                        </Row>
                        <Row className="mb-3">
                            <Col sm={6}><strong>Seats:</strong> {car.seatingCapacity}</Col>
                            <Col sm={6}><strong>Doors:</strong> {car.doorNumber}</Col>
                        </Row>
                        <Row className="mb-3">
                            <Col sm={6}><strong>Luggage Capacity:</strong> {car.luggageCapacity} L</Col>
                            <Col sm={6}><strong>Category:</strong> {car.category}</Col>
                        </Row>
                        <Row className="mb-3">
                            <Col sm={6}><strong>Air Conditioning:</strong> {car.airConditioning ? 'Yes' : 'No'}</Col>
                            <Col sm={6}><strong>Segment:</strong> {car.segment}</Col>
                        </Row>
                        <Row className="mb-3">
                            <Col sm={12}><strong>Infotainment:</strong> {car.infotainmentOptions}</Col>
                        </Row>
                        <Row>
                            <Col sm={12}><strong>Safety Features:</strong> {car.safetyFeatures}</Col>
                        </Row>
                    </Card.Body>
                </Card>

                {/* Delete Confirmation Modal */}
                <Modal
                    show={showModal}
                    onHide={() => {
                        if(deleteAction) {
                            setShowModal(false);
                            navigate(`/carModels`);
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
                        <Modal.Title>Delete car model</Modal.Title>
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
        </div>
    );
};

export default CarModelDetails;
