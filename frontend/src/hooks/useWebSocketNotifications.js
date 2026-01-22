import { useEffect, useState } from 'react';
import SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';

const useWebSocketNotifications = () => {
    const [notifications, setNotifications] = useState([]);
    const [connected, setConnected] = useState(false);
    const [client, setClient] = useState(null);

    useEffect(() => {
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
        setClient(stompClient);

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

    return {
        notifications,
        connected,
        clearNotifications,
        removeNotification,
    };
};

export default useWebSocketNotifications;
