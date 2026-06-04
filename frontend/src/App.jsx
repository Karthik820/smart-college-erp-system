import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { Toaster } from 'react-hot-toast';
import { AuthProvider, useAuth } from './context/AuthContext';
import Sidebar from './components/Sidebar';
import Navbar from './components/Navbar';
import Landing from './pages/Landing';
import Login from './pages/Login';
import AdminLogin from './pages/AdminLogin';
import Admin from './pages/Admin';
import Register from './pages/Register';
import Dashboard from './pages/Dashboard';
import Attendance from './pages/Attendance';
import Assignments from './pages/Assignments';
import Notices from './pages/Notices';
import Events from './pages/Events';
import Placements from './pages/Placements';
import Chat from './pages/Chat';

const ProtectedRoute = ({ children }) => {
    const { user, loading } = useAuth();
    if (loading) return <div className="min-h-screen flex items-center justify-center bg-dark-900"><div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary"></div></div>;
    if (!user) return <Navigate to="/login" />;
    return children;
};

const AdminRoute = ({ children }) => {
    const { user, loading } = useAuth();
    if (loading) return <div className="min-h-screen flex items-center justify-center bg-[#07070c]"><div className="animate-spin rounded-full h-12 w-12 border-b-2 border-red-500"></div></div>;
    if (!user || user.role !== 'ADMIN') return <Navigate to="/admin-login" />;
    return children;
};

const FacultyRoute = ({ children }) => {
    const { user, loading } = useAuth();
    if (loading) return <div className="min-h-screen flex items-center justify-center bg-[#07070c]"><div className="animate-spin rounded-full h-12 w-12 border-b-2 border-cyan-400"></div></div>;
    if (!user || user.role !== 'FACULTY') return <Navigate to="/login" state={{ role: 'FACULTY' }} />;
    return children;
};

const StudentRoute = ({ children }) => {
    const { user, loading } = useAuth();
    if (loading) return <div className="min-h-screen flex items-center justify-center bg-[#07070c]"><div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary"></div></div>;
    if (!user || user.role !== 'STUDENT') return <Navigate to="/login" state={{ role: 'STUDENT' }} />;
    return children;
};

const RoleRedirectHandler = () => {
    const { user } = useAuth();
    if (user) {
        if (user.role === 'ADMIN') return <Navigate to="/admin/dashboard" replace />;
        if (user.role === 'FACULTY') return <Navigate to="/faculty/dashboard" replace />;
        if (user.role === 'STUDENT') return <Navigate to="/student/dashboard" replace />;
    }
    return <Navigate to="/login" replace />;
};

const Layout = ({ children }) => (
    <div className="flex min-h-screen bg-transparent bg-grid-pattern animate-fade-in">
        <Sidebar />
        <div className="flex-1 flex flex-col relative overflow-hidden">
            {/* Soft background blob for layout */}
            <div className="absolute top-[-10%] right-[-5%] w-[500px] h-[500px] bg-primary rounded-full mix-blend-screen filter blur-[120px] opacity-20 pointer-events-none animate-blob"></div>
            <div className="absolute bottom-[-10%] left-[-5%] w-[500px] h-[500px] bg-secondary rounded-full mix-blend-screen filter blur-[120px] opacity-20 pointer-events-none animate-blob" style={{ animationDelay: '2s' }}></div>
            
            <div className="flex-1 overflow-y-auto px-8 pb-8 z-10 relative">
                <Navbar />
                <main className="max-w-7xl mx-auto">{children}</main>
            </div>
        </div>
    </div>
);

const App = () => {
    return (
        <AuthProvider>
            <Router>
                <Toaster position="top-right" toastOptions={{ style: { background: '#1a1a1a', color: '#fff', border: '1px solid #A855F7' } }} />
                <Routes>
                    {/* Public Landing Page */}
                    <Route path="/" element={<Landing />} />
                    
                    {/* Authentication Paths */}
                    <Route path="/login" element={<Login />} />
                    <Route path="/admin-login" element={<AdminLogin />} />
                    <Route path="/register" element={<Register />} />
                    
                    {/* Admin Dashboard & Panel Area */}
                    <Route 
                        path="/admin/*" 
                        element={
                            <AdminRoute>
                                <Routes>
                                    <Route path="/dashboard" element={<Layout><Dashboard /></Layout>} />
                                    <Route path="/" element={<Admin />} />
                                    <Route path="*" element={<Navigate to="/admin/dashboard" replace />} />
                                </Routes>
                            </AdminRoute>
                        } 
                    />

                    {/* Faculty Portal Area */}
                    <Route
                        path="/faculty/*"
                        element={
                            <FacultyRoute>
                                <Layout>
                                    <Routes>
                                        <Route path="/dashboard" element={<Dashboard />} />
                                        <Route path="/attendance" element={<Attendance />} />
                                        <Route path="/assignments" element={<Assignments />} />
                                        <Route path="/notices" element={<Notices />} />
                                        <Route path="/events" element={<Events />} />
                                        <Route path="/placements" element={<Placements />} />
                                        <Route path="/chat" element={<Chat />} />
                                        <Route path="*" element={<Navigate to="/faculty/dashboard" replace />} />
                                    </Routes>
                                </Layout>
                            </FacultyRoute>
                        }
                    />

                    {/* Student Portal Area */}
                    <Route
                        path="/student/*"
                        element={
                            <StudentRoute>
                                <Layout>
                                    <Routes>
                                        <Route path="/dashboard" element={<Dashboard />} />
                                        <Route path="/attendance" element={<Attendance />} />
                                        <Route path="/assignments" element={<Assignments />} />
                                        <Route path="/notices" element={<Notices />} />
                                        <Route path="/events" element={<Events />} />
                                        <Route path="/placements" element={<Placements />} />
                                        <Route path="/chat" element={<Chat />} />
                                        <Route path="*" element={<Navigate to="/student/dashboard" replace />} />
                                    </Routes>
                                </Layout>
                            </StudentRoute>
                        }
                    />

                    {/* Fallback to dashboard based on role */}
                    <Route
                        path="/*"
                        element={
                            <ProtectedRoute>
                                <RoleRedirectHandler />
                            </ProtectedRoute>
                        }
                    />
                </Routes>
            </Router>
        </AuthProvider>
    );
};

export default App;

