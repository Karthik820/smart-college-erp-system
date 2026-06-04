import React from 'react';
import { NavLink } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { LayoutDashboard, BookOpen, CheckSquare, Bell, Calendar, Briefcase, MessageSquare, LogOut } from 'lucide-react';

const Sidebar = () => {
    const { user, logout } = useAuth();
    const role = user?.role?.toLowerCase() || 'student';

    const getNavItems = () => {
        if (role === 'admin') {
            return [
                { name: 'Dashboard', path: '/admin/dashboard', icon: LayoutDashboard },
                { name: 'Admin Panel', path: '/admin', icon: BookOpen },
            ];
        }
        return [
            { name: 'Dashboard', path: `/${role}/dashboard`, icon: LayoutDashboard },
            { name: 'Attendance', path: `/${role}/attendance`, icon: CheckSquare },
            { name: 'Assignments', path: `/${role}/assignments`, icon: BookOpen },
            { name: 'Notices', path: `/${role}/notices`, icon: Bell },
            { name: 'Events', path: `/${role}/events`, icon: Calendar },
            { name: 'Placements', path: `/${role}/placements`, icon: Briefcase },
            { name: 'Chat', path: `/${role}/chat`, icon: MessageSquare },
        ];
    };

    const navItems = getNavItems();

    return (
        <aside className="w-64 glass-dark border-r border-white/5 text-white min-h-screen flex flex-col transition-all duration-300">
            <div className="p-6">
                <h1 className="text-2xl font-bold neon-text">Smart College</h1>
                <p className="text-xs text-gray-400 mt-1 uppercase tracking-wider">{user?.role}</p>
            </div>
            
            <nav className="flex-1 px-4 space-y-2 mt-4">
                {navItems.map((item) => (
                    <NavLink
                        key={item.name}
                        to={item.path}
                        className={({ isActive }) =>
                            `flex items-center space-x-3 px-4 py-3 rounded-xl transition-all duration-300 ${
                                isActive
                                    ? 'bg-gradient-to-r from-primary to-secondary text-white shadow-[0_0_15px_rgba(168,85,247,0.5)]'
                                    : 'text-gray-400 hover:bg-white/5 hover:text-white hover:shadow-[0_0_10px_rgba(255,255,255,0.05)]'
                            }`
                        }
                    >
                        <item.icon className="w-5 h-5" />
                        <span className="font-medium">{item.name}</span>
                    </NavLink>
                ))}
            </nav>

            <div className="p-4 mt-auto">
                <button
                    onClick={logout}
                    className="flex items-center space-x-3 w-full px-4 py-3 text-red-400 hover:bg-red-500/20 hover:shadow-[0_0_15px_rgba(248,113,113,0.3)] rounded-xl transition-all duration-300"
                >
                    <LogOut className="w-5 h-5" />
                    <span className="font-medium">Logout</span>
                </button>
            </div>
        </aside>
    );
};

export default Sidebar;
