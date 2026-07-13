import {Button, Nav} from 'react-bootstrap';
import {FaCar, FaClipboardList, FaHome, FaUser, FaCarSide,FaMapMarkerAlt} from 'react-icons/fa';
import { GiPositionMarker } from "react-icons/gi";
import { LuLogs } from "react-icons/lu";
import { IoAnalyticsOutline } from "react-icons/io5";
import { Link } from 'react-router-dom';
import {useUser} from "../contexts/AuthProvider.tsx";
import { useState } from 'react';
import { Toast, ToastContainer } from "react-bootstrap";


const SidebarMenu = ({closeSidebar }: {closeSidebar: () => void }) => {
    const me = useUser();
    const [logoutError, setLogoutError] = useState(false);
    return (
        <>
            <div className="sidebar-header d-flex justify-content-between align-items-center mb-3">
                <h3 className="mb-0">
                    <strong>Car rental</strong>
                </h3>
                <Button
                    variant="outline-light"
                    className="base-button rounded-pill"
                    style={{ border: "none" }}
                    onClick={async () => {
                        try {
                            await logout(); // POST /logout + redirect finale
                        } catch (e) {
                            // fallback: resta nella UI e mostra errore/redirect
                            setLogoutError(true);
                            //window.location.href = `${window.location.origin}/ui/home`;

                        }
                    }}
                >
                    Logout
                </Button>
            </div>
            <hr/>
        <Nav className="flex-column">
            {me!!.role === 'CUSTOMER' && (
                <>

                    <Nav.Item>
                        <Link
                            to="/home"
                            className="sidebar-link d-flex align-items-center"
                            onClick={closeSidebar}
                        >
                            <FaHome className="me-2" /> <span>Home</span>
                        </Link>
                    </Nav.Item>
                    <hr/>
                    <Nav.Item>
                        <Link
                            to="/profile"
                            className="sidebar-link d-flex align-items-center"
                            onClick={() => { closeSidebar(); }}
                        >
                            <FaUser className="me-2" /> <span>Profile</span>
                        </Link>
                    </Nav.Item>
                    <hr/>
                    <Nav.Item>
                        <Link
                            to={`/reservations/customers/${me?.userId}`}
                            className="sidebar-link d-flex align-items-center"
                            onClick={closeSidebar}
                        >
                            <FaClipboardList className="me-2" /> <span>My Reservations</span>
                        </Link>
                    </Nav.Item>
                    <hr/>
                </>
            )}


            {me!!.role === 'FLEET_MANAGER' && (
                <>
                    <Nav.Item>
                        <Link
                            to="/home"
                            className="sidebar-link d-flex align-items-center"
                            onClick={closeSidebar}
                        >
                            <FaHome className="me-2" /> <span>Home</span>
                        </Link>
                    </Nav.Item>
                    <hr/>
                    <Nav.Item>
                        <Link
                            to="/profile"
                            className="sidebar-link d-flex align-items-center"
                            onClick={() => { closeSidebar(); }}
                        >
                            <FaUser className="me-2" /> Profile
                        </Link>
                    </Nav.Item>
                    <hr/>
                    <Nav.Item>
                        <Link
                            to="/carModels"
                            className="sidebar-link  d-flex align-items-center"
                            onClick={() => { closeSidebar(); }}
                        >
                            <FaCar className="me-2" /> <span>Manage Car models</span>
                        </Link>
                    </Nav.Item>
                    <hr/>
                    <Nav.Item>
                        <Link
                            to="/models"
                            className="sidebar-link  d-flex align-items-center"
                            onClick={() => { closeSidebar(); }}
                        >
                            <FaCarSide className="me-2" /> <span>Manage Vehicles</span>
                        </Link>
                    </Nav.Item>
                    <hr/>
                </>
            )}

            {me!!.role === 'STAFF' && (
                <>
                    <Nav.Item>
                        <Link
                            to="/home"
                            className="sidebar-link d-flex align-items-center"
                            onClick={() => { closeSidebar(); }}
                        >
                            <FaHome className="me-2" /> <span>Home</span>
                        </Link>
                    </Nav.Item>
                    <hr/>
                    <Nav.Item>
                        <Link
                            to="/profile"
                            className="sidebar-link d-flex align-items-center"
                            onClick={() => { closeSidebar(); }}
                        >
                            <FaUser className="me-2" /> Profile
                        </Link>
                    </Nav.Item>
                    <hr/>
                    <Nav.Item>
                        <Link
                            to="/carModels"
                            className="sidebar-link  d-flex align-items-center"
                            onClick={() => { closeSidebar(); }}
                        >
                            <FaCar className="me-2" /> <span>View Car models</span>
                        </Link>
                    </Nav.Item>
                    <hr/>
                    <Nav.Item>
                        <Link
                            to="/vehicles"
                            className="sidebar-link  d-flex align-items-center"
                            onClick={() => { closeSidebar(); }}
                        >
                            <FaCarSide className="me-2" /> <span>View Vehicles</span>
                        </Link>
                    </Nav.Item>
                    <hr/>
                    <Nav.Item>
                        <Link
                            to="/reservations"
                            className="sidebar-link  d-flex align-items-center"
                            onClick={() => { closeSidebar(); }}
                        >
                            <FaClipboardList className="me-2" /> <span>Manage Reservations</span>
                        </Link>
                    </Nav.Item>
                    <hr/>
                    <Nav.Item>
                        <Link
                            to="/tracking"
                            className="sidebar-link  d-flex align-items-center"
                            onClick={() => { closeSidebar(); }}
                        >
                            <GiPositionMarker className="me-2" /> <span>Tracking cars</span>
                        </Link>
                    </Nav.Item>
                    <hr/>
                </>
            )}

            {me!!.role === 'MANAGER' && (
                <>
                    <Nav.Item>
                        <Link
                            to="/home"
                            className="sidebar-link d-flex align-items-center"
                            onClick={() => { closeSidebar(); }}
                        >
                            <FaHome className="me-2" /> <span>Home</span>
                        </Link>
                    </Nav.Item>
                    <hr/>
                    <Nav.Item>
                        <Link
                            to="/analytics"
                            className="sidebar-link d-flex align-items-center"
                            onClick={() => { closeSidebar(); }}
                        >
                            <IoAnalyticsOutline className="me-2" /> <span>Analytics</span>
                        </Link>
                    </Nav.Item>
                    <hr/>
                    <Nav.Item>
                        <Link
                            to="/tracking"
                            className="sidebar-link d-flex align-items-center"
                            onClick={() => { closeSidebar(); }}
                        >
                            <FaMapMarkerAlt className="me-2" /> <span>Tracking cars</span>
                        </Link>
                    </Nav.Item>
                    <hr/>
                    <Nav.Item>
                        <Link
                            to="/logs"
                            className="sidebar-link d-flex align-items-center"
                            onClick={() => { closeSidebar(); }}
                        >
                            <LuLogs className="me-2" /> <span>Access Logs</span>
                        </Link>
                    </Nav.Item>
                    <hr/>
                </>
            )}
        </Nav>
    <ToastContainer position="top-end" className="p-3">
        <Toast
            bg="danger"
            show={logoutError}
            onClose={() => setLogoutError(false)}
            delay={4000}
            autohide
        >
            <Toast.Header closeButton>
                <strong className="me-auto">Logout error</strong>
            </Toast.Header>
            <Toast.Body className="text-white">
                Unable to log out correctly. Please try again.
            </Toast.Body>
        </Toast>
    </ToastContainer>
        </>
    );
};
/*function getCookie(name: string) {
    return document.cookie
        .split("; ")
        .find(row => row.startsWith(name + "="))
        ?.split("=")[1];
}*/

export async function logout() {
    // Metodo più sicuro: redirect GET per evitare CSRF issues
    window.location.href = "/logout";
}

export default SidebarMenu;
