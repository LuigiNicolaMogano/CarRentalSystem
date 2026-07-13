import { useEffect, useState } from "react";
import { Bar, Line } from "react-chartjs-2";
import {
    Chart as ChartJS,
    CategoryScale,
    LinearScale,
    BarElement,
    Title,
    Tooltip,
    Legend,
    PointElement,
    LineElement,
    Filler   // <-- import Filler
} from "chart.js";
import {analyticsService_url} from "../../GlobalVariables.ts";

ChartJS.register(
    CategoryScale,
    LinearScale,
    BarElement,
    LineElement,
    PointElement,
    Title,
    Tooltip,
    Legend,
    Filler   // <-- register Filler
);




interface FleetDTO {
    modelName: string;
    utilizationPercentage: number;
    avgKmPerRentalDay: number;
    totalActiveRentalDays: number;
}

interface RevenueDTO {
    modelName: string;
    totalRevenue: number;
    avgRevenuePerRental: number;
    rentalCount: number;
    revenuePercentage: number;
}

interface MaintenanceDTO {
    modelName: string;
    maintenanceCount: number;
    avgMaintenanceInterval: number;
    lastMaintenanceDate: string | null;
}

interface SeasonalDTO {
    quarter: string;
    totalRevenue: number;
    growthPercentage: number;
    topPerformingModel: string | null;
}

export const AnalyticsDashboard = () => {
    const [fleet, setFleet] = useState<FleetDTO[]>([]);
    const [revenue, setRevenue] = useState<RevenueDTO[]>([]);
    const [maintenance, setMaintenance] = useState<MaintenanceDTO[]>([]);
    const [seasonal, setSeasonal] = useState<SeasonalDTO[]>([]);

    useEffect(() => {
        fetch(`${analyticsService_url}analytics/fleet/utilization-by-model`).then(res => res.json()).then(setFleet);
        fetch(`${analyticsService_url}analytics/revenue/by-vehicle-model`).then(res => res.json()).then(setRevenue);
        fetch(`${analyticsService_url}analytics/fleet/maintenance-ranking`).then(res => res.json()).then(setMaintenance);
        fetch(`${analyticsService_url}analytics/revenue/seasonal-trends?year=2025`).then(res => res.json()).then(setSeasonal);
    }, []);

    // Chart data
    const fleetData = {
        labels: fleet.map(f => f.modelName),
        datasets: [{
            label: 'Utilization %',
            data: fleet.map(f => f.utilizationPercentage),
            backgroundColor: 'rgba(54, 162, 235, 0.6)',
        }]
    };

    const revenueData = {
        labels: revenue.map(r => r.modelName),
        datasets: [{
            label: 'Total Revenue',
            data: revenue.map(r => r.totalRevenue),
            backgroundColor: 'rgba(255, 99, 132, 0.6)',
        }]
    };

    const seasonalData = {
        labels: seasonal.map(s => s.quarter),
        datasets: [
            {
                label: 'Total Revenue',
                data: seasonal.map(s => s.totalRevenue),
                borderColor: 'rgba(75,192,192,1)',
                backgroundColor: 'rgba(75,192,192,0.2)',
                tension: 0.3,
                fill: true,
                type: 'line' as const
            }
        ]
    };

    return (
        <div style={{ padding: "2rem" }}>
            <h1>Analytics Dashboard</h1>

            <section>
                <h2>Fleet Utilization</h2>
                <Bar data={fleetData} />
            </section>

            <section>
                <h2>Revenue by Vehicle Model</h2>
                <Bar data={revenueData} />
            </section>

            <section>
                <h2>Maintenance Ranking</h2>
                <ul>
                    {maintenance.map(m => (
                        <li key={m.modelName}>
                            {m.modelName}: {m.maintenanceCount} maintenances, Avg Interval: {m.avgMaintenanceInterval.toFixed(1)} days
                        </li>
                    ))}
                </ul>
            </section>

            <section>
                <h2>Seasonal Revenue Trends</h2>
                <Line data={seasonalData} />
            </section>
        </div>
    );
};
