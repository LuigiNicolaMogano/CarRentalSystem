import { FaCheckCircle, FaTimesCircle, FaPaypal } from 'react-icons/fa';
import { Container, Card} from 'react-bootstrap';

type PaymentStatusProps = {
    status: 'success' | 'cancel';
};

const PaymentStatus = ({ status }: PaymentStatusProps) => {

    return (
        <Container className="d-flex justify-content-center align-items-center" style={{ minHeight: '70vh' }}>
            <Card className="text-center p-4" style={{ maxWidth: '400px', width: '100%'}}>
                <div className="mb-4">
                    {status === 'success' && <FaCheckCircle size={80} color="#28a745" />}
                    {status === 'cancel' && <FaTimesCircle size={80} color="#dc3545" />}
                </div>

                <h2 style={{ color: status === 'success' ? '#28a745' : '#dc3545' }}>
                    {status === 'success' ? 'Payment succeeded!' : 'Payment canceled!'}
                </h2>

                <p className="mb-4" style={{ fontSize: '1.1rem' }}>
                    {status === 'success'
                        ? 'Thank you for your payment! \nYour reservation has been paid successfully'
                        : 'Your payment has been canceled. If you have any questions, please contact our support'}
                </p>

                <div className="mb-2">
                    <FaPaypal size={40} color="#003087" />
                    <small className="d-block mt-2 text-muted">Powered by PayPal</small>
                </div>
            </Card>
        </Container>
    );
};

export default PaymentStatus;
