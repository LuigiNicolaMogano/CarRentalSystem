import React from "react";
import { Pagination } from "react-bootstrap";
import { FaChevronLeft, FaChevronRight } from "react-icons/fa";

interface PaginationProps {
    currentPage: number;
    totalPages: number;
    handlePageChange: (page: number) => void;
}

const PaginationComponent: React.FC<PaginationProps> = ({ currentPage, totalPages, handlePageChange }) => {
    return (
        <div className="d-flex justify-content-center mt-4">
            <Pagination>
                <Pagination.Prev
                    onClick={() => handlePageChange(currentPage - 1)}
                    disabled={currentPage === 0}
                    className="pagination-btn"
                >
                    <FaChevronLeft />
                </Pagination.Prev>

                {[...Array(totalPages)].map((_, i) => (
                    <Pagination.Item
                        key={i}
                        active={i === currentPage}
                        onClick={() => handlePageChange(i)}
                        className={`pagination-item ${i === currentPage ? "active-custom" : ""}`}
                    >
                        {i + 1}
                    </Pagination.Item>
                ))}

                <Pagination.Next
                    onClick={() => handlePageChange(currentPage + 1)}
                    disabled={currentPage >= totalPages - 1}
                    className="pagination-btn"
                >
                    <FaChevronRight />
                </Pagination.Next>
            </Pagination>
        </div>
    );
};

export default PaginationComponent;
