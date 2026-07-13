import { useState } from 'react';
import {useLocation, useNavigate} from 'react-router-dom';
import {
    Form,
    Button,
    Spinner,
    Alert,
    Container,
    Card
} from 'react-bootstrap';
import {currency, reservationService_url} from '../../GlobalVariables.ts';
import {getCookieValue} from "../../utils/authentication/cookiesFunc.ts";


const PaymentPage = () => {
    const location = useLocation();
    const navigate = useNavigate();

    const payment_info = location.state as {
        reservationId: string;
        customerId: string;
        amount: number;
    };


    const [error, setError] = useState<string | null>(null);
    const [loading, setLoading] = useState(false);


    const handleSubmit = async () => {

        setLoading(true);
        setError(null);

        const dto = {
            reservationId: payment_info.reservationId,
            customerId: payment_info.customerId,
            amount: payment_info.amount,
            currency: currency,
            paypalOrderId: null,
            approvalPaymentUrl: null,
        };

        try {
            const response = await fetch(`${reservationService_url}reservations/${payment_info.reservationId}/pay`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'X-XSRF-TOKEN': getCookieValue('XSRF-TOKEN') || '',
                },
                credentials: 'include',
                body: JSON.stringify(dto),
            });

            if (!response.ok) {
                const errText = await response.text();
                setError(errText || 'Payment failed. Try again.');
            }

            const data = await response.json();

            if (data.approvalPaymentUrl) {
                const popup = window.open(
                    data.approvalPaymentUrl,
                    'paypalWindow',
                    'width=500,height=700'
                );

                if (!popup) {
                    setError('Unable to open popup. Please allow popups for this site.');
                    return;
                }

                const pollTimer = setInterval(() => {
                    if (popup.closed) {
                        clearInterval(pollTimer);
                        navigate(`/reservations/customers/${payment_info.customerId}`);
                    }
                }, 1000);
            } else {
                setError('Missing approval URL.');
            }

        } catch (err: any) {
            setError(err.message || 'Unexpected error');
            setLoading(false);
        }
    };

    const handleCancel = () => {
        navigate(`/reservations/${payment_info.reservationId}`);
    };

    return (
        <Container className="my-4">
            <Card className="p-4 mb-0 w-50 h-100 mx-auto">
                <Card.Title className="text-center mb-4" style={{ color: 'var(--primary-color)' }}>
                    <h3>Fill in your billing information</h3>
                </Card.Title>


                  <div className="text-center my-3">
                      <h4 className="fw-bold text-primary">
                          <span className="badge py-2 px-4" style={{ fontSize: '1.8rem', color: 'white', backgroundColor: 'var(--primary-color)' }}>
                              {payment_info.amount.toFixed(2)} €
                          </span>
                      </h4>
                  </div>
                <hr style={{ borderColor: 'var(--primary-color)', borderWidth: '2px' }} />

                {error && (
                    <Alert variant="danger" className="text-center fw-bold">
                        {error}
                    </Alert>
                )}

                <Form>

                    <div className="text-center">
                        <Button
                            variant="outline"
                            className="me-2 details-button"
                            onClick={handleCancel}
                            disabled={loading}
                        >
                            Cancel
                        </Button>
                        <Button
                            className="base-button"
                            onClick={handleSubmit}
                            disabled={loading}
                        >
                            {loading ? (
                                <>
                                    <Spinner animation="border" size="sm" /> Processing...
                                </>
                            ) : (
                                'Confirm and Pay'
                            )}
                        </Button>
                    </div>
                </Form>
            </Card>
        </Container>
    );
};

export default PaymentPage;
