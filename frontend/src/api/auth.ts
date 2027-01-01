import { createContext, useContext, useState } from "react";

type Role = "ADMIN" | "USER";

export const fetchUserSession = (): Promise<{ isLoggedIn: boolean; role: Role}> => {
    return new Promise((resolve) => {
        setTimeout(() => {
            resolve({ isLoggedIn: true, role: 'ADMIN' }); // You can switch role to test
        }, 1000);
    });
}