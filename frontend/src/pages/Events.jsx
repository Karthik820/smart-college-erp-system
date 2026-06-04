import React, { useState, useEffect } from 'react';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import { Loader2, CalendarDays, Plus, Edit2, Trash2 } from 'lucide-react';
import Modal from '../components/Modal';
import toast from 'react-hot-toast';

const Events = () => {
    const { user } = useAuth();
    const [events, setEvents] = useState([]);
    const [loading, setLoading] = useState(true);
    
    // Modal states
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [isSubmitting, setIsSubmitting] = useState(false);
    const [editingId, setEditingId] = useState(null);
    const [formData, setFormData] = useState({ name: '', description: '', dateTime: '' });

    const isFacultyOrAdmin = user?.role === 'FACULTY' || user?.role === 'ADMIN';

    useEffect(() => {
        fetchData();
    }, []);

    const fetchData = async () => {
        setLoading(true);
        try {
            const res = await api.get('/events');
            setEvents(res.data);
        } catch (err) {
            toast.error('Failed to load events.');
        } finally {
            setLoading(false);
        }
    };

    const handleOpenModal = (event = null) => {
        if (event) {
            setEditingId(event.id);
            const date = new Date(event.dateTime);
            const formattedDate = new Date(date.getTime() - date.getTimezoneOffset() * 60000).toISOString().slice(0, 16);
            setFormData({ name: event.name, description: event.description, dateTime: formattedDate });
        } else {
            setEditingId(null);
            setFormData({ name: '', description: '', dateTime: '' });
        }
        setIsModalOpen(true);
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setIsSubmitting(true);
        try {
            if (editingId) {
                await api.put(`/events/${editingId}`, formData);
                toast.success('Event updated successfully!');
            } else {
                await api.post('/events', formData);
                toast.success('Event created successfully!');
            }
            setIsModalOpen(false);
            fetchData();
        } catch (err) {
            toast.error('Action failed.');
        } finally {
            setIsSubmitting(false);
        }
    };

    const handleDelete = async (id) => {
        if (!window.confirm('Are you sure you want to delete this event?')) return;
        try {
            await api.delete(`/events/${id}`);
            toast.success('Event deleted.');
            fetchData();
        } catch (err) {
            toast.error('Failed to delete event.');
        }
    };

    return (
        <div className="glass p-8 rounded-2xl border-primary/20 min-h-[70vh] animate-fade-in-up">
            <div className="flex justify-between items-center mb-6">
                <h2 className="text-3xl font-bold neon-text">Upcoming Events</h2>
                {isFacultyOrAdmin && (
                    <button onClick={() => handleOpenModal()} className="bg-primary hover:bg-primary/80 text-white px-4 py-2 rounded-lg flex items-center font-medium transition-colors shadow-[0_0_15px_rgba(168,85,247,0.4)]">
                        <Plus className="w-5 h-5 mr-1" /> Add Event
                    </button>
                )}
            </div>
            
            {loading ? (
                <div className="flex justify-center items-center h-40">
                    <Loader2 className="w-8 h-8 animate-spin text-primary" />
                </div>
            ) : events.length === 0 ? (
                <p className="text-gray-400">No upcoming events.</p>
            ) : (
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                    {events.map((event) => (
                        <div key={event.id} className="relative overflow-hidden bg-dark-800/80 p-6 rounded-2xl border border-secondary/20 hover:shadow-[0_0_20px_rgba(236,72,153,0.15)] transition-all group">
                            <div className="absolute top-[-20%] right-[-10%] w-32 h-32 bg-secondary rounded-full mix-blend-screen filter blur-[50px] opacity-20 group-hover:opacity-40 transition-opacity pointer-events-none"></div>
                            
                            {isFacultyOrAdmin && (
                                <div className="absolute top-4 right-4 flex space-x-2 z-10 opacity-0 group-hover:opacity-100 transition-opacity">
                                    <button onClick={() => handleOpenModal(event)} className="p-1.5 bg-dark-700 text-blue-400 hover:text-blue-300 rounded-md border border-white/10">
                                        <Edit2 className="w-4 h-4" />
                                    </button>
                                    <button onClick={() => handleDelete(event.id)} className="p-1.5 bg-dark-700 text-red-400 hover:text-red-300 rounded-md border border-white/10">
                                        <Trash2 className="w-4 h-4" />
                                    </button>
                                </div>
                            )}

                            <h3 className="text-xl font-bold text-white mb-3 pr-16">{event.name}</h3>
                            <p className="text-sm text-gray-300 mb-6">{event.description}</p>
                            
                            <div className="space-y-2 mt-auto">
                                <div className="flex items-center text-xs text-gray-400">
                                    <CalendarDays className="w-4 h-4 mr-2 text-primary" />
                                    {new Date(event.dateTime).toLocaleString()}
                                </div>
                            </div>
                        </div>
                    ))}
                </div>
            )}

            <Modal isOpen={isModalOpen} onClose={() => setIsModalOpen(false)} title={editingId ? "Edit Event" : "Add Event"}>
                <form onSubmit={handleSubmit} className="space-y-4">
                    <div>
                        <label className="block text-sm font-medium text-gray-300 mb-1">Name</label>
                        <input required type="text" value={formData.name} onChange={e => setFormData({...formData, name: e.target.value})} className="w-full bg-dark-900 border border-white/10 rounded-lg p-2.5 text-white focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary transition-all" />
                    </div>
                    <div>
                        <label className="block text-sm font-medium text-gray-300 mb-1">Description</label>
                        <textarea required rows="3" value={formData.description} onChange={e => setFormData({...formData, description: e.target.value})} className="w-full bg-dark-900 border border-white/10 rounded-lg p-2.5 text-white focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary transition-all" />
                    </div>
                    <div>
                        <label className="block text-sm font-medium text-gray-300 mb-1">Date & Time</label>
                        <input required type="datetime-local" value={formData.dateTime} onChange={e => setFormData({...formData, dateTime: e.target.value})} className="w-full bg-dark-900 border border-white/10 rounded-lg p-2.5 text-white focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary transition-all" />
                    </div>
                    <div className="flex justify-end pt-4 border-t border-white/5 mt-6">
                        <button type="button" onClick={() => setIsModalOpen(false)} className="px-4 py-2 text-gray-400 hover:text-white mr-3">Cancel</button>
                        <button type="submit" disabled={isSubmitting} className="bg-primary hover:bg-primary/80 text-white px-6 py-2 rounded-lg font-medium shadow-[0_0_15px_rgba(168,85,247,0.4)] disabled:opacity-50 flex items-center">
                            {isSubmitting && <Loader2 className="w-4 h-4 animate-spin mr-2" />}
                            {editingId ? 'Update' : 'Create'}
                        </button>
                    </div>
                </form>
            </Modal>
        </div>
    );
};

export default Events;
