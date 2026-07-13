import { useState, useEffect } from 'react';
import {useParams, useLocation, useNavigate} from 'react-router-dom';
import { Spinner, Alert, Button, Modal } from 'react-bootstrap';
import VehicleDetailsComponent from "./VehicleDetailsComponent.tsx";
import {currency, reservationService_url} from '../../GlobalVariables.ts';
import { CarModel, Vehicle } from '../../types.tsx';
import { differenceInCalendarDays, format } from 'date-fns';
import {getCookieValue} from "../../utils/authentication/cookiesFunc.ts";
import {useUser} from "../../contexts/AuthProvider.tsx";



const ReservationVehicleDetails = () => {
    const navigate = useNavigate();
    const { vehicleId } = useParams<{ vehicleId: string }>();
    const me = useUser();
    const location = useLocation();
    const { combinedStart, combinedEnd  } = location.state || {};
    const startDate = format(new Date(combinedStart), 'yyyy-MM-dd');
    const endDate = format(new Date(combinedEnd), 'yyyy-MM-dd');
    const startTime = format(new Date(combinedStart), 'HH:mm');
    const endTime = format(new Date(combinedEnd), 'HH:mm');

    const numberOfDays = Math.max(1, differenceInCalendarDays(new Date(endDate), new Date(startDate)));


    const [vehicle, setVehicle] = useState<Vehicle | null>(null);
    const [model, setModel] = useState<CarModel | null>(null);

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    const [showModal, setShowModal] = useState(false);

    const [resultMessage, setResultMessage] = useState('');
    const [isSuccess, setIsSuccess] = useState(true);
    const [isBooking, setIsBooking] = useState(false);




    useEffect(() => {
        const fetchVehicle = async () => {
            setLoading(true);
            setError(null);

            try {
                const res = await fetch(`${reservationService_url}vehicles/${vehicleId}`);
                const vehicleData = await res.json();

                if (!res.ok) {
                    setError(vehicleData.detail || "Failed to fetch vehicle data");
                } else {
                    setVehicle(vehicleData);
                    if (vehicleData.model) {
                        setModel(vehicleData.model);
                    } else {
                        setError("Model not found");
                    }
                }
            } catch (err: any) {
                console.error(err);
                setError(err.message || "Error loading vehicle");
            } finally {
                setLoading(false);
            }
        };

        fetchVehicle();
    }, [vehicleId]);


    // Handle booking confirmation
    const handleConfirmBooking = async () => {
        if (!vehicle || !model || !startDate || !endDate) return;

        const reservationData = {
            customerId: me?.userId,
            vehicleId: vehicle.id,
            startDate: combinedStart,
            endDate: combinedEnd
        };

        setShowModal(true);
        setIsBooking(true); // Start booking process

        try {
            const response = await fetch(`${reservationService_url}reservations/`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'X-XSRF-TOKEN': getCookieValue('XSRF-TOKEN') || '',
                },
                credentials: 'include',
                body: JSON.stringify(reservationData)
            });

            const result = await response.json();

            if (response.ok) {
                setResultMessage('Your booking has been confirmed!');
                setIsSuccess(true);
            } else {
                setResultMessage(result.message || 'Error during booking');
                setIsSuccess(false);
            }
            // Simulate a delay for the spinner to show up
            setTimeout(() => {
                setIsBooking(false); // End booking process after a delay
            }, 1000);
        } catch (err) {
            console.error(err);
            setResultMessage('Failed to confirm booking. Please try again.');
            setIsSuccess(false);

            // Simulate a delay for the spinner to show up
            setTimeout(() => {
                setIsBooking(false); // End booking process after a delay
            }, 1000);
        }
    };




    if (loading) {
        return (
            <div className="text-center my-5">
                <Spinner />
            </div>
        );
    }

    if (error) {
        return <Alert variant="danger">{error}</Alert>;
    }

    if (!vehicle || !model) {
        return <p>Data unavailable</p>;
    }


    return (
        <div className="container my-5">

            {/* Vehicle Details */}
            <VehicleDetailsComponent model={model} vehicle={vehicle} />

            <hr className="my-5" style={{ borderTop: '2px solid var(--primary-color)', width: '80%', margin: '0 auto' }} />

            {/* Booking Summary */}
            <div className="d-flex justify-content-center mb-5">
                <div className="p-4 shadow-sm rounded border bg-white" style={{ maxWidth: 500, width: '100%' }}>
                    <h5 className="fw-semibold text-center mb-4">Booking Summary</h5>

                    <div className="d-flex justify-content-between mb-2">
                        <span className="text-muted">Start</span>
                        <span>{new Date(startDate).toLocaleDateString() + ", " + startTime}</span>
                    </div>

                    <div className="d-flex justify-content-between mb-2">
                        <span className="text-muted">End</span>
                        <span>{new Date(endDate).toLocaleDateString()  + ", " + endTime}</span>
                    </div>

                    <div className="d-flex justify-content-between mb-2">
                        <span className="text-muted">Days</span>
                        <span>{numberOfDays}</span>
                    </div>

                    <div className="d-flex justify-content-between mb-2">
                        <span className="text-muted">Daily Price</span>
                        <span>{currency == 'EUR' ? '€' : '$'} {model.dailyPrice} </span>
                    </div>

                    <hr className="my-3" />

                    <div className="d-flex justify-content-between mb-3">
                        <strong>Total</strong>
                        <strong className="text-primary">{currency == 'EUR' ? '€' : '$'} {model.dailyPrice * numberOfDays}</strong>
                    </div>

                    <div className="text-center">
                        <Button className="base-button px-5" onClick={handleConfirmBooking}>
                            Confirm Booking
                        </Button>
                    </div>
                </div>
            </div>

            {/* Result Modal */}
            <Modal
                show={showModal}
                onHide={() => setShowModal(false)}
                centered
                size="sm"
                backdrop={isSuccess ? "static" : true}
                keyboard={!isSuccess}
            >
                <Modal.Body className="text-center">
                    {/* Show spinner when booking is in progress */}
                    {isBooking ? (
                        <Spinner animation="border" style={{color: 'var(--primary-color)'}}/>
                    ) : (
                        <p className={`fw-semibold fs-5 mb-4 ${isSuccess ? 'text-success' : 'text-danger'}`}>
                            {resultMessage}
                        </p>
                    )}

                    {isSuccess && !isBooking && (
                        <>
                            <Button
                                className="base-button"
                                onClick={() => navigate(`/reservations/customers/${me?.userId}`)}
                            >
                                Go to My Reservations
                            </Button>
                        </>
                    )}
                </Modal.Body>
            </Modal>


        </div>
    );
};

export default ReservationVehicleDetails;
