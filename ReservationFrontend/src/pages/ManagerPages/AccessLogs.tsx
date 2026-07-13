import React, {useCallback, useEffect, useRef, useState} from "react";
import { Table, Button, Form, Row, Col, Spinner, Container, Alert, Badge } from "react-bootstrap";
import { FaSync, FaFilter, FaChevronUp, FaChevronDown, FaUndo } from "react-icons/fa";
import PaginationComponent from "../../components/PaginationComponent.tsx";
import {analyticsService_url} from "../../GlobalVariables.ts";


interface AccessLog {
    id: number;
    timestamp: string;
    userId: string | null;
    action: string;
    ipAddress: string | null;
    status: string;
    serviceName: string;
    details?: string | null;
}

const AccessLogs: React.FC = () => {
    const [logs, setLogs] = useState<AccessLog[]>([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);

    const [showFilters, setShowFilters] = useState(false);
    const [filters, setFilters] = useState({
        status: "",
        action: "",
        serviceName: "",
    });

    const [currentPage, setCurrentPage] = useState(0);
    const [totalPages, setTotalPages] = useState(1);

    const LOGS_URL = `${analyticsService_url}access-logs`;

    const abortRef = useRef<AbortController | null>(null);

    const getAuthHeader = () => {
        const token =
            localStorage.getItem("access_token") ||
            localStorage.getItem("token") ||
            sessionStorage.getItem("access_token");

        return token ? { Authorization: `Bearer ${token}` } : {};
    };

    const buildQueryString = (params: Record<string, string | undefined>) => {
        const sp = new URLSearchParams();
        for (const [k, v] of Object.entries(params)) {
            const value = (v ?? "").trim();
            if (value !== "") sp.set(k, value);
        }
        return sp.toString();
    };

    const safeTime = (s?: string) => {
        const t = s ? Date.parse(s) : NaN;
        return Number.isFinite(t) ? t : 0;
    };

    // ✅ IMPORTANT: useCallback così l'interval usa sempre la versione aggiornata
    const fetchLogs = useCallback(async () => {
        // abort precedente
        abortRef.current?.abort();
        const controller = new AbortController();
        abortRef.current = controller;

        try {
            setLoading(true);
            setError(null);

            const queryString = buildQueryString({
                page: String(currentPage),
                size: "10",
                status: filters.status,
                //action: filters.action,
                serviceName: filters.serviceName,
            });

            const url = queryString ? `${LOGS_URL}?${queryString}` : LOGS_URL;

            const res = await fetch(url, {
                method: "GET",
                headers: {
                    Accept: "application/json",
                    ...(getAuthHeader() as Record<string, string>),
                },
                signal: controller.signal,
            });

            const raw = await res.text().catch(() => "");
            const payload = raw ? (() => { try { return JSON.parse(raw); } catch { return raw; } })() : null;

            if (!res.ok) {
                if (res.status === 401 || res.status === 403) {
                    throw new Error("Not Authorized. Please log in again.");
                }
                const msg =
                    typeof payload === "string"
                        ? payload
                        : (payload as any)?.message || (payload as any)?.error || JSON.stringify(payload ?? "");
                throw new Error(`HTTP ${res.status}${msg ? ` - ${msg}` : ""}`);
            }

            const content: AccessLog[] =
                Array.isArray((payload as any)?.content) ? (payload as any).content :
                    Array.isArray(payload) ? (payload as any) :
                        [];

            const pages =
                typeof (payload as any)?.totalPages === "number" ? (payload as any).totalPages : 1;

            const sorted = [...content].sort((a, b) => safeTime(b.timestamp) - safeTime(a.timestamp));

            const actionQ = filters.action.trim().toLowerCase();
            const filtered = actionQ
                ? sorted.filter((log) => (log.action ?? "").toLowerCase().includes(actionQ))
                : sorted;



            setLogs(filtered);
            setTotalPages(pages);
        } catch (err: any) {
            if (err?.name === "AbortError") return;
            console.error("Error fetching logs:", err);
            setError(err?.message ?? "Error fetching logs");
            setLogs([]);
            setTotalPages(1);
        } finally {
            setLoading(false);
        }
    }, [LOGS_URL, currentPage, filters]); // ✅ dipendenze complete

    // ✅ ora i filtri funzionano: ogni cambio filtri o pagina rifà fetch
    useEffect(() => {
        fetchLogs();
        // cleanup: abort se smonti o cambi deps
        return () => abortRef.current?.abort();
    }, [fetchLogs]);

    // ✅ polling che usa sempre fetchLogs aggiornato
    useEffect(() => {
        const interval = setInterval(() => {
            fetchLogs();
        }, 30000);
        return () => clearInterval(interval);
    }, [fetchLogs]);

    const handlePageChange = (page: number) => setCurrentPage(page);

    const handleFilterChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
        const { name, value } = e.target;
        setFilters((prev) => ({ ...prev, [name]: value }));
        setCurrentPage(0); // ok: torna a pagina 0 quando filtri cambiano
    };

    const handleResetFilters = () => {
        setFilters({ status: "", action: "", serviceName: "" });
        setCurrentPage(0);
    };

    const statusClass = (status: string) => {
        const code = parseInt(status, 10);
        if (!Number.isFinite(code)) return "";
        if (code >= 500) return "table-danger";
        if (code >= 400) return "table-warning";
        return "table-success";
    };

    return (
        <Container className="my-4">
            <div className="d-flex justify-content-between align-items-center mb-2">
                <h2 className="fw-bold">Logs</h2>
                <div className="d-flex gap-2">
                    <Button
                        size="sm"
                        variant="outline"
                        className="d-inline-flex align-items-center gap-2 rounded py-0"
                        onClick={() => setShowFilters((prev) => !prev)}
                    >
                        <FaFilter size={10} />
                        {showFilters ? "Hide Filters" : "Show Filters"}
                        {showFilters ? <FaChevronUp /> : <FaChevronDown />}
                    </Button>

                    <Button
                        size="sm"
                        variant="outline"
                        className="d-inline-flex align-items-center gap-2 rounded py-0"
                        onClick={fetchLogs}
                    >
                        <FaSync /> Refresh
                    </Button>
                </div>
            </div>

            {showFilters && (
                <Form className="mb-4">
                    <Row className="gy-2">
                        <Col md={3}>
                            <Form.Group controlId="serviceFilter">
                                <Form.Label>Service</Form.Label>
                                <Form.Select name="serviceName" value={filters.serviceName} onChange={handleFilterChange}>
                                    <option value="">All</option>
                                    <option value="RESERVATION">RESERVATION</option>
                                    <option value="USER">USER</option>
                                    <option value="PAYMENT">PAYMENT</option>
                                    <option value="GPS">GPS</option>
                                </Form.Select>
                            </Form.Group>
                        </Col>


                        <Col md={3}>
                            <Form.Group controlId="statusFilter">
                                <Form.Label>Status (HTTP)</Form.Label>
                                <Form.Control
                                    type="text"
                                    name="status"
                                    value={filters.status}
                                    onChange={(e: React.ChangeEvent<HTMLInputElement>) => handleFilterChange(e)}
                                    placeholder="e.g. 200, 401, 403, 500"
                                />
                            </Form.Group>
                        </Col>

                        <Col md={3}>
                            <Form.Group controlId="actionFilter">
                                <Form.Label>Action </Form.Label>
                                <Form.Control
                                    type="text"
                                    name="action"
                                    value={filters.action}
                                    onChange={(e: React.ChangeEvent<HTMLInputElement>) => handleFilterChange(e)}
                                    placeholder='e.g. "POST /api/v1/reservations"'
                                />
                            </Form.Group>
                        </Col>
                    </Row>

                    <div className="d-flex justify-content-end mt-3">
                        <Button
                            size="sm"
                            variant="outline"
                            className="d-inline-flex align-items-center gap-2 py-1 px-3"
                            onClick={handleResetFilters}
                        >
                            <FaUndo size={16} />
                            Reset Filters
                        </Button>
                    </div>
                </Form>
            )}

            {loading ? (
                <div className="d-flex justify-content-center align-items-center" style={{ height: "60vh" }}>
                    <Spinner />
                </div>
            ) : error ? (
                <Alert variant="danger">{error}</Alert>
            ) : logs.length === 0 ? (
                <Alert variant="warning" className="text-center">
                    No logs available.
                </Alert>
            ) : (
                <div className="table-responsive">
                    <Table striped bordered hover>
                        <thead className="table-primary">
                        <tr>
                            <th>Timestamp</th>
                            <th>Service</th>
                            <th>User</th>
                            <th>Action</th>
                            <th>IP Address</th>
                            <th>Status</th>
                        </tr>
                        </thead>
                        <tbody>
                        {logs.map((log) => (
                            <tr key={log.id} className={statusClass(log.status)}>
                                <td>{new Date(log.timestamp).toLocaleString()}</td>
                                <td>
                                    <Badge bg="secondary">{log.serviceName}</Badge>
                                </td>
                                <td>{log.userId ?? "-"}</td>
                                <td style={{ maxWidth: 420, wordBreak: "break-word" }}>{log.action}</td>
                                <td>{log.ipAddress ?? "-"}</td>
                                <td className="fw-bold">{log.status}</td>
                            </tr>
                        ))}
                        </tbody>
                    </Table>
                </div>
            )}

            <PaginationComponent
                currentPage={currentPage}
                totalPages={totalPages}
                handlePageChange={handlePageChange}
            />
        </Container>
    );
};

export default AccessLogs;
