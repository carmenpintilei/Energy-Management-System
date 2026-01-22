import React, { useState } from 'react';
import { useNotifications } from '../context/NotificationContext';
import './NotificationBell.css';

const NotificationBell = () => {
    const { notifications, connected, clearNotifications, removeNotification } = useNotifications();
    const [isOpen, setIsOpen] = useState(false);

    const unreadCount = notifications.length;

    const togglePanel = () => {
        setIsOpen(!isOpen);
    };

    const formatTimestamp = (timestamp) => {
        const date = new Date(timestamp);
        const now = new Date();
        const diff = now - date;

        const minutes = Math.floor(diff / 60000);
        const hours = Math.floor(diff / 3600000);
        const days = Math.floor(diff / 86400000);

        if (minutes < 1) return 'Just now';
        if (minutes < 60) return `${minutes}m ago`;
        if (hours < 24) return `${hours}h ago`;
        return `${days}d ago`;
    };

    return (
        <div className="notification-bell-container">
            <button
                className={`notification-bell-button ${connected ? 'connected' : 'disconnected'}`}
                onClick={togglePanel}
                aria-label="Notifications"
            >
                <span className="bell-icon">🔔</span>
                {unreadCount > 0 && (
                    <span className="notification-badge">{unreadCount > 99 ? '99+' : unreadCount}</span>
                )}
                <span className={`connection-indicator ${connected ? 'online' : 'offline'}`}></span>
            </button>

            {isOpen && (
                <>
                    <div className="notification-overlay" onClick={togglePanel}></div>
                    <div className="notification-panel">
                        <div className="notification-panel-header">
                            <h3>Notifications</h3>
                            {unreadCount > 0 && (
                                <button
                                    className="clear-all-button"
                                    onClick={() => {
                                        clearNotifications();
                                        setIsOpen(false);
                                    }}
                                >
                                    Clear All
                                </button>
                            )}
                        </div>

                        <div className="notification-panel-body">
                            {notifications.length === 0 ? (
                                <div className="no-notifications">
                                    <span className="no-notifications-icon">✓</span>
                                    <p>No new notifications</p>
                                </div>
                            ) : (
                                notifications.map((notification) => (
                                    <div key={notification.id} className="notification-item">
                                        <div className="notification-item-icon">🚨</div>
                                        <div className="notification-item-content">
                                            <div className="notification-item-title">
                                                Overconsumption Alert
                                            </div>
                                            <div className="notification-item-message">
                                                Device <strong>{notification.deviceName || notification.deviceId}</strong> exceeded limit
                                            </div>
                                            <div className="notification-item-details">
                                                {notification.actualConsumption?.toFixed(2)} kWh / {notification.maxConsumption?.toFixed(2)} kWh
                                            </div>
                                            <div className="notification-item-time">
                                                {formatTimestamp(notification.timestamp)}
                                            </div>
                                        </div>
                                        <button
                                            className="notification-item-close"
                                            onClick={() => removeNotification(notification.id)}
                                            aria-label="Dismiss"
                                        >
                                            ✕
                                        </button>
                                    </div>
                                ))
                            )}
                        </div>

                        <div className="notification-panel-footer">
                            <div className="connection-status">
                                <span className={`status-dot ${connected ? 'online' : 'offline'}`}></span>
                                {connected ? 'Connected' : 'Disconnected'}
                            </div>
                        </div>
                    </div>
                </>
            )}
        </div>
    );
};

export default NotificationBell;
