import { useState, useEffect } from 'react';
import {useLocation, useNavigate, useParams} from 'react-router-dom';
import { Spinner, Button, Modal, Alert, Row, Col } from 'react-bootstrap';
import {
    FaCalendarAlt,
    FaCar,
    FaClipboardList,
    FaChevronDown,
    FaChevronUp,
    FaClock,
    FaMoneyBillWave,
    FaCreditCard
} from 'react-icons/fa';
import VehicleDetailsComponent from "./VehicleDetailsComponent.tsx";
import {currency, reservationService_url} from '../../GlobalVariables.ts';
import { Reservation, CarModel, Vehicle } from '../../types.tsx';
import '../../App.css';
import EditReservation from "./EditReservation.tsx";
import {calculateTotalPrice} from "../../utils/calculateTotalPrice.ts";
import {format} from "date-fns";
import {getCookieValue} from "../../utils/authentication/cookiesFunc.ts";

const ReservationMainInfoSection = ({ reservation, model }: { reservation: Reservation, model: CarModel }) => {
    const startDate = format(new Date(reservation.startDate), 'yyyy-MM-dd');
    const endDate = format(new Date(reservation.endDate), 'yyyy-MM-dd');

    const numberOfDays = Math.max(1, (new Date(endDate).getTime() - new Date(startDate).getTime()) / (1000 * 3600 * 24));
    const totalPrice = calculateTotalPrice({
        start: startDate,
        end: endDate,
        dailyPrice: reservation.vehicle.model.dailyPrice
    });

    const formatDateTime = (date: Date) => {
        return format(date, 'dd-MM-yyyy, HH:mm');
    };

    return (
        <Row className="text-center justify-content-center flex-wrap gap-3 mb-4">
            <Col className="mb-3">
                <div className="d-flex justify-content-center align-items-center mx-auto mb-2">
                    <FaCar size={27} style={{ color: 'var(--secondary-color)' }} />
                </div>
                <small className="text-muted">Vehicle</small>
                <p className="fw-semibold mb-0">{model?.brand} {model?.model}</p>
            </Col>
            <Col className="mb-3">
                <div className="d-flex justify-content-center align-items-center mx-auto mb-2">
                    <FaClipboardList size={27} style={{ color: 'var(--secondary-color)' }} />
                </div>
                <small className="text-muted">Reservation Status</small>
                <p className="fw-semibold mb-0">{reservation.status === 'CREATED' ? 'BOOKED' : reservation.status === 'DELIVERABLE' ? 'READY' : reservation.status.replace('_', ' ')}</p>
            </Col>

            <Col className="mb-3">
                <div className="d-flex justify-content-center align-items-center mx-auto mb-2">
                    <FaCalendarAlt size={27} style={{ color: 'var(--secondary-color)' }} />
                </div>
                <small className="text-muted">Reservation Period</small>
                <p className="fw-semibold mb-0">{formatDateTime(new Date(reservation.startDate))}</p>

                <p className="fw-semibold mb-0">{formatDateTime(new Date(reservation.endDate))}</p>
            </Col>

            <Col className="mb-3">
                <div className="d-flex justify-content-center align-items-center mx-auto mb-2">
                    <FaClock size={27} style={{ color: 'var(--secondary-color)' }} />
                </div>
                <small className="text-muted">Duration</small>
                <p className="fw-semibold mb-0">{numberOfDays} {numberOfDays > 1 ? 'days' : 'day'}</p>
            </Col>

            <Col className="mb-3">
                <div className="d-flex justify-content-center align-items-center mx-auto mb-2">
                    <FaMoneyBillWave size={27} style={{ color: 'var(--secondary-color)' }} />
                </div>
                <small className="text-muted">Total price</small>
                <p className="fw-semibold mb-0">{currency == 'EUR' ? '€' : '$'}{totalPrice}</p>
            </Col>
            <Col className="mb-3">
                <div className="d-flex justify-content-center align-items-center mx-auto mb-2">
                    <FaCreditCard size={27} style={{ color: 'var(--secondary-color)' }} />
                </div>
                <small className="text-muted">Payment Status</small>
                <p className="fw-semibold mb-0">{reservation.paid  ? 'PAID' : 'TO PAY'}</p>
            </Col>
        </Row>
    );
};

const ReservationDetails = () => {
    const navigate = useNavigate();
    const { reservationId } = useParams<{ reservationId: string }>();
    const [reservation, setReservation] = useState<Reservation | null>(null);
    const [vehicle, setVehicle] = useState<Vehicle | null>(null);
    const [model, setModel] = useState<CarModel | null>(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [showCancelModal, setShowCancelModal] = useState(false);
    const [resultMessage, setResultMessage] = useState('');
    const [isCancelSuccess, setIsCancelSuccess] = useState<boolean | null>(null);
    const [showVehicleDetails, setShowVehicleDetails] = useState(false);
    const [showEditReservation, setShowEditReservation] = useState(false);
    const location = useLocation();
    const [showSuccess, setShowSuccess] = useState(false);

    const fetchReservation = async () => {
        setLoading(true);
        try {
            const res = await fetch(`${reservationService_url}reservations/${reservationId}`);
            const data = await res.json();
            setReservation(data);
            if (data.vehicle) {
                setVehicle(data.vehicle);
                if (data.vehicle.model) {
                    setModel(data.vehicle.model);
                }
            }
        } catch (err) {
            setError("Error loading reservation details.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchReservation();
    }, [reservationId]);

    useEffect(() => {
        if (location.state?.success) {
            setShowSuccess(true);
            setTimeout(() => {
                setShowSuccess(false);
                setShowEditReservation(false);
                fetchReservation();
            }, 4000);
        }else{
            setShowSuccess(false);
            setShowEditReservation(false);
        }
    }, [location.state]);

    const handleCancellation = async () => {
        try {
            const response = await fetch(`${reservationService_url}reservations/${reservationId}/cancel?vehicleId=${vehicle!!.id}`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'X-XSRF-TOKEN': getCookieValue('XSRF-TOKEN') || '',
                },
                credentials: 'include',
            });
            if (response.ok) {
                setResultMessage('Reservation canceled successfully');
                setIsCancelSuccess(true);
            } else {
                setResultMessage('Failed to cancel reservation');
                setIsCancelSuccess(false);
            }
        } catch (error) {
            setResultMessage('Failed to cancel reservation');
            setIsCancelSuccess(false);
        } finally {
            setTimeout(() => {
                setShowCancelModal(false)
                setIsCancelSuccess(null)
                setResultMessage("")
                navigate('/reservations/customers/' + reservation!!.customerId);
            }, 2000);
        }
    };

    if (loading) return <div className="text-center my-5"><Spinner animation="border" style={{ color: 'var(--primary-color)' }} /></div>;
    if (error) return <Alert variant="danger">{error}</Alert>;
    if (!reservation || !vehicle || !model) return <p>Data unavailable</p>;

    return (
        <div className="container my-2">
            <div className="text-center mb-4">
                <h2 className="fw-bold">Reservation Details</h2>
            </div>
            <hr />

            {/* Main Info Section */}
            <ReservationMainInfoSection reservation={reservation} model={model} />

            {/* Success Modal */}
            <Modal show={showSuccess} onHide={() => setShowSuccess(false)} centered size="sm">
                <Modal.Body >
                    <p className="text-center fw-semibold text-success fs-5 m-3">Reservation updated successfully!</p>
                </Modal.Body>
            </Modal>

            {/* Modify and Cancel Buttons */}
            {!showEditReservation && <div className="d-flex justify-content-between my-5">
                <Button
                    variant="outline"
                    className="filter-button d-inline-flex align-items-center gap-2 rounded py-0"
                    onClick={() => setShowVehicleDetails(prev => !prev)}
                >
                    {showVehicleDetails ? "Hide Vehicle Details" : "Show Vehicle Details"}
                    {showVehicleDetails ? <FaChevronUp /> : <FaChevronDown />}
                </Button>

                {reservation.status === 'CREATED' &&
                    <div className="ms-auto">
                        <Button
                            variant="secondary me-2"
                            className="edit-button"
                            onClick={() => {
                                setShowEditReservation(prev => !prev);
                                setShowVehicleDetails(false);
                            }}
                        >
                            Edit
                        </Button>
                        <Button
                            className="delete-button"
                            onClick={() => {
                                setShowCancelModal(true);
                            }}
                        >
                            Cancel reservation
                        </Button>
                    </div>
                }
            </div>}

            {showVehicleDetails && !showEditReservation && <VehicleDetailsComponent vehicle={vehicle} model={model} />}

            {showEditReservation && reservationId && <EditReservation reservationId={reservationId} />}

            {/* Cancel confirmation modal */}
            <Modal show={showCancelModal} onHide={() => setShowCancelModal(false)} centered>
                <Modal.Header closeButton>
                    <Modal.Title>Confirm Cancellation</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    {isCancelSuccess ? (
                        <p className="text-center fw-semibold text-success fs-5 m-3">Reservation canceled successfully!</p>
                    ) : !isCancelSuccess && (
                        <p className="text-center fw-semibold text-danger fs-5 m-3">{resultMessage}</p>
                    )}

                    {isCancelSuccess == null &&
                        <p className="text-center fw-semibold">
                            Are you sure you want to cancel this reservation?<br />
                            This action cannot be undone
                        </p>
                    }
                </Modal.Body>
                {isCancelSuccess === null &&
                <Modal.Footer>
                    <Button variant="outline" className="details-button" onClick={() => setShowCancelModal(false)}>
                        <strong>Cancel</strong>
                    </Button>
                    <Button variant="danger" className="base-button px-3" onClick={handleCancellation}>
                        Confirm
                    </Button>
                </Modal.Footer>
                }
            </Modal>

        </div>
    );
};

export default ReservationDetails;
