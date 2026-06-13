import React, { useState, useEffect } from 'react';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import { Loader2, Calendar, Plus, Edit2, Trash2, CheckCircle, Upload } from 'lucide-react';
import Modal from '../components/Modal';
import toast from 'react-hot-toast';

const Assignments = () => {
    const { user } = useAuth();
    const [assignments, setAssignments] = useState([]);
    const [submissions, setSubmissions] = useState({});
    const [loading, setLoading] = useState(true);
    
    // Modal states
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [isSubmitting, setIsSubmitting] = useState(false);
    const [editingId, setEditingId] = useState(null);
    const [formData, setFormData] = useState({ title: '', description: '', deadline: '', subjectId: '', sectionId: '' });
    const [myClasses, setMyClasses] = useState([]); // faculty/admin: assigned subject+section pairs

    const isFacultyOrAdmin = user?.role === 'FACULTY' || user?.role === 'ADMIN';

    useEffect(() => {
        fetchData();
    }, [user]);

    const fetchData = async () => {
        setLoading(true);
        try {
            const [assnRes, subRes] = await Promise.all([
                api.get('/assignments'),
                user?.role === 'STUDENT' ? api.get(`/submissions/student/${user.id}`) : Promise.resolve({ data: [] })
            ]);
            setAssignments(assnRes.data);

            if (user?.role === 'STUDENT') {
                const subMap = {};
                subRes.data.forEach(sub => {
                    subMap[sub.assignment.id] = sub;
                });
                setSubmissions(subMap);
            } else if (isFacultyOrAdmin) {
                // Load the faculty's assigned subject/section pairs for the create form
                try {
                    const dashRes = await api.get('/dashboard/faculty');
                    setMyClasses(dashRes.data.classesAssigned || []);
                } catch {
                    setMyClasses([]);
                }
            }
        } catch (err) {
            toast.error('Failed to load assignments.');
        } finally {
            setLoading(false);
        }
    };

    const handleOpenModal = (assignment = null) => {
        if (assignment) {
            setEditingId(assignment.id);
            // Format datetime-local string
            const date = new Date(assignment.deadline);
            const formattedDate = new Date(date.getTime() - date.getTimezoneOffset() * 60000).toISOString().slice(0, 16);
            setFormData({
                title: assignment.title,
                description: assignment.description,
                deadline: formattedDate,
                subjectId: assignment.subject?.id || '',
                sectionId: assignment.section?.id || ''
            });
        } else {
            setEditingId(null);
            setFormData({ title: '', description: '', deadline: '', subjectId: '', sectionId: '' });
        }
        setIsModalOpen(true);
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        if (!formData.subjectId || !formData.sectionId) {
            toast.error('Please select a class (subject/section) for this assignment.');
            return;
        }
        setIsSubmitting(true);
        try {
            const payload = {
                title: formData.title,
                description: formData.description,
                deadline: formData.deadline,
                subjectId: formData.subjectId,
                sectionId: formData.sectionId
            };
            if (editingId) {
                await api.put(`/assignments/${editingId}`, payload);
                toast.success('Assignment updated successfully!');
            } else {
                await api.post('/assignments', payload);
                toast.success('Assignment created successfully!');
            }
            setIsModalOpen(false);
            fetchData();
        } catch (err) {
            toast.error(err.response?.data?.message || 'Action failed.');
        } finally {
            setIsSubmitting(false);
        }
    };

    const handleDelete = async (id) => {
        if (!window.confirm('Are you sure you want to delete this assignment?')) return;
        try {
            await api.delete(`/assignments/${id}`);
            toast.success('Assignment deleted.');
            fetchData();
        } catch (err) {
            toast.error('Failed to delete assignment.');
        }
    };

    const handleStudentSubmit = async (assignmentId) => {
        try {
            const existingSub = submissions[assignmentId];
            if (existingSub) {
                // Toggle status back to pending or something? The prompt says "Toggle submission status"
                const newStatus = existingSub.status === 'SUBMITTED' ? 'PENDING' : 'SUBMITTED';
                await api.put(`/submissions/${existingSub.id}`, { status: newStatus, submissionDate: new Date().toISOString() });
                toast.success(`Marked as ${newStatus}`);
            } else {
                await api.post('/submissions', {
                    student: { id: user.id },
                    assignment: { id: assignmentId },
                    status: 'SUBMITTED',
                    submissionDate: new Date().toISOString()
                });
                toast.success('Assignment submitted!');
            }
            fetchData();
        } catch (err) {
            toast.error('Failed to submit assignment.');
        }
    };

    return (
        <div className="glass p-8 rounded-2xl border-primary/20 min-h-[70vh] animate-fade-in-up">
            <div className="flex justify-between items-center mb-6">
                <h2 className="text-3xl font-bold neon-text">Assignments</h2>
                {isFacultyOrAdmin && (
                    <button onClick={() => handleOpenModal()} className="bg-primary hover:bg-primary/80 text-white px-4 py-2 rounded-lg flex items-center font-medium transition-colors shadow-[0_0_15px_rgba(168,85,247,0.4)]">
                        <Plus className="w-5 h-5 mr-1" /> Add Assignment
                    </button>
                )}
            </div>
            
            {loading ? (
                <div className="flex justify-center items-center h-40">
                    <Loader2 className="w-8 h-8 animate-spin text-primary" />
                </div>
            ) : assignments.length === 0 ? (
                <div className="text-center py-12 bg-dark-800/30 rounded-xl border border-white/5">
                    <BookOpen className="w-12 h-12 text-gray-500 mx-auto mb-3" />
                    <p className="text-gray-400">No active assignments.</p>
                </div>
            ) : (
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                    {assignments.map((assignment) => {
                        const sub = submissions[assignment.id];
                        const isSubmitted = sub?.status === 'SUBMITTED';
                        return (
                            <div key={assignment.id} className="bg-dark-800/60 p-6 rounded-xl border border-white/5 hover:border-primary/50 hover:shadow-[0_0_15px_rgba(168,85,247,0.2)] transition-all flex flex-col h-full relative group">
                                {isFacultyOrAdmin && (
                                    <div className="absolute top-4 right-4 flex space-x-2 opacity-0 group-hover:opacity-100 transition-opacity">
                                        <button onClick={() => handleOpenModal(assignment)} className="p-1.5 bg-dark-700 text-blue-400 hover:text-blue-300 rounded-md border border-white/10 hover:border-blue-400/50">
                                            <Edit2 className="w-4 h-4" />
                                        </button>
                                        <button onClick={() => handleDelete(assignment.id)} className="p-1.5 bg-dark-700 text-red-400 hover:text-red-300 rounded-md border border-white/10 hover:border-red-400/50">
                                            <Trash2 className="w-4 h-4" />
                                        </button>
                                    </div>
                                )}
                                
                                <h3 className="text-xl font-bold text-white mb-2 pr-12">{assignment.title}</h3>
                                <p className="text-sm text-gray-400 mb-4 flex-grow">{assignment.description}</p>
                                
                                <div className="space-y-4 mt-auto">
                                    <div className="flex justify-between items-center text-xs pt-4 border-t border-white/10">
                                        <span className="text-gray-300">By: <span className="text-secondary font-medium">{assignment.faculty?.name || 'Faculty'}</span></span>
                                        <span className="flex items-center text-primary bg-primary/10 px-2 py-1 rounded-md">
                                            <Calendar className="w-3 h-3 mr-1" />
                                            {new Date(assignment.deadline).toLocaleString()}
                                        </span>
                                    </div>
                                    
                                    {!isFacultyOrAdmin && (
                                        <button 
                                            onClick={() => handleStudentSubmit(assignment.id)}
                                            className={`w-full py-2 rounded-lg font-medium flex justify-center items-center transition-all ${isSubmitted ? 'bg-green-500/20 text-green-400 border border-green-500/30 hover:bg-green-500/30' : 'bg-primary/20 text-primary border border-primary/30 hover:bg-primary/40 shadow-[0_0_10px_rgba(168,85,247,0.2)]'}`}
                                        >
                                            {isSubmitted ? (
                                                <><CheckCircle className="w-4 h-4 mr-2" /> Submitted</>
                                            ) : (
                                                <><Upload className="w-4 h-4 mr-2" /> Submit Assignment</>
                                            )}
                                        </button>
                                    )}
                                </div>
                            </div>
                        )
                    })}
                </div>
            )}

            <Modal isOpen={isModalOpen} onClose={() => setIsModalOpen(false)} title={editingId ? "Edit Assignment" : "Add Assignment"}>
                <form onSubmit={handleSubmit} className="space-y-4">
                    <div>
                        <label className="block text-sm font-medium text-gray-300 mb-1">Class (Subject / Section)</label>
                        <select
                            required
                            value={formData.subjectId && formData.sectionId ? JSON.stringify({ subjectId: formData.subjectId, sectionId: formData.sectionId }) : ''}
                            onChange={e => {
                                if (!e.target.value) { setFormData({ ...formData, subjectId: '', sectionId: '' }); return; }
                                const { subjectId, sectionId } = JSON.parse(e.target.value);
                                setFormData({ ...formData, subjectId, sectionId });
                            }}
                            className="w-full bg-dark-900 border border-white/10 rounded-lg p-2.5 text-white focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary transition-all"
                        >
                            <option value="">Select Subject / Section</option>
                            {myClasses.map((c, i) => (
                                <option key={i} value={JSON.stringify({ subjectId: c.subjectId, sectionId: c.sectionId })}>
                                    {c.subjectCode} — {c.subjectName} ({c.sectionName})
                                </option>
                            ))}
                        </select>
                        {myClasses.length === 0 && (
                            <p className="text-xs text-yellow-500/80 mt-1">No classes are allocated to you yet. Ask the admin to assign a subject/section.</p>
                        )}
                    </div>
                    <div>
                        <label className="block text-sm font-medium text-gray-300 mb-1">Title</label>
                        <input required type="text" value={formData.title} onChange={e => setFormData({...formData, title: e.target.value})} className="w-full bg-dark-900 border border-white/10 rounded-lg p-2.5 text-white focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary transition-all" />
                    </div>
                    <div>
                        <label className="block text-sm font-medium text-gray-300 mb-1">Description</label>
                        <textarea required rows="4" value={formData.description} onChange={e => setFormData({...formData, description: e.target.value})} className="w-full bg-dark-900 border border-white/10 rounded-lg p-2.5 text-white focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary transition-all" />
                    </div>
                    <div>
                        <label className="block text-sm font-medium text-gray-300 mb-1">Deadline</label>
                        <input required type="datetime-local" value={formData.deadline} onChange={e => setFormData({...formData, deadline: e.target.value})} className="w-full bg-dark-900 border border-white/10 rounded-lg p-2.5 text-white focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary transition-all" />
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

export default Assignments;
