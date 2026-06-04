import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';
import { 
  Users, 
  User,
  BookOpen, 
  Bell, 
  Calendar, 
  Loader2, 
  Percent, 
  Award, 
  AlertTriangle,
  Building,
  TrendingUp,
  MapPin,
  ClipboardList
} from 'lucide-react';
import { Link } from 'react-router-dom';

const StatCard = ({ title, value, icon: Icon, iconClass }) => (
    <div className="glass p-6 rounded-2xl flex items-center justify-between hover:-translate-y-2 hover:shadow-[0_0_20px_rgba(168,85,247,0.2)] transition-all duration-300 group border border-white/5">
        <div>
            <p className="text-gray-400 text-sm font-medium">{title}</p>
            <h3 className="text-3xl font-bold text-white mt-1">{value}</h3>
        </div>
        <div className="w-12 h-12 rounded-xl flex items-center justify-center bg-dark-800 border border-white/5 group-hover:shadow-[0_0_15px_rgba(168,85,247,0.4)] transition-all duration-300">
            <Icon className={`w-6 h-6 ${iconClass}`} />
        </div>
    </div>
);


const Dashboard = () => {
    const { user } = useAuth();
    const [loading, setLoading] = useState(true);
    const rolePrefix = user ? `/${user.role.toLowerCase()}` : '';
    const [metrics, setMetrics] = useState(null);

    useEffect(() => {
        const fetchDashboardData = async () => {
            if (!user) return;
            setLoading(true);
            try {
                let url = '/dashboard';
                if (user.role === 'ADMIN') url = '/dashboard/admin';
                else if (user.role === 'FACULTY') url = '/dashboard/faculty';
                else if (user.role === 'STUDENT') url = '/dashboard/student';

                const res = await api.get(url);
                setMetrics(res.data);
            } catch (error) {
                console.error("Failed to load dashboard data");
            } finally {
                setLoading(false);
            }
        };
        fetchDashboardData();
    }, [user]);

    if (loading) {
        return (
            <div className="flex justify-center items-center h-96">
                <Loader2 className="w-10 h-10 animate-spin text-primary" />
            </div>
        );
    }

    return (
        <div className="space-y-8 animate-fade-in">
            {/* Header banner */}
            <div className="flex justify-between items-center border-b border-white/5 pb-5">
                <div>
                    <h2 className="text-3xl font-extrabold text-white">
                        Welcome back, <span className="neon-text">{user?.name}</span>! 👋
                    </h2>
                    <p className="text-gray-400 text-xs mt-1">Here is the active summary of your portal dashboard.</p>
                </div>
                <div className="px-3.5 py-1.5 rounded-full bg-primary/10 border border-primary/20 text-xs font-semibold text-primary">
                    Role: {user?.role}
                </div>
            </div>

            {/* --- ADMIN DASHBOARD --- */}
            {user?.role === 'ADMIN' && metrics && (
                <div className="space-y-8">
                    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-5 gap-6">
                        <StatCard title="Total Students" value={metrics.totalStudents} icon={Users} iconClass="text-primary" />
                        <StatCard title="Total Faculty" value={metrics.totalFaculty} icon={User} iconClass="text-cyan-400" />
                        <StatCard title="Departments" value={metrics.totalDepartments} icon={Building} iconClass="text-pink-400" />
                        <StatCard title="Global Attendance" value={`${Math.round(metrics.globalAttendancePercentage)}%`} icon={Percent} iconClass="text-green-400" />
                        <StatCard title="Placements Active" value={metrics.placementOpportunities} icon={Award} iconClass="text-yellow-400" />
                    </div>

                    <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
                        {/* Students by Department */}
                        <div className="glass p-6 rounded-2xl border-white/5 space-y-4">
                            <h3 className="text-lg font-bold text-white mb-2">Students by Department</h3>
                            <div className="space-y-4">
                                {Object.entries(metrics.studentsByDepartment || {}).map(([dept, count]) => (
                                    <div key={dept} className="space-y-1">
                                        <div className="flex justify-between text-xs font-semibold text-gray-400">
                                            <span>{dept} Department</span>
                                            <span className="text-white font-bold">{count} Students</span>
                                        </div>
                                        <div className="h-2 bg-dark-900 rounded-full overflow-hidden">
                                            <div className="h-full bg-primary rounded-full" style={{ width: `${Math.min(100, (count / 20) * 100)}%` }}></div>
                                        </div>
                                    </div>
                                ))}
                                {Object.keys(metrics.studentsByDepartment || {}).length === 0 && (
                                    <div className="text-xs text-gray-500 text-center py-6">No students seeded yet. Go to Admin &gt; Student Directory to add them.</div>
                                )}
                            </div>
                        </div>

                        {/* Quick admin controls */}
                        <div className="glass p-6 rounded-2xl border-white/5 space-y-4">
                            <h3 className="text-lg font-bold text-white mb-2">Quick Administration Controls</h3>
                            <div className="grid grid-cols-2 gap-4">
                                <Link to="/admin" className="p-4 bg-dark-800 border border-white/5 rounded-xl text-center hover:border-red-500/50 hover:shadow-[0_0_15px_rgba(239,68,68,0.15)] transition-all">
                                    <Building className="w-5 h-5 mx-auto mb-2 text-red-400" />
                                    <span className="text-xs font-bold text-gray-200">Manage College</span>
                                </Link>
                                <Link to="/admin" className="p-4 bg-dark-800 border border-white/5 rounded-xl text-center hover:border-red-500/50 hover:shadow-[0_0_15px_rgba(239,68,68,0.15)] transition-all">
                                    <Users className="w-5 h-5 mx-auto mb-2 text-red-400" />
                                    <span className="text-xs font-bold text-gray-200">Manage Students</span>
                                </Link>
                            </div>
                        </div>
                    </div>
                </div>
            )}

            {/* --- FACULTY DASHBOARD --- */}
            {user?.role === 'FACULTY' && metrics && (
                <div className="space-y-8">
                    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
                        <StatCard title="Assigned Classes" value={metrics.assignedClassesCount} icon={ClipboardList} iconClass="text-cyan-400" />
                        <StatCard title="Active Alerts" value={metrics.activeAlertsCount} icon={AlertTriangle} iconClass="text-red-500" />
                        <StatCard title="Pending Submissions" value={metrics.pendingSubmissionsCount} icon={BookOpen} iconClass="text-purple-400" />
                        <StatCard title="Classes Avg Attendance" value={`${Math.round(metrics.averageAttendancePercentage)}%`} icon={Percent} iconClass="text-green-400" />
                    </div>

                    <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
                        {/* Classes list */}
                        <div className="lg:col-span-2 glass p-6 rounded-2xl border-white/5 space-y-4">
                            <h3 className="text-lg font-bold text-white border-b border-white/10 pb-2">Your Assigned Subjects</h3>
                            <div className="space-y-4">
                                {metrics.classesAssigned?.map((c, i) => (
                                    <div key={i} className="flex justify-between items-center p-4 rounded-xl bg-dark-800/40 border border-white/5 hover:border-primary/30 transition-all">
                                        <div>
                                            <div className="text-sm font-bold text-white">{c.subjectCode} - {c.subjectName}</div>
                                            <div className="text-xs text-gray-500 mt-1">Section: {c.sectionName} | Branch: {c.departmentCode}</div>
                                        </div>
                                        <Link to={`${rolePrefix}/attendance`} className="px-3 py-1.5 bg-primary/20 text-primary border border-primary/30 hover:bg-primary/30 rounded-lg text-xs font-bold transition-all">
                                            Mark Attendance
                                        </Link>
                                    </div>
                                ))}
                                {(!metrics.classesAssigned || metrics.classesAssigned.length === 0) && (
                                    <div className="text-xs text-gray-500 text-center py-6">You have no subject assignments. Please contact the administrator.</div>
                                )}
                            </div>
                        </div>

                        {/* Defaulter Alert Flag */}
                        <div className="glass p-6 rounded-2xl border-red-500/20 bg-red-950/5 relative overflow-hidden flex flex-col justify-between">
                            <div className="absolute top-0 right-0 w-32 h-32 bg-red-500 rounded-full mix-blend-screen filter blur-[80px] opacity-10 pointer-events-none"></div>
                            <div className="space-y-4 relative z-10">
                                <div className="flex items-center space-x-2 text-red-500">
                                    <AlertTriangle className="w-6 h-6" />
                                    <h3 className="text-lg font-bold">Attendance Alerts</h3>
                                </div>
                                <p className="text-xs text-gray-400 leading-relaxed">
                                    There are currently <span className="text-red-500 font-bold text-sm">{metrics.activeAlertsCount}</span> student records on the defaulter list.
                                </p>
                            </div>
                            <Link to={`${rolePrefix}/attendance`} className="mt-6 w-full text-center py-3 bg-red-950/40 border border-red-800/40 hover:bg-red-800/40 text-red-400 rounded-xl text-xs font-bold transition-all relative z-10">
                                Open Defaulters Drawer
                            </Link>
                        </div>
                    </div>
                </div>
            )}

            {/* --- STUDENT DASHBOARD --- */}
            {user?.role === 'STUDENT' && metrics && (
                <div className="space-y-8">
                    {/* Defaulter warning banner */}
                    {metrics.isDefaulter && (
                        <div className="p-4 bg-red-500/10 border border-red-500/30 text-red-400 rounded-2xl flex items-center space-x-3 shadow-[0_0_15px_rgba(239,68,68,0.2)] animate-pulse">
                            <AlertTriangle className="w-6 h-6 shrink-0" />
                            <div>
                                <div className="font-bold text-sm">Attendance Alert Defaulter Flagged</div>
                                <p className="text-xs text-red-400/80 mt-0.5">Your attendance in one or more subjects is below 35%. A warning alert has been sent. Please contact faculty.</p>
                            </div>
                        </div>
                    )}

                    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
                        <StatCard title="Overall Attendance" value={`${Math.round(metrics.overallAttendancePercentage)}%`} icon={Percent} iconClass="text-primary" />
                        <StatCard title="Assignments Due" value={metrics.assignmentsDue} icon={ClipboardList} iconClass="text-purple-400" />
                        <StatCard title="Upcoming Events" value={metrics.upcomingEventsCount} icon={Calendar} iconClass="text-cyan-400" />
                        <StatCard title="Placements Logs" value={metrics.placementOpportunitiesCount} icon={Award} iconClass="text-yellow-400" />
                    </div>

                    <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
                        {/* Subject breakdown */}
                        <div className="lg:col-span-2 glass p-6 rounded-2xl border-white/5 space-y-4">
                            <h3 className="text-lg font-bold text-white border-b border-white/10 pb-2">Subject Wise Attendance</h3>
                            <div className="space-y-4">
                                {Object.entries(metrics.subjectWiseAttendance || {}).map(([subj, percent]) => (
                                    <div key={subj} className="space-y-1">
                                        <div className="flex justify-between text-xs font-semibold">
                                            <span className="text-gray-300">{subj}</span>
                                            <span className={`font-black ${percent < 35 ? 'text-red-500' : percent < 75 ? 'text-yellow-500' : 'text-green-500'}`}>
                                                {Math.round(percent)}%
                                            </span>
                                        </div>
                                        <div className="h-2 bg-dark-900 rounded-full overflow-hidden border border-white/5">
                                            <div 
                                                className={`h-full rounded-full transition-all duration-300 ${percent < 35 ? 'bg-red-500' : percent < 75 ? 'bg-yellow-500' : 'bg-green-500'}`} 
                                                style={{ width: `${percent}%` }}
                                            />
                                        </div>
                                    </div>
                                ))}
                                {Object.keys(metrics.subjectWiseAttendance || {}).length === 0 && (
                                    <div className="text-xs text-gray-500 text-center py-6">No attendance logs available.</div>
                                )}
                            </div>
                        </div>

                        {/* Next event deadline */}
                        <div className="glass p-6 rounded-2xl border-white/5 relative overflow-hidden flex flex-col justify-between">
                            <div className="absolute top-0 right-0 w-32 h-32 bg-primary rounded-full mix-blend-screen filter blur-[80px] opacity-10 pointer-events-none"></div>
                            <div className="space-y-4 relative z-10">
                                <h3 className="text-lg font-bold text-white border-b border-white/10 pb-2">Quick Actions</h3>
                                <div className="space-y-3">
                                    <Link to={`${rolePrefix}/attendance`} className="w-full flex items-center justify-between p-3 bg-dark-800 border border-white/5 rounded-xl hover:border-primary/50 text-xs font-bold text-gray-200 transition-all">
                                        <span>View Attendance Log</span>
                                        <Percent className="w-4 h-4 text-primary" />
                                    </Link>
                                    <Link to={`${rolePrefix}/assignments`} className="w-full flex items-center justify-between p-3 bg-dark-800 border border-white/5 rounded-xl hover:border-primary/50 text-xs font-bold text-gray-200 transition-all">
                                        <span>Submit Assignments</span>
                                        <ClipboardList className="w-4 h-4 text-primary" />
                                    </Link>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
};

export default Dashboard;

