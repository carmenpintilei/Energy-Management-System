import { useEffect, useState } from "react";
import { userApi } from "../api/userApi";
import { useNavigate } from "react-router-dom";
import AdminChatPanel from "../components/AdminChatPanel";

function AdminUsers() {
    const [users, setUsers] = useState([]);
    const [error, setError] = useState("");
    const [editingUser, setEditingUser] = useState(null);
    const [editData, setEditData] = useState({ username: "", role: "" });
    const [chatUser, setChatUser] = useState(null); // Track which user's chat is open
    const navigate = useNavigate();

    useEffect(() => {
        userApi
            .get("/getAllUsers")
            .then((res) => setUsers(res.data))
            .catch(() => setError("Eroare la incarcarea utilizatorilor."));
    }, []);

    const handleDelete = async (id) => {
        if (!window.confirm("Sigur vrei sa stergi acest utilizator?")) return;
        try {
            await userApi.delete(`/deleteUser/${id}`);
            setUsers((prev) => prev.filter((u) => u.id !== id));
        } catch {
            alert("Eroare la stergere!");
        }
    };

    const handleEdit = (user) => {
        setEditingUser(user.id);
        setEditData({
            username: user.username,
            role: user.role || "USER",
        });
    };

    const handleSave = async (id) => {
        try {
            await userApi.put(`/updateUser/${id}`, editData);
            setUsers((prev) =>
                prev.map((u) => (u.id === id ? { ...u, ...editData } : u))
            );
            setEditingUser(null);
        } catch {
            alert("Eroare la actualizare!");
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
                <h2 style={{ color: "#040004" }}>Administrare Utilizatori</h2>

                <div style={{ display: "flex", gap: "10px" }}>
                    <button
                        onClick={() => navigate("/register")}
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
                        ➕ Adauga utilizator
                    </button>

                    <button
                        onClick={() => navigate("/admin")}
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
                        💡 Inapoi la Device-uri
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

            {/* 🔹 Lista utilizatori */}
            <div
                style={{
                    display: "flex",
                    flexDirection: "column",
                    gap: "20px",
                    width: "70%",
                    marginInline: "auto",
                }}
            >
                {users.map((u) => (
                    <div
                        key={u.id}
                        style={{
                            backgroundColor: "#fff",
                            borderRadius: "14px",
                            boxShadow: "0 4px 10px rgba(0,0,0,0.08)",
                            padding: "20px 25px",
                        }}
                    >
                        {editingUser === u.id ? (
                            <div
                                style={{
                                    display: "flex",
                                    flexDirection: "column",
                                    gap: "10px",
                                }}
                            >
                                <input
                                    type="text"
                                    placeholder="Username"
                                    value={editData.username}
                                    onChange={(e) =>
                                        setEditData({
                                            ...editData,
                                            username: e.target.value,
                                        })
                                    }
                                    style={{
                                        padding: "8px",
                                        borderRadius: "8px",
                                        border: "1px solid #ccc",
                                        width: "100%",
                                    }}
                                />
                                <select
                                    value={editData.role}
                                    onChange={(e) =>
                                        setEditData({
                                            ...editData,
                                            role: e.target.value,
                                        })
                                    }
                                    style={{
                                        padding: "8px",
                                        borderRadius: "8px",
                                        border: "1px solid #ccc",
                                        width: "100%",
                                    }}
                                >
                                    <option value="USER">USER</option>
                                    <option value="ADMIN">ADMIN</option>
                                </select>

                                <div
                                    style={{
                                        display: "flex",
                                        justifyContent: "flex-end",
                                        gap: "12px",
                                        marginTop: "5px",
                                    }}
                                >
                                    <button
                                        onClick={() => handleSave(u.id)}
                                        style={{
                                            backgroundColor: "#ec4899",
                                            color: "white",
                                            border: "none",
                                            borderRadius: "6px",
                                            padding: "8px 16px",
                                            cursor: "pointer",
                                            fontWeight: "bold",
                                        }}
                                    >
                                        💾 Salveaza
                                    </button>
                                    <button
                                        onClick={() => setEditingUser(null)}
                                        style={{
                                            backgroundColor: "#9ca3af",
                                            color: "white",
                                            border: "none",
                                            borderRadius: "6px",
                                            padding: "8px 16px",
                                            cursor: "pointer",
                                            fontWeight: "bold",
                                        }}
                                    >
                                        ❌ Anuleaza
                                    </button>
                                </div>
                            </div>
                        ) : (
                            <div
                                style={{
                                    display: "flex",
                                    justifyContent: "space-between",
                                    alignItems: "center",
                                }}
                            >
                                <h3
                                    style={{
                                        margin: 0,
                                        color: "#000",
                                        fontSize: "18px",
                                    }}
                                >
                                    {u.username}
                                </h3>
                                <div style={{ display: "flex", gap: "10px" }}>
                                    <button
                                        onClick={() => handleEdit(u)}
                                        style={{
                                            backgroundColor: "#fbcfe8",
                                            color: "#111",
                                            border: "none",
                                            borderRadius: "6px",
                                            padding: "8px 14px",
                                            cursor: "pointer",
                                        }}
                                    >
                                        ✏️ Editeaza
                                    </button>
                                    <button
                                        onClick={() => setChatUser({ id: u.id, username: u.username })}
                                        style={{
                                            backgroundColor: "#3b82f6",
                                            color: "white",
                                            border: "none",
                                            borderRadius: "6px",
                                            padding: "8px 14px",
                                            cursor: "pointer",
                                        }}
                                    >
                                        💬 Chat
                                    </button>
                                    <button
                                        onClick={() => handleDelete(u.id)}
                                        style={{
                                            backgroundColor: "#dc2626",
                                            color: "white",
                                            border: "none",
                                            borderRadius: "6px",
                                            padding: "8px 14px",
                                            cursor: "pointer",
                                        }}
                                    >
                                        🗑️ Sterge
                                    </button>
                                </div>
                            </div>
                        )}
                    </div>
                ))}
            </div>

            {/* Admin Chat Panel */}
            {chatUser && (
                <>
                    {/* Overlay */}
                    <div
                        onClick={() => setChatUser(null)}
                        style={{
                            position: 'fixed',
                            top: 0,
                            left: 0,
                            right: 0,
                            bottom: 0,
                            backgroundColor: 'rgba(0,0,0,0.5)',
                            zIndex: 999
                        }}
                    />
                    <AdminChatPanel
                        userId={chatUser.id}
                        username={chatUser.username}
                        onClose={() => setChatUser(null)}
                    />
                </>
            )}
        </div>
    );
}

export default AdminUsers;
