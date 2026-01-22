import React, { useState, useEffect, useRef } from 'react';
import SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';
import './ChatPanel.css';

const ChatPanel = ({ onClose }) => {
    const [messages, setMessages] = useState([]);
    const [inputValue, setInputValue] = useState('');
    const [isConnected, setIsConnected] = useState(false);
    const clientRef = useRef(null);
    const messagesEndRef = useRef(null);
    const inputRef = useRef(null);

    // Get or create consistent userId
    const getUserId = () => {
        let storedUserId = localStorage.getItem('userId');
        if (!storedUserId) {
            storedUserId = 'user_' + Date.now();
            localStorage.setItem('userId', storedUserId);
        }
        return storedUserId;
    };
    const userId = getUserId();
    const recipientId = 'admin';

    useEffect(() => {
        connect();

        return () => {
            if (clientRef.current) {
                clientRef.current.deactivate();
            }
        };
    }, []);

    useEffect(() => {
        scrollToBottom();
    }, [messages]);

    useEffect(() => {
        inputRef.current?.focus();
    }, []);

    const connect = () => {
        if (clientRef.current && clientRef.current.active) {
            return;
        }

        // Load chat history
        const token = localStorage.getItem('token');
        fetch(`http://localhost:8088/history/${userId}/${recipientId}`, {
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

        // Connect to WebSocket
        const client = new Client({
            webSocketFactory: () => new SockJS(`http://localhost:8087/ws?user=${userId}`),
            reconnectDelay: 5000,
            heartbeatIncoming: 4000,
            heartbeatOutgoing: 4000,
            debug: (str) => {
                console.log('[Chat WebSocket]', str);
            },
            onConnect: () => {
                setIsConnected(true);
                console.log('✅ Connected to Chat WebSocket as user:', userId);

                // Subscribe to direct topic for this user
                const destination = `/topic/user.${userId}`;
                console.log('📡 Subscribing to:', destination);

                client.subscribe(destination, (message) => {
                    const chatMessage = JSON.parse(message.body);
                    console.log('📩 Received chat message:', chatMessage);
                    setMessages((prev) => [...prev, chatMessage]);
                });
            },
            onStompError: (frame) => {
                console.error('WebSocket error:', frame.headers['message']);
                setIsConnected(false);
            },
            onWebSocketClose: () => {
                console.log('❌ Chat WebSocket closed');
                setIsConnected(false);
            }
        });

        client.activate();
        clientRef.current = client;
    };

    const sendMessage = () => {
        if (!inputValue.trim() || !clientRef.current || !isConnected) return;

        const chatMessage = {
            senderId: userId,
            recipientId: recipientId,
            content: inputValue.trim(),
            timestamp: Date.now(),
            isAdmin: false
        };

        clientRef.current.publish({
            destination: '/app/chat',
            body: JSON.stringify(chatMessage)
        });

        console.log(' Sent chat message');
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

    const formatTime = (timestamp) => {
        return new Date(timestamp).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    };

    return (
        <div className="chat-panel">
            {/* Header */}
            <div className="chat-header">
                <div className="chat-header-info">
                    <div className="chat-avatar">🤖</div>
                    <div className="chat-header-text">
                        <h4>Support Assistant</h4>
                        <span className={`chat-status ${isConnected ? '' : 'offline'}`}>
                            {isConnected ? 'Online' : 'Connecting...'}
                        </span>
                    </div>
                </div>
                <button className="chat-close-btn" onClick={onClose}>✕</button>
            </div>

            {/* Messages */}
            <div className="chat-messages">
                {messages.length === 0 && (
                    <div className="chat-message admin">
                        <div className="message-content">
                            Hello! How can I help you today? 👋
                        </div>
                    </div>
                )}
                {messages.map((msg, index) => {
                    const isMe = msg.senderId === userId;
                    return (
                        <div
                            key={msg.id || index}
                            className={`chat-message ${isMe ? 'user' : 'admin'}`}
                        >
                            <div className="message-content">
                                {msg.content}
                            </div>
                            <div className="message-time">
                                {formatTime(msg.timestamp)}
                            </div>
                        </div>
                    );
                })}
                <div ref={messagesEndRef} />
            </div>

            {/* Input */}
            <div className="chat-input-container">
                <input
                    ref={inputRef}
                    type="text"
                    className="chat-input"
                    placeholder={isConnected ? "Type a message..." : "Connecting..."}
                    value={inputValue}
                    onChange={(e) => setInputValue(e.target.value)}
                    onKeyPress={handleKeyPress}
                    disabled={!isConnected}
                />
                <button
                    className="chat-send-btn"
                    onClick={sendMessage}
                    disabled={!inputValue.trim() || !isConnected}
                >
                    ➤
                </button>
            </div>
        </div>
    );
};

export default ChatPanel;
