import { useEffect, useMemo, useRef, useState } from "react";
import { Badge, Offcanvas, Button, ListGroup } from "react-bootstrap";
import { FaBell } from "react-icons/fa";
import { reservationService_url } from "../GlobalVariables.ts";
import { NotificationDTO } from "../types.tsx";

type Props = {
    userId: number;
    className?: string;
};

export function NotificationBell({ userId, className }: Props) {
    console.log("[Bell] render", { userId });

    const [notifications, setNotifications] = useState<NotificationDTO[]>([]);
    const [show, setShow] = useState(false);
    const esRef = useRef<EventSource | null>(null);

    const unreadCount = useMemo(
        () => notifications.filter((n) => !n.read).length,
        [notifications]
    );

    // (Optional) Load persisted notifications when user changes
    useEffect(() => {
        if (!userId || userId <= 0) {
            setNotifications([]);
            return;
        }

        const saved = localStorage.getItem(`notifications_${userId}`);
        if (!saved) {
            setNotifications([]);
            return;
        }
        try {
            const parsed = JSON.parse(saved) as NotificationDTO[];
            setNotifications(Array.isArray(parsed) ? parsed : []);
        } catch {
            setNotifications([]);
        }
    }, [userId]);

    // Persist on change
    useEffect(() => {
        if (!userId || userId <= 0) return;
        localStorage.setItem(`notifications_${userId}`, JSON.stringify(notifications));
    }, [notifications, userId]);

    // SSE connection
    useEffect(() => {
        console.log("[Bell] SSE effect start", { userId });

        // Always close previous connection
        if (esRef.current) {
            esRef.current.close();
            esRef.current = null;
        }

        // Do not connect with invalid userId
        if (!userId || userId <= 0) {
            console.log("[Bell] userId invalid, skip SSE", { userId });
            return;
        }

        const base = reservationService_url.endsWith("/")
            ? reservationService_url
            : `${reservationService_url}/`;

        const url = `${base}notifications/stream?userId=${userId}`;
        console.log("[Bell] connecting SSE", url);

        const es = new EventSource(url, { withCredentials: true });
        esRef.current = es;
        setTimeout(() => console.log("[SSE] STATE after 1s", es.readyState), 1000);

        es.onopen = () => {
            console.log("[SSE] OPEN", { url, readyState: es.readyState });
        };

        es.onerror = (err) => {
            console.log("[SSE] ERROR", { url, readyState: es.readyState, err });
        };

        // Debug: default SSE messages (without event name)
        es.onmessage = (event) => {
            console.log("[SSE] MESSAGE", event.data);
        };

        // Custom event: "notification"
        const onNotification = (event: MessageEvent) => {
            console.log("[SSE] NOTIFICATION raw:", event.data);

            try {
                const data = JSON.parse(event.data) as NotificationDTO;
                const newItem: NotificationDTO = { ...data, read: false };

                setNotifications((prev) => [newItem, ...prev]);
            } catch (e) {
                console.error("[SSE] invalid payload:", e);
            }
        };
        es.addEventListener("ping", (e: any) => {
            console.log("[SSE] PING", e.data);
        });


        es.addEventListener("notification", onNotification as EventListener);

        return () => {
            es.removeEventListener("notification", onNotification as EventListener);
            es.close();
            if (esRef.current === es) esRef.current = null;
            console.log("[SSE] CLOSED", { url });
        };
    }, [userId]);

    const openPanel = () => {
        setShow(true);
        setNotifications((prev) => prev.map((n) => ({ ...n, read: true })));
    };

    return (
        <>
            <Button
                variant="link"
                className={`text-white position-relative p-0 ${className ?? ""}`}
                style={{ textDecoration: "none" }}
                onClick={openPanel}
                aria-label="Open notifications"
            >
                <FaBell size={22} />
                {unreadCount > 0 && (
                    <Badge
                        bg="danger"
                        pill
                        className="position-absolute top-0 start-100 translate-middle"
                        style={{
                            fontSize: "0.6rem",
                            padding: "0.25em 0.4em",
                            boxShadow: "0 0 6px rgba(0,0,0,0.4)",
                        }}
                    >
                        {unreadCount}
                    </Badge>
                )}
            </Button>

            <Offcanvas
                show={show}
                onHide={() => setShow(false)}
                placement="end"
                backdrop
                style={{ color: "var(--primary-color)" }}
            >
                <Offcanvas.Header closeButton>
                    <Offcanvas.Title>Notifications</Offcanvas.Title>
                </Offcanvas.Header>

                <Offcanvas.Body>
                    {notifications.length === 0 ? (
                        <p className="text-muted text-center">No new notifications</p>
                    ) : (
                        <ListGroup variant="flush">
                            {notifications.map((n, idx) => (
                                <ListGroup.Item key={`${n.id ?? "noid"}-${idx}`}>
                                    <div className="fw-bold small">{n.message}</div>
                                    <div className="text-muted" style={{ fontSize: "0.75rem" }}>
                                        {new Date(n.timestamp).toLocaleString()}
                                    </div>
                                </ListGroup.Item>
                            ))}
                        </ListGroup>
                    )}
                </Offcanvas.Body>
            </Offcanvas>
        </>
    );
}
