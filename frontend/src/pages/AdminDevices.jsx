import { useEffect, useState } from "react";
import { deviceApi } from "../api/deviceApi";
import { userApi } from "../api/userApi";
import { useNavigate } from "react-router-dom";

function AdminDevices() {
    const [devices, setDevices] = useState([]);
    const [users, setUsers] = useState([]);
    const [error, setError] = useState("");
    const [selectedUser, setSelectedUser] = useState({});
    const [showAddForm, setShowAddForm] = useState(false);
    const [newDevice, setNewDevice] = useState({ name: "", description: "", maxConsumption: "" });
    const navigate = useNavigate();

    const loadDevices = async () => {
        try {
            const res = await deviceApi.get("/getAllDevices");
            setDevices(res.data);
        } catch {
            setError("Eroare la incarcarea device-urilor.");
        }
    };

    const loadUsers = async () => {
        try {
            const res = await userApi.get("/getAllUsers");
            setUsers(res.data);
        } catch {
            console.error("Eroare la incarcarea utilizatorilor.");
        }
    };

    useEffect(() => {
        loadDevices();
        loadUsers();
    }, []);

    const handleDelete = async (id) => {
        if (!window.confirm("Sigur vrei sa stergi acest device?")) return;
        try {
            await deviceApi.delete(`/deleteDevice/${id}`);
            setDevices((prev) => prev.filter((d) => d.id !== id));
        } catch {
            alert("Eroare la stergere!");
        }
    };

    const handleAssign = async (deviceId) => {
        const userId = selectedUser[deviceId];
        if (!userId) {
            alert("Selecteaza un utilizator!");
            return;
        }
        try {
            await deviceApi.put(`/${deviceId}/assign/${userId}`);
            alert("✅ Device-ul a fost asignat cu succes!");
            loadDevices();
        } catch {
            alert("❌ Eroare la asignare!");
        }
    };

    const handleUnassign = async (deviceId) => {
        const userId = selectedUser[deviceId];
        if (!userId) {
            alert("Selecteaza un utilizator pentru a dezasigna!");
            return;
        }
        try {
            await deviceApi.put(`/${deviceId}/unassign/${userId}`);
            alert("🔓 Device-ul a fost dezasignat!");
            loadDevices();
        } catch {
            alert("❌ Eroare la dezasignare!");
        }
    };

    const handleAddDevice = async () => {
        if (!newDevice.name || !newDevice.description || !newDevice.maxConsumption) {
            alert("Completeaza toate campurile!");
            return;
        }
        try {
            await deviceApi.post("/createDevice", {
                name: newDevice.name,
                description: newDevice.description,
                maxConsumption: parseFloat(newDevice.maxConsumption),
            });
            alert("✅ Device adaugat cu succes!");
            setShowAddForm(false);
            setNewDevice({ name: "", description: "", maxConsumption: "" });
            loadDevices();
        } catch {
            alert("❌ Eroare la adaugare device!");
        }
    };

    const handleLogout = () => {
        localStorage.removeItem("token");
        navigate("/", { replace: true });
    };

    return (
        <div
            style={{
                fontFamily: "Arial, sans-serif",
                backgroundColor: "#ffffff",
                minHeight: "100vh",
                padding: "40px",
            }}
        >
            {/* 🔹 Header */}
            <div
                style={{
                    display: "flex",
                    justifyContent: "space-between",
                    alignItems: "center",
                    marginBottom: "30px",
                }}
            >
                <h2 style={{ color: "#020000" }}>Administrare Device-uri</h2>

                <div style={{ display: "flex", gap: "10px" }}>
                    <button
                        onClick={() => setShowAddForm(true)}
                        style={{
                            backgroundColor: "#f472b6",
                            color: "white",
                            border: "none",
                            borderRadius: "8px",
                            padding: "10px 16px",
                            cursor: "pointer",
                            fontWeight: "bold",
                        }}
                    >
                        ➕ Adauga Device
                    </button>

                    <button
                        onClick={() => navigate("/admin/users")}
                        style={{
                            backgroundColor: "#ec4899",
                            color: "white",
                            border: "none",
                            borderRadius: "8px",
                            padding: "10px 16px",
                            cursor: "pointer",
                            fontWeight: "bold",
                        }}
                    >
                        👥 Administreaza utilizatori
                    </button>

                    <button
                        onClick={handleLogout}
                        style={{
                            backgroundColor: "#dc2626",
                            color: "white",
                            border: "none",
                            borderRadius: "8px",
                            padding: "10px 16px",
                            cursor: "pointer",
                            fontWeight: "bold",
                        }}
                    >
                        Logout
                    </button>
                </div>
            </div>

            {error && <p style={{ color: "red" }}>{error}</p>}

            {/* 🔹 Formular adaugare device */}
            {showAddForm && (
                <div
                    style={{
                        backgroundColor: "white",
                        borderRadius: "12px",
                        boxShadow: "0 2px 8px rgba(0,0,0,0.1)",
                        padding: "20px",
                        marginBottom: "20px",
                        width: "60%",
                        marginInline: "auto",
                    }}
                >
                    <h3 style={{ color: "#be185d" }}>Adauga un nou device</h3>
                    <input
                        type="text"
                        placeholder="Nume device"
                        value={newDevice.name}
                        onChange={(e) => setNewDevice({ ...newDevice, name: e.target.value })}
                        style={{ display: "block", margin: "8px 0", padding: "8px", width: "100%" }}
                    />
                    <input
                        type="text"
                        placeholder="Descriere"
                        value={newDevice.description}
                        onChange={(e) =>
                            setNewDevice({ ...newDevice, description: e.target.value })
                        }
                        style={{ display: "block", margin: "8px 0", padding: "8px", width: "100%" }}
                    />
                    <input
                        type="number"
                        placeholder="Consum maxim (W)"
                        value={newDevice.maxConsumption}
                        onChange={(e) =>
                            setNewDevice({ ...newDevice, maxConsumption: e.target.value })
                        }
                        style={{ display: "block", margin: "8px 0", padding: "8px", width: "100%" }}
                    />

                    <div style={{ marginTop: "10px", textAlign: "right" }}>
                        <button
                            onClick={handleAddDevice}
                            style={{
                                backgroundColor: "#ec4899",
                                color: "white",
                                border: "none",
                                borderRadius: "6px",
                                padding: "8px 14px",
                                marginRight: "10px",
                                cursor: "pointer",
                            }}
                        >
                            ✅ Salveaza
                        </button>
                        <button
                            onClick={() => setShowAddForm(false)}
                            style={{
                                backgroundColor: "#dc2626",
                                color: "white",
                                border: "none",
                                borderRadius: "6px",
                                padding: "8px 14px",
                                cursor: "pointer",
                            }}
                        >
                            ❌ Anuleaza
                        </button>
                    </div>
                </div>
            )}

            {/* 🔹 Lista device-uri */}
            <div
                style={{
                    display: "flex",
                    flexDirection: "column",
                    gap: "20px",
                    width: "70%",
                    marginInline: "auto",
                }}
            >
                {devices.map((d) => (
                    <div
                        key={d.id}
                        style={{
                            backgroundColor: "#fff",
                            borderRadius: "14px",
                            boxShadow: "0 4px 10px rgba(0,0,0,0.08)",
                            padding: "20px 25px",
                            display: "flex",
                            justifyContent: "space-between",
                            alignItems: "center",
                        }}
                    >
                        {/* Stanga - detalii */}
                        <div style={{ flex: "1" }}>
                            <h3 style={{ margin: "0 0 8px 0", color: "#a21caf" }}>{d.name}</h3>
                            <p style={{ margin: "0 0 6px 0", color: "#6b7280" }}>{d.description}</p>
                            <p style={{ margin: "0 0 6px 0", color: "#ec4899", fontWeight: "bold" }}>
                                Consum: {d.maxConsumption} W
                            </p>
                            {d.assignedUsernames && d.assignedUsernames.length > 0 ? (
                                <p style={{ color: "#000000", fontWeight: "bold" }}>
                                    Asignat la: {d.assignedUsernames.join(", ")}
                                </p>
                            ) : (
                                <p style={{ color: "#9ca3af" }}>Neasignat</p>
                            )}
                        </div>

                        {/* Dreapta - actiuni */}
                        <div style={{ textAlign: "right" }}>
                            <select
                                value={selectedUser[d.id] || ""}
                                onChange={(e) =>
                                    setSelectedUser({ ...selectedUser, [d.id]: e.target.value })
                                }
                                style={{
                                    padding: "6px",
                                    borderRadius: "6px",
                                    border: "1px solid #ccc",
                                    marginRight: "10px",
                                }}
                            >
                                <option value="">-- Selecteaza utilizator --</option>
                                {users.map((u) => (
                                    <option key={u.id} value={u.id}>
                                        {u.username}
                                    </option>
                                ))}
                            </select>

                            <div style={{ marginTop: "8px" }}>
                                <button
                                    onClick={() => handleAssign(d.id)}
                                    style={{
                                        backgroundColor: "#f472b6",
                                        color: "white",
                                        border: "none",
                                        borderRadius: "6px",
                                        padding: "8px 12px",
                                        marginRight: "8px",
                                        cursor: "pointer",
                                    }}
                                >
                                    🔗 Asigneaza
                                </button>
                                <button
                                    onClick={() => handleUnassign(d.id)}
                                    style={{
                                        backgroundColor: "#f9a8d4",
                                        color: "white",
                                        border: "none",
                                        borderRadius: "6px",
                                        padding: "8px 12px",
                                        marginRight: "8px",
                                        cursor: "pointer",
                                    }}
                                >
                                    🔓 Dezasigneaza
                                </button>
                                <button
                                    style={{
                                        backgroundColor: "#fbcfe8",
                                        color: "#111",
                                        border: "none",
                                        borderRadius: "6px",
                                        padding: "8px 12px",
                                        marginRight: "8px",
                                        cursor: "pointer",
                                    }}
                                >
                                    ✏️ Editeaza
                                </button>
                                <button
                                    onClick={() => handleDelete(d.id)}
                                    style={{
                                        backgroundColor: "#dc2626",
                                        color: "white",
                                        border: "none",
                                        borderRadius: "6px",
                                        padding: "8px 12px",
                                        cursor: "pointer",
                                    }}
                                >
                                    🗑️ Sterge
                                </button>
                            </div>
                        </div>
                    </div>
                ))}
            </div>
        </div>
    );
}

export default AdminDevices;
