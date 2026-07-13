import { useCallback, useEffect, useMemo, useRef, useState } from "react";
import { MapContainer, TileLayer, Marker, Popup, Polyline, useMap } from "react-leaflet";
import L from "leaflet";
import { gpsService_url } from "../../GlobalVariables";
import { FaCar, FaMapMarkerAlt, FaClock, FaRoute,  FaPlus, FaTimes, FaSync, FaFilter, FaHistory, FaTachometerAlt, FaCalendarAlt } from "react-icons/fa";
import {Spinner, Alert, Badge, Button} from "react-bootstrap";

// ---------- DTO ----------
type GpsDataDto = {
    licensePlate: string;
    timestamp: string; // ISO string
    latitude: number;
    longitude: number;
};

type LastKnown = {
    licensePlate: string;
    lat: number;
    lon: number;
    timestamp: string;
};

type GpsPoint = {
    licensePlate: string;
    lat: number;
    lon: number;
    timestamp: string;
};

type GpsStatsDto = {
    licensePlate: string;
    points: number;
    distanceKm: number;
    from: string | null;
    to: string | null;
};

// ---------- Config ----------
const POLLING_MS = 15000;

// ---------- URL helpers ----------
function joinUrl(base: string, path: string) {
    const b = base.endsWith("/") ? base.slice(0, -1) : base;
    const p = path.startsWith("/") ? path : `/${path}`;
    return `${b}${p}`;
}
function withPrefix(path: string) {
    const p = path.startsWith("/") ? path : `/${path}`;
    return `${p}`;
}

// ---------- HTTP helpers ----------
async function readJsonOrThrow<T>(res: Response, url: string): Promise<T> {
    const contentType = res.headers.get("content-type") ?? "";
    const text = await res.text();

    if (!res.ok) {
        throw new Error(`HTTP ${res.status} ${res.statusText} calling ${url}\n${text.slice(0, 300)}`);
    }
    if (!contentType.includes("application/json")) {
        throw new Error(`Expected JSON but got "${contentType}" from ${url}\n${text.slice(0, 300)}`);
    }
    return JSON.parse(text) as T;
}

async function apiGet<T>(path: string, signal?: AbortSignal): Promise<T> {
    const url = joinUrl(gpsService_url, withPrefix(path));
    const res = await fetch(url, {
        credentials: "include",
        headers: { Accept: "application/json" },
        signal,
    });
    return readJsonOrThrow<T>(res, url);
}

// ---------- API ----------
async function fetchLatestActive(signal?: AbortSignal): Promise<LastKnown[]> {
    const list = await apiGet<GpsDataDto[]>("gps/latest", signal);
    return list.map((p) => ({
        licensePlate: String(p.licensePlate),
        lat: p.latitude,
        lon: p.longitude,
        timestamp: p.timestamp,
    }));
}

async function fetchLatestOne(licensePlate: string, signal?: AbortSignal): Promise<LastKnown | null> {
    try {
        const dto = await apiGet<GpsDataDto>(`gps/${encodeURIComponent(licensePlate)}/latest`, signal);
        return {
            licensePlate: String(dto.licensePlate),
            lat: dto.latitude,
            lon: dto.longitude,
            timestamp: dto.timestamp,
        };
    } catch (e: any) {
        // Se il backend risponde 404, vogliamo solo “null” e non errore in UI
        const msg = String(e?.message ?? "");
        if (msg.includes("HTTP 404")) return null;
        throw e;
    }
}

async function fetchLatestMany(plates: string[], signal?: AbortSignal): Promise<LastKnown[]> {
    const latest = await Promise.all(plates.map((p) => fetchLatestOne(p, signal)));
    return latest.filter(Boolean) as LastKnown[];
}

async function fetchHistoryRange(plate: string, fromIso: string, toIso: string, signal?: AbortSignal): Promise<GpsPoint[]> {
    const list = await apiGet<GpsDataDto[]>(
        `gps/${encodeURIComponent(plate)}/range?from=${encodeURIComponent(fromIso)}&to=${encodeURIComponent(toIso)}`,
        signal
    );
    return list.map((p) => ({
        licensePlate: p.licensePlate,
        lat: p.latitude,
        lon: p.longitude,
        timestamp: p.timestamp,
    }));
}

async function fetchStats(plate: string, fromIso: string, toIso: string, signal?: AbortSignal): Promise<GpsStatsDto> {
    return apiGet<GpsStatsDto>(
        `gps/${encodeURIComponent(plate)}/stats?from=${encodeURIComponent(fromIso)}&to=${encodeURIComponent(toIso)}`,
        signal
    );
}

// ---------- time helpers ----------
function parseTs(ts: string): number {
    const t1 = Date.parse(ts);
    if (!Number.isNaN(t1)) return t1;
    const t2 = Date.parse(ts + "Z");
    if (!Number.isNaN(t2)) return t2;
    return 0;
}

function formatTs(ts: string): string {
    const ms = parseTs(ts);
    if (!ms) return ts;
    return new Date(ms).toLocaleString();
}

function isoNow(): string {
    return new Date().toISOString();
}

function isoMinusMinutes(minutes: number): string {
    const ms = Date.now() - minutes * 60_000;
    return new Date(ms).toISOString();
}

// ---------- Fit map ----------
function FitToData({ positions, poly }: { positions: LastKnown[]; poly: [number, number][] }) {
    const map = useMap();

    useEffect(() => {
        const pts: [number, number][] =
            poly.length > 0 ? poly : positions.map((p) => [p.lat, p.lon] as [number, number]);

        if (pts.length === 0) return;

        if (pts.length === 1) {
            map.setView(pts[0], 14);
        } else {
            const bounds = L.latLngBounds(pts.map(([lat, lon]) => L.latLng(lat, lon)));
            map.fitBounds(bounds, { padding: [20, 20] });
        }
    }, [positions, poly, map]);

    return null;
}

// ---------- UI ----------
type Mode = "ACTIVE_ONLY" | "SELECTED_PLATES";

const RANGE_OPTIONS: Array<{ label: string; minutes: number; icon: string }> = [
    { label: "Last 15 minutes", minutes: 15, icon: "🕐" },
    { label: "Last hour", minutes: 60, icon: "🕑" },
    { label: "Last 3 hours", minutes: 180, icon: "🕒" },
    { label: "Last 24 hours", minutes: 1440, icon: "📅" },
];

// Custom vehicle icon
const createVehicleIcon = (isSelected: boolean = false) => {
    return new L.DivIcon({
        html: `<div style="
            background-color: ${isSelected ? 'var(--secondary-color)' : 'var(--primary-color)'};
            color: white;
            border-radius: 50%;
            width: 32px;
            height: 32px;
            display: flex;
            align-items: center;
            justify-content: center;
            border: 3px solid white;
            box-shadow: 0 2px 8px rgba(0,0,0,0.3);
            font-size: 14px;
        ">
            <i class="bi bi-car-front-fill"></i>
        </div>`,
        className: 'custom-vehicle-marker',
        iconSize: [32, 32],
        iconAnchor: [16, 16],
        popupAnchor: [0, -16]
    });
};

export default function Tracking() {
    // --- Mode ---
    const [mode, setMode] = useState<Mode>("SELECTED_PLATES");

    // --- Plates selection ---
    const [licensePlates, setLicensePlates] = useState<string[]>([]);
    const [newPlate, setNewPlate] = useState("");
    const [plateFilter, _] = useState(""); // filtro UI lista

    // --- Latest positions ---
    const [positions, setPositions] = useState<LastKnown[]>([]);
    const [loadingLatest, setLoadingLatest] = useState(false);

    // --- Selected vehicle history + stats ---
    const [selected, setSelected] = useState<string | null>(null);
    const [history, setHistory] = useState<GpsPoint[]>([]);
    const [stats, setStats] = useState<GpsStatsDto | null>(null);
    const [loadingHistory, setLoadingHistory] = useState(false);

    // --- Range filter (server-side) ---
    const [rangeMinutes, setRangeMinutes] = useState<number>(60); // default 1h

    // --- Error ---
    const [error, setError] = useState<string | null>(null);

    const mapCenter: [number, number] = [45.0703, 7.6869]; // Torino
    const poly = useMemo(() => history.map((p) => [p.lat, p.lon] as [number, number]), [history]);

    const pollAbortRef = useRef<AbortController | null>(null);
    const histAbortRef = useRef<AbortController | null>(null);

    // ---------- Derived: visible list of plates (UI filter) ----------
    const filteredPlates = useMemo(() => {
        const q = plateFilter.trim().toUpperCase();
        if (!q) return licensePlates;
        return licensePlates.filter((p) => p.includes(q));
    }, [licensePlates, plateFilter]);

    // ---------- Add/remove plates ----------
    const addPlate = useCallback(() => {
        const v = newPlate.trim().toUpperCase();
        if (!v) return;
        setLicensePlates((prev) => Array.from(new Set([...prev, v])));
        setNewPlate("");
    }, [newPlate]);

    const removePlate = useCallback(
        (plate: string) => {
            setLicensePlates((prev) => prev.filter((x) => x !== plate));
            if (selected === plate) {
                histAbortRef.current?.abort();
                setSelected(null);
                setHistory([]);
                setStats(null);
            }
        },
        [selected]
    );

    // ---------- Polling Latest ----------
    useEffect(() => {
        let mounted = true;

        async function run() {
            pollAbortRef.current?.abort();
            const ac = new AbortController();
            pollAbortRef.current = ac;

            setLoadingLatest(true);
            try {
                let data: LastKnown[] = [];
                if (mode === "ACTIVE_ONLY") {
                    data = await fetchLatestActive(ac.signal);
                } else {
                    data = await fetchLatestMany(licensePlates, ac.signal);
                }
                if (!mounted) return;
                setPositions(data);
                setError(null);
            } catch (e: any) {
                if (e?.name === "AbortError") return;
                if (!mounted) return;
                setError(e?.message ?? "Errore");
            } finally {
                if (mounted) setLoadingLatest(false);
            }
        }

        run();
        const int = setInterval(run, POLLING_MS);

        return () => {
            mounted = false;
            clearInterval(int);
            pollAbortRef.current?.abort();
        };
    }, [mode, licensePlates]);

    // ---------- Open history (server-side range) + stats ----------
    const openHistory = useCallback(
        async (plate: string) => {
            setSelected(plate);

            histAbortRef.current?.abort();
            const ac = new AbortController();
            histAbortRef.current = ac;

            const toIso = isoNow();
            const fromIso = isoMinusMinutes(rangeMinutes);

            setLoadingHistory(true);
            try {
                const [hist, st] = await Promise.all([
                    fetchHistoryRange(plate, fromIso, toIso, ac.signal),
                    fetchStats(plate, fromIso, toIso, ac.signal),
                ]);

                // In caso il backend non garantisca ordinamento:
                hist.sort((a, b) => parseTs(a.timestamp) - parseTs(b.timestamp));

                setHistory(hist);
                setStats(st);
                setError(null);
            } catch (e: any) {
                if (e?.name === "AbortError") return;
                setError(e?.message ?? "Errore");
            } finally {
                setLoadingHistory(false);
            }
        },
        [rangeMinutes]
    );

    // se cambia range e ho un selected, ricarico
    useEffect(() => {
        if (selected) openHistory(selected);
    }, [rangeMinutes, selected, openHistory]);

    // ---------- Helpers UI ----------
    const selectedLabel = selected ? `Vehicle ${selected}` : "No vehicle selected";
    const rangeLabel = RANGE_OPTIONS.find((o) => o.minutes === rangeMinutes)?.label ?? `${rangeMinutes}m`;

    const clearHistory = useCallback(() => {
        histAbortRef.current?.abort();
        setSelected(null);
        setHistory([]);
        setStats(null);
    }, []);

    const displayedVehicles = useMemo(() => {
        // per "ACTIVE_ONLY" mostro l'elenco dai marker (attive) + filtro testo
        if (mode === "ACTIVE_ONLY") {
            const list = positions.map((p) => p.licensePlate);
            const q = plateFilter.trim().toUpperCase();
            if (!q) return list;
            return list.filter((p) => p.includes(q));
        }
        return filteredPlates;
    }, [mode, positions, filteredPlates, plateFilter]);

    // ---------- Render ----------
    return (
        <div className="container-fluid p-4">
            <div className="row g-4">
                {/* Header */}
                <div className="col-12">
                    <div className="d-flex justify-content-between align-items-center mb-4">
                        <div>
                            <h2 className="fw-bold mb-2" style={{ color: "var(--primary-color)" }}>
                                Vehicle Tracking
                            </h2>
                            <p className="text-muted mb-0">
                                Real-time GPS tracking and vehicle analytics
                            </p>
                        </div>
                        <div className="d-flex gap-2 align-items-center">
                            {loadingLatest && (
                                <div className="d-flex align-items-center gap-2 text-muted">
                                    <Spinner size="sm" />
                                    <span>Updating...</span>
                                </div>
                            )}
                            <Button
                                variant="outline-light"
                                className="base-button rounded-pill d-flex align-items-center gap-2"

                                onClick={() => {
                                    pollAbortRef.current?.abort();
                                    const ac = new AbortController();
                                    pollAbortRef.current = ac;
                                    setLoadingLatest(true);

                                    const doRun = async () => {
                                        try {
                                            const data = mode === "ACTIVE_ONLY"
                                                ? await fetchLatestActive(ac.signal)
                                                : await fetchLatestMany(licensePlates, ac.signal);
                                            setPositions(data);
                                            setError(null);
                                        } catch (e: any) {
                                            if (e?.name !== "AbortError") setError(e?.message ?? "Errore");
                                        } finally {
                                            setLoadingLatest(false);
                                        }
                                    };

                                    doRun();
                                }}
                            >
                                <FaSync />
                                Refresh
                            </Button>
                        </div>
                    </div>
                </div>
                {/* Map */}
                <div className="col-12 col-xl-8">
                    <div className="card border-0 shadow-sm">
                        <div className="card-header bg-white border-0 py-3">
                            <div className="d-flex justify-content-between align-items-center">
                                <div>
                                    <h5 className="mb-1" style={{ color: "var(--primary-color)" }}>
                                        <FaMapMarkerAlt className="me-2" />
                                        Live Map
                                    </h5>
                                    <div className="d-flex gap-3 small text-muted">
                                        <span>
                                            Mode: <span className="fw-semibold text-primary">
                                                {mode === "ACTIVE_ONLY" ? "Active vehicles" : "Selected plates"}
                                            </span>
                                        </span>
                                        <span>
                                            <FaClock className="me-1" />
                                            Updates every {POLLING_MS / 1000}s
                                        </span>
                                        <span>
                                            <FaHistory className="me-1" />
                                            History: <span className="fw-semibold text-primary">{rangeLabel}</span>
                                        </span>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <div className="card-body p-0">
                            <div style={{ height: 600 }}>
                                <MapContainer center={mapCenter} zoom={12} style={{ height: "100%", width: "100%" }}>
                                    <TileLayer
                                        url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
                                        attribution="&copy; OpenStreetMap contributors"
                                    />

                                    <FitToData positions={positions} poly={poly} />

                                    {positions.map((p) => (
                                        <Marker
                                            key={p.licensePlate}
                                            position={[p.lat, p.lon]}
                                            icon={createVehicleIcon(selected === p.licensePlate)}
                                            eventHandlers={{ click: () => openHistory(p.licensePlate) }}
                                        >
                                            <Popup>
                                                <div className="p-2" style={{ minWidth: 200 }}>
                                                    <div className="d-flex align-items-center mb-2">
                                                        <FaCar className="text-primary me-2" />
                                                        <strong className="text-primary">Vehicle {p.licensePlate}</strong>
                                                    </div>
                                                    <div className="small mb-1">
                                                        <FaMapMarkerAlt className="text-muted me-1" />
                                                        {p.lat.toFixed(5)}, {p.lon.toFixed(5)}
                                                    </div>
                                                    <div className="small mb-2 text-muted">
                                                        <FaClock className="me-1" />
                                                        {formatTs(p.timestamp)}
                                                    </div>
                                                    <div className="d-grid">
                                                        <Button
                                                            variant="outline-light"
                                                            className="base-button rounded-pill"
                                                            style={{ border: "none" }}
                                                            onClick={() => openHistory(p.licensePlate)}
                                                        >
                                                            <FaRoute className="me-1" />
                                                            View History
                                                        </Button>
                                                    </div>
                                                </div>
                                            </Popup>
                                        </Marker>
                                    ))}

                                    {poly.length > 1 && (
                                        <Polyline
                                            positions={poly}
                                            color="var(--secondary-color)"
                                            weight={3}
                                            opacity={0.8}
                                        />
                                    )}
                                </MapContainer>
                            </div>
                        </div>

                        {error && (
                            <div className="card-footer bg-danger bg-opacity-10 border-0">
                                <Alert variant="danger" className="mb-0">
                                    <small>{error}</small>
                                </Alert>
                            </div>
                        )}
                    </div>
                </div>

                {/* Controls */}
                <div className="col-12 col-xl-4">
                    {/* Filters Card */}
                    <div className="card border-0 shadow-sm mb-4">
                        <div className="card-header bg-white border-0 py-3">
                            <h6 className="mb-0 d-flex align-items-center">
                                <FaFilter className="me-2 var(--primary-color)" />
                                Filters & Settings
                            </h6>
                        </div>
                        <div className="card-body">
                            {/* Mode Selection */}
                            <div className="mb-4">
                                <label className="form-label fw-semibold">Tracking Mode</label>
                                <div className="btn-group w-100" role="group">
                                    <input
                                        type="radio"
                                        className="btn-check"
                                        name="mode"
                                        id="mode-selected"
                                        value="SELECTED_PLATES"
                                        checked={mode === "SELECTED_PLATES"}
                                        onChange={(e) => {
                                            const m = e.target.value as Mode;
                                            setMode(m);
                                            clearHistory();
                                        }}
                                    />
                                    <label className="btn btn-outline-primary" htmlFor="mode-selected">
                                        <FaCar className="me-1" />
                                        Selected
                                    </label>
                                    
                                    <input
                                        type="radio"
                                        className="btn-check"
                                        name="mode"
                                        id="mode-active"
                                        value="ACTIVE_ONLY"
                                        checked={mode === "ACTIVE_ONLY"}
                                        onChange={(e) => {
                                            const m = e.target.value as Mode;
                                            setMode(m);
                                            clearHistory();
                                        }}
                                    />
                                    <label className="btn btn-outline-primary" htmlFor="mode-active">
                                        <FaTachometerAlt className="me-1" />
                                        Active
                                    </label>
                                </div>
                                <div className="form-text mt-2">
                                    <small className="text-muted">
                                        {mode === "ACTIVE_ONLY" 
                                            ? "Shows all vehicles currently transmitting GPS data"
                                            : "Track specific license plates you add manually"}
                                    </small>
                                </div>
                            </div>

                            {/* Time Range */}
                            <div className="mb-3">
                                <label className="form-label fw-semibold">
                                    <FaCalendarAlt className="me-1" />
                                    History Range
                                </label>
                                <select
                                    className="form-select"
                                    value={rangeMinutes}
                                    onChange={(e) => setRangeMinutes(Number(e.target.value))}
                                >
                                    {RANGE_OPTIONS.map((o) => (
                                        <option key={o.minutes} value={o.minutes}>
                                            {o.icon} {o.label}
                                        </option>
                                    ))}
                                </select>
                                <div className="form-text mt-2">
                                    <small className="text-muted">
                                        Time window for vehicle history and analytics
                                    </small>
                                </div>
                            </div>
                        </div>
                    </div>

                    {/* Plates Management */}
                    {mode === "SELECTED_PLATES" && (
                        <div className="card border-0 shadow-sm mb-4">
                            <div className="card-header bg-white border-0 py-3">
                                <h6 className="mb-0 d-flex align-items-center">
                                    <FaCar className="me-2 var(--primary-color)" />
                                    Tracked Vehicles
                                </h6>
                            </div>
                            <div className="card-body">
                                {/* Add Plate */}
                                <div className="input-group mb-3">
                                    <input
                                        className="form-control"
                                        placeholder="Add license plate (e.g., AB000CD)"
                                        value={newPlate}
                                        onChange={(e) => setNewPlate(e.target.value.toUpperCase())}
                                        onKeyDown={(e) => {
                                            if (e.key === "Enter" && newPlate.trim()) {
                                                addPlate();
                                            }
                                        }}
                                        aria-label="License plate"
                                    />

                                    <Button
                                        variant="primary"
                                        className="rounded-end"
                                        disabled={!newPlate.trim()}
                                        onClick={addPlate}
                                        title="Add vehicle"
                                        aria-label="Add vehicle"
                                    >
                                        <FaPlus />
                                    </Button>
                                </div>

                                <div className="form-text">
                                    Press <kbd>Enter</kbd> or click <strong>+</strong> to add a vehicle.
                                </div>


                                {/* Vehicle List */}
                                {displayedVehicles.length === 0 ? (
                                    <div className="text-center py-4">
                                        <FaCar className="text-muted mb-2" style={{ fontSize: "2rem" }} />
                                        <p className="text-muted small mb-0">
                                            {plateFilter ? "No vehicles match your search" : "No vehicles added yet"}
                                        </p>
                                    </div>
                                ) : (
                                    <div className="vehicle-list">
                                        {displayedVehicles.map((plate) => (
                                            <div
                                                key={plate}
                                                className={`d-flex align-items-center justify-content-between border rounded-3 px-3 py-2 mb-2 ${
                                                    selected === plate ? "bg-primary bg-opacity-10 border-primary" : "border-light"
                                                }`}
                                                style={{ transition: "all 0.2s ease" }}
                                            >
                                                <button
                                                    className="btn btn-link text-decoration-none p-0 flex-grow-1 text-start"
                                                    onClick={() => openHistory(plate)}
                                                >
                                                    <div className="d-flex align-items-center">
                                                        <FaCar className={`me-2 ${selected === plate ? "text-primary" : "text-muted"}`} />
                                                        <span className={`fw-semibold ${selected === plate ? "text-primary" : "text-dark"}`}>
                                                            {plate}
                                                        </span>
                                                    </div>
                                                </button>
                                                <button
                                                    className="btn btn-sm btn-outline-danger"
                                                    onClick={() => removePlate(plate)}
                                                    title="Remove vehicle"
                                                >
                                                    <FaTimes />
                                                </button>
                                            </div>
                                        ))}
                                    </div>
                                )}
                            </div>
                        </div>
                    )}

                    {/* Active Vehicles */}
                    {mode === "ACTIVE_ONLY" && (
                        <div className="card border-0 shadow-sm mb-4">
                            <div className="card-header bg-white border-0 py-3">
                                <h6 className="mb-0 d-flex align-items-center">
                                    <FaTachometerAlt className="me-2 text-success" />
                                    Active Vehicles
                                    <Badge bg="success" className="ms-2">
                                        {displayedVehicles.length}
                                    </Badge>
                                </h6>
                            </div>
                            <div className="card-body">
                                {displayedVehicles.length === 0 ? (
                                    <div className="text-center py-4">
                                        <FaTachometerAlt className="text-muted mb-2" style={{ fontSize: "2rem" }} />
                                        <p className="text-muted small mb-0">
                                            {plateFilter ? "No active vehicles match your search" : "No active vehicles detected"}
                                        </p>
                                    </div>
                                ) : (
                                    <div className="vehicle-list">
                                        {displayedVehicles.map((plate) => (
                                            <div
                                                key={plate}
                                                className={`d-flex align-items-center justify-content-between border rounded-3 px-3 py-2 mb-2 ${
                                                    selected === plate ? "bg-success bg-opacity-10 border-success" : "border-light"
                                                }`}
                                                style={{ transition: "all 0.2s ease" }}
                                            >
                                                <button
                                                    className="btn btn-link text-decoration-none p-0 flex-grow-1 text-start"
                                                    onClick={() => openHistory(plate)}
                                                >
                                                    <div className="d-flex align-items-center">
                                                        <FaCar className={`me-2 ${selected === plate ? "text-success" : "text-muted"}`} />
                                                        <span className={`fw-semibold ${selected === plate ? "text-success" : "text-dark"}`}>
                                                            {plate}
                                                        </span>
                                                    </div>
                                                </button>
                                                <Badge bg="success" className="ms-2">
                                                    <FaClock className="me-1" />
                                                    Active
                                                </Badge>
                                            </div>
                                        ))}
                                    </div>
                                )}
                            </div>
                        </div>
                    )}

                    {/* History & Analytics */}
                    <div className="card border-0 shadow-sm">
                        <div className="card-header bg-white border-0 py-3">
                            <div className="d-flex justify-content-between align-items-center">
                                <h6 className="mb-0 d-flex align-items-center">
                                    <FaHistory className="me-2 var(--primary-color)" />
                                    Analytics
                                </h6>
                                {history.length > 0 && (
                                    <Button
                                        size="sm"
                                        variant="outline"
                                        className="d-inline-flex align-items-center gap-2 rounded py-0"
                                        onClick={clearHistory}
                                    >
                                        <FaTimes className="me-1" /> Clear
                                    </Button>
                                )}
                            </div>
                        </div>

                        <div className="card-body">
                            <div className="small text-muted mb-3">{selectedLabel}</div>

                            {loadingHistory && (
                                <div className="text-center py-4">
                                    <Spinner className="mb-2" />
                                    <div className="text-muted small">Loading analytics...</div>
                                </div>
                            )}

                            {!loadingHistory && selected && (
                                <>
                                    {/* Stats Cards */}
                                    {stats && (
                                        <div className="row g-2 mb-3">
                                            <div className="col-6">
                                                <div className="bg-primary bg-opacity-10 rounded-3 p-3 text-center">
                                                    <div className="text-primary fw-bold mb-1">
                                                        {stats.points}
                                                    </div>
                                                    <div className="text-muted small">Data Points</div>
                                                </div>
                                            </div>
                                            <div className="col-6">
                                                <div className="bg-success bg-opacity-10 rounded-3 p-3 text-center">
                                                    <div className="text-success fw-bold mb-1">
                                                        {stats.distanceKm.toFixed(2)} km
                                                    </div>
                                                    <div className="text-muted small">Distance</div>
                                                </div>
                                            </div>
                                        </div>
                                    )}

                                    {/* Time Range */}
                                    <div className="bg-light rounded-3 p-3 mb-3">
                                        <div className="small">
                                            <div className="mb-1">
                                                <FaCalendarAlt className="me-1 text-muted" />
                                                <span className="fw-semibold">Range:</span> {rangeLabel}
                                            </div>
                                            {stats?.from && stats?.to && (
                                                <div className="text-muted">
                                                    <FaClock className="me-1" />
                                                    {formatTs(stats.from)} → {formatTs(stats.to)}
                                                </div>
                                            )}
                                        </div>
                                    </div>

                                    {/* History Points */}
                                    <div className="mb-3">
                                        <div className="d-flex justify-content-between align-items-center mb-2">
                                            <span className="small text-muted">
                                                Track Points: <span className="fw-semibold">{history.length}</span>
                                            </span>
                                            {history.length > 0 && (
                                                <Badge bg="primary" className="ms-2">
                                                    {history.length > 50 ? "50+" : history.length} points
                                                </Badge>
                                            )}
                                        </div>

                                        {history.length === 0 ? (
                                            <div className="text-center py-4 bg-light rounded-3">
                                                <FaRoute className="text-muted mb-2" style={{ fontSize: "1.5rem" }} />
                                                <p className="text-muted small mb-0">No GPS data in selected time range</p>
                                            </div>
                                        ) : (
                                            <div style={{ maxHeight: 250, overflow: "auto" }} className="border rounded-3 p-2 bg-light">
                                                {history.slice(-50).map((p, idx) => (
                                                    <div
                                                        key={`${p.timestamp}-${idx}`}
                                                        className="small d-flex justify-content-between align-items-center py-1 border-bottom border-light"
                                                    >
                                                        <span className="text-muted">
                                                            <FaClock className="me-1" />
                                                            {formatTs(p.timestamp)}
                                                        </span>
                                                        <span className="font-monospace text-primary">
                                                            {p.lat.toFixed(4)}, {p.lon.toFixed(4)}
                                                        </span>
                                                    </div>
                                                ))}
                                                {history.length > 50 && (
                                                    <div className="small text-muted mt-2 text-center">
                                                        Showing latest 50 of {history.length} points
                                                    </div>
                                                )}
                                            </div>
                                        )}
                                    </div>
                                </>
                            )}

                            {!selected && (
                                <div className="text-center py-4">
                                    <FaRoute className="text-muted mb-2" style={{ fontSize: "2rem" }} />
                                    <p className="text-muted small mb-0">
                                        Select a vehicle to view analytics
                                    </p>
                                </div>
                            )}
                        </div>
                    </div>

                    {/* Help Text */}
                    <div className="mt-3">
                        <div className="alert alert-info small">
                            <FaCar className="me-2" />
                            <strong>Tip:</strong> Click on map markers or vehicle names to load their GPS history and analytics
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
}
