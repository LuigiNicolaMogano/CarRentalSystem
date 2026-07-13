import { Routes, Route } from "react-router-dom";
import { AuthProvider} from "./contexts/AuthProvider";
import MainLayout from "./pages/GeneralPages/MainLayout";
import NotFound from "./pages/GeneralPages/NotFound";
import './App.css';
import 'bootstrap/dist/css/bootstrap.min.css';
import PaymentResult from "./pages/CustomerPages/PaymentResult.tsx";


function App() {
    return (
        <AuthProvider>
            <AppRoutes />
        </AuthProvider>
    );
}

function AppRoutes() {
    return (
        <div className="min-vh-100 d-flex flex-column">
            <Routes>
                {/*<Route path="/" element={user?.name ? <Navigate to="/home" replace /> : <LoginPage />} />*/}
                {/* Main app layout */}
                <Route path="/*" element={<MainLayout />} />

                <Route path="payment/success" element={<PaymentResult status="success" />} />
                <Route path="payment/cancel" element={<PaymentResult status="cancel" />} />

                {/* 404 fallback */}
                <Route path="*" element={<NotFound />} />
            </Routes>
        </div>
    );
}

export default App;
