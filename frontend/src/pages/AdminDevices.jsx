import { useEffect, useState } from "react";
import { deviceApi } from "../api/deviceApi";
import { userApi } from "../api/userApi";
import { useNavigate } from "react-router-dom";
// 🔑 IMPORTURI NOI PENTRU GRAFIC ȘI MONITORING
import { monitoringApi } from "../api/monitoringApi.js";
import EnergyChart from "./EnergyChart";

function AdminDevices() {
    const [devices, setDevices] = useState([]);
    const [users, setUsers] = useState([]);
    const [error, setError] = useState("");
    const [selectedUser, setSelectedUser] = useState({});
    const [showAddForm, setShowAddForm] = useState(false);
    const [newDevice, setNewDevice] = useState({ name: "", description: "", maxConsumption: "" });

    // 🔑 Starea pentru editare
    const [editingDevice, setEditingDevice] = useState(null); // Contine ID-ul dispozitivului editat
    const [editedData, setEditedData] = useState({ name: "", description: "", maxConsumption: "" });

    // 🔑 STĂRI NOI PENTRU VIZUALIZARE CONSUM (copiate din Devices.jsx)
    const today = new Date().toISOString().split('T')[0];
    const [viewingDevice, setViewingDevice] = useState(null); // Dispozitivul selectat pentru grafic
    const [selectedDate, setSelectedDate] = useState(today);
    const [consumptionData, setConsumptionData] = useState([]);
    const [loadingData, setLoadingData] = useState(false);
    const [viewingError, setViewingError] = useState(""); // Eroare specifică vizualizării

    const navigate = useNavigate();

    // 🔑 Functie pentru a gasi UUID-ul primului utilizator alocat (pentra pre-selectie)
    const getAssignedUserId = (device, allUsers) => {
        if (!device.usernames || device.usernames.length === 0 || allUsers.length === 0) return "";

        const assignedUsername = device.usernames[0];
        const assignedUser = allUsers.find(u => u.username === assignedUsername);

        return assignedUser ? assignedUser.id : "";
    };

    const loadDevices = async () => {
        try {
            const res = await deviceApi.get("/getAllDevices");

            const initialSelected = {};
            res.data.forEach(d => {
                // Pre-populam dropdown-ul
                const assignedId = getAssignedUserId(d, users);
                if (assignedId) {
                    initialSelected[d.id] = assignedId;
                }
            });

            // Folosim doar initialSelected pentru a seta valoarea default
            setSelectedUser(initialSelected);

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
            setUsers([]);
        }
    };

    useEffect(() => {
        loadUsers();
    }, []);

    useEffect(() => {
        // 🔑 Sincronizam incarcarea device-urilor dupa ce userii s-au incarcat
        if (users.length > 0) {
            loadDevices();
        }
    }, [users]);

    const handleDelete = async (id) => {
        if (!window.confirm("Sigur vrei sa stergi acest device?")) return;
        try {
            await deviceApi.delete(`/deleteDevice/${id}`);
            alert("✅ Device-ul a fost șters!");
            setDevices((prev) => prev.filter((d) => d.id !== id));
        } catch (error) {
            // Logăm eroarea completă pentru a o vedea în consolă
            console.error("Eroare la stergere:", error.response || error);
            alert("❌ Eroare la ștergere!");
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
        } catch (error) {
            console.error("Eroare la asignare:", error.response || error);
            alert("❌ Eroare la asignare!");
        }
    };

    const handleUnassign = async (deviceId) => {
        const device = devices.find(d => d.id === deviceId);
        const assignedUserId = getAssignedUserId(device, users);

        if (!assignedUserId) {
            alert("Device-ul nu este asignat niciunui utilizator!");
            return;
        }

        try {
            await deviceApi.put(`/${deviceId}/unassign/${assignedUserId}`);
            alert("🔓 Device-ul a fost dezasignat!");
            loadDevices();
        } catch (error) {
            console.error("Eroare la dezasignare:", error.response || error);
            alert("❌ Eroare la dezasignare!");
        }
    };

    // 🔑 Funcția care inițiază modul de editare
    const handleEditStart = (device) => {
        setEditingDevice(device.id);
        // Populăm starea de editare cu datele curente ale device-ului
        setEditedData({
            name: device.name,
            description: device.description,
            // Asigură-te că maxConsumption este număr sau string
            maxConsumption: device.maxConsumption.toString(),
        });
        setViewingDevice(null); // Ascundem graficul la editare
    };

    // 🔑 Funcția care trimite cererea PUT (Update)
    const handleUpdate = async (id) => {
        if (!editedData.name || !editedData.description || !editedData.maxConsumption) {
            alert("Completeaza toate campurile!");
            return;
        }
        try {
            const response = await deviceApi.put(`/updateDevice/${id}`, {
                name: editedData.name,
                description: editedData.description,
                maxConsumption: parseFloat(editedData.maxConsumption),
            });

            if (response.status === 204 || response.status === 200) {
                alert("✅ Device-ul a fost actualizat cu succes!");
                setEditingDevice(null); // Ieșim din modul de editare
                loadDevices(); // Reîncărcăm datele
            } else {
                throw new Error("Eroare la server, cod: " + response.status);
            }

        } catch (error) {
            console.error("Eroare la actualizare device:", error.response || error);
            alert("❌ Eroare la actualizare device!");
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

    // 🔑 LOGICA DE PRELUARE A DATELOR DE CONSUM (Copiata din Devices.jsx)
    const fetchConsumption = (deviceId, date) => {
        setLoadingData(true);
        setConsumptionData([]);
        setViewingError(""); // Curățăm eroarea veche

        monitoringApi
            .get(`/${deviceId}?date=${date}`)
            .then((response) => {
                setConsumptionData(response.data);
            })
            .catch((err) => {
                if (err.response && err.response.status === 404) {
                    setViewingError(`Nu există date de consum pentru ${date}.`);
                } else {
                    setViewingError("Eroare la preluarea datelor de consum.");
                }
            })
            .finally(() => {
                setLoadingData(false);
            });
    };

    // 🔑 Handler pentru schimbarea datei (Copiata din Devices.jsx)
    const handleDateChange = (e) => {
        const newDate = e.target.value;
        setSelectedDate(newDate);
        if (viewingDevice) {
            fetchConsumption(viewingDevice.id, newDate);
        }
    };

    // 🔑 Handler pentru click pe butonul "Vezi Consum"
    const handleViewConsumption = (deviceId) => {
        // 1. Găsim dispozitivul complet
        const device = devices.find(d => d.id === deviceId);

        // Dacă device-ul vizualizat este deja acesta, îl ascundem
        if (viewingDevice?.id === deviceId) {
            setViewingDevice(null);
            return;
        }

        // 2. Setăm dispozitivul ca fiind cel vizualizat
        setViewingDevice(device);

        // 3. Resetăm data la ziua de azi și încărcăm datele
        setSelectedDate(today);
        fetchConsumption(deviceId, today);

        // 4. Scroll (Opțional: asigură vizibilitatea graficului imediat)
        // SetTimeOut pentru a permite DOM-ului să se randeze înainte de scroll
        setTimeout(() => {
            document.getElementById('consumption-viewer')?.scrollIntoView({ behavior: 'smooth' });
        }, 100);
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
            {/* 🔹 Header (neschimbat) */}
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

            {/* 🔹 Formular adaugare device (neschimbat) */}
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
                            flexDirection: editingDevice === d.id ? "column" : "row", // Schimba layout-ul in modul editare
                        }}
                    >
                        {editingDevice === d.id ? (
                            // 🔑 FORMULAR DE EDITARE
                            <div style={{ width: "100%" }}>
                                <h3 style={{ color: "#a21caf", marginBottom: "15px" }}>Editeaza: {d.name}</h3>
                                <input
                                    type="text"
                                    placeholder="Nume device"
                                    value={editedData.name}
                                    onChange={(e) => setEditedData({ ...editedData, name: e.target.value })}
                                    style={{ display: "block", margin: "8px 0", padding: "8px", width: "100%" }}
                                />
                                <input
                                    type="text"
                                    placeholder="Descriere"
                                    value={editedData.description}
                                    onChange={(e) => setEditedData({ ...editedData, description: e.target.value })}
                                    style={{ display: "block", margin: "8px 0", padding: "8px", width: "100%" }}
                                />
                                <input
                                    type="number"
                                    placeholder="Consum maxim (W)"
                                    value={editedData.maxConsumption}
                                    onChange={(e) => setEditedData({ ...editedData, maxConsumption: e.target.value })}
                                    style={{ display: "block", margin: "8px 0", padding: "8px", width: "100%" }}
                                />

                                <div style={{ marginTop: "15px", textAlign: "right" }}>
                                    <button
                                        onClick={() => handleUpdate(d.id)}
                                        style={{
                                            backgroundColor: "#10b981", // Verde pentru Salvare
                                            color: "white",
                                            border: "none",
                                            borderRadius: "6px",
                                            padding: "8px 14px",
                                            marginRight: "10px",
                                            cursor: "pointer",
                                        }}
                                    >
                                        💾 Salveaza Modificările
                                    </button>
                                    <button
                                        onClick={() => setEditingDevice(null)}
                                        style={{
                                            backgroundColor: "#9ca3af", // Gri pentru Anulare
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
                        ) : (
                            <>
                                {/* Stanga - detalii (Mod Normal) */}
                                <div style={{ flex: "1" }}>
                                    <h3 style={{ margin: "0 0 8px 0", color: "#a21caf" }}>{d.name}</h3>
                                    <p style={{ margin: "0 0 6px 0", color: "#6b7280" }}>{d.description}</p>
                                    <p style={{ margin: "0 0 6px 0", color: "#ec4899", fontWeight: "bold" }}>
                                        Consum: {d.maxConsumption} W
                                    </p>
                                    {/* Afisare utilizator asignat */}
                                    {d.usernames && d.usernames.length > 0 ? (
                                        <p style={{ color: "#000000", fontWeight: "bold" }}>
                                            Asignat la: {d.usernames.join(", ")}
                                        </p>
                                    ) : (
                                        <p style={{ color: "#9ca3af" }}>Neasignat</p>
                                    )}
                                </div>

                                {/* Dreapta - actiuni (Mod Normal) */}
                                <div style={{ textAlign: "right" }}>
                                    <select
                                        // 🔑 Valoarea este luată din selectedUser, sau inițializată
                                        value={selectedUser[d.id] || getAssignedUserId(d, users)}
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
                                            onClick={() => handleEditStart(d)} // 🔑 ADAUGAT ON CLICK PENTRU EDITARE
                                            style={{
                                                backgroundColor: "#fbcfe8",
                                                color: "white",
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
                                                marginRight: "8px",
                                                cursor: "pointer",
                                            }}
                                        >
                                            🗑️ Sterge
                                        </button>
                                        <button
                                            onClick={() => handleViewConsumption(d.id)} // 🔑 Apelarea funcției de vizualizare
                                            style={{
                                                backgroundColor: "#10b981", // Verde (Va fi schimbat la Albastru)
                                                color: "white",
                                                border: "none",
                                                borderRadius: "6px",
                                                padding: "8px 12px",
                                                marginRight: "8px",
                                                cursor: "pointer",
                                            }}
                                        >
                                            📈 Vezi Consum
                                        </button>
                                    </div>
                                </div>
                            </>
                        )}
                    </div>
                ))}
            </div>


            {/* ------------------------------------------------------------------ */}
            {/* 🔹 SECȚIUNEA DE VIZUALIZARE ȘI GRAFIC */}
            {viewingDevice && (
                <div
                    id="consumption-viewer"
                    style={{
                        marginTop: '50px',
                        padding: '30px',
                        border: '1px solid #e5e7eb',
                        borderRadius: '14px',
                        backgroundColor: '#f9fafb',
                        width: '70%',
                        marginInline: 'auto'
                    }}
                >

                    {/* 🔑 HEADERUL SECȚIUNII (Titlu și Buton de Închidere) */}
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
                        <h3 style={{ color: '#000000', margin: 0 }}>
                            Consum Orar pentru: {viewingDevice.name}
                        </h3>

                        {/* ❌ BUTONUL DE ÎNCHIDERE MUTAT AICI ❌ */}
                        <button
                            onClick={() => setViewingDevice(null)}
                            style={{
                                backgroundColor: "#dc2626",
                                color: "white",
                                border: "none",
                                borderRadius: "6px",
                                padding: "8px 14px",
                                cursor: "pointer",
                                fontWeight: 'bold'
                            }}
                        >
                            ❌ Închide Vizualizarea
                        </button>
                    </div>


                    {/* 1. Selector de dată (Calendar) */}
                    <div style={{ marginBottom: '20px', display: 'flex', alignItems: 'center' }}>
                        <label style={{ marginRight: '15px', fontWeight: 'bold' }}>Selectează Data:</label>
                        <input
                            type="date"
                            value={selectedDate}
                            onChange={handleDateChange}
                            style={{ padding: '8px', borderRadius: '5px', border: '1px solid #ccc' }}
                        />
                    </div>

                    {/* 2. Zona de afișare a datelor/grafic */}
                    {loadingData && <p style={{ color: '#3b82f6' }}>Încărcare date de consum pentru {selectedDate}...</p>}

                    {!loadingData && consumptionData.length === 0 ? (
                        <p style={{ color: '#6b7280' }}>
                            {viewingError || `Nu există date de consum înregistrate pentru ${selectedDate}.`}
                        </p>
                    ) : (
                        <div style={{ height: '400px', width: '100%', padding: '10px', backgroundColor: 'white', borderRadius: '8px', boxShadow: '0 2px 5px rgba(0,0,0,0.05)' }}>
                            <EnergyChart data={consumptionData} />

                            <p style={{ textAlign: 'center', color: '#10b981', fontWeight: 'bold', marginTop: '10px' }}>
                                ZONĂ GRAFIC (Afișează Consumul Orar)
                            </p>

                            {/* Lista de debugging compactă (rămâne neschimbată) */}
                            <div style={{
                                maxHeight: '100px',
                                overflowY: 'auto',
                                padding: '5px 0',
                                display: 'grid',
                                gridTemplateColumns: '1fr 1fr 1fr',
                                gap: '5px 15px',
                                fontSize: '13px'
                            }}>
                                {consumptionData.map(item => (
                                    <div key={item.timestamp} style={{ borderBottom: '1px dotted #eee', padding: '3px 0' }}>
                                <span style={{ fontWeight: 'normal', color: '#6b7280' }}>
                                    Ora {new Date(item.timestamp).getHours()}:00:
                                </span>
                                        <span style={{ fontWeight: 'bold', color: '#a21caf', marginLeft: '5px' }}>
                                     {item.energyConsumption.toFixed(2)} kWh
                                </span>
                                    </div>
                                ))}
                            </div>
                            {/* SFÂRȘIT ARANJARE DATELOR */}

                        </div>
                    )}

                    {/* 🛑 Butonul de închidere vechi a fost șters de aici 🛑 */}

                </div>
            )}



        </div>
    );
}

export default AdminDevices;