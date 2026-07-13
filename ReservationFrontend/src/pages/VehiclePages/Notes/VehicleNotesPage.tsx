import React, { useState, useEffect } from 'react';
import {
    Card,
    Container,
    Row,
    Col,
    Button,
    Form,
    Spinner,
    Alert,
} from 'react-bootstrap';
import { Link, useParams } from 'react-router-dom';
import { reservationService_url } from "../../../GlobalVariables.ts";
import PaginationComponent from "../../../components/PaginationComponent.tsx";
import {FaChevronDown, FaChevronUp, FaFilter, FaPlus, FaUndo} from "react-icons/fa";
import {Note} from "../../../types.tsx";
import {useUser} from "../../../contexts/AuthProvider.tsx";



const VehicleNotesPage = () => {
    const me = useUser()
    const { modelId, id } = useParams<{ modelId: string, id: string }>();
    const [notes, setNotes] = useState<Note[]>([]);

    // Filter state
    const [showFilters, setShowFilters] = useState(false);
    const [filters, setFilters] = useState({
        author: '',
        date: '',
    });

    // Pagination state
    const [currentPage, setCurrentPage] = useState(0);
    const [totalPages, setTotalPages] = useState(1);
    const [itemsPerPage, setItemsPerPage] = useState(10);

    // Loading and error state
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);


    // Fetch notes from the API
    useEffect(() => {
        const fetchNotes = async () => {
            setLoading(true);
            try {
                const queryParams = new URLSearchParams({});
                if (filters.author.trim()) queryParams.append('author', filters.author);
                if (filters.date) queryParams.append('date', filters.date + "T00:00:00");
                queryParams.append("page", currentPage.toString());
                queryParams.append("size", itemsPerPage.toString());

                const response = await fetch(`${reservationService_url}vehicles/${id}/notes/?${queryParams.toString()}`);
                const data = await response.json();

                if (data.content && Array.isArray(data.content)) {
                    setNotes(data.content);
                    // Set info paging based on response
                    setTotalPages(data.totalPages);
                    setItemsPerPage(data.size)
                } else {
                    const errorData = await response.json();
                    setError(errorData.detail || "Error retrieving note records");
                }
            } catch (error) {
                setError('Failed to fetch notes.');
            } finally {
                setLoading(false);
            }
        };

        fetchNotes().catch((err) => {
            console.error("Unhandled error in fetchNotes:", err);
        });
    }, [currentPage, filters, itemsPerPage]);


    const handleFilterChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement>) => {
        const { name, value } = e.target;
        setFilters(prev => ({ ...prev, [name]: value }));
        setCurrentPage(0);
    };

    const handleResetFilters = () => {
        setFilters({ author: '', date: ''});
        setCurrentPage(0);
    };


    const handlePageChange = (page: number) => {
        if (page >= 0 && page < totalPages) {
            setCurrentPage(page);
        }
    };

    return (
        <Container className="my-4">
            <div className="d-flex justify-content-between align-items-center">
                <div>
                    <h2 className="mb-1 fw-bold">Vehicle Notes</h2>
                    <p className="text-muted fw-medium">Vehicle ID: {id}</p>
                </div>
                {me!!.role == 'FLEET_MANAGER' && <Link to={`/models/${modelId}/vehicles/${id}/notes/add`} className="text-decoration-none">
                    <Button className="base-button d-flex align-items-center gap-2 px-3 py-2 rounded-3 shadow-sm">
                        <FaPlus size={16} />
                        <span>Add Note</span>
                    </Button>
                </Link>}
            </div>

            <div className="mb-3 text-end">
                <Button
                    size="sm"
                    variant="outline"
                    className="filter-button d-inline-flex align-items-center gap-2 rounded py-0"
                    onClick={() => setShowFilters(prev => !prev)}
                >
                    <FaFilter size={10}/>
                    {showFilters ? "Hide Filters" : "Show Filters"}
                    {showFilters ? <FaChevronUp /> : <FaChevronDown />}
                </Button>
            </div>

            {showFilters && (
                <Form className="mb-4">
                    <Row className="g-3">
                        <Col md={4}>
                            <Form.Group>
                                <Form.Label>Author</Form.Label>
                                <Form.Control
                                    type="text"
                                    name="author"
                                    placeholder="e.g. John Doe"
                                    value={filters.author}
                                    onChange={handleFilterChange}
                                />
                            </Form.Group>
                        </Col>
                        <Col md={4}>
                            <Form.Group>
                                <Form.Label>Date</Form.Label>
                                <Form.Control
                                    type="date"
                                    name="date"
                                    value={filters.date}
                                    onChange={handleFilterChange}
                                />
                            </Form.Group>
                        </Col>
                    </Row>
                    <Col xs={12} className="d-flex justify-content-end mt-3">
                        <Button
                            size="sm"
                            variant="outline"
                            className="filter-button d-inline-flex align-items-center gap-2 py-1 px-3"
                            onClick={handleResetFilters}
                        >
                            <FaUndo size={16} />
                            Reset Filters
                        </Button>
                    </Col>
                </Form>
            )}

            {loading ?
                <div className="d-flex justify-content-center align-items-center" style={{ height: '60vh' }}>
                    <Spinner/>
                </div>
                : error ? (
                <Alert variant="danger">{error}</Alert>
            ) : notes.length === 0 ? (
                <Alert variant="warning" className="text-center">
                    No notes found.
                </Alert>
            ) : (
                <Row>
                    {notes.map((note) => (
                        <Col md={12} key={note.id} className="mb-4">
                            <Card className="shadow-sm border-0">
                                <Card.Body>
                                    <div className="d-flex justify-content-between align-items-center mb-2">
                                        <Card.Title className="mb-0">Note #{note.id}</Card.Title>
                                    </div>
                                    <Card.Subtitle className="text-muted mb-2">
                                        {note.author} &mdash; {new Date(note.date).toLocaleDateString()}
                                    </Card.Subtitle>
                                    <Card.Text className="text-body">
                                        {note.content}
                                    </Card.Text>
                                </Card.Body>
                            </Card>
                        </Col>
                    ))}
                </Row>
            )}

            {/* Pagination */}
            <PaginationComponent
                currentPage={currentPage}
                totalPages={totalPages}
                handlePageChange={handlePageChange}
            />

        </Container>
    );
};

export default VehicleNotesPage;
