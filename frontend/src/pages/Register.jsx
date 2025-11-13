import { useState } from "react";
import { authApi } from "../api/authApi";

function Register() {
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [message, setMessage] = useState("");
    const [error, setError] = useState("");

    const handleRegister = async (e) => {
        e.preventDefault();
        setMessage("");
        setError("");

        try {
            await authApi.post("/register", { username, password });
            setMessage("Utilizator creat cu succes!");
            setUsername("");
            setPassword("");
        } catch (err) {
            setError("Eroare la inregistrare. Verifica datele introduse.");
        }
    };

    return (
        <div
            style={{
                display: "flex",
                justifyContent: "center",
                alignItems: "center",
                height: "100vh",
                backgroundColor: "#ffffff",
                fontFamily: "Arial, sans-serif",
            }}
        >
            <div
                style={{
                    backgroundColor: "white",
                    padding: "40px 50px",
                    borderRadius: "16px",
                    boxShadow: "0 8px 20px rgba(0, 0, 0, 0.15)",
                    textAlign: "center",
                    width: "380px",
                }}
            >
                <h2 style={{ color: "#000000", marginBottom: "20px" }}>Inregistrare Utilizator</h2>

                <form onSubmit={handleRegister}>
                    <input
                        type="text"
                        placeholder="Username"
                        value={username}
                        onChange={(e) => setUsername(e.target.value)}
                        style={{
                            width: "100%",
                            padding: "12px",
                            marginBottom: "14px",
                            borderRadius: "8px",
                            border: "1px solid #ccc",
                            fontSize: "15px",
                            boxSizing: "border-box",
                        }}
                    />
                    <input
                        type="password"
                        placeholder="Parola"
                        value={password}
                        onChange={(e) => setPassword(e.target.value)}
                        style={{
                            width: "100%",
                            padding: "12px",
                            marginBottom: "22px",
                            borderRadius: "8px",
                            border: "1px solid #ccc",
                            fontSize: "15px",
                            boxSizing: "border-box",
                        }}
                    />

                    <button
                        type="submit"
                        style={{
                            width: "100%",
                            backgroundColor: "#ec4899",
                            color: "white",
                            border: "none",
                            borderRadius: "8px",
                            padding: "12px 0",
                            cursor: "pointer",
                            fontWeight: "bold",
                            fontSize: "15px",
                            transition: "background 0.2s",
                        }}
                        onMouseEnter={(e) => (e.target.style.backgroundColor = "#db2777")}
                        onMouseLeave={(e) => (e.target.style.backgroundColor = "#ec4899")}
                    >
                        Creeaza cont
                    </button>
                </form>

                {message && (
                    <p
                        style={{
                            color: "#16a34a",
                            marginTop: "18px",
                            fontWeight: "bold",
                        }}
                    >
                        {message}
                    </p>
                )}

                {error && (
                    <p
                        style={{
                            color: "#dc2626",
                            marginTop: "18px",
                            fontWeight: "bold",
                        }}
                    >
                        {error}
                    </p>
                )}
            </div>
        </div>
    );
}

export default Register;
