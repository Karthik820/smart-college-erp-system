import React from 'react';
import { useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import { 
  GraduationCap, 
  BookOpen, 
  Calendar, 
  MessageSquare, 
  Award, 
  Bell, 
  ShieldAlert, 
  ArrowRight, 
  CheckCircle,
  Mail,
  Phone,
  MapPin,
  Lock
} from 'lucide-react';

const Landing = () => {
  const navigate = useNavigate();

  const handleLoginRedirect = (role) => {
    if (role === 'ADMIN') {
      navigate('/admin-login');
    } else {
      navigate('/login', { state: { role } });
    }
  };

  const fadeInUp = {
    hidden: { opacity: 0, y: 30 },
    visible: { opacity: 1, y: 0, transition: { duration: 0.6, ease: 'easeOut' } }
  };

  const staggerContainer = {
    hidden: { opacity: 0 },
    visible: {
      opacity: 1,
      transition: {
        staggerChildren: 0.15
      }
    }
  };

  const features = [
    { icon: <ShieldAlert className="w-8 h-8 text-cyan-400" />, title: 'Smart Attendance Alert', desc: 'Real-time monitoring engine alerts faculty and parents if attendance falls below 35%.' },
    { icon: <BookOpen className="w-8 h-8 text-purple-400" />, title: 'Academic Management', desc: 'Manage courses, sections, and student profiles with deep database records.' },
    { icon: <Calendar className="w-8 h-8 text-pink-400" />, title: 'Events & Placements', desc: 'Stay updated on college-wide events, hackathons, and placement drives.' },
    { icon: <MessageSquare className="w-8 h-8 text-emerald-400" />, title: 'Integrated Chat', desc: 'Direct WebSocket-based chat channels between students and faculty.' },
    { icon: <Award className="w-8 h-8 text-yellow-400" />, title: 'Gradebook & Assignments', desc: 'Faculty can create assignments and grade student submissions directly.' },
    { icon: <Bell className="w-8 h-8 text-blue-400" />, title: 'Instant Notices', desc: 'Push global announcements or department notices to keep everyone synced.' }
  ];

  const stats = [
    { value: '5000+', label: 'Active Students' },
    { value: '250+', label: 'Expert Faculty' },
    { value: '98%', label: 'Placement Rate' },
    { value: '99.9%', label: 'Uptime SLA' }
  ];

  const testimonials = [
    { quote: "The portal changed how we manage classes. The defaulter tracking and parent alert system are lifesavers.", author: "Dr. Alan Turing", role: "CSE Department Head" },
    { quote: "Checking attendance logs and submitting assignments has never been this smooth. The dark UI is a huge bonus!", author: "Student 1", role: "CSE Undergrad" }
  ];

  return (
    <div className="min-h-screen bg-[#07070a] text-white overflow-hidden relative font-sans">
      {/* Dynamic Glowing Background Orbs */}
      <div className="absolute top-[-10%] left-[-10%] w-[500px] h-[500px] bg-primary rounded-full mix-blend-screen filter blur-[150px] opacity-25 pointer-events-none animate-blob"></div>
      <div className="absolute bottom-[10%] right-[-10%] w-[600px] h-[600px] bg-secondary rounded-full mix-blend-screen filter blur-[150px] opacity-20 pointer-events-none animate-blob" style={{ animationDelay: '3s' }}></div>
      <div className="absolute top-[40%] left-[30%] w-[400px] h-[400px] bg-cyan-600 rounded-full mix-blend-screen filter blur-[150px] opacity-15 pointer-events-none animate-blob" style={{ animationDelay: '6s' }}></div>

      {/* Grid Overlay */}
      <div className="absolute inset-0 bg-[linear-gradient(to_right,#80808012_1px,transparent_1px),linear-gradient(to_bottom,#80808012_1px,transparent_1px)] bg-[size:40px_40px] pointer-events-none"></div>

      {/* Header / Navbar */}
      <header className="relative z-50 max-w-7xl mx-auto px-6 py-6 flex justify-between items-center border-b border-white/5 bg-black/25 backdrop-blur-md">
        <div className="flex items-center space-x-3 cursor-pointer" onClick={() => navigate('/')}>
          <div className="p-2 bg-gradient-to-tr from-primary to-secondary rounded-xl shadow-[0_0_15px_rgba(168,85,247,0.5)]">
            <GraduationCap className="w-7 h-7 text-white" />
          </div>
          <span className="text-2xl font-bold tracking-wider bg-clip-text text-transparent bg-gradient-to-r from-primary via-purple-300 to-cyan-400">SMART COLLEGE</span>
        </div>
        <nav className="hidden md:flex space-x-8 text-sm font-medium text-gray-300">
          <a href="#about" className="hover:text-primary transition-colors">About</a>
          <a href="#features" className="hover:text-primary transition-colors">Features</a>
          <a href="#testimonials" className="hover:text-primary transition-colors">Testimonials</a>
          <a href="#contact" className="hover:text-primary transition-colors">Contact</a>
        </nav>
        <div className="flex space-x-3">
          <button 
            onClick={() => handleLoginRedirect('ADMIN')}
            className="flex items-center space-x-1 px-4 py-2 border border-white/10 rounded-xl hover:border-primary/50 text-xs font-semibold text-gray-300 hover:text-white hover:shadow-[0_0_15px_rgba(168,85,247,0.2)] transition-all duration-300"
          >
            <Lock className="w-3.5 h-3.5" />
            <span>Admin Portal</span>
          </button>
        </div>
      </header>

      {/* Hero Section */}
      <section className="relative z-10 max-w-7xl mx-auto px-6 pt-20 pb-24 text-center">
        <motion.div 
          initial="hidden" 
          animate="visible" 
          variants={fadeInUp}
          className="max-w-4xl mx-auto"
        >
          <div className="inline-flex items-center space-x-2 px-3.5 py-1.5 rounded-full bg-primary/10 border border-primary/20 text-xs font-semibold tracking-wide text-primary shadow-[0_0_15px_rgba(168,85,247,0.15)] mb-6">
            <span className="flex h-2 w-2 rounded-full bg-primary animate-pulse"></span>
            <span>Version 2.0 Live - Enterprise Grade Edition</span>
          </div>

          <h1 className="text-5xl md:text-7xl font-extrabold tracking-tight mb-8">
            Smart College <br />
            <span className="bg-clip-text text-transparent bg-gradient-to-r from-primary via-pink-400 to-cyan-400 drop-shadow-[0_0_30px_rgba(168,85,247,0.2)]">
              ERP Platform
            </span>
          </h1>

          <p className="text-lg md:text-xl text-gray-400 mb-12 max-w-2xl mx-auto leading-relaxed">
            A Modern Academic Management Ecosystem for Students, Faculty, and Administration. Experience speed, beauty, and security combined.
          </p>

          <div className="flex flex-col sm:flex-row justify-center items-center gap-5">
            <button 
              onClick={() => handleLoginRedirect('STUDENT')}
              className="w-full sm:w-auto px-8 py-4 bg-gradient-to-r from-primary to-secondary rounded-xl text-sm font-bold shadow-[0_0_25px_rgba(168,85,247,0.45)] hover:shadow-[0_0_35px_rgba(236,72,153,0.6)] hover:scale-[1.03] transition-all duration-300 flex items-center justify-center space-x-2"
            >
              <span>Student Login</span>
              <ArrowRight className="w-4 h-4" />
            </button>
            <button 
              onClick={() => handleLoginRedirect('FACULTY')}
              className="w-full sm:w-auto px-8 py-4 bg-[#111] border border-white/10 rounded-xl text-sm font-bold hover:border-cyan-400/50 hover:shadow-[0_0_25px_rgba(34,211,238,0.2)] hover:scale-[1.03] transition-all duration-300 flex items-center justify-center space-x-2"
            >
              <span>Faculty Login</span>
              <ArrowRight className="w-4 h-4 text-cyan-400" />
            </button>
            <button 
              onClick={() => handleLoginRedirect('ADMIN')}
              className="w-full sm:w-auto px-8 py-4 bg-[#111] border border-red-500/20 rounded-xl text-sm font-bold hover:border-red-500/60 hover:shadow-[0_0_25px_rgba(239,68,68,0.25)] hover:scale-[1.03] transition-all duration-300 flex items-center justify-center space-x-2"
            >
              <span>Admin Login</span>
              <Lock className="w-4 h-4 text-red-500" />
            </button>
          </div>
        </motion.div>
      </section>

      {/* Statistics Section */}
      <section className="relative z-10 max-w-7xl mx-auto px-6 py-12 border-y border-white/5 bg-black/10 backdrop-blur-sm">
        <div className="grid grid-cols-2 md:grid-cols-4 gap-8 text-center">
          {stats.map((stat, i) => (
            <div key={i} className="space-y-2">
              <div className="text-3xl md:text-5xl font-extrabold text-transparent bg-clip-text bg-gradient-to-r from-primary to-cyan-400 drop-shadow-[0_0_15px_rgba(168,85,247,0.15)]">
                {stat.value}
              </div>
              <div className="text-xs md:text-sm font-semibold tracking-wider uppercase text-gray-500">{stat.label}</div>
            </div>
          ))}
        </div>
      </section>

      {/* About Section */}
      <section id="about" className="relative z-10 max-w-7xl mx-auto px-6 py-24">
        <div className="grid md:grid-cols-2 gap-12 items-center">
          <motion.div 
            initial="hidden"
            whileInView="visible"
            viewport={{ once: true }}
            variants={fadeInUp}
            className="space-y-6"
          >
            <h2 className="text-4xl font-bold neon-text">Next-Generation ERP Experience</h2>
            <p className="text-gray-400 leading-relaxed">
              Designed for modern universities, this platform eliminates paperwork, streamlines communication, and automates core processes. Backed by high-speed server endpoints, real-time alerts, and complete database persistence.
            </p>
            <div className="space-y-3.5">
              {['100% cloud persistent databases', 'State of the art JWT refresh cycles', 'Low attendance automated parental calls', 'Comprehensive audit logs'].map((txt, idx) => (
                <div key={idx} className="flex items-center space-x-3 text-sm text-gray-300">
                  <CheckCircle className="w-5 h-5 text-primary" />
                  <span>{txt}</span>
                </div>
              ))}
            </div>
          </motion.div>
          <div className="relative group rounded-2xl overflow-hidden border border-white/10 shadow-[0_0_30px_rgba(0,0,0,0.5)]">
            <div className="absolute inset-0 bg-gradient-to-tr from-primary/20 to-cyan-500/20 mix-blend-color group-hover:scale-105 transition-transform duration-500"></div>
            <div className="bg-[#111] p-10 h-72 flex flex-col justify-between">
              <div className="flex justify-between items-start">
                <div className="p-3 bg-dark-800 rounded-xl border border-white/5 text-primary">
                  <BookOpen className="w-8 h-8" />
                </div>
                <span className="text-xs font-semibold text-gray-500 bg-white/5 px-2.5 py-1 rounded-full uppercase">Analytics</span>
              </div>
              <div className="space-y-2">
                <div className="text-xl font-bold">Comprehensive Dashboards</div>
                <p className="text-xs text-gray-400 leading-relaxed">Tailored interfaces for student grades, faculty logs, and system audit logs.</p>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Features Grid */}
      <section id="features" className="relative z-10 max-w-7xl mx-auto px-6 py-20 bg-black/10">
        <div className="text-center mb-16 space-y-4">
          <h2 className="text-4xl font-bold neon-text">Explore Features</h2>
          <p className="text-gray-400 max-w-xl mx-auto text-sm">Discover how our modular design delivers a robust, secure, and user-friendly experience.</p>
        </div>

        <motion.div 
          initial="hidden"
          whileInView="visible"
          viewport={{ once: true }}
          variants={staggerContainer}
          className="grid md:grid-cols-3 gap-8"
        >
          {features.map((feat, i) => (
            <motion.div 
              key={i} 
              variants={fadeInUp}
              className="glass p-8 rounded-2xl border-white/5 hover:border-primary/30 shadow-lg hover:shadow-[0_0_25px_rgba(168,85,247,0.15)] transition-all duration-300 hover:-translate-y-1.5 flex flex-col justify-between"
            >
              <div className="space-y-4">
                <div className="p-3 bg-white/5 rounded-xl w-fit border border-white/5">
                  {feat.icon}
                </div>
                <h3 className="text-lg font-bold">{feat.title}</h3>
                <p className="text-xs text-gray-400 leading-relaxed">{feat.desc}</p>
              </div>
            </motion.div>
          ))}
        </motion.div>
      </section>

      {/* Testimonials */}
      <section id="testimonials" className="relative z-10 max-w-7xl mx-auto px-6 py-24">
        <div className="text-center mb-16">
          <h2 className="text-4xl font-bold neon-text">Loved by Educators & Students</h2>
        </div>

        <div className="grid md:grid-cols-2 gap-8">
          {testimonials.map((t, i) => (
            <div key={i} className="glass p-8 rounded-2xl border-white/5 relative flex flex-col justify-between">
              <span className="text-6xl text-primary/20 absolute top-4 left-4 font-serif">“</span>
              <p className="text-gray-300 italic relative z-10 mb-6 leading-relaxed">
                {t.quote}
              </p>
              <div className="flex items-center space-x-3">
                <div className="w-10 h-10 rounded-full bg-primary/20 flex items-center justify-center font-bold text-primary">
                  {t.author.charAt(0)}
                </div>
                <div>
                  <div className="text-sm font-bold text-white">{t.author}</div>
                  <div className="text-xs text-gray-500">{t.role}</div>
                </div>
              </div>
            </div>
          ))}
        </div>
      </section>

      {/* Contact Section */}
      <section id="contact" className="relative z-10 max-w-7xl mx-auto px-6 py-20 bg-black/10 border-t border-white/5">
        <div className="grid md:grid-cols-2 gap-12">
          <div className="space-y-6">
            <h2 className="text-4xl font-bold neon-text font-sans">Get In Touch</h2>
            <p className="text-gray-400 text-sm leading-relaxed">Have questions about university deployment, database persistence setups, or custom modules? Connect with our support crew.</p>
            
            <div className="space-y-4 pt-4">
              <div className="flex items-center space-x-3 text-sm text-gray-400">
                <Mail className="w-5 h-5 text-primary" />
                <span>support@college-erp.edu</span>
              </div>
              <div className="flex items-center space-x-3 text-sm text-gray-400">
                <Phone className="w-5 h-5 text-primary" />
                <span>+91 80 2345 6789</span>
              </div>
              <div className="flex items-center space-x-3 text-sm text-gray-400">
                <MapPin className="w-5 h-5 text-primary" />
                <span>Silicon Valley Tech Corridor, Bangalore</span>
              </div>
            </div>
          </div>

          <form onSubmit={e => e.preventDefault()} className="space-y-4 glass p-8 rounded-2xl border-white/5">
            <div>
              <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Full Name</label>
              <input type="text" className="w-full bg-[#111] border border-white/10 rounded-xl p-3 text-sm text-white focus:outline-none focus:border-primary transition-all" placeholder="John Doe" />
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Email Address</label>
              <input type="email" className="w-full bg-[#111] border border-white/10 rounded-xl p-3 text-sm text-white focus:outline-none focus:border-primary transition-all" placeholder="john@email.com" />
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Message</label>
              <textarea rows="4" className="w-full bg-[#111] border border-white/10 rounded-xl p-3 text-sm text-white focus:outline-none focus:border-primary transition-all" placeholder="How can we help you?"></textarea>
            </div>
            <button className="w-full py-3 bg-gradient-to-r from-primary to-secondary rounded-xl text-sm font-bold hover:shadow-[0_0_20px_rgba(168,85,247,0.45)] transition-all duration-300">
              Send Message
            </button>
          </form>
        </div>
      </section>

      {/* Footer */}
      <footer className="relative z-10 border-t border-white/5 bg-black/40 py-8 text-center text-xs text-gray-500">
        <div className="max-w-7xl mx-auto px-6 flex flex-col md:flex-row justify-between items-center gap-4">
          <div>&copy; 2026 Smart College ERP Platform. All rights reserved.</div>
          <div className="flex space-x-6">
            <a href="#about" className="hover:text-primary transition-colors">Privacy Policy</a>
            <a href="#features" className="hover:text-primary transition-colors">Terms of Service</a>
            <a href="#contact" className="hover:text-primary transition-colors">Support</a>
          </div>
        </div>
      </footer>
    </div>
  );
};

export default Landing;
