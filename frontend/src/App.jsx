import { Routes, Route } from "react-router-dom";
import Login from "./pages/Login";
import Register from "./pages/Register";
import Users from "./pages/Users";
import Devices from "./pages/Devices";
import AdminUsers from "./pages/AdminUsers";
import AdminDevices from "./pages/AdminDevices";


function App() {
    return (
        <Routes>
            <Route path="/" element={<Login />} />
            <Route path="/register" element={<Register />} />
            <Route path="/users" element={<Users />} />
            <Route path="/devices" element={<Devices />} />
            <Route path="/admin" element={<AdminDevices />} />
            <Route path="/admin/users" element={<AdminUsers />} />
        </Routes>
    );
}

export default App;
