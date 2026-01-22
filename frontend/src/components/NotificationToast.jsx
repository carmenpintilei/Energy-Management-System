import React, { useEffect, useState } from 'react';
import { useNotifications } from '../context/NotificationContext';
import './NotificationToast.css';

const NotificationToast = () => {
    const { notifications, removeNotification } = useNotifications();
    const [visibleNotifications, setVisibleNotifications] = useState([]);

    useEffect(() => {
        if (notifications.length > 0) {
            const latestNotification = notifications[0];

            // Add to visible notifications, deduplicate by deviceId
            setVisibleNotifications((prev) => {
                const filtered = prev.filter((n) => n.deviceId !== latestNotification.deviceId);
                return [...filtered, latestNotification];
            });
        }
    }, [notifications]);

    const handleDismiss = (id) => {
        setVisibleNotifications((prev) => prev.filter((n) => n.id !== id));
        removeNotification(id);
    };

    const getSeverityClass = (actualConsumption, maxConsumption) => {
        const percentage = (actualConsumption / maxConsumption) * 100;
        if (percentage >= 150) return 'critical';
        if (percentage >= 120) return 'warning';
        return 'info';
    };

    // Don't show notifications for ADMIN users
    const userRole = localStorage.getItem('role');
    if (userRole === 'ADMIN') {
        return null;
    }

    return (
        <div className="notification-container">
            {visibleNotifications.map((notification) => {
                const severity = getSeverityClass(
                    notification.actualConsumption,
                    notification.maxConsumption
                );

                return (
                    <div
                        key={notification.id}
                        className={`notification-toast ${severity}`}
                    >
                        <div className="notification-icon">
                            {severity === 'critical' && '🚨'}
                            {severity === 'warning' && '⚠️'}
                            {severity === 'info' && 'ℹ️'}
                        </div>

                        <div className="notification-content">
                            <div className="notification-title">
                                {severity === 'critical' && 'Critical Overconsumption!'}
                                {severity === 'warning' && 'High Consumption Alert'}
                                {severity === 'info' && 'Consumption Notice'}
                            </div>
                            <div className="notification-message">
                                Device <strong>{notification.deviceName || notification.deviceId}</strong> exceeded max consumption!
                            </div>
                            <div className="notification-details">
                                Device: <strong>{notification.deviceName || notification.deviceId}</strong> |
                                Actual: <strong>{notification.actualConsumption?.toFixed(2)} kWh</strong> |
                                Max: <strong>{notification.maxConsumption?.toFixed(2)} kWh</strong>
                            </div>
                        </div>

                        <button
                            className="notification-close"
                            onClick={() => handleDismiss(notification.id)}
                            aria-label="Dismiss notification"
                        >
                            ✕
                        </button>
                    </div>
                );
            })}
        </div>
    );
};

export default NotificationToast;
