import React, { useState, useEffect } from 'react';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import { Loader2, Briefcase, IndianRupee, Plus, Edit2, Trash2 } from 'lucide-react';
import Modal from '../components/Modal';
import toast from 'react-hot-toast';

const Placements = () => {
    const { user } = useAuth();
    const [placements, setPlacements] = useState([]);
    const [loading, setLoading] = useState(true);
    
    // Modal states
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [isSubmitting, setIsSubmitting] = useState(false);
    const [editingId, setEditingId] = useState(null);
    const [formData, setFormData] = useState({ companyName: '', jobRole: '', description: '' });

    const isFacultyOrAdmin = user?.role === 'FACULTY' || user?.role === 'ADMIN';

    useEffect(() => {
        fetchData();
    }, []);

    const fetchData = async () => {
        setLoading(true);
        try {
            const res = await api.get('/placements');
            setPlacements(res.data);
        } catch (err) {
            toast.error('Failed to load placement data.');
        } finally {
            setLoading(false);
        }
    };

    const handleOpenModal = (placement = null) => {
        if (placement) {
            setEditingId(placement.id);
            setFormData({ companyName: placement.companyName, jobRole: placement.jobRole, description: placement.description });
        } else {
            setEditingId(null);
            setFormData({ companyName: '', jobRole: '', description: '' });
        }
        setIsModalOpen(true);
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setIsSubmitting(true);
        try {
            if (editingId) {
                await api.put(`/placements/${editingId}`, formData);
                toast.success('Placement updated successfully!');
            } else {
                await api.post('/placements', formData);
                toast.success('Placement created successfully!');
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
        if (!window.confirm('Are you sure you want to delete this placement drive?')) return;
        try {
            await api.delete(`/placements/${id}`);
            toast.success('Placement deleted.');
            fetchData();
        } catch (err) {
            toast.error('Failed to delete placement.');
        }
    };

    return (
        <div className="glass p-8 rounded-2xl border-primary/20 min-h-[70vh] animate-fade-in-up">
            <div className="flex justify-between items-center mb-6">
                <h2 className="text-3xl font-bold neon-text flex items-center">
                    <Briefcase className="mr-3 text-primary" /> Placement Drives
                </h2>
                {isFacultyOrAdmin && (
                    <button onClick={() => handleOpenModal()} className="bg-primary hover:bg-primary/80 text-white px-4 py-2 rounded-lg flex items-center font-medium transition-colors shadow-[0_0_15px_rgba(168,85,247,0.4)]">
                        <Plus className="w-5 h-5 mr-1" /> Add Drive
                    </button>
                )}
            </div>
            
            {loading ? (
                <div className="flex justify-center items-center h-40">
                    <Loader2 className="w-8 h-8 animate-spin text-primary" />
                </div>
            ) : placements.length === 0 ? (
                <p className="text-gray-400">No active placement drives.</p>
            ) : (
                <div className="space-y-4">
                    {placements.map((placement) => (
                        <div key={placement.id} className="group relative flex flex-col md:flex-row justify-between items-start md:items-center bg-dark-800/50 p-6 rounded-xl border border-white/5 hover:border-primary/40 transition-colors">
                            {isFacultyOrAdmin && (
                                <div className="absolute top-4 right-4 flex space-x-2 opacity-0 group-hover:opacity-100 transition-opacity">
                                    <button onClick={() => handleOpenModal(placement)} className="p-1.5 bg-dark-700 text-blue-400 hover:text-blue-300 rounded-md border border-white/10">
                                        <Edit2 className="w-4 h-4" />
                                    </button>
                                    <button onClick={() => handleDelete(placement.id)} className="p-1.5 bg-dark-700 text-red-400 hover:text-red-300 rounded-md border border-white/10">
                                        <Trash2 className="w-4 h-4" />
                                    </button>
                                </div>
                            )}
                            <div>
                                <h3 className="text-xl font-bold text-white mb-1">{placement.companyName}</h3>
                                <p className="text-sm text-gray-400 font-medium mb-2">{placement.jobRole}</p>
                                <p className="text-sm text-gray-500">{placement.description}</p>
                            </div>
                        </div>
                    ))}
                </div>
            )}

            <Modal isOpen={isModalOpen} onClose={() => setIsModalOpen(false)} title={editingId ? "Edit Drive" : "Add Drive"}>
                <form onSubmit={handleSubmit} className="space-y-4">
                    <div>
                        <label className="block text-sm font-medium text-gray-300 mb-1">Company Name</label>
                        <input required type="text" value={formData.companyName} onChange={e => setFormData({...formData, companyName: e.target.value})} className="w-full bg-dark-900 border border-white/10 rounded-lg p-2.5 text-white focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary transition-all" />
                    </div>
                    <div>
                        <label className="block text-sm font-medium text-gray-300 mb-1">Job Role</label>
                        <input required type="text" value={formData.jobRole} onChange={e => setFormData({...formData, jobRole: e.target.value})} className="w-full bg-dark-900 border border-white/10 rounded-lg p-2.5 text-white focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary transition-all" />
                    </div>
                    <div>
                        <label className="block text-sm font-medium text-gray-300 mb-1">Description / Package</label>
                        <textarea required rows="3" value={formData.description} onChange={e => setFormData({...formData, description: e.target.value})} className="w-full bg-dark-900 border border-white/10 rounded-lg p-2.5 text-white focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary transition-all" />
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

export default Placements;
