// context/AuthContext.tsx
import React, { createContext, useContext, useEffect, useState } from 'react';
import {fetchUserSession} from "../api/auth.ts";


type Role = 'user' | 'admin' | 'moderator';

interface AuthContextType {
    isLoggedIn: boolean;
    role: Role;
    loading: boolean;
}

const AuthContext = createContext<AuthContextType | null>(null);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
    const [auth, setAuth] = useState<Omit<AuthContextType, 'loading'>>({
        isLoggedIn: false,
        role: 'user',
    });
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        fetchUserSession()
            .then((data) => {
                // @ts-ignore
                setAuth(data)
                setLoading(false);
            })
            .catch(() => {
                setAuth({ isLoggedIn: false, role: 'user' });
                setLoading(false);
            });
    }, []);

    return <AuthContext.Provider value={{ ...auth, loading }}>{children}</AuthContext.Provider>;
};

export const useAuth = () => {
    const context = useContext(AuthContext);
    if (!context) throw new Error('useAuth must be used within an AuthProvider');
    return context;
};