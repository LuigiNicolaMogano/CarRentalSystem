import {Container, Navbar, Button, Offcanvas} from 'react-bootstrap';
import {useLocation, useNavigate, matchPath, Route, Routes} from 'react-router-dom';
import { BsCarFront } from "react-icons/bs";
import {useState} from "react";
import Dashboard from "./Dashboard.tsx";
import UserProfile from "../Profile.tsx";
import CarModelCatalog from "../CarModelPages/CarModelCatalog.tsx";
import CarModelDetails from "../CarModelPages/CarModelDetails.tsx";
import AddCarModelPage from "../CarModelPages/AddCarModelPage.tsx";
import EditCarModelPage from "../CarModelPages/EditCarModelPage.tsx";
import VehicleCatalog from "../VehiclePages/VehicleCatalog.tsx";
import VehicleDetails from "../VehiclePages/VehicleDetails.tsx";
import VehicleMaintenancesPage from "../VehiclePages/Maintenances/VehicleMaintenancesPage.tsx";
import VehicleNotesPage from "../VehiclePages/Notes/VehicleNotesPage.tsx";
import AddVehiclePage from "../VehiclePages/AddVehiclePage.tsx";
import EditVehiclePage from "../VehiclePages/EditVehiclePage.tsx";
import AddVehicleNotesPage from "../VehiclePages/Notes/AddVehicleNotesPage.tsx";
import AddVehicleMaintenancePage from "../VehiclePages/Maintenances/AddVehicleMaintenancePage.tsx";
import EditVehicleMaintenancePage from "../VehiclePages/Maintenances/EditVehicleMaintenancePage.tsx";
import ReservationListPage from "../ReservationPages/ReservationListPage.tsx";
import ReservationsList from "../CustomerPages/ReservationsList.tsx";
import ReservationDetails from "../CustomerPages/ReservationDetails.tsx";
import ReservationVehicleDetails from "../CustomerPages/ReservationVehicleDetails.tsx";
import EditReservation from "../CustomerPages/EditReservation.tsx";
import PaymentPage from "../CustomerPages/PaymentPage.tsx";
import SidebarMenu from "../../components/SideBarComponent.tsx";
import {FaBars} from "react-icons/fa";
import Unauthorized from "./Unauthorized.tsx";
import {ProtectedRoute} from "../ProtectedRoutes.tsx";
import {useUser} from "../../contexts/AuthProvider.tsx";
import LoginPage from "./LoginPage.tsx";
import Tracking from "../Tracking/TrackingCars.tsx";
import {NotificationBell} from "../../components/NotificationBell.tsx";
import {AnalyticsDashboard} from "../ManagerPages/AnalyticsDashboard.tsx";
import AccessLogs from "../ManagerPages/AccessLogs.tsx";
import SecurityDashboard from "../ManagerPages/SecurityDashboard.tsx";
import ModelVehicleCatalog from "../VehiclePages/ModelVehicleCatalog.tsx";




export function MainLayout() {
    const me = useUser();
    const isLoggedIn = Boolean(me?.name);

    const location = useLocation();
    const navigate = useNavigate();
    const [showSidebar, setShowSidebar] = useState(false);




    const isDashboard = location.pathname === '/' || location.pathname === '/home';

    const staticRoutes = [
        { pattern: '/carModels/add', to: '/carModels' },
        { pattern: '/carModels/:id/edit', to: ({ id }: any) => `/carModels/${id}` },
        { pattern: '/carModels/:id', to: () => '/carModels' },

        { pattern: '/vehicles/add', to: '/models' },

        { pattern: '/models/:id/vehicles', to: () => `/models` },
        { pattern: '/models/:id/vehicles/add', to: ({ id }: any) => `/models/${id}/vehicles` },
        { pattern: '/models/:modelId/vehicles/:id/edit', to: ({ modelId, id }: any) => `models/${modelId}/vehicles/${id}` },
        { pattern: '/models/:modelId/vehicles/:id', to: ({ modelId }: any) => `/models/${modelId}/vehicles` },
        { pattern: '/models/:modelId/vehicles/:id/maintenances', to: ({ modelId, id }: any) => `/models/${modelId}/vehicles/${id}` },
        { pattern: '/models/:modelId/vehicles/:id/maintenances/add', to: ({ modelId, id }: any) => `/models/${modelId}/vehicles/${id}/maintenances` },
        { pattern: '/models/:modelId/vehicles/:id/maintenances/:maintenanceId/edit', to: ({ modelId, id, maintenanceId }: any) => `/models/${modelId}/vehicles/${id}/maintenances/${maintenanceId}` },
        { pattern: '/models/:modelId/vehicles/:id/notes', to: ({ modelId, id }: any) => `/models/${modelId}/vehicles/${id}` },
        { pattern: '/models/:modelId/vehicles/:id/notes/add', to: ({ modelId, id }: any) => `/models/${modelId}/vehicles/${id}/notes` },

        { pattern: '/reservations', to: '/home' },
        { pattern: '/reservations/vehicles/:vehicleId', to: () => me!!.role === 'CUSTOMER' ? '/home' : '/vehicles' },
        { pattern: '/profile', to: () => '/home' },
    ];

    const dynamicRoutes = [
        {
            pattern: '/reservations/:reservationId',
            resolveTo: () => `/reservations/customers/${localStorage.getItem("customerId")}`
        },
        {
            pattern: '/reservations/:reservationId/edit',
            resolveTo: () => `/reservations/customers/${localStorage.getItem("customerId")}`
        },
        {
            pattern: '/reservations/customers/:customerId',
            resolveTo: () => '/home'
        },
        {
            pattern: '/payment',
            resolveTo: () => `/reservations/customers/${localStorage.getItem("customerId")}`
        },
        {
            pattern: '/payment/success',
            resolveTo: () => `/reservations/customers/${localStorage.getItem("customerId")}`
        },
        {
            pattern: '/payment/cancel',
            resolveTo: () => `/reservations/customers/${localStorage.getItem("customerId")}`
        }
    ];

    const handleBack = () => {
        const currentPath = location.pathname;

        // Try dynamic pattern match first
        for (const route of dynamicRoutes) {
            if (matchPath({ path: route.pattern, end: true }, currentPath)) {
                navigate(route.resolveTo());
                return;
            }
        }

        // Try static pattern-based fallback
        for (const route of staticRoutes) {
            const match = matchPath({ path: route.pattern, end: true }, currentPath);
            if (match) {
                const target = typeof route.to === 'function' ? route.to(match.params) : route.to;
                navigate(target);
                return;
            }
        }

        // Fallback to home
        navigate('/home');
    };



    const handleCloseSidebar = () => setShowSidebar(false);
    const toggleSidebar = () => setShowSidebar(prevState => !prevState);




    return (
        <>
            <Navbar fixed="top" expand="lg" className="header-container shadow-sm px-3">
                <Container fluid className="d-flex justify-content-between">
                    <Navbar.Brand className="fw-bold">
                        <BsCarFront size={27} style={{ marginBottom: '3px', marginRight: '15px' }} />
                        <span>Car Rental</span>
                    </Navbar.Brand>
                </Container>


                <div className="d-flex align-items-center">
                    {isLoggedIn && (
                        <>
                            {/* Notification */}
                            {me!!.role === "CUSTOMER" && <NotificationBell userId={me?.userId ?? 0} className="me-3" />}

                            <Button variant="outline-light" onClick={toggleSidebar} className="aria-label" style={{ border: "none" }}>
                                <FaBars size={20} />
                            </Button>
                            <Offcanvas show={showSidebar} onHide={handleCloseSidebar} placement="end" className="custom-sidebar">
                                <Offcanvas.Body>
                                    <SidebarMenu closeSidebar={handleCloseSidebar} />
                                </Offcanvas.Body>
                            </Offcanvas>
                        </>
                    )}
                </div>
            </Navbar>


            <main className="content-container mt-5 pt-4 px-4">
                {!isDashboard && (
                    <div className="mb-3">
                        <span
                            onClick={handleBack}
                            className="cursor-pointer fw-semibold back-link"
                            style={{ color: "var(--primary-color)" }}
                        >
                            ← Back
                        </span>
                    </div>
                )}



                <Routes>
                    {!me?.name && <Route path="/" element={<LoginPage />} />}
                    <Route path="home" element={<Dashboard />} />
                    <Route path="profile" element={<UserProfile userId={me?.userId ?? 0} />} />
                    <Route path="unauthorized" element={<Unauthorized />} />

                    <Route path="carModels" element={<ProtectedRoute allowedRoles={["STAFF", "FLEET_MANAGER"]}><CarModelCatalog /></ProtectedRoute>} />
                    <Route path="carModels/:id" element={<ProtectedRoute allowedRoles={["STAFF", "FLEET_MANAGER"]}><CarModelDetails /></ProtectedRoute>} />
                    <Route path="carModels/add" element={<ProtectedRoute allowedRoles={["FLEET_MANAGER"]}><AddCarModelPage /></ProtectedRoute>} />
                    <Route path="carModels/:id/edit" element={<ProtectedRoute allowedRoles={["FLEET_MANAGER"]}><EditCarModelPage /></ProtectedRoute>} />

                    <Route path="models" element={<ProtectedRoute allowedRoles={["STAFF", "FLEET_MANAGER"]}><ModelVehicleCatalog /></ProtectedRoute>} />
                    <Route path="models/:id/vehicles" element={<ProtectedRoute allowedRoles={["STAFF", "FLEET_MANAGER"]}><VehicleCatalog /></ProtectedRoute>} />
                    <Route path="models/:modelId/vehicles/:id" element={<ProtectedRoute allowedRoles={["STAFF", "FLEET_MANAGER"]}><VehicleDetails /></ProtectedRoute>} />
                    <Route path="models/:modelId/vehicles/:id/maintenances" element={<ProtectedRoute allowedRoles={["STAFF", "FLEET_MANAGER"]}><VehicleMaintenancesPage /></ProtectedRoute>} />
                    <Route path="models/:modelId/vehicles/:id/notes" element={<ProtectedRoute allowedRoles={["STAFF", "FLEET_MANAGER"]}><VehicleNotesPage /></ProtectedRoute>} />
                    <Route path="vehicles/add" element={<ProtectedRoute allowedRoles={["FLEET_MANAGER"]}><AddVehiclePage /></ProtectedRoute>} />
                    <Route path="models/:id/vehicles/add" element={<ProtectedRoute allowedRoles={["FLEET_MANAGER"]}><AddVehiclePage /></ProtectedRoute>} />
                    <Route path="models/:modelId/vehicles/:id/edit" element={<ProtectedRoute allowedRoles={["FLEET_MANAGER"]}><EditVehiclePage /></ProtectedRoute>} />

                    <Route path="models/:modelId/vehicles/:id/notes/add" element={<ProtectedRoute allowedRoles={["FLEET_MANAGER"]}><AddVehicleNotesPage /></ProtectedRoute>} />
                    <Route path="models/:modelId/vehicles/:id/maintenances/add" element={<ProtectedRoute allowedRoles={["FLEET_MANAGER"]}><AddVehicleMaintenancePage /></ProtectedRoute>} />
                    <Route path="models/:modelId/vehicles/:id/maintenances/:maintenanceId/edit" element={<ProtectedRoute allowedRoles={["FLEET_MANAGER"]}><EditVehicleMaintenancePage /></ProtectedRoute>} />

                    <Route path="reservations" element={<ProtectedRoute allowedRoles={["STAFF"]}><ReservationListPage /></ProtectedRoute>} />

                    <Route path="reservations/customers/:customerId" element={<ProtectedRoute allowedRoles={["CUSTOMER"]}><ReservationsList /></ProtectedRoute>} />
                    <Route path="reservations/:reservationId" element={<ProtectedRoute allowedRoles={["CUSTOMER"]}><ReservationDetails /></ProtectedRoute>} />
                    <Route path="reservations/vehicles/:vehicleId" element={<ProtectedRoute allowedRoles={["CUSTOMER"]}><ReservationVehicleDetails /></ProtectedRoute>} />
                    <Route path="reservations/:reservationId/edit" element={<ProtectedRoute allowedRoles={["CUSTOMER"]}><EditReservation reservationId=":reservationId" /></ProtectedRoute>} />
                    <Route path="payment" element={<ProtectedRoute allowedRoles={["CUSTOMER"]}><PaymentPage /></ProtectedRoute>} />


                    <Route path="/tracking" element={<ProtectedRoute allowedRoles={["STAFF", "MANAGER"]}><Tracking /></ProtectedRoute>} />

                    <Route path="/analytics" element={<ProtectedRoute allowedRoles={["MANAGER"]}><AnalyticsDashboard /></ProtectedRoute>} />
                    <Route path="/logs" element={<ProtectedRoute allowedRoles={["MANAGER"]}><AccessLogs /></ProtectedRoute>} />
                    <Route path="/security" element={<ProtectedRoute allowedRoles={["MANAGER"]}><SecurityDashboard /></ProtectedRoute>} />

                </Routes>



            </main>
        </>
    );
}

export default MainLayout;
