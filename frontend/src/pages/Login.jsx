import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { authApi } from "../api/authApi";
import { jwtDecode } from "jwt-decode";

function Login() {
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState("");
    const navigate = useNavigate();

    const handleLogin = async (e) => {
        e.preventDefault();
        setError("");

        try {
            const response = await authApi.post("/login", { username, password });
            const token = response.data.token?.replace("Bearer ", "");
            if (!token) throw new Error("Token lipsa in raspunsul serverului");

            localStorage.setItem("token", token);
            localStorage.setItem("username", username);

            // decodare token pentru rol
            let role = "USER";
            try {
                const decoded = jwtDecode(token);
                if (decoded.role) {
                    role = decoded.role;
                } else if (decoded.authorities && decoded.authorities.length > 0) {
                    role = decoded.authorities[0].authority.replace("ROLE_", "");
                }
            } catch (err) {
                console.warn("Token invalid:", err);
            }

            localStorage.setItem("role", role);
            navigate(role === "ADMIN" ? "/admin" : "/devices");

        } catch (err) {
            console.error("Eroare la login:", err);
            setError("Login failed. Please check your credentials.");
        }
    };

    return (
        <div
            style={{
                display: "flex",
                justifyContent: "center",
                alignItems: "center",
                height: "100vh",
                backgroundColor: "#f8fafc",
                fontFamily: "Arial, sans-serif",
            }}
        >
            <div
                style={{
                    backgroundColor: "white",
                    padding: "45px 50px",
                    borderRadius: "16px",
                    boxShadow: "0 8px 24px rgba(0, 0, 0, 0.15)",
                    textAlign: "center",
                    width: "380px",
                }}
            >
                <h2
                    style={{
                        color: "#111827",
                        marginBottom: "25px",
                        fontSize: "22px",
                        fontWeight: "bold",
                    }}
                >
                    🔐 Login
                </h2>

                <form onSubmit={handleLogin}>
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
                            border: "1px solid #d1d5db",
                            fontSize: "15px",
                            boxSizing: "border-box",
                        }}
                    />
                    <input
                        type="password"
                        placeholder="Password"
                        value={password}
                        onChange={(e) => setPassword(e.target.value)}
                        style={{
                            width: "100%",
                            padding: "12px",
                            marginBottom: "20px",
                            borderRadius: "8px",
                            border: "1px solid #d1d5db",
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
                            fontSize: "16px",
                            transition: "background-color 0.2s, transform 0.1s",
                        }}
                        onMouseEnter={(e) => (e.target.style.backgroundColor = "#db2777")}
                        onMouseLeave={(e) => (e.target.style.backgroundColor = "#ec4899")}
                        onMouseDown={(e) => (e.target.style.transform = "scale(0.98)")}
                        onMouseUp={(e) => (e.target.style.transform = "scale(1)")}
                    >
                         Login
                    </button>
                </form>

                {error && (
                    <p
                        style={{
                            color: "#dc2626",
                            marginTop: "16px",
                            fontWeight: "bold",
                            fontSize: "14px",
                        }}
                    >
                        {error}
                    </p>
                )}

                <p
                    style={{
                        marginTop: "25px",
                        color: "#9ca3af",
                        fontSize: "13px",
                    }}
                >

                </p>
            </div>
        </div>
    );
}

export default Login;
