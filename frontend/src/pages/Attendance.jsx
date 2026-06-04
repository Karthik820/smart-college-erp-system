import React, { useState, useEffect } from 'react';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import { 
  Loader2, 
  Check, 
  X, 
  Calendar, 
  BookOpen, 
  Users, 
  AlertTriangle, 
  Mail, 
  MessageSquare, 
  Phone, 
  Percent, 
  User 
} from 'lucide-react';
import toast from 'react-hot-toast';

const Attendance = () => {
    const { user } = useAuth();
    const [loading, setLoading] = useState(false);
    
    // Core selection states
    const [myClasses, setMyClasses] = useState([]);
    const [selectedClass, setSelectedClass] = useState(''); // Stores JSON string of {subjectId, sectionId}
    const [selectedDate, setSelectedDate] = useState(new Date().toISOString().split('T')[0]);
    
    // Class marking states
    const [studentsList, setStudentsList] = useState([]); // array of { studentUserId, name, usn, status: 'PRESENT'|'ABSENT', recordId }
    const [hasMarked, setHasMarked] = useState(false); // does attendance exist for today?

    // Defaulters Alert State (Faculty only)
    const [defaulters, setDefaulters] = useState([]);
    const [loadingAlerts, setLoadingAlerts] = useState(false);

    // Student Analytics State
    const [analytics, setAnalytics] = useState(null);

    const isFaculty = user?.role === 'FACULTY' || user?.role === 'ADMIN';

    useEffect(() => {
        if (!user) return;

        if (isFaculty) {
            fetchFacultyClasses();
            fetchDefaulterAlerts();
        } else {
            fetchStudentAnalytics();
        }
    }, [user]);

    // --- FACULTY LOGIC ---
    const fetchFacultyClasses = async () => {
        try {
            const res = await api.get('/dashboard/faculty');
            setMyClasses(res.data.classesAssigned || []);
        } catch (err) {
            toast.error('Failed to load assigned classes.');
        }
    };

    const fetchDefaulterAlerts = async () => {
        setLoadingAlerts(true);
        try {
            const res = await api.get('/alerts/faculty');
            setDefaulters(res.data || []);
        } catch (err) {
            console.error(err);
        } finally {
            setLoadingAlerts(false);
        }
    };

    const handleLoadClassList = async () => {
        if (!selectedClass) {
            toast.error('Please select a class first.');
            return;
        }

        setLoading(true);
        try {
            const { subjectId, sectionId } = JSON.parse(selectedClass);

            // 1. Get marked attendance records for this date
            const resMarked = await api.get(`/attendance/filter?sectionId=${sectionId}&subjectId=${subjectId}&date=${selectedDate}`);
            
            // 2. Get all students allocated to this section
            const resAllStudents = await api.get('/admin/students');
            const sectionStudents = resAllStudents.data.filter(s => s.section?.id === sectionId);

            if (resMarked.data.length > 0) {
                // Attendance is already marked, map it
                const mapped = sectionStudents.map(student => {
                    const record = resMarked.data.find(m => m.student?.id === student.user?.id);
                    return {
                        studentUserId: student.user?.id,
                        name: student.fullName,
                        usn: student.usn,
                        status: record ? record.status : 'PRESENT',
                        recordId: record ? record.id : null
                    };
                });
                setStudentsList(mapped);
                setHasMarked(true);
            } else {
                // No attendance marked for this date yet, default to PRESENT
                const mapped = sectionStudents.map(student => ({
                    studentUserId: student.user?.id,
                    name: student.fullName,
                    usn: student.usn,
                    status: 'PRESENT',
                    recordId: null
                }));
                setStudentsList(mapped);
                setHasMarked(false);
            }
        } catch (err) {
            toast.error('Failed to load class list.');
        } finally {
            setLoading(false);
        }
    };

    const toggleStatus = (studentUserId) => {
        setStudentsList(studentsList.map(s => {
            if (s.studentUserId === studentUserId) {
                return { ...s, status: s.status === 'PRESENT' ? 'ABSENT' : 'PRESENT' };
            }
            return s;
        }));
    };

    const handleBulkToggle = (status) => {
        setStudentsList(studentsList.map(s => ({ ...s, status })));
    };

    const handleSaveAttendance = async () => {
        if (studentsList.length === 0) return;
        setLoading(true);
        try {
            const { subjectId, sectionId } = JSON.parse(selectedClass);
            const payload = {
                subjectId,
                sectionId,
                date: selectedDate,
                records: studentsList.map(s => ({
                    studentId: s.studentUserId,
                    status: s.status
                }))
            };

            await api.post('/attendance/submit', payload);
            toast.success('Attendance records saved successfully!');
            fetchDefaulterAlerts(); // Refresh alerts list
            handleLoadClassList(); // Reload class list
        } catch (err) {
            toast.error('Failed to save attendance.');
        } finally {
            setLoading(false);
        }
    };

    // --- ALERTS TRIGGER ACTIONS ---
    const handleAlertAction = async (type, alertId) => {
        try {
            let res;
            if (type === 'warning') {
                res = await api.post(`/alerts/${alertId}/warning`);
                toast.success('Warning letter generated & emailed to student!');
            } else if (type === 'sms') {
                res = await api.post(`/alerts/${alertId}/sms`);
                toast.success('Defaulter SMS warning dispatched to parent!');
            } else if (type === 'call') {
                res = await api.post(`/alerts/${alertId}/call`);
                toast.success('Automated parental warning call queued!');
            }
            fetchDefaulterAlerts();
        } catch (err) {
            toast.error(err.response?.data?.message || 'Failed to dispatch alert.');
        }
    };

    // --- STUDENT LOGIC ---
    const fetchStudentAnalytics = async () => {
        setLoading(true);
        try {
            const res = await api.get(`/attendance/student/${user.id}/analytics`);
            setAnalytics(res.data);
        } catch (err) {
            toast.error('Failed to load attendance analytics.');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="space-y-8 animate-fade-in">
            {/* Page Header */}
            <div>
                <h1 className="text-3xl font-extrabold tracking-tight neon-text">Attendance Portal</h1>
                <p className="text-gray-400 text-sm mt-1">Track lecture attendance and manage parental alert monitoring.</p>
            </div>

            {/* FACULTY PORTAL LAYOUT */}
            {isFaculty && (
                <div className="grid lg:grid-cols-3 gap-8">
                    {/* Left Column: Marking Panel */}
                    <div className="lg:col-span-2 space-y-6">
                        <div className="glass p-6 rounded-2xl border-white/5 space-y-4">
                            <h2 className="text-xl font-bold flex items-center space-x-2">
                                <Users className="w-5 h-5 text-primary" />
                                <span>Lecture Selector</span>
                            </h2>
                            <div className="grid sm:grid-cols-3 gap-4 items-end">
                                <div>
                                    <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Lecture Slot</label>
                                    <select 
                                        value={selectedClass} 
                                        onChange={e => setSelectedClass(e.target.value)}
                                        className="w-full bg-[#111] border border-white/10 rounded-xl p-3 text-xs text-white focus:outline-none"
                                    >
                                        <option value="">Select Subject/Section</option>
                                        {myClasses.map((c, i) => (
                                            <option key={i} value={JSON.stringify({ subjectId: c.subjectId, sectionId: c.sectionId })}>
                                                {c.subjectCode} ({c.sectionName})
                                            </option>
                                        ))}
                                    </select>
                                </div>
                                <div>
                                    <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Lecture Date</label>
                                    <input 
                                        type="date" 
                                        value={selectedDate} 
                                        onChange={e => setSelectedDate(e.target.value)}
                                        className="w-full bg-[#111] border border-white/10 rounded-xl p-3 text-xs text-white focus:outline-none"
                                    />
                                </div>
                                <button 
                                    onClick={handleLoadClassList}
                                    className="w-full px-4 py-3 bg-gradient-to-r from-primary to-secondary rounded-xl text-xs font-bold shadow-[0_0_15px_rgba(168,85,247,0.3)] transition-all hover:scale-[1.02]"
                                >
                                    Load Class List
                                </button>
                            </div>
                        </div>

                        {studentsList.length > 0 && (
                            <div className="glass p-6 rounded-2xl border-white/5 space-y-4">
                                <div className="flex flex-col sm:flex-row justify-between sm:items-center gap-4">
                                    <div>
                                        <h3 className="text-lg font-bold">Class List</h3>
                                        <p className="text-xs text-gray-400">Mark student presence for this session.</p>
                                    </div>
                                    <div className="flex gap-2">
                                        <button onClick={() => handleBulkToggle('PRESENT')} className="px-3 py-1.5 bg-green-950 text-green-400 border border-green-800/40 text-xs font-semibold rounded-lg hover:bg-green-900/20">
                                            Mark All Present
                                        </button>
                                        <button onClick={() => handleBulkToggle('ABSENT')} className="px-3 py-1.5 bg-red-950 text-red-400 border border-red-800/40 text-xs font-semibold rounded-lg hover:bg-red-900/20">
                                            Mark All Absent
                                        </button>
                                    </div>
                                </div>

                                <div className="overflow-x-auto border border-white/5 rounded-xl">
                                    <table className="w-full text-left">
                                        <thead className="bg-white/5 text-gray-400 text-xs uppercase">
                                          <tr>
                                            <th className="p-4">Student Name</th>
                                            <th className="p-4">USN</th>
                                            <th className="p-4 text-center">Status</th>
                                          </tr>
                                        </thead>
                                        <tbody className="text-sm">
                                          {studentsList.map(st => (
                                            <tr key={st.studentUserId} className="border-b border-white/5 hover:bg-white/5 transition-colors">
                                              <td className="p-4 font-semibold text-white">{st.name}</td>
                                              <td className="p-4 font-mono text-gray-400">{st.usn}</td>
                                              <td className="p-4 flex justify-center">
                                                <button 
                                                    onClick={() => toggleStatus(st.studentUserId)}
                                                    className={`px-3 py-1.5 rounded-lg flex items-center space-x-1.5 text-xs font-bold transition-all ${st.status === 'PRESENT' ? 'bg-green-500/20 text-green-400 border border-green-500/40 shadow-[0_0_10px_rgba(34,197,94,0.15)]' : 'bg-red-500/20 text-red-400 border border-red-500/40 shadow-[0_0_10px_rgba(239,68,68,0.15)]'}`}
                                                >
                                                    {st.status === 'PRESENT' ? <Check className="w-3.5 h-3.5" /> : <X className="w-3.5 h-3.5" />}
                                                    <span>{st.status}</span>
                                                </button>
                                              </td>
                                            </tr>
                                          ))}
                                        </tbody>
                                    </table>
                                </div>

                                <div className="flex justify-between items-center pt-4 border-t border-white/5">
                                    <span className="text-xs text-gray-500">
                                        {hasMarked ? '⚠️ Updates will overwrite existing logs for this date.' : '🆕 Fresh marking session.'}
                                    </span>
                                    <button 
                                        onClick={handleSaveAttendance}
                                        disabled={loading}
                                        className="px-6 py-3 bg-gradient-to-r from-primary to-secondary text-white rounded-xl text-xs font-bold shadow-[0_0_15px_rgba(168,85,247,0.4)] disabled:opacity-50 flex items-center"
                                    >
                                        {loading && <Loader2 className="w-3.5 h-3.5 animate-spin mr-2" />}
                                        <span>Save Session Attendance</span>
                                    </button>
                                </div>
                            </div>
                        )}
                    </div>

                    {/* Right Column: Attendance Monitor Alerts Drawer */}
                    <div className="space-y-6">
                        <div className="glass p-6 rounded-2xl border-red-500/20 space-y-4">
                            <h2 className="text-xl font-bold text-red-500 flex items-center space-x-2">
                                <AlertTriangle className="w-5 h-5" />
                                <span>Defaulter Monitor (&lt;35%)</span>
                            </h2>
                            <p className="text-xs text-gray-500 leading-relaxed">
                                Students with critically low attendance. Use alert buttons to trigger automatic parental SMS, calls, or warn student.
                            </p>

                            {loadingAlerts ? (
                                <div className="flex justify-center py-10">
                                    <Loader2 className="w-6 h-6 animate-spin text-red-500" />
                                </div>
                            ) : defaulters.length === 0 ? (
                                <div className="p-4 text-center border border-white/5 rounded-xl text-gray-500 text-xs">
                                    No attendance alerts currently active.
                                </div>
                            ) : (
                                <div className="space-y-4 max-h-[60vh] overflow-y-auto pr-1">
                                    {defaulters.map(def => (
                                        <div key={def.id} className="p-4 bg-red-950/10 border border-red-500/20 rounded-xl space-y-3">
                                            <div className="flex justify-between items-start">
                                                <div>
                                                    <div className="font-bold text-white text-sm">{def.student?.name}</div>
                                                    <div className="text-[10px] text-gray-400 font-mono">Subject: {def.subject?.code}</div>
                                                </div>
                                                <span className="px-2 py-0.5 bg-red-500/20 text-red-400 rounded text-xs font-black shadow-[0_0_5px_rgba(239,68,68,0.2)]">
                                                    {def.attendancePercentage.toFixed(1)}%
                                                </span>
                                            </div>

                                            {/* Action triggers */}
                                            <div className="flex justify-between items-center gap-1.5 pt-2 border-t border-white/5">
                                                <button 
                                                    onClick={() => handleAlertAction('warning', def.id)}
                                                    title="Send Warning Email"
                                                    className={`flex-1 p-2 rounded-lg text-xs font-semibold flex items-center justify-center space-x-1 transition-all ${def.warningSent ? 'bg-green-950/20 text-green-400 border border-green-800/30' : 'bg-dark-800 hover:bg-dark-700 text-gray-300 border border-white/10'}`}
                                                >
                                                    <Mail className="w-3.5 h-3.5" />
                                                    <span>Warn</span>
                                                </button>
                                                <button 
                                                    onClick={() => handleAlertAction('sms', def.id)}
                                                    title="SMS Parent"
                                                    className={`flex-1 p-2 rounded-lg text-xs font-semibold flex items-center justify-center space-x-1 transition-all ${def.parentSmsSent ? 'bg-green-950/20 text-green-400 border border-green-800/30' : 'bg-dark-800 hover:bg-dark-700 text-gray-300 border border-white/10'}`}
                                                >
                                                    <MessageSquare className="w-3.5 h-3.5" />
                                                    <span>SMS</span>
                                                </button>
                                                <button 
                                                    onClick={() => handleAlertAction('call', def.id)}
                                                    title="Call Parent"
                                                    className={`flex-1 p-2 rounded-lg text-xs font-semibold flex items-center justify-center space-x-1 transition-all ${def.parentCallInitiated ? 'bg-green-950/20 text-green-400 border border-green-800/30' : 'bg-dark-800 hover:bg-dark-700 text-gray-300 border border-white/10'}`}
                                                >
                                                    <Phone className="w-3.5 h-3.5" />
                                                    <span>Call</span>
                                                </button>
                                            </div>
                                        </div>
                                    ))}
                                </div>
                            )}
                        </div>
                    </div>
                </div>
            )}

            {/* STUDENT PORTAL LAYOUT */}
            {!isFaculty && analytics && (
                <div className="grid md:grid-cols-3 gap-8">
                    {/* Overall Summary Card */}
                    <div className="glass p-8 rounded-2xl border-white/5 flex flex-col items-center justify-center text-center space-y-4 relative">
                        <div className="p-3 bg-primary/20 rounded-full border border-primary/40 text-primary">
                            <Percent className="w-8 h-8" />
                        </div>
                        <div>
                            <div className="text-4xl font-extrabold neon-text">
                                {analytics.attendancePercentage.toFixed(1)}%
                            </div>
                            <div className="text-sm font-semibold uppercase tracking-wider text-gray-500 mt-2">Overall Attendance</div>
                        </div>

                        {analytics.attendancePercentage < 75 ? (
                            <div className="p-3 bg-yellow-500/10 border border-yellow-500/30 text-yellow-400 rounded-xl text-xs flex items-center space-x-2 shadow-[0_0_10px_rgba(234,179,8,0.15)]">
                                <AlertTriangle className="w-4 h-4 shrink-0" />
                                <span>Attendance is below the required 75% threshold!</span>
                            </div>
                        ) : (
                            <div className="p-3 bg-green-500/10 border border-green-500/30 text-green-400 rounded-xl text-xs flex items-center space-x-2 shadow-[0_0_10px_rgba(34,197,94,0.15)]">
                                <Check className="w-4 h-4 shrink-0" />
                                <span>Excellent. Your attendance is in the safe zone.</span>
                            </div>
                        )}

                        <div className="grid grid-cols-2 gap-4 w-full pt-4 border-t border-white/5">
                            <div className="text-center">
                                <div className="text-lg font-bold text-white">{analytics.presentClasses}</div>
                                <div className="text-xs text-gray-500">Present Classes</div>
                            </div>
                            <div className="text-center">
                                <div className="text-lg font-bold text-white">{analytics.absentClasses}</div>
                                <div className="text-xs text-gray-500">Absent Classes</div>
                            </div>
                        </div>
                    </div>

                    {/* Subject Wise breakdown */}
                    <div className="md:col-span-2 glass p-8 rounded-2xl border-white/5 space-y-6">
                        <h3 className="text-xl font-bold flex items-center space-x-2">
                            <BookOpen className="w-5 h-5 text-primary" />
                            <span>Subject Breakdown</span>
                        </h3>

                        <div className="space-y-4">
                            {Object.entries(analytics.subjectWisePercentage).map(([subj, percent]) => (
                                <div key={subj} className="space-y-2">
                                    <div className="flex justify-between items-center text-sm">
                                        <span className="font-bold text-white">{subj}</span>
                                        <span className={`font-black ${percent < 35 ? 'text-red-500' : percent < 75 ? 'text-yellow-500' : 'text-green-500'}`}>
                                            {percent.toFixed(1)}%
                                        </span>
                                    </div>
                                    <div className="h-2.5 bg-dark-900 rounded-full overflow-hidden border border-white/5">
                                        <div 
                                            className={`h-full rounded-full transition-all duration-500 ${percent < 35 ? 'bg-red-500 shadow-[0_0_10px_rgba(239,68,68,0.5)]' : percent < 75 ? 'bg-yellow-500 shadow-[0_0_10px_rgba(234,179,8,0.5)]' : 'bg-green-500 shadow-[0_0_10px_rgba(34,197,94,0.5)]'}`}
                                            style={{ width: `${percent}%` }}
                                        />
                                    </div>
                                </div>
                            ))}
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
};

export default Attendance;
