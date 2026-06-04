import React, { useState, useEffect } from 'react';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import { Loader2, Megaphone, Plus, Edit2, Trash2 } from 'lucide-react';
import Modal from '../components/Modal';
import toast from 'react-hot-toast';

const Notices = () => {
    const { user } = useAuth();
    const [notices, setNotices] = useState([]);
    const [loading, setLoading] = useState(true);
    
    // Modal states
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [isSubmitting, setIsSubmitting] = useState(false);
    const [editingId, setEditingId] = useState(null);
    const [formData, setFormData] = useState({ title: '', content: '' });

    const isFacultyOrAdmin = user?.role === 'FACULTY' || user?.role === 'ADMIN';

    useEffect(() => {
        fetchData();
    }, []);

    const fetchData = async () => {
        setLoading(true);
        try {
            const res = await api.get('/notices');
            setNotices(res.data);
        } catch (err) {
            toast.error('Failed to load notices.');
        } finally {
            setLoading(false);
        }
    };

    const handleOpenModal = (notice = null) => {
        if (notice) {
            setEditingId(notice.id);
            setFormData({ title: notice.title, content: notice.content });
        } else {
            setEditingId(null);
            setFormData({ title: '', content: '' });
        }
        setIsModalOpen(true);
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setIsSubmitting(true);
        try {
            const payload = { ...formData, faculty: { id: user.id } }; // Assuming notice needs faculty
            if (editingId) {
                await api.put(`/notices/${editingId}`, payload);
                toast.success('Notice updated successfully!');
            } else {
                await api.post('/notices', payload);
                toast.success('Notice created successfully!');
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
        if (!window.confirm('Are you sure you want to delete this notice?')) return;
        try {
            await api.delete(`/notices/${id}`);
            toast.success('Notice deleted.');
            fetchData();
        } catch (err) {
            toast.error('Failed to delete notice.');
        }
    };

    return (
        <div className="glass p-8 rounded-2xl border-primary/20 min-h-[70vh] animate-fade-in-up">
            <div className="flex justify-between items-center mb-6">
                <h2 className="text-3xl font-bold neon-text flex items-center">
                    <Megaphone className="mr-3 text-secondary" /> College Notices
                </h2>
                {isFacultyOrAdmin && (
                    <button onClick={() => handleOpenModal()} className="bg-primary hover:bg-primary/80 text-white px-4 py-2 rounded-lg flex items-center font-medium transition-colors shadow-[0_0_15px_rgba(168,85,247,0.4)]">
                        <Plus className="w-5 h-5 mr-1" /> Add Notice
                    </button>
                )}
            </div>
            
            {loading ? (
                <div className="flex justify-center items-center h-40">
                    <Loader2 className="w-8 h-8 animate-spin text-primary" />
                </div>
            ) : notices.length === 0 ? (
                <p className="text-gray-400">No notices posted yet.</p>
            ) : (
                <div className="space-y-4">
                    {notices.map((notice) => (
                        <div key={notice.id} className="group relative bg-gradient-to-r from-dark-800 to-dark-900 p-6 rounded-xl border border-l-4 border-l-primary border-white/5 hover:bg-dark-800 transition-colors">
                            {isFacultyOrAdmin && (
                                <div className="absolute top-4 right-4 flex space-x-2 opacity-0 group-hover:opacity-100 transition-opacity">
                                    <button onClick={() => handleOpenModal(notice)} className="p-1.5 bg-dark-700 text-blue-400 hover:text-blue-300 rounded-md border border-white/10">
                                        <Edit2 className="w-4 h-4" />
                                    </button>
                                    <button onClick={() => handleDelete(notice.id)} className="p-1.5 bg-dark-700 text-red-400 hover:text-red-300 rounded-md border border-white/10">
                                        <Trash2 className="w-4 h-4" />
                                    </button>
                                </div>
                            )}
                            <div className="flex justify-between items-start mb-2 pr-16">
                                <h3 className="text-lg font-bold text-white">{notice.title}</h3>
                                <span className="text-xs text-gray-500">{new Date(notice.date).toLocaleString()}</span>
                            </div>
                            <p className="text-gray-400">{notice.content}</p>
                        </div>
                    ))}
                </div>
            )}

            <Modal isOpen={isModalOpen} onClose={() => setIsModalOpen(false)} title={editingId ? "Edit Notice" : "Add Notice"}>
                <form onSubmit={handleSubmit} className="space-y-4">
                    <div>
                        <label className="block text-sm font-medium text-gray-300 mb-1">Title</label>
                        <input required type="text" value={formData.title} onChange={e => setFormData({...formData, title: e.target.value})} className="w-full bg-dark-900 border border-white/10 rounded-lg p-2.5 text-white focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary transition-all" />
                    </div>
                    <div>
                        <label className="block text-sm font-medium text-gray-300 mb-1">Content</label>
                        <textarea required rows="4" value={formData.content} onChange={e => setFormData({...formData, content: e.target.value})} className="w-full bg-dark-900 border border-white/10 rounded-lg p-2.5 text-white focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary transition-all" />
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

export default Notices;
