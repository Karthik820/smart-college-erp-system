import React from 'react';
import { useAuth } from '../context/AuthContext';
import { UserCircle, Search, Bell } from 'lucide-react';

const Navbar = () => {
    const { user } = useAuth();

    return (
        <header className="glass sticky top-0 z-30 h-16 flex items-center justify-between px-6 mb-8 rounded-b-2xl border-b border-primary/20">
            <div className="flex items-center bg-dark-800/50 rounded-full px-4 py-2 w-96 border border-white/10 focus-within:border-primary focus-within:shadow-[0_0_15px_rgba(168,85,247,0.3)] transition-all">
                <Search className="w-4 h-4 text-gray-400" />
                <input
                    type="text"
                    placeholder="Search students, notices..."
                    className="bg-transparent border-none outline-none ml-2 w-full text-sm text-gray-200 placeholder-gray-500"
                />
            </div>

            <div className="flex items-center space-x-6">
                <button className="relative text-gray-400 hover:text-primary transition-colors hover:drop-shadow-[0_0_8px_rgba(168,85,247,0.8)]">
                    <Bell className="w-5 h-5" />
                    <span className="absolute top-0 right-0 w-2 h-2 bg-secondary rounded-full animate-ping"></span>
                    <span className="absolute top-0 right-0 w-2 h-2 bg-secondary rounded-full shadow-[0_0_8px_rgba(236,72,153,0.8)]"></span>
                </button>
                <div className="flex items-center space-x-3 pl-6 border-l border-white/10">
                    <div className="text-right hidden md:block">
                        <p className="text-sm font-semibold text-gray-200">{user?.name}</p>
                        <p className="text-xs text-gray-400">{user?.email}</p>
                    </div>
                    <div className="w-10 h-10 rounded-full bg-gradient-to-tr from-primary to-secondary flex items-center justify-center text-white font-bold shadow-[0_0_15px_rgba(168,85,247,0.5)]">
                        {user?.name?.charAt(0).toUpperCase()}
                    </div>
                </div>
            </div>
        </header>
    );
};

export default Navbar;
