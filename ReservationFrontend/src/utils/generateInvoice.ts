import { jsPDF } from 'jspdf';
import { format } from 'date-fns';
import { Reservation } from '../types.tsx';
import {currency} from "../GlobalVariables.ts";

export const generateInvoice = (
    reservation: Reservation,
    totalPrice: number,
) => {
    const doc = new jsPDF();

    // Header
    doc.setFontSize(22);
    doc.text('Car Rental Invoice', 20, 20);

    doc.setFontSize(10);
    doc.text(`Invoice Date: ${format(new Date(), 'dd/MM/yyyy')}`, 20, 25);

    // Reservation Details
    doc.setFontSize(14);
    doc.text('Reservation Details', 20, 35);
    doc.setDrawColor(200);
    doc.line(20, 37, 190, 37);

    doc.setFontSize(11);
    let y = 45;
    doc.text(`Start Date: ${format(new Date(reservation.startDate), 'dd/MM/yyyy HH:mm')}`, 20, y);
    y+= 6;
    doc.text(`End Date: ${format(new Date(reservation.endDate), 'dd/MM/yyyy HH:mm')}`, 20, y);

    // Vehicle Info
    y += 12;
    doc.setFontSize(14);
    doc.text('Vehicle Information', 20, y);
    doc.line(20, y + 2, 190, y + 2);

    y += 8;
    doc.setFontSize(11);

    const vehicle = reservation.vehicle;
    if (vehicle) {
        const model = vehicle.model;
        doc.text(`Brand: ${model.brand}`, 20, y); y += 6;
        doc.text(`Model: ${model.model}`, 20, y); y += 6;
        doc.text(`Year: ${model.modelYear}`, 20, y); y += 6;
        doc.text(`Category: ${model.category}`, 20, y); y += 6;
        doc.text(`Doors: ${model.doorNumber} | Seats: ${model.seatingCapacity} | Luggage: ${model.luggageCapacity}`, 20, y); y += 6;
        doc.text(`Engine: ${model.engineType} | Transmission: ${model.transmissionType}`, 20, y); y += 6;
        doc.text(`Drivetrain: ${model.drivetrain} | Displacement: ${model.motorDisplacement}cc`, 20, y); y += 6;
        doc.text(`Air Conditioning: ${model.airConditioning ? 'Yes' : 'No'}`, 20, y); y += 6;

       const infotainment = Array.isArray(model.infotainmentOptions) && model.infotainmentOptions.length > 0
           ? model.infotainmentOptions.join(', ')
           : 'None';
       doc.text(`Infotainment: ${infotainment}`, 20, y);
       y += 6;

       const safety = Array.isArray(model.safetyFeatures) && model.safetyFeatures.length > 0
           ? model.safetyFeatures.join(', ')
           : 'Standard';
       doc.text(`Safety Features: ${safety}`, 20, y);
       y += 6;

        doc.text(`License Plate: ${vehicle.licensePlate}`, 20, y); y += 6;
        doc.text(`VIN: ${vehicle.vin}`, 20, y); y += 6;
        doc.text(`Kilometers: ${vehicle.kilometersTravelled} km`, 20, y); y += 6;
        doc.text(`Fuel: ${vehicle.remainingFuel}/${vehicle.totalFuel} L`, 20, y);
    } else {
        doc.text('No vehicle information available.', 20, y);
        y += 6;
    }

    // Total Price
    y += 12;
    doc.setFontSize(14);
    doc.text('Total Amount', 20, y);
    doc.line(20, y + 2, 190, y + 2);

    y += 10;
    doc.setFontSize(12);
    doc.setTextColor(0, 100, 0);
    doc.text(`Total Paid: ${currency == 'EUR' ? '€' : '$'}${totalPrice.toFixed(2)}`, 20, y);
    doc.setTextColor(0, 0, 0);

    // Footer
    doc.setFontSize(10);
    doc.setTextColor(150);
    doc.text('Thank you for choosing our car rental service!', 20, y + 40);

    doc.save(`invoice_${reservation.id}.pdf`);
};
