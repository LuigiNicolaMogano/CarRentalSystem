import React, { useEffect, useState } from 'react';
import { useParams, Link, useNavigate } from "react-router-dom";
import {
    Card,
    ListGroup,
    Spinner,
    Alert,
    Container,
    Badge,
    Button,
    OverlayTrigger,
    Tooltip,
    ProgressBar
} from 'react-bootstrap';
import { FaCalendarCheck, FaCalendarTimes, FaClock, FaDoorOpen, FaFileInvoiceDollar, FaPaypal } from 'react-icons/fa';
import "./../../App.css";
import PaginationComponent from "../../components/PaginationComponent.tsx";
import { carImage_default_url, currency, paymentService_url, reservationService_url } from "../../GlobalVariables.ts";
import { PaymentOrderResponseDTO, Reservation } from "../../types.tsx";
import carImage_default from "../../assets/car-7.jpg";
import { calculateTotalPrice } from "../../utils/calculateTotalPrice.ts";
import { format } from "date-fns";
import { generateInvoice } from "../../utils/generateInvoice.ts";
import { getCookieValue } from "../../utils/authentication/cookiesFunc.ts";



/* ---------------------------------- */
/* Deadline timer                     */
/* ---------------------------------- */
const useNow = (tickMs = 1000) => {
    const [now, setNow] = useState<number>(Date.now());
    useEffect(() => { const id = setInterval(() => setNow(Date.now()), tickMs); return () => clearInterval(id); }, [tickMs]);
    return now;
};

// Safari-safe: "YYYY-MM-DD HH:mm:ss" -> "YYYY-MM-DDTHH:mm:ss"
const parseDateSafe = (s?: string | null) => {
    if (!s) return null;
    const iso = s.includes('T') ? s : s.replace(' ', 'T');
    const d = new Date(iso);
    return isNaN(d.getTime()) ? null : d;
};

type DeadlineProps = { createdAt: Date; deadline: Date; nowEpoch: number; };

const PickupDeadline: React.FC<DeadlineProps> = ({ createdAt, deadline, nowEpoch }) => {
    const totalMs   = Math.max(1, deadline.getTime() - createdAt.getTime());
    const elapsedMs = Math.min(totalMs, Math.max(0, nowEpoch - createdAt.getTime()));
    const leftMs    = Math.max(0, deadline.getTime() - nowEpoch);
    const percent   = Math.min(100, Math.round((elapsedMs / totalMs) * 100));
    const expired   = nowEpoch >= deadline.getTime();

    const hh = Math.floor(leftMs / 3600000);
    const mm = Math.floor((leftMs % 3600000) / 60000);
    const ss = Math.floor((leftMs % 60000) / 1000);
    const left = `${String(hh).padStart(2,'0')}:${String(mm).padStart(2,'0')}:${String(ss).padStart(2,'0')}`;

    const variant = expired ? 'danger' : percent > 75 ? 'warning' : 'success';

    return (
        <div style={{ minWidth: 260 }}>
            <OverlayTrigger placement="top" overlay={<Tooltip>Remaining time: {expired ? 'expired' : left}</Tooltip>}>
                <div
                    className="deadline-chip my-2"
                    style={{
                        display: 'inline-flex',
                        alignItems: 'center',
                        gap: 8,
                        padding: '6px 10px',
                        borderRadius: 999,
                        background: expired
                            ? 'linear-gradient(90deg,#dc3545,#b02a37)'
                            : 'linear-gradient(90deg,var(--primary-color,#0d6efd),#dd9712)',
                        color: 'white',
                        fontWeight: 700,
                        boxShadow: '0 4px 14px rgba(0,0,0,0.12)'
                    }}
                >
                    <FaClock />
                    <span>
            Pick up by {format(deadline, "dd/MM/yyyy, HH:mm")}
                        {expired
                            ? <span style={{ opacity: 0.9, fontWeight: 600 }}> · expired</span>
                            : <span style={{ opacity: 0.9, fontWeight: 600 }}> · {left}</span>}
          </span>
                </div>
            </OverlayTrigger>

            <div className="mt-2">
                <ProgressBar now={expired ? 100 : percent} variant={variant} style={{ height: 6, borderRadius: 999 }} />
            </div>
        </div>
    );
};






const ReservationsList = () => {
    const { customerId } = useParams<{ customerId: string }>();
    const navigate = useNavigate();

    const [reservations, setReservations] = useState<Reservation[]>([]);
    const [currentPage, setCurrentPage] = useState(0);
    const [totalPages, setTotalPages] = useState(1);
    const [itemsPerPage, setItemsPerPage] = useState(20);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);

    // banner feedback
    const [banner, setBanner] = useState<{ msg: string; variant: 'success'|'danger' } | null>(null);
    const showBanner = (msg: string, variant: 'success'|'danger' = 'success') => {
        setBanner({ msg, variant });
        setTimeout(() => setBanner(null), 3500);
    };

    useEffect(() => { if (customerId) localStorage.setItem("customerId", customerId); }, [customerId]);

    useEffect(() => {
        const fetchCustomerReservations = async () => {
            setLoading(true);
            setError(null);

            const queryParams = new URLSearchParams({
                page: currentPage.toString(),
                size: itemsPerPage.toString()
            });

            try {
                const response = await fetch(`${reservationService_url}reservations/customers/${customerId}?${queryParams}`);
                const data = await response.json();

                if (!response.ok) setError(data.detail || "Failed to fetch reservations");

                if (data.content && Array.isArray(data.content)) {
                    const sortedReservations = data.content.sort(
                        (a: Reservation, b: Reservation) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
                    );
                    setReservations(sortedReservations);
                    setTotalPages(data.totalPages);
                    setItemsPerPage(data.size);
                    console.log("Fetched reservations:", sortedReservations);
                } else {
                    setError(data.detail);
                }
            } catch {
                setError("An error occurred while fetching your reservations");
            } finally {
                setLoading(false);
            }
        };

        fetchCustomerReservations().catch(console.error);
    }, [customerId, currentPage, itemsPerPage]);

    // Payment
    const [_, setPaymentForInvoice] = useState<PaymentOrderResponseDTO | null>(null);
    const [loadingPayment, setLoadingPayment] = useState(false);

    const handleGenerateInvoice = async (reservation: Reservation, totalPrice: number) => {
        setLoadingPayment(true);
        try {
            const queryParams = new URLSearchParams({
                reservationId: reservation.id.toString(),
                status: "COMPLETED",
                page: "0",
                size: "1",
                sort: "id,asc"
            });

            const response = await fetch(`${paymentService_url}orders/?${queryParams.toString()}`);
            const data = await response.json();

            if (!response.ok || !data.content || data.content.length === 0) {
                showBanner("No payment order found for this reservation", 'danger');
                return;
            }

            const paymentOrder = data.content[0];
            setPaymentForInvoice(paymentOrder);
            generateInvoice(reservation, totalPrice);
        } catch {
            showBanner("Error fetching payment order", 'danger');
        } finally {
            setLoadingPayment(false);
        }
    };

    // Pickup
    const [pickupLoadingId, setPickupLoadingId] = useState<number | null>(null);
    async function confirmPickup(reservationId: number) {
        setPickupLoadingId(reservationId);
        try {
            const res = await fetch(`${reservationService_url}reservations/${reservationId}/pickup`, {
                method: 'POST',
                credentials: 'include',
                headers: {
                    'Content-Type': 'application/json',
                    'X-XSRF-TOKEN': getCookieValue('XSRF-TOKEN') || ''
                }
            });

            const data = await res.json().catch(() => null);

            if (!res.ok) {
                const message = (data && (data.detail || data.title)) || 'Pickup failed';
                setError(message);
                showBanner(message, 'danger');
                return;
            }

            setReservations(prev =>
                prev.map(r => (r.id === reservationId ? { ...r, ...(data || {}), status: 'PICKED_UP' } : r))
            );

            showBanner('Pickup confirmed!', 'success');
        } catch (e: any) {
            setError(e.message);
            showBanner(e.message || 'Error confirming pickup', 'danger');
        } finally {
            setPickupLoadingId(null);
        }
    }

    const handlePageChange = (page: number) => setCurrentPage(page);
    useEffect(() => { setCurrentPage(0); }, [customerId]);

    // render ticking
    const now = useNow(1000);

    if (loading || error || reservations.length === 0) {
        return (
            <div className="d-flex justify-content-center align-items-center w-100" style={{ height: '40vh' }}>
                {loading ? (
                    <Spinner animation="border" />
                ) : (
                    <Alert variant={error ? "danger" : "info"} className="text-center w-50">
                        {error || "You don’t have any reservations yet."}
                    </Alert>
                )}
            </div>
        );
    }

    return (
        <Container className="my-4">
            <h3 className="fw-bold mb-3">Your Reservations</h3>

            {banner && (
                <Alert variant={banner.variant} onClose={() => setBanner(null)} dismissible className="mb-3">
                    {banner.msg}
                </Alert>
            )}

            {reservations.map(reservation => {
                const { vehicle } = reservation;

                const model = vehicle?.model || {};
                const imageUrl = model.image ? `${carImage_default_url}/${model.image}` : carImage_default;
                const brand = model.brand || "Unknown";
                const modelName = model.model || "Unknown";
                const modelYear = model.modelYear || "";
                const dailyPrice = model.dailyPrice || 0;

                const start = new Date(reservation.startDate);
                const end = new Date(reservation.endDate);
                const totalPrice = calculateTotalPrice({ start, end, dailyPrice });
                const formatDate = (date: Date) => format(date, "dd/MM/yyyy, HH:mm");

                // usa pickup_deadline dal backend
                const rawDeadline = (reservation as any).pickup_deadline ?? null;
                const parsed = parseDateSafe(rawDeadline);
                const deadline = parsed ?? new Date(start.getTime() + 30 * 60 * 1000);
                const expired  = now >= deadline.getTime();

                return (
                    <Card key={reservation.id} className="mb-4 rounded-4 overflow-hidden">
                        <div className="d-flex flex-column flex-md-row">
                            <img src={imageUrl} alt={`${brand} ${modelName}`} style={{ width: "220px", objectFit: "cover" }} />
                            <div className="flex-grow-1 p-3">

                                {/* --- STATUS ICON + BADGE (reattivi a expired) --- */}
                                <div className="d-flex align-items-center gap-2 mb-2">
                                    {reservation.status === 'CREATED' && <FaClock color="var(--primary-color)" />}
                                    {reservation.status === 'DELIVERABLE' && !expired && <FaDoorOpen color="#dd9712" />}
                                    {reservation.status === 'DELIVERABLE' &&  expired && <FaCalendarTimes color="#dc3545" />}
                                    {reservation.status === 'PICKED_UP' && <FaCalendarCheck color="green" />}
                                    {reservation.status === 'RETURNED' && <FaCalendarCheck color="var(--secondary-color)" />}
                                    {reservation.status === 'CANCELLED' && <FaCalendarTimes color="red" />}

                                    <Badge
                                        bg={
                                            reservation.status === 'DELIVERABLE'
                                                ? (expired ? 'danger' : 'warning')
                                                : reservation.status === 'CREATED'
                                                    ? 'primary'
                                                    : reservation.status === 'PICKED_UP'
                                                        ? 'success'
                                                        : reservation.status === 'RETURNED'
                                                            ? 'secondary'
                                                            : 'danger'
                                        }
                                        className="badge"
                                    >
                                        {reservation.status === 'DELIVERABLE'
                                            ? (expired ? 'Pickup expired' : 'Ready')
                                            : (reservation.status === 'CREATED' ? 'Booked' : reservation.status.replace('_', ' '))
                                        }
                                    </Badge>

                                    <div className="ms-auto">
                                        {reservation.paid && (
                                            <OverlayTrigger
                                                placement="top"
                                                overlay={<Tooltip id={`tooltip-download-${reservation.id}`}>Download invoice order</Tooltip>}
                                            >
                                                <Button
                                                    size="sm"
                                                    className="base-button rounded-circle d-flex justify-content-center align-items-center"
                                                    style={{ width: '30px', height: '30px', padding: '0' }}
                                                    onClick={() => handleGenerateInvoice(reservation, totalPrice)}
                                                    disabled={loadingPayment}
                                                >
                                                    <FaFileInvoiceDollar />
                                                </Button>
                                            </OverlayTrigger>
                                        )}
                                    </div>

                                    <Link key={reservation.id} to={`/reservations/${reservation.id}`} style={{ textDecoration: 'none' }}>
                                        <OverlayTrigger
                                            placement="top"
                                            overlay={<Tooltip id={`tooltip-details-${reservation.id}`}>Details of your reservation</Tooltip>}
                                        >
                                            <Button
                                                size="sm"
                                                className="ms-auto base-button rounded-circle d-flex justify-content-center align-items-center"
                                                style={{ width: '30px', height: '30px', padding: '0' }}
                                            >
                                                i
                                            </Button>
                                        </OverlayTrigger>
                                    </Link>
                                </div>

                                <h5 className="fw-bold">{brand} {modelName} ({modelYear})</h5>
                                <div className="text-muted small mb-2">
                                    {model.transmissionType} | {model.engineType} | {model.seatingCapacity} Seats | {model.doorNumber} Doors
                                </div>

                                <ListGroup variant="flush">
                                    <ListGroup.Item className="px-0 py-1"><strong>Start:</strong> {formatDate(start)}</ListGroup.Item>
                                    <ListGroup.Item className="px-0 py-1"><strong>End:</strong> {formatDate(end)}</ListGroup.Item>
                                    <ListGroup.Item className="px-0 py-1"><strong>Daily Price:</strong> {dailyPrice} {currency == 'EUR' ? '€' : '$'}</ListGroup.Item>
                                    <ListGroup.Item className="px-0 py-1 fw-bold">
                                        {reservation.paid ? (
                                            <span style={{ color: 'green' }}>Total paid: {totalPrice} {currency == 'EUR' ? '€' : '$'}</span>
                                        ) : (
                                            <span style={{ color: 'red' }}>Total to pay: {totalPrice} {currency == 'EUR' ? '€' : '$'}</span>
                                        )}
                                    </ListGroup.Item>
                                </ListGroup>

                                {reservation.status === 'DELIVERABLE' && (
                                    <div className="d-flex align-items-center gap-3 mt-2 flex-wrap">
                                        <PickupDeadline
                                            createdAt={new Date(reservation.createdAt)}
                                            deadline={deadline}
                                            nowEpoch={now}
                                        />
                                        <div className="ms-auto">
                                            <OverlayTrigger
                                                placement="top"
                                                overlay={<Tooltip>{expired ? 'Deadline expired – contact support' : 'Confirm that you picked up the vehicle'}</Tooltip>}
                                            >
                        <span>
                          <Button
                              size="sm"
                              className="base-button my-2"
                              onClick={() => confirmPickup(reservation.id)}
                              disabled={pickupLoadingId === reservation.id || expired}
                          >
                            {expired
                                ? 'Deadline expired'
                                : (pickupLoadingId === reservation.id
                                    ? (<><Spinner animation="border" size="sm" className="me-2" /> Confirming...</>)
                                    : 'Confirm pickup')}
                          </Button>
                        </span>
                                            </OverlayTrigger>
                                        </div>
                                    </div>
                                )}

                                {reservation.status === 'RETURNED' && !reservation.paid && (
                                    <Button
                                        size="sm"
                                        className="ms-auto base-button"
                                        onClick={() => {
                                            navigate('/payment', {
                                                state: {
                                                    reservationId: reservation.id,
                                                    customerId: reservation.customerId,
                                                    amount: totalPrice,
                                                }
                                            });
                                        }}
                                        style={{
                                            backgroundColor: '#ffc439',
                                            fontWeight: 'bold',
                                            border: '1px solid #ccc',
                                            display: 'flex',
                                            alignItems: 'center',
                                            gap: '5px',
                                        }}
                                    >
                                        <FaPaypal /> Pay now
                                    </Button>
                                )}
                            </div>
                        </div>
                    </Card>
                );
            })}

            <PaginationComponent
                currentPage={currentPage}
                totalPages={totalPages}
                handlePageChange={handlePageChange}
            />
        </Container>
    );
};

export default ReservationsList;
