import React, { useState } from 'react';
import { Row, Col} from 'react-bootstrap';
import { FaTachometerAlt, FaCogs, FaTools, FaUserFriends, FaSuitcase, FaGasPump, FaDollarSign } from 'react-icons/fa';
import {CarModel, Vehicle} from "../../types.tsx";
import {carImage_default_url, currency} from "../../GlobalVariables.ts";


interface VehicleDetailsComponentProps {
    model: CarModel;
    vehicle: Vehicle;
}

const Feature = ({ icon, label, value }: { icon: React.ReactNode; label: string; value: string | number }) => (
    <Col className="mb-3">
        <div
            className="bg-light rounded-circle d-flex justify-content-center align-items-center mx-auto mb-2"
            style={{ width: 70, height: 70, color: 'var(--secondary-color)' }}
        >
            {icon}
        </div>
        <small className="text-muted">{label}</small>
        <p className="fw-semibold mb-0">{value}</p>
    </Col>
);

const MainInfoSection = ({ model, vehicle }: { model: any; vehicle: any }) => (
    <Row className="text-center justify-content-center flex-wrap gap-3 mb-4">
        <Feature icon={<FaTachometerAlt size={27}/>} label="Kilometers" value={`${vehicle.kilometersTravelled} km`} />
        <Feature icon={<FaCogs size={27}/>} label="Transmission" value={model.transmissionType} />
        <Feature icon={<FaTools size={27}/>} label="Engine" value={model.engineType} />
        <Feature icon={<FaUserFriends size={27}/>} label="Seats" value={`${model.seatingCapacity} Adults`} />
        <Feature icon={<FaSuitcase size={27}/>} label="Luggage" value={`${model.luggageCapacity} Bags`} />
        <Feature icon={<FaGasPump size={27}/>} label="Fuel" value={`${vehicle.remainingFuel}L / ${vehicle.totalFuel}L`} />
        <Feature icon={<FaDollarSign size={27}/>} label="Price/Day" value={`${currency == 'EUR' ? '€' : '$'} ${model.dailyPrice}`} />
    </Row>
);

const AdditionalInfoSection = ({ model }: { model: any }) => {
    const [activeTab, setActiveTab] = useState<'description' | 'features' | 'reviews'>('description');

    const renderContent = () => {
        switch (activeTab) {
            case 'description':
                return (
                    <Row className="justify-content-center mb-4">
                        <Col md={8}>
                            <p className="text-muted my-4">
                                {model.description ||
                                    "Designed for modern families and adventurous drivers alike, this versatile SUV combines comfort, performance, and cutting-edge technology. With its spacious interior, advanced safety features, and seamless infotainment system, every journey feels smooth and connected. Whether you're navigating city streets or exploring new landscapes, this model delivers reliability, style, and a driving experience you’ll love."}
                            </p>
                            <div className="d-flex justify-content-center align-items-center">
                                <i className="bi bi-calendar-event me-2" style={{ color: 'var(--secondary-color)' }}></i>
                                <strong className="me-1">Model Year:</strong> {model.modelYear}

                                <i className="bi bi-ev-station me-2 mx-5" style={{ color: 'var(--secondary-color)' }}></i>
                                <strong className="me-1">Drivetrain:</strong> {model.drivetrain}

                                <i className="bi bi-car-front-fill me-2 mx-5" style={{ color: 'var(--secondary-color)' }}></i>
                                <strong className="me-1">Segment:</strong> {model.segment}

                                <i className="bi bi-door-open me-2 mx-5" style={{ color: 'var(--secondary-color)' }}></i>
                                <strong className="me-1">Door number:</strong> {model.doorNumber}
                            </div>
                        </Col>
                    </Row>
                );
            case 'features':
                return (
                    <Row className="justify-content-center text-center my-3" style={{ rowGap: '0.5rem', columnGap: '1rem' }}>
                        {/* Air Conditioning */}
                        <Col xs="auto">
                            <div className="d-flex align-items-center">
                                <i
                                    className={`bi ${model.airConditioning ? 'bi-check text-success' : 'bi-x text-danger'} me-2 fs-5`}
                                ></i>
                                <span className="text-muted medium">Air Conditioning</span>
                            </div>
                        </Col>

                        {/* More Features */}
                        {[...model.infotainmentOptions.split(','), ...model.safetyFeatures.split(',')].map(
                            (feature: string, index: number) => (
                                <Col key={index} xs="auto">
                                    <div className="d-flex align-items-center">
                                        <i className="bi bi-check me-2 text-success fs-5"></i>
                                        <span className="text-muted medium">{feature.trim()}</span>
                                    </div>
                                </Col>
                            )
                        )}
                    </Row>
                );
            case 'reviews':
                return (
                    <div className="text-muted my-4">
                        <p>No reviews yet.</p>
                    </div>
                );
            default:
                return null;
        }
    };

    return (
        <div className="my-5 text-center">
            {/* Tab Navigation */}
            <div className="d-flex justify-content-center mb-3 gap-4">
                {['description', 'features', 'reviews'].map((tab) => (
                    <button
                        key={tab}
                        className={`btn btn-link text-decoration-none fw-semibold`}
                        style={{
                            borderRadius: 0,
                            color: activeTab === tab ? 'var(--secondary-color)' : 'grey',
                            fontWeight: activeTab === tab ? 'bold' : 'normal'
                        }}
                        onClick={() => setActiveTab(tab as any)}
                    >
                        {tab.charAt(0).toUpperCase() + tab.slice(1)}
                    </button>
                ))}
            </div>
            <hr className="my-1" style={{ borderTop: '2px solid #ddd', width: '80%', margin: '0 auto' }} />
            {/* Tab Content */}
            {renderContent()}
        </div>
    );
};

const VehicleDetailsComponent: React.FC<VehicleDetailsComponentProps> = ({ model, vehicle }) => (
    <div className="container my-4">
        {/* Vehicle Image and Model Details */}
        <div className="text-center mb-4 d-flex flex-column align-items-center">
            <img
                src={model?.image ? `${carImage_default_url}/${model.image}` : `${carImage_default_url}/car-7.jpg`}
                alt={`${model.brand} ${model.model}`}
                className="img-fluid rounded shadow-sm"
                style={{ maxHeight: '500px', objectFit: 'cover', width: '100%' }}
            />
            <p className="text-uppercase text-muted mt-4 mb-0">{model.brand}</p>
            <h2 className="fw-bold">{model.model}</h2>
        </div>

        {/* Main Info Section */}
        <MainInfoSection model={model} vehicle={vehicle} />

        {/* Additional Info Section */}
        <AdditionalInfoSection model={model} />
    </div>
);

export default VehicleDetailsComponent;
