import { deviceApi } from "../api/deviceApi";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";

function Devices() {
    const [devices, setDevices] = useState([]);
    const [error, setError] = useState("");
    const navigate = useNavigate();

    useEffect(() => {
        deviceApi
            .get("/myDevices")
            .then((response) => setDevices(response.data))
            .catch(() => setError("Eroare la incarcarea device-urilor."));
    }, []);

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
                            style={{
                                backgroundColor: "#fff",
                                borderRadius: "14px",
                                boxShadow: "0 4px 10px rgba(0,0,0,0.08)",
                                padding: "20px",
                                textAlign: "left",
                                transition: "transform 0.2s, box-shadow 0.2s",
                                borderTop: "5px solid #ec4899",
                            }}
                            onMouseEnter={(e) => {
                                e.currentTarget.style.transform = "scale(1.03)";
                                e.currentTarget.style.boxShadow =
                                    "0 6px 14px rgba(0,0,0,0.15)";
                            }}
                            onMouseLeave={(e) => {
                                e.currentTarget.style.transform = "scale(1)";
                                e.currentTarget.style.boxShadow =
                                    "0 4px 10px rgba(0,0,0,0.08)";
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
                        </div>
                    ))
                )}
            </div>
        </div>
    );
}

export default Devices;
