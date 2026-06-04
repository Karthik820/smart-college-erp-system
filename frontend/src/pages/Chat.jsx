import React, { useState, useEffect, useRef } from 'react';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import { Loader2, Send, MessageSquare } from 'lucide-react';
import toast from 'react-hot-toast';

const Chat = () => {
    const [messages, setMessages] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [newMessage, setNewMessage] = useState('');
    const [profile, setProfile] = useState(null);
    const [sections, setSections] = useState([]);
    const [selectedSectionId, setSelectedSectionId] = useState('');
    const { user } = useAuth();
    const messagesEndRef = useRef(null);

    useEffect(() => {
        const loadInitialData = async () => {
            try {
                // 1. Fetch user profile to get complete details
                const profileRes = await api.get('/users/profile');
                const userProfile = profileRes.data;
                setProfile(userProfile);

                if (userProfile.role === 'STUDENT') {
                    const secId = userProfile.section?.id || '';
                    setSelectedSectionId(secId);
                } else if (userProfile.role === 'FACULTY') {
                    // Fetch faculty classes
                    const facultyDashboardRes = await api.get('/dashboard/faculty');
                    const classes = facultyDashboardRes.data.classesAssigned || [];
                    // Keep unique sections
                    const uniqueSections = [];
                    const seen = new Set();
                    for (const c of classes) {
                        if (!seen.has(c.sectionId)) {
                            seen.add(c.sectionId);
                            uniqueSections.push({
                                id: c.sectionId,
                                name: `${c.departmentCode} - ${c.sectionName}`
                            });
                        }
                    }
                    setSections(uniqueSections);
                    if (uniqueSections.length > 0) {
                        setSelectedSectionId(uniqueSections[0].id);
                    } else {
                        setLoading(false);
                    }
                } else if (userProfile.role === 'ADMIN') {
                    // Fetch all sections
                    const adminSectionsRes = await api.get('/admin/sections');
                    const allSecs = adminSectionsRes.data || [];
                    setSections(allSecs.map(s => ({
                        id: s.id,
                        name: `${s.department?.code || ''} - ${s.name}`
                    })));
                    if (allSecs.length > 0) {
                        setSelectedSectionId(allSecs[0].id);
                    } else {
                        setLoading(false);
                    }
                }
            } catch (err) {
                console.error("Failed to load initial chat dependencies", err);
                setError('Failed to configure chat session.');
                setLoading(false);
            }
        };

        loadInitialData();
    }, []);

    const fetchMessages = async () => {
        if (!selectedSectionId) return;
        try {
            const res = await api.get(`/messages?sectionId=${selectedSectionId}`);
            setMessages(res.data);
        } catch (err) {
            setError('Failed to load chat messages.');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        if (!selectedSectionId) return;
        setLoading(true);
        fetchMessages();
        const interval = setInterval(fetchMessages, 5000);
        return () => clearInterval(interval);
    }, [selectedSectionId]);

    const scrollToBottom = () => {
        messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
    };

    useEffect(() => {
        scrollToBottom();
    }, [messages]);

    const handleSendMessage = async (e) => {
        e.preventDefault();
        if (!newMessage.trim() || !selectedSectionId) return;

        try {
            const payload = {
                senderId: String(user.id),
                senderName: user.name,
                content: newMessage,
                sectionId: selectedSectionId
            };
            await api.post('/messages', payload);
            setNewMessage('');
            fetchMessages(); // refresh list immediately
        } catch (err) {
            toast.error('Failed to send message.');
        }
    };

    return (
        <div className="glass p-6 flex flex-col rounded-2xl border-primary/20 h-[80vh] animate-fade-in-up">
            <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 mb-6 pb-4 border-b border-white/5">
                <div className="flex items-center space-x-3">
                    <div className="p-2 bg-primary/10 border border-primary/20 rounded-xl text-primary">
                        <MessageSquare className="w-6 h-6" />
                    </div>
                    <div>
                        <h2 className="text-2xl font-bold neon-text leading-none">Campus Chat</h2>
                        <p className="text-xs text-gray-500 mt-1">Real-time room channels for sections</p>
                    </div>
                </div>
                
                {/* Section selection dropdown for faculty/admin */}
                {(user?.role === 'FACULTY' || user?.role === 'ADMIN') && sections.length > 0 && (
                    <div className="flex items-center space-x-2 w-full sm:w-auto">
                        <label className="text-xs font-semibold text-gray-400 uppercase tracking-wider shrink-0">Chat Room:</label>
                        <select
                            value={selectedSectionId}
                            onChange={(e) => {
                                setSelectedSectionId(e.target.value);
                                setMessages([]);
                            }}
                            className="w-full sm:w-56 bg-dark-900 border border-white/10 rounded-xl p-2.5 text-xs text-white focus:outline-none focus:border-primary transition-all"
                        >
                            {sections.map((sec, idx) => (
                                <option key={idx} value={sec.id}>{sec.name}</option>
                            ))}
                        </select>
                    </div>
                )}

                {/* Locked room label for student */}
                {user?.role === 'STUDENT' && profile?.section && (
                    <div className="px-3.5 py-1.5 rounded-full bg-primary/10 border border-primary/20 text-xs font-semibold text-primary">
                        Room: {profile.department?.code} - {profile.section?.name}
                    </div>
                )}
            </div>
            
            {loading && messages.length === 0 ? (
                <div className="flex-1 flex justify-center items-center">
                    <Loader2 className="w-8 h-8 animate-spin text-primary" />
                </div>
            ) : error && messages.length === 0 ? (
                <p className="text-red-400 flex-1">{error}</p>
            ) : (
                <div className="flex-1 overflow-y-auto space-y-4 pr-4 custom-scrollbar">
                    {messages.length === 0 && (
                        <div className="text-center mt-20 space-y-2">
                            <p className="text-gray-500 text-xs">No messages yet in this room.</p>
                            <p className="text-[10px] text-gray-600">Start the conversation below!</p>
                        </div>
                    )}
                    {messages.map((msg) => {
                        const isMe = String(msg.senderId) === String(user?.id);
                        return (
                            <div key={msg.id} className={`flex flex-col ${isMe ? 'items-end' : 'items-start'}`}>
                                <div className="text-xs text-gray-500 mb-1 ml-1">{isMe ? 'You' : msg.senderName}</div>
                                <div className={`max-w-[70%] px-4 py-2 rounded-2xl ${isMe ? 'bg-gradient-to-r from-primary to-secondary text-white rounded-br-none shadow-[0_0_10px_rgba(168,85,247,0.3)]' : 'bg-dark-800 border border-white/10 text-gray-100 rounded-bl-none'}`}>
                                    {msg.content}
                                </div>
                                <div className="text-[10px] text-gray-600 mt-1">
                                    {new Date(msg.timestamp).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                                </div>
                            </div>
                        );
                    })}
                    <div ref={messagesEndRef} />
                </div>
            )}

            <form onSubmit={handleSendMessage} className="mt-4 flex gap-2 pt-4 border-t border-white/10">
                <input
                    type="text"
                    value={newMessage}
                    onChange={(e) => setNewMessage(e.target.value)}
                    placeholder={!selectedSectionId ? "No chat room available" : "Type a message..."}
                    disabled={!selectedSectionId}
                    className="flex-1 bg-dark-900 border border-white/10 rounded-xl px-4 py-3 text-white focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent transition-all disabled:opacity-50"
                />
                <button
                    type="submit"
                    disabled={!selectedSectionId}
                    className="bg-primary hover:bg-secondary transition-colors text-white p-3 rounded-xl shadow-[0_0_15px_rgba(168,85,247,0.4)] flex items-center justify-center disabled:opacity-50"
                >
                    <Send className="w-5 h-5" />
                </button>
            </form>
        </div>
    );
};

export default Chat;
