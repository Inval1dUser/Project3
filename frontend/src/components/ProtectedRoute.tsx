import React from 'react';
import {Navigate, Outlet} from "react-router"
import { useAuth } from "../context/authContext.tsx";

interface ProtectedRouteProps {
    isAuthenticated: boolean;
}

export const ProtectedRoute = ({ isAuthenticated }: ProtectedRouteProps) => {
    return isAuthenticated ? (<Outlet />) : <Navigate to={"/login"} replace={true} />;
};