import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { GraduationCap, Lock, Mail, Loader2, ShieldAlert } from 'lucide-react';
import toast from 'react-hot-toast';

const AdminLogin = () => {
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);
    const { login } = useAuth();
    const navigate = useNavigate();

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');
        setLoading(true);
        try {
            const userData = await login(email, password);
            if (userData.role !== 'ADMIN') {
                setError('Access denied. This portal is for Administrators only.');
                toast.error('Access denied. Admin role required.');
                localStorage.removeItem('token');
                localStorage.removeItem('role');
                localStorage.removeItem('userId');
                localStorage.removeItem('user');
            } else {
                toast.success('System Administrator Authenticated');
                navigate('/admin/dashboard');
            }
        } catch (err) {
            setError(err.response?.data?.message || 'Invalid credentials or server error.');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="min-h-screen bg-transparent bg-grid-pattern animate-fade-in flex items-center justify-center relative overflow-hidden">
            {/* Background elements */}
            <div className="absolute top-[-10%] left-[-10%] w-96 h-96 bg-primary rounded-full mix-blend-screen filter blur-[100px] opacity-20 animate-blob"></div>
            <div className="absolute top-[20%] right-[-10%] w-96 h-96 bg-secondary rounded-full mix-blend-screen filter blur-[100px] opacity-20 animate-blob" style={{ animationDelay: '2s' }}></div>
            <div className="absolute bottom-[-20%] left-[20%] w-96 h-96 bg-primary rounded-full mix-blend-screen filter blur-[100px] opacity-20 animate-blob" style={{ animationDelay: '4s' }}></div>

            <div className="relative w-full max-w-md p-8 glass-dark rounded-3xl z-10 border border-red-500/20 shadow-[0_0_40px_rgba(239,68,68,0.15)] transition-transform duration-300 hover:scale-[1.02]">
                <div className="text-center mb-8">
                    <div className="inline-flex items-center justify-center w-16 h-16 rounded-full bg-gradient-to-tr from-red-600 to-primary mb-4 shadow-[0_0_20px_rgba(239,68,68,0.5)]">
                        <ShieldAlert className="w-8 h-8 text-white" />
                    </div>
                    <h2 className="text-3xl font-bold neon-text tracking-tight text-red-500">Admin Portal</h2>
                    <p className="text-gray-400 mt-2">Sign in to Smart College Administration</p>
                </div>

                {error && (
                    <div className="bg-red-500/10 border border-red-500/50 text-red-400 p-3 rounded-xl mb-6 text-sm text-center shadow-[0_0_10px_rgba(248,113,113,0.2)]">
                        {error}
                    </div>
                )}

                <form onSubmit={handleSubmit} className="space-y-6">
                    <div>
                        <div className="relative">
                            <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                                <Mail className="h-5 w-5 text-gray-500" />
                            </div>
                            <input
                                type="email"
                                required
                                value={email}
                                onChange={(e) => setEmail(e.target.value)}
                                className="block w-full pl-10 pr-3 py-3 border border-white/10 rounded-xl bg-[#111] text-white placeholder-gray-500 focus:outline-none focus:ring-2 focus:ring-red-500 focus:border-transparent focus:shadow-[0_0_15px_rgba(239,68,68,0.3)] transition-all"
                                placeholder="Admin Email"
                            />
                        </div>
                    </div>
                    <div>
                        <div className="relative">
                            <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                                <Lock className="h-5 w-5 text-gray-500" />
                            </div>
                            <input
                                type="password"
                                required
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                className="block w-full pl-10 pr-3 py-3 border border-white/10 rounded-xl bg-[#111] text-white placeholder-gray-500 focus:outline-none focus:ring-2 focus:ring-red-500 focus:border-transparent focus:shadow-[0_0_15px_rgba(239,68,68,0.3)] transition-all"
                                placeholder="Admin Password"
                            />
                        </div>
                    </div>

                    <button
                        type="submit"
                        disabled={loading}
                        className="w-full flex justify-center py-3 px-4 border border-transparent rounded-xl shadow-[0_0_20px_rgba(239,68,68,0.4)] text-sm font-semibold text-white bg-gradient-to-r from-red-600 to-primary hover:shadow-[0_0_25px_rgba(239,68,68,0.6)] focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-red-500 focus:ring-offset-dark-900 transition-all duration-300 disabled:opacity-50"
                    >
                        {loading ? <Loader2 className="w-5 h-5 animate-spin" /> : 'Access Panel'}
                    </button>

                    <div className="text-center mt-6">
                        <Link to="/" className="text-gray-400 hover:text-white transition-colors text-xs">
                            &larr; Back to Landing Page
                        </Link>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default AdminLogin;
