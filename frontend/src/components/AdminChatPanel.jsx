import React, { useState, useEffect, useRef } from 'react';
import SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';

const AdminChatPanel = ({ userId, username, onClose }) => {
    const [messages, setMessages] = useState([]);
    const [inputValue, setInputValue] = useState('');
    const [isConnected, setIsConnected] = useState(false);
    const clientRef = useRef(null);
    const messagesEndRef = useRef(null);
    const inputRef = useRef(null);

    // Admin's ID
    const adminId = 'admin';
    const recipientId = userId; // The user we're chatting with

    useEffect(() => {
        connect();

        return () => {
            if (clientRef.current) {
                clientRef.current.deactivate();
            }
        };
    }, [userId]);

    useEffect(() => {
        scrollToBottom();
    }, [messages]);

    useEffect(() => {
        inputRef.current?.focus();
    }, []);

    const connect = () => {
        if (clientRef.current && clientRef.current.active) {
            clientRef.current.deactivate();
        }

        // TODO: History loading disabled - need to fix ID mapping between WebSocket session IDs and database user IDs
        // The issue: WebSocket uses "user_TIMESTAMP", but this receives database UUID
        // For now, only real-time messages from WebSocket will be displayed
        /*
        const token = localStorage.getItem('token');
        fetch(`http://localhost:8088/history/${adminId}/${recipientId}`, {
            headers: {
                'Authorization': `Bearer ${token}`
            }
        })
            .then(res => res.json())
            .then(data => {
                if (Array.isArray(data)) {
                    setMessages(data);
                }
                scrollToBottom();
            })
            .catch(err => console.error('Failed to load chat history:', err));
        */

        // Connect to WebSocket as admin
        const client = new Client({
            webSocketFactory: () => new SockJS(`http://localhost:8087/ws?user=${adminId}`),
            reconnectDelay: 5000,
            heartbeatIncoming: 4000,
            heartbeatOutgoing: 4000,
            debug: (str) => {
                console.log('[Admin Chat WebSocket]', str);
            },
            onConnect: () => {
                setIsConnected(true);
                console.log('✅ Connected to Admin Chat WebSocket');

                // Subscribe to admin's topic
                const destination = `/topic/user.${adminId}`;
                console.log('📡 Admin subscribing to:', destination);

                client.subscribe(destination, (message) => {
                    const chatMessage = JSON.parse(message.body);
                    console.log('📩 Admin received chat message:', chatMessage);
                    // Display all messages from the admin's topic (already filtered by backend)
                    setMessages((prev) => [...prev, chatMessage]);
                });
            },
            onStompError: (frame) => {
                console.error('WebSocket error:', frame.headers['message']);
                setIsConnected(false);
            },
            onWebSocketClose: () => {
                console.log('❌ Admin Chat WebSocket closed');
                setIsConnected(false);
            }
        });

        client.activate();
        clientRef.current = client;
    };

    const sendMessage = () => {
        if (!inputValue.trim() || !clientRef.current || !isConnected) return;

        const chatMessage = {
            senderId: adminId,
            recipientId: recipientId,
            content: inputValue.trim(),
            timestamp: Date.now(),
            isAdmin: true
        };

        clientRef.current.publish({
            destination: '/app/chat',
            body: JSON.stringify(chatMessage)
        });

        console.log('📤 Admin sent chat message');
        setInputValue('');
    };

    const scrollToBottom = () => {
        messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
    };

    const handleKeyPress = (e) => {
        if (e.key === 'Enter' && !e.shiftKey) {
            e.preventDefault();
            sendMessage();
        }
    };

    return (
        <div style={{
            position: 'fixed',
            top: '50%',
            left: '50%',
            transform: 'translate(-50%, -50%)',
            width: '400px',
            height: '500px',
            backgroundColor: 'white',
            borderRadius: '16px',
            boxShadow: '0 10px 40px rgba(0,0,0,0.3)',
            display: 'flex',
            flexDirection: 'column',
            zIndex: 1000,
            overflow: 'hidden'
        }}>
            {/* Header */}
            <div style={{
                background: 'linear-gradient(135deg, #ec4899 0%, #f472b6 100%)',
                padding: '16px 20px',
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'center'
            }}>
                <div style={{ color: 'white' }}>
                    <div style={{ fontSize: '16px', fontWeight: 'bold' }}>
                        💬 Chat cu {username}
                    </div>
                    <div style={{ fontSize: '12px', opacity: 0.8 }}>
                        {isConnected ? '🟢 Conectat' : '🔴 Deconectat'}
                    </div>
                </div>
                <button
                    onClick={onClose}
                    style={{
                        background: 'rgba(255,255,255,0.2)',
                        border: 'none',
                        color: 'white',
                        width: '32px',
                        height: '32px',
                        borderRadius: '50%',
                        cursor: 'pointer',
                        fontSize: '18px'
                    }}
                >
                    ✕
                </button>
            </div>

            {/* Messages */}
            <div style={{
                flex: 1,
                overflowY: 'auto',
                padding: '16px',
                backgroundColor: '#f8f9fa'
            }}>
                {messages.length === 0 ? (
                    <div style={{ textAlign: 'center', color: '#888', marginTop: '20px' }}>
                        Nicio conversație încă...
                    </div>
                ) : (
                    messages.map((msg, index) => {
                        const isMe = msg.senderId === adminId;
                        return (
                            <div
                                key={index}
                                style={{
                                    display: 'flex',
                                    justifyContent: isMe ? 'flex-end' : 'flex-start',
                                    marginBottom: '12px'
                                }}
                            >
                                <div style={{
                                    maxWidth: '75%',
                                    padding: '10px 14px',
                                    borderRadius: isMe ? '16px 16px 4px 16px' : '16px 16px 16px 4px',
                                    backgroundColor: isMe ? '#ec4899' : 'white',
                                    color: isMe ? 'white' : '#333',
                                    boxShadow: '0 2px 4px rgba(0,0,0,0.1)'
                                }}>
                                    <div style={{ fontSize: '14px' }}>{msg.content}</div>
                                    <div style={{
                                        fontSize: '10px',
                                        opacity: 0.7,
                                        marginTop: '4px',
                                        textAlign: 'right'
                                    }}>
                                        {new Date(msg.timestamp).toLocaleTimeString([], {
                                            hour: '2-digit',
                                            minute: '2-digit'
                                        })}
                                    </div>
                                </div>
                            </div>
                        );
                    })
                )}
                <div ref={messagesEndRef} />
            </div>

            {/* Input */}
            <div style={{
                padding: '16px',
                borderTop: '1px solid #eee',
                display: 'flex',
                gap: '10px',
                backgroundColor: 'white'
            }}>
                <input
                    ref={inputRef}
                    type="text"
                    value={inputValue}
                    onChange={(e) => setInputValue(e.target.value)}
                    onKeyPress={handleKeyPress}
                    placeholder="Scrie un mesaj..."
                    disabled={!isConnected}
                    style={{
                        flex: 1,
                        padding: '12px 16px',
                        borderRadius: '24px',
                        border: '1px solid #ddd',
                        outline: 'none',
                        fontSize: '14px'
                    }}
                />
                <button
                    onClick={sendMessage}
                    disabled={!isConnected || !inputValue.trim()}
                    style={{
                        width: '44px',
                        height: '44px',
                        borderRadius: '50%',
                        border: 'none',
                        backgroundColor: isConnected && inputValue.trim() ? '#ec4899' : '#ccc',
                        color: 'white',
                        cursor: isConnected && inputValue.trim() ? 'pointer' : 'not-allowed',
                        fontSize: '18px'
                    }}
                >
                    ➤
                </button>
            </div>
        </div>
    );
};

export default AdminChatPanel;
