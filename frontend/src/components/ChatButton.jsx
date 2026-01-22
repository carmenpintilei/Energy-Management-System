import React, { useState } from 'react';
import ChatPanel from './ChatPanel';
import './ChatButton.css';

const ChatButton = () => {
    const [isOpen, setIsOpen] = useState(false);

    // Only show for USER role, not ADMIN
    const userRole = localStorage.getItem('role');
    if (userRole === 'ADMIN') {
        return null;
    }

    const toggleChat = () => {
        setIsOpen(!isOpen);
    };

    return (
        <>
            {/* Floating Chat Button */}
            <button
                className={`chat-fab ${isOpen ? 'active' : ''}`}
                onClick={toggleChat}
                aria-label="Open chat"
            >
                {isOpen ? (
                    <span className="chat-icon">✕</span>
                ) : (
                    <span className="chat-icon">💬</span>
                )}
            </button>

            {/* Chat Panel */}
            {isOpen && <ChatPanel onClose={() => setIsOpen(false)} />}
        </>
    );
};

export default ChatButton;
