import React, { createContext, useContext, useEffect, useState } from 'react';
import SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';

const NotificationContext = createContext(null);

export const NotificationProvider = ({ children }) => {
    const [notifications, setNotifications] = useState([]);
    const [connected, setConnected] = useState(false);

    useEffect(() => {
        // Only connect for USER role, not ADMIN
        const userRole = localStorage.getItem('role');
        if (userRole === 'ADMIN') {
            console.log('[WebSocket] Skipping connection for ADMIN user');
            return;
        }

        // Create WebSocket connection to WebSocket microservice
        const socket = new SockJS('http://localhost:8087/ws');
        const stompClient = new Client({
            webSocketFactory: () => socket,
            debug: (str) => {
                console.log('[WebSocket]', str);
            },
            reconnectDelay: 5000,
            heartbeatIncoming: 4000,
            heartbeatOutgoing: 4000,
        });

        stompClient.onConnect = () => {
            console.log('✅ Connected to WebSocket');
            setConnected(true);

            // Subscribe to overconsumption notifications
            stompClient.subscribe('/topic/overconsumption', (message) => {
                const alert = JSON.parse(message.body);
                console.log('🔔 Received overconsumption alert:', alert);

                setNotifications((prev) => {
                    // Remove any existing notification for this device (deduplicate)
                    const filtered = prev.filter((n) => n.deviceId !== alert.deviceId);

                    return [
                        {
                            ...alert,
                            id: Date.now(),
                            timestamp: alert.timestamp || new Date().toISOString(),
                        },
                        ...filtered,
                    ];
                });
            });
        };

        stompClient.onDisconnect = () => {
            console.log('❌ Disconnected from WebSocket');
            setConnected(false);
        };

        stompClient.onStompError = (frame) => {
            console.error('WebSocket error:', frame);
            setConnected(false);
        };

        stompClient.activate();

        return () => {
            if (stompClient) {
                stompClient.deactivate();
            }
        };
    }, []);

    const clearNotifications = () => {
        setNotifications([]);
    };

    const removeNotification = (id) => {
        setNotifications((prev) => prev.filter((n) => n.id !== id));
    };

    const value = {
        notifications,
        connected,
        clearNotifications,
        removeNotification,
    };

    return (
        <NotificationContext.Provider value={value}>
            {children}
        </NotificationContext.Provider>
    );
};

export const useNotifications = () => {
    const context = useContext(NotificationContext);
    if (!context) {
        throw new Error('useNotifications must be used within a NotificationProvider');
    }
    return context;
};

export default useNotifications;
