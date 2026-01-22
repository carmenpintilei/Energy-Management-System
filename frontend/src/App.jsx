import React from "react";
import { Routes, Route, Navigate } from "react-router-dom"; // ❗ Importă Navigate
import Login from "./pages/Login";
import Register from "./pages/Register";
import Users from "./pages/Users";
import Devices from "./pages/Devices";
import AdminUsers from "./pages/AdminUsers";
import AdminDevices from "./pages/AdminDevices";
import NotificationToast from "./components/NotificationToast";
import { NotificationProvider } from "./context/NotificationContext";

function App() {
    return (
        <NotificationProvider>
            <NotificationToast />
            <Routes>
                <Route path="/" element={<Login />} />
                <Route path="/register" element={<Register />} />
                <Route path="/users" element={<Users />} />
                <Route path="/devices" element={<Devices />} />

                {/* 🔑 CORECTIE RUTARE: Redirecționează /admin la pagina principală de administrare (devices) */}
                <Route path="/admin" element={<Navigate to="/admin/devices" replace />} />

                {/* 🔑 CORECTIE RUTARE: Ruta principală de administrare este /admin/devices */}
                <Route path="/admin/devices" element={<AdminDevices />} />

                <Route path="/admin/users" element={<AdminUsers />} />

                {/* 🔑 Adaugă o rută catch-all pentru 404 (opțional, dar recomandat) */}
                <Route path="*" element={<h1>404 Not Found</h1>} />
            </Routes>
        </NotificationProvider>
    );
}

export default App;