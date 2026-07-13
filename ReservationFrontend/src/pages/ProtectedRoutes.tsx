import { ReactNode } from "react";
import { Navigate } from "react-router-dom";
import { useUser } from "../contexts/AuthProvider";

type ProtectedRouteProps = {
    children: ReactNode;
    allowedRoles: string[];
};

export const ProtectedRoute = ({ children, allowedRoles }: ProtectedRouteProps) => {
    const user = useUser();

    const role = user?.role as string | undefined;
    const isLoading = user === null;

    console.log("ProtectedRoute role:", role);
    console.log("Allowed:", allowedRoles);

    if (isLoading) {
        return (
            <div className="d-flex justify-content-center align-items-center vh-100">
                <div className="text-center">
                    <div className="spinner-border text-primary mb-3" role="status" />
                    <h5>Loading...</h5>
                </div>
            </div>
        );
    }

    if (!role || !allowedRoles.includes(role)) {
        return <Navigate to="/unauthorized" replace />;
    }

    return <>{children}</>;
};
