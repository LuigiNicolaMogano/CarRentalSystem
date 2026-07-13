// Vehicle interface
export interface Vehicle {
    id: number;
    licensePlate: string;
    vin: string;
    kilometersTravelled: number;
    remainingFuel: number;
    totalFuel: number;
    model: CarModel;
}

// Car Model interface
export interface CarModel {
    id: number;
    brand: string;
    model: string;
    modelYear: number;
    segment: string;
    doorNumber: number;
    seatingCapacity: number;
    luggageCapacity: number;
    category: string;
    engineType: string;
    transmissionType: string;
    drivetrain: string;
    motorDisplacement: number;
    airConditioning: boolean;
    infotainmentOptions: string[];
    safetyFeatures: string[];
    dailyPrice: number;
    description: string;
    image: string;
    vehiclesCount: number;
}

// Maintenance interface
export interface Maintenance {
    id: number;
    status: 'SCHEDULED' | 'IN_PROGRESS' | 'COMPLETED';
    startDate: string;
    endDate: string;
    description: string;
    vehicleId: number;
}


// Note interface
export interface Note {
    id: number;
    content: string;
    author: string;
    date: string;
    vehicleId: number;
}


// Reservation interface
export interface Reservation {
    id: number;
    customerId: number;
    vehicle: Vehicle;
    startDate: string;
    endDate: string;
    paid: boolean;
    status: 'CREATED' |  'DELIVERABLE' | 'PICKED_UP' | 'RETURNED' | 'CANCELLED';
    createdAt: string;
    updatedAt?: string;
}


export interface PaymentOrderResponseDTO {
    id: number;
    status: 'CREATED' | 'PENDING' | 'PAID' | 'COMPLETED' | 'CANCELLED' ;
    paypalOrderId?: string;
    reservationId: number;
    customerId: number;
    amount: number;
    currency: string;
    approvalPaymentUrl?: string;
    createdAt?: string;
    updatedAt?: string;
}


export interface User {
    id: number;
    firstName?: string;
    lastName?: string;
    email?: string;
    phone?: string;
    birthDate?: string;
}

export interface Customer extends User {
    id: number;
    firstName: string;
    lastName: string;
    email: string;
    phone: string;
    birthDate: string;
    preferences?: string;
    eligibility?: boolean;
    avgReliabilityScore: number;
}

export interface Staff extends User {
    id: number;
    firstName: string;
    lastName: string;
    email: string;
    phone: string;
    birthDate: string;
    position?: string;
    hiredDate?: string;
}

export interface FleetManager extends User {
    id: number;
    firstName: string;
    lastName: string;
    email: string;
    phone: string;
    birthDate: string;
    position?: string;
    hiredDate?: string;
}

export type FullUser = Customer | Staff | FleetManager;

export interface NotificationDTO {
    id: number;
    userId: number;
    message: string;
    timestamp: string;
    read?: boolean;
}




