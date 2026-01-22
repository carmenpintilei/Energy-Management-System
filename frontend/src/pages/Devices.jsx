import { deviceApi } from "../api/deviceApi";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { monitoringApi } from "../api/monitoringApi.js";
import EnergyChart from "./EnergyChart";
import ChatButton from "../components/ChatButton";

function Devices() {
    const [devices, setDevices] = useState([]);
    const [error, setError] = useState("");
    const navigate = useNavigate();

    // 🆕 STĂRI NOI PENTRU MONITORING
    const today = new Date().toISOString().split('T')[0]; // Data de azi (YYYY-MM-DD)
    const [selectedDevice, setSelectedDevice] = useState(null);
    const [selectedDate, setSelectedDate] = useState(today);
    const [consumptionData, setConsumptionData] = useState([]); // Datele orare de la Monitoring Service
    const [loadingData, setLoadingData] = useState(false);

    useEffect(() => {
        // Preluarea inițială a listei de dispozitive
        deviceApi
            .get("/myDevices")
            .then((response) => setDevices(response.data))
            .catch(() => setError("Eroare la incarcarea device-urilor."));
    }, []);

    const handleLogout = () => {
        localStorage.removeItem("token");
        navigate("/", { replace: true });
    };

    // 🆕 LOGICA DE PRELUARE A DATELOR DE CONSUM
    const fetchConsumption = (deviceId, date) => {
        setLoadingData(true);
        setConsumptionData([]);



        // Apelare MonitoringController: GET /api/monitoring/{deviceId}?date=YYYY-MM-DD
        monitoringApi
            .get(`/${deviceId}?date=${date}`)
            .then((response) => {
                console.log("CONSUMPTION DATA:", response.data);
                setConsumptionData(response.data);
                setError("");
            })
            .catch((err) => {
                // Tratare caz 404 (Nu există date pentru acea zi)
                if (err.response && err.response.status === 404) {
                    setError(`Nu există date de consum pentru ${date}.`);
                } else {
                    setError("Eroare la preluarea datelor de consum.");
                }
            })
            .finally(() => {
                setLoadingData(false);
            });
    };

    // 🆕 Handler pentru selectarea unui dispozitiv (la click pe card)
    const handleSelectDevice = (device) => {
        // Dacă același device este selectat din nou, îl deselectează
        if (selectedDevice && selectedDevice.id === device.id) {
            setSelectedDevice(null);
            setConsumptionData([]);
        } else {
            setSelectedDevice(device);
            // Imediat ce selectezi un device, încarci datele pentru data curentă
            fetchConsumption(device.id, selectedDate);
        }
    };

    // 🆕 Handler pentru schimbarea datei
    const handleDateChange = (e) => {
        const newDate = e.target.value;
        setSelectedDate(newDate);
        if (selectedDevice) {
            // Reîncarcă datele pentru noul device selectat
            fetchConsumption(selectedDevice.id, newDate);
        }
    };

    // ------------------------------------------------------------------
    // RENDER
    // ------------------------------------------------------------------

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
                <h2 style={{ color: "#000000", fontWeight: "bold" }}>Device-urile mele</h2>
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

            {error && <p style={{ color: "red" }}>{error}</p>}

            {/* 🔹 Lista device-uri */}
            <div
                style={{
                    display: "grid",
                    gridTemplateColumns: "repeat(auto-fill, minmax(280px, 1fr))",
                    gap: "25px",
                    width: "80%",
                    marginInline: "auto",
                    marginBottom: "50px",
                }}
            >
                {devices.length === 0 ? (
                    <p
                        style={{
                            color: "#9ca3af",
                            fontSize: "16px",
                            textAlign: "center",
                            gridColumn: "1 / -1",
                        }}
                    >
                        🌸 Nu ai niciun device asignat momentan.
                    </p>
                ) : (
                    devices.map((d) => (
                        <div
                            key={d.id}
                            // 🌟 Adaugă logica de selectare la click 🌟
                            onClick={() => handleSelectDevice(d)}
                            style={{
                                backgroundColor: "#fff",
                                borderRadius: "14px",
                                boxShadow: selectedDevice?.id === d.id ? "0 4px 15px rgba(162, 33, 175, 0.5)" : "0 4px 10px rgba(0,0,0,0.08)", // Evidențiere selectare
                                padding: "20px",
                                textAlign: "left",
                                transition: "transform 0.2s, box-shadow 0.2s",
                                borderTop: selectedDevice?.id === d.id ? "5px solid #a21caf" : "5px solid #ec4899",
                                cursor: "pointer",
                            }}
                            onMouseEnter={(e) => {
                                e.currentTarget.style.transform = "scale(1.03)";
                                e.currentTarget.style.boxShadow =
                                    "0 6px 14px rgba(0,0,0,0.15)";
                            }}
                            onMouseLeave={(e) => {
                                e.currentTarget.style.transform = "scale(1)";
                                e.currentTarget.style.boxShadow = selectedDevice?.id === d.id ? "0 4px 15px rgba(162, 33, 175, 0.5)" : "0 4px 10px rgba(0,0,0,0.08)";
                            }}
                        >
                            <h3
                                style={{
                                    margin: "0 0 8px 0",
                                    color: "#a21caf",
                                    fontSize: "18px",
                                }}
                            >
                                {d.name}
                            </h3>
                            <p style={{ margin: "0 0 6px 0", color: "#6b7280" }}>
                                {d.description}
                            </p>
                            <p
                                style={{
                                    margin: "0",
                                    color: "#db2777",
                                    fontWeight: "bold",
                                }}
                            >
                                🔋 Consum maxim: {d.maxConsumption} W
                            </p>
                            {selectedDevice?.id === d.id && (
                                <p style={{ color: "#a21caf", marginTop: '10px', fontWeight: 'bold' }}>
                                    (Selectat pentru vizualizare)
                                </p>
                            )}
                        </div>
                    ))
                )}
            </div>

            {/* ------------------------------------------------------------------ */}
            {/* 🔹 SECȚIUNEA DE VIZUALIZARE ȘI GRAFIC (Apare sub lista de device-uri) */}
            {selectedDevice && (
                <div style={{ marginTop: '50px', padding: '30px', border: '1px solid #e5e7eb', borderRadius: '14px', backgroundColor: '#f9fafb', width: '80%', marginInline: 'auto' }}>
                    <h3 style={{ color: '#000000', marginBottom: '20px' }}>
                        Consum Orar pentru: {selectedDevice.name}
                    </h3>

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
                            {error || `Nu există date de consum înregistrate pentru ${selectedDate}.`}
                        </p>
                    ) : (
                        // ⚠️ Zona Graficului (Aici trebuie să inserezi componenta de Grafic)
                        <div style={{ height: '400px', width: '100%', padding: '10px', backgroundColor: 'white', borderRadius: '8px', boxShadow: '0 2px 5px rgba(0,0,0,0.05)' }}>

                            {/* TODO: 🌟 Integrează Componenta de Grafic AICI 🌟 */}
                            <EnergyChart data={consumptionData} />

                            <p style={{ textAlign: 'center', color: '#10b981', fontWeight: 'bold' }}>
                                ZONĂ GRAFIC (Afișează Consumul Orar)
                            </p>

                            {/* Afișare simplă pentru debugging (va fi înlocuită de grafic) */}
                            <ul style={{ maxHeight: '300px', overflowY: 'auto', listStyleType: 'none', padding: 0 }}>
                                {consumptionData.map(item => (
                                    <li key={item.timestamp} style={{ borderBottom: '1px dotted #eee', padding: '5px 0' }}>
                                        Ora {new Date(item.timestamp).getHours()}:00 &rarr;
                                        <span style={{ fontWeight: 'bold' }}> {item.energyConsumption.toFixed(2)} kWh</span>
                                    </li>
                                ))}
                            </ul>
                        </div>
                    )}
                </div>
            )}

            {/* Chat Button */}
            <ChatButton />
        </div>
    );
}

export default Devices;