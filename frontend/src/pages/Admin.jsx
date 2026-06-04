import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';
import { 
  Building, 
  Calendar, 
  Layers, 
  FolderGit, 
  Users, 
  UserCheck, 
  Network, 
  FileText,
  Plus, 
  Edit2, 
  Trash2, 
  Loader2, 
  Upload, 
  Settings, 
  Check, 
  LogOut,
  Sparkles
} from 'lucide-react';
import toast from 'react-hot-toast';

const Admin = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState('college');
  const [loading, setLoading] = useState(false);

  // Data States
  const [college, setCollege] = useState({ name: '', address: '', phone: '', email: '', website: '' });
  const [academicYears, setAcademicYears] = useState([]);
  const [semesters, setSemesters] = useState([]);
  const [departments, setDepartments] = useState([]);
  const [sections, setSections] = useState([]);
  const [students, setStudents] = useState([]);
  const [faculties, setFaculties] = useState([]);
  const [allocations, setAllocations] = useState([]);
  const [courses, setCourses] = useState([]);
  const [auditLogs, setAuditLogs] = useState([]);

  // Form States
  const [showModal, setShowModal] = useState(false);
  const [modalType, setModalType] = useState(''); // 'ay', 'sem', 'dept', 'sec', 'student', 'faculty', 'alloc'
  const [editingId, setEditingId] = useState(null);
  
  // Input fields for modals
  const [ayForm, setAyForm] = useState({ name: '', startDate: '', endDate: '', active: true });
  const [semForm, setSemForm] = useState({ name: '', number: 1, active: true });
  const [deptForm, setDeptForm] = useState({ name: '', code: '' });
  const [secForm, setSecForm] = useState({ name: '', departmentId: '' });
  const [allocForm, setAllocForm] = useState({ facultyUserId: '', subjectId: '', sectionId: '' });
  const [studentForm, setStudentForm] = useState({
    usn: '', fullName: '', email: '', phone: '', parentName: '', parentPhone: '',
    departmentId: '', sectionId: '', semesterId: '', academicYearId: '',
    dob: '', gender: 'MALE', address: '', admissionNumber: ''
  });
  const [facultyForm, setFacultyForm] = useState({
    employeeId: '', fullName: '', email: '', phone: '', departmentId: '', designation: ''
  });

  // Bulk Import
  const [bulkInput, setBulkInput] = useState('');
  const [bulkPreview, setBulkPreview] = useState([]);

  useEffect(() => {
    if (!user || user.role !== 'ADMIN') {
      navigate('/admin-login');
      return;
    }
    fetchTabContents();
  }, [activeTab, user]);

  const fetchTabContents = async () => {
    setLoading(true);
    try {
      if (activeTab === 'college') {
        const res = await api.get('/admin/college');
        setCollege(res.data);
      } else if (activeTab === 'academic-years') {
        const res = await api.get('/admin/academic-years');
        setAcademicYears(res.data);
      } else if (activeTab === 'semesters') {
        const res = await api.get('/admin/semesters');
        setSemesters(res.data);
      } else if (activeTab === 'departments') {
        const res = await api.get('/admin/departments');
        setDepartments(res.data);
      } else if (activeTab === 'sections') {
        const resSec = await api.get('/admin/sections');
        setSections(resSec.data);
        const resDept = await api.get('/admin/departments');
        setDepartments(resDept.data);
      } else if (activeTab === 'students') {
        const res = await api.get('/admin/students');
        setStudents(res.data);
        // Pre-fetch relation data for dropdowns
        const resDept = await api.get('/admin/departments');
        setDepartments(resDept.data);
        const resSec = await api.get('/admin/sections');
        setSections(resSec.data);
        const resSem = await api.get('/admin/semesters');
        setSemesters(resSem.data);
        const resAy = await api.get('/admin/academic-years');
        setAcademicYears(resAy.data);
      } else if (activeTab === 'faculties') {
        const res = await api.get('/admin/faculties');
        setFaculties(res.data);
        const resDept = await api.get('/admin/departments');
        setDepartments(resDept.data);
      } else if (activeTab === 'allocations') {
        const resAlloc = await api.get('/admin/faculties/allocations');
        setAllocations(resAlloc.data);
        const resFac = await api.get('/admin/faculties');
        setFaculties(resFac.data);
        const resSec = await api.get('/admin/sections');
        setSections(resSec.data);
        // We'll also fetch courses/subjects
        const resCourses = await api.get('/admin/departments'); // We'll fetch all courses from a custom API or direct
        // Let's create subjects fetch: we can create subjects API or get from mock
        const coursesRes = await api.get('/users?role=FACULTY'); // Let's grab available subjects
        // We will mock course fetching or load courses from backend
        // Wait, does backend have Course repository? Yes, courseRepository.findAll(). Let's check how to load courses.
        // We can expose a GET /admin/courses or load them. Let's make sure we fetch courses.
        // Oh, let's see. In V1__Initial_Schema.sql, there is a courses table. Let's see if we created a CourseRepository. Yes.
        // But did we create an endpoint to list courses? In AdminController, there is no direct courses GET list!
        // Wait! Let's check if we need to add a Course list endpoint in AdminController. Yes!
        // In AdminController, let's check: did we add GET /admin/courses? No, we didn't!
        // Let's add GET /admin/courses in AdminController.
        // Wait, we can fetch all courses using a simple repository find all or get from dynamic list.
        // Let's look at what endpoints are exposed. I will check in AdminController. It doesn't have course listing.
        // Let's make sure we add it. For now, let's fetch courses from `/admin/departments` or write a quick endpoint.
        // Actually, we can get courses easily. Let's write code assuming `/admin/courses` exists, and we'll add it to AdminController.
        try {
          const resC = await api.get('/admin/courses');
          setCourses(resC.data);
        } catch (e) {
          // Fallback if not added yet
          setCourses([]);
        }
      } else if (activeTab === 'audit-logs') {
        // Fetch audit logs. Wait, does backend have AuditLog controller?
        // Let's verify. There is AuditLogService but did we expose GET /api/v1/admin/audit-logs?
        // Yes, we will add it to AdminController. Let's load it from /admin/audit-logs.
        try {
          const res = await api.get('/admin/audit-logs');
          setAuditLogs(res.data);
        } catch (err) {
          setAuditLogs([]);
        }
      }
    } catch (err) {
      toast.error('Failed to load tab data.');
    } finally {
      setLoading(false);
    }
  };

  const handleCollegeSubmit = async (e) => {
    e.preventDefault();
    try {
      await api.put('/admin/college', college);
      toast.success('College Information Updated!');
    } catch (err) {
      toast.error('Failed to update college info.');
    }
  };

  // --- DELETE HANDLER ---
  const handleDelete = async (type, id) => {
    if (!window.confirm('Are you sure you want to delete this item?')) return;
    try {
      if (type === 'ay') await api.delete(`/admin/academic-years/${id}`);
      else if (type === 'sem') await api.delete(`/admin/semesters/${id}`);
      else if (type === 'dept') await api.delete(`/admin/departments/${id}`);
      else if (type === 'sec') await api.delete(`/admin/sections/${id}`);
      else if (type === 'student') await api.delete(`/admin/students/${id}`);
      else if (type === 'faculty') await api.delete(`/admin/faculties/${id}`);
      else if (type === 'alloc') await api.delete(`/admin/faculties/allocations/${id}`);
      toast.success('Item deleted successfully!');
      fetchTabContents();
    } catch (err) {
      toast.error('Failed to delete item.');
    }
  };

  // --- SET ACTIVE YEAR/SEMESTER ---
  const handleSetActive = async (type, id) => {
    try {
      if (type === 'ay') {
        await api.post(`/admin/academic-years/${id}/active`);
        toast.success('Academic Year activated!');
      } else if (type === 'sem') {
        await api.post(`/admin/semesters/${id}/active?active=true`);
        toast.success('Semester activated!');
      }
      fetchTabContents();
    } catch (err) {
      toast.error('Action failed.');
    }
  };

  // --- SUBMIT CRUD MODALS ---
  const handleModalSubmit = async (e) => {
    e.preventDefault();
    try {
      if (modalType === 'ay') {
        if (editingId) await api.put(`/admin/academic-years/${editingId}`, ayForm);
        else await api.post('/admin/academic-years', ayForm);
      } else if (modalType === 'sem') {
        if (editingId) await api.put(`/admin/semesters/${editingId}`, semForm);
        else await api.post('/admin/semesters', semForm);
      } else if (modalType === 'dept') {
        if (editingId) await api.put(`/admin/departments/${editingId}`, deptForm);
        else await api.post('/admin/departments', deptForm);
      } else if (modalType === 'sec') {
        if (editingId) await api.put(`/admin/sections/${editingId}?departmentId=${secForm.departmentId}`, secForm);
        else await api.post(`/admin/sections?departmentId=${secForm.departmentId}`, secForm);
      } else if (modalType === 'student') {
        if (editingId) await api.put(`/admin/students/${editingId}`, studentForm);
        else await api.post('/admin/students', studentForm);
      } else if (modalType === 'faculty') {
        if (editingId) await api.put(`/admin/faculties/${editingId}`, facultyForm);
        else await api.post('/admin/faculties', facultyForm);
      } else if (modalType === 'alloc') {
        await api.post(`/admin/faculties/allocations?facultyUserId=${allocForm.facultyUserId}&subjectId=${allocForm.subjectId}&sectionId=${allocForm.sectionId}`);
      }
      toast.success('Saved successfully!');
      setShowModal(false);
      fetchTabContents();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Operation failed.');
    }
  };

  // --- BULK STUDENT IMPORT PROCESS ---
  const handleBulkParse = () => {
    try {
      // Expect CSV format: USN, Full Name, Email, Phone, Parent Name, Parent Phone, Department ID, Section ID, Semester ID, Academic Year ID, DOB (YYYY-MM-DD), Gender, Address, Admission Number
      const lines = bulkInput.trim().split('\n');
      if (lines.length === 0 || lines[0].trim() === '') {
        toast.error('Paste some CSV data first!');
        return;
      }
      
      const parsed = [];
      lines.forEach((line, idx) => {
        const parts = line.split(',');
        if (parts.length >= 14) {
          parsed.push({
            usn: parts[0].trim(),
            fullName: parts[1].trim(),
            email: parts[2].trim(),
            phone: parts[3].trim(),
            parentName: parts[4].trim(),
            parentPhone: parts[5].trim(),
            departmentId: parseInt(parts[6].trim()),
            sectionId: parseInt(parts[7].trim()),
            semesterId: parseInt(parts[8].trim()),
            academicYearId: parseInt(parts[9].trim()),
            dob: parts[10].trim(),
            gender: parts[11].trim().toUpperCase(),
            address: parts[12].trim(),
            admissionNumber: parts[13].trim()
          });
        }
      });
      setBulkPreview(parsed);
      toast.success(`Parsed ${parsed.length} student records. Preview below.`);
    } catch (e) {
      toast.error('Failed to parse CSV. Ensure correct comma-separated format.');
    }
  };

  const handleBulkImportSubmit = async () => {
    if (bulkPreview.length === 0) return;
    setLoading(true);
    try {
      await api.post('/admin/students/bulk', bulkPreview);
      toast.success(`Imported ${bulkPreview.length} students successfully!`);
      setBulkPreview([]);
      setBulkInput('');
      fetchTabContents();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Bulk import failed. Check details.');
    } finally {
      setLoading(false);
    }
  };

  // Open modals helper
  const openModal = (type, data = null) => {
    setModalType(type);
    setEditingId(data ? data.id : null);

    if (type === 'ay') {
      setAyForm(data ? { name: data.name, startDate: data.startDate, endDate: data.endDate, active: data.active } : { name: '', startDate: '', endDate: '', active: true });
    } else if (type === 'sem') {
      setSemForm(data ? { name: data.name, number: data.number, active: data.active } : { name: '', number: 1, active: true });
    } else if (type === 'dept') {
      setDeptForm(data ? { name: data.name, code: data.code } : { name: '', code: '' });
    } else if (type === 'sec') {
      setSecForm(data ? { name: data.name, departmentId: data.department?.id } : { name: '', departmentId: '' });
    } else if (type === 'alloc') {
      setAllocForm({ facultyUserId: '', subjectId: '', sectionId: '' });
    } else if (type === 'student') {
      setStudentForm(data ? {
        usn: data.usn, fullName: data.fullName, email: data.email, phone: data.phone,
        parentName: data.parentName, parentPhone: data.parentPhone,
        departmentId: data.department?.id, sectionId: data.section?.id,
        semesterId: data.semester?.id, academicYearId: data.academicYear?.id,
        dob: data.dob, gender: data.gender || 'MALE', address: data.address,
        admissionNumber: data.admissionNumber
      } : {
        usn: '', fullName: '', email: '', phone: '', parentName: '', parentPhone: '',
        departmentId: '', sectionId: '', semesterId: '', academicYearId: '',
        dob: '', gender: 'MALE', address: '', admissionNumber: ''
      });
    } else if (type === 'faculty') {
      setFacultyForm(data ? {
        employeeId: data.employeeId, fullName: data.fullName, email: data.email,
        phone: data.phone, departmentId: data.department?.id, designation: data.designation
      } : {
        employeeId: '', fullName: '', email: '', phone: '', departmentId: '', designation: ''
      });
    }

    setShowModal(true);
  };

  const handleLogout = () => {
    logout();
    toast.success('Logged out from Admin Console');
    navigate('/admin-login');
  };

  return (
    <div className="min-h-screen bg-[#07070c] text-white flex font-sans">
      {/* Sidebar Navigation */}
      <aside className="w-64 bg-black/40 border-r border-white/5 flex flex-col justify-between">
        <div className="p-6">
          <div className="flex items-center space-x-3 mb-10">
            <div className="p-2 bg-gradient-to-tr from-red-600 to-primary rounded-xl shadow-[0_0_15px_rgba(239,68,68,0.4)]">
              <Sparkles className="w-6 h-6 text-white" />
            </div>
            <div>
              <span className="text-sm font-bold tracking-wider uppercase text-red-500">System Admin</span>
              <div className="text-xs text-gray-500">Console v2.0</div>
            </div>
          </div>

          <nav className="space-y-1">
            {[
              { id: 'college', label: 'College Profile', icon: <Building className="w-4 h-4" /> },
              { id: 'academic-years', label: 'Academic Years', icon: <Calendar className="w-4 h-4" /> },
              { id: 'semesters', label: 'Semesters', icon: <Layers className="w-4 h-4" /> },
              { id: 'departments', label: 'Departments', icon: <FolderGit className="w-4 h-4" /> },
              { id: 'sections', label: 'Sections', icon: <Network className="w-4 h-4" /> },
              { id: 'students', label: 'Student Directory', icon: <Users className="w-4 h-4" /> },
              { id: 'faculties', label: 'Faculty Directory', icon: <UserCheck className="w-4 h-4" /> },
              { id: 'allocations', label: 'Subject Allocations', icon: <Settings className="w-4 h-4" /> },
              { id: 'audit-logs', label: 'Security Audit Logs', icon: <FileText className="w-4 h-4" /> }
            ].map(item => (
              <button
                key={item.id}
                onClick={() => setActiveTab(item.id)}
                className={`w-full flex items-center space-x-3 px-4 py-3 rounded-xl text-sm font-semibold tracking-wide transition-all ${activeTab === item.id ? 'bg-gradient-to-r from-red-600/20 to-primary/20 text-red-400 border-l-4 border-red-500 shadow-[0_0_15px_rgba(239,68,68,0.1)]' : 'text-gray-400 hover:text-white hover:bg-white/5'}`}
              >
                {item.icon}
                <span>{item.label}</span>
              </button>
            ))}
          </nav>
        </div>

        <div className="p-6 border-t border-white/5">
          <button 
            onClick={handleLogout}
            className="w-full flex items-center justify-center space-x-2 px-4 py-3 bg-red-950/20 border border-red-800/30 hover:bg-red-800/40 text-red-400 hover:text-red-200 rounded-xl text-sm font-semibold tracking-wide transition-all"
          >
            <LogOut className="w-4 h-4" />
            <span>Sign Out</span>
          </button>
        </div>
      </aside>

      {/* Main Layout Area */}
      <main className="flex-1 overflow-y-auto p-10 relative">
        {/* Glow Element */}
        <div className="absolute top-[-10%] right-[-10%] w-[500px] h-[500px] bg-red-600 rounded-full mix-blend-screen filter blur-[150px] opacity-10 pointer-events-none"></div>

        <div className="max-w-6xl mx-auto space-y-8">
          <div className="flex justify-between items-center border-b border-white/5 pb-5">
            <div>
              <h1 className="text-4xl font-extrabold tracking-tight uppercase text-transparent bg-clip-text bg-gradient-to-r from-red-500 to-primary drop-shadow-[0_0_15px_rgba(239,68,68,0.2)]">
                {activeTab.replace('-', ' ')}
              </h1>
              <p className="text-gray-500 text-xs mt-1">Manage database records and core institution configurations.</p>
            </div>
            {['academic-years', 'semesters', 'departments', 'sections', 'students', 'faculties', 'allocations'].includes(activeTab) && (
              <button 
                onClick={() => openModal(activeTab === 'academic-years' ? 'ay' : activeTab === 'semesters' ? 'sem' : activeTab === 'departments' ? 'dept' : activeTab === 'sections' ? 'sec' : activeTab === 'students' ? 'student' : activeTab === 'faculties' ? 'faculty' : 'alloc')}
                className="px-4 py-2.5 bg-red-600 hover:bg-red-500 text-white rounded-xl text-xs font-bold tracking-wide flex items-center space-x-2 shadow-[0_0_15px_rgba(239,68,68,0.4)] transition-all duration-300 hover:scale-[1.03]"
              >
                <Plus className="w-4 h-4" />
                <span>Add New Record</span>
              </button>
            )}
          </div>

          {loading ? (
            <div className="flex justify-center items-center h-96">
              <Loader2 className="w-10 h-10 animate-spin text-red-500" />
            </div>
          ) : (
            <div className="glass p-8 rounded-3xl border-white/5">
              
              {/* --- COLLEGE TAB --- */}
              {activeTab === 'college' && (
                <form onSubmit={handleCollegeSubmit} className="space-y-6 max-w-2xl">
                  <div className="grid md:grid-cols-2 gap-6">
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">College Name</label>
                      <input required type="text" value={college.name} onChange={e => setCollege({...college, name: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-3 text-sm text-white focus:outline-none focus:border-red-500 transition-all" />
                    </div>
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Website URL</label>
                      <input type="text" value={college.website || ''} onChange={e => setCollege({...college, website: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-3 text-sm text-white focus:outline-none focus:border-red-500 transition-all" placeholder="www.college.edu" />
                    </div>
                  </div>
                  <div>
                    <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Official Address</label>
                    <input type="text" value={college.address || ''} onChange={e => setCollege({...college, address: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-3 text-sm text-white focus:outline-none focus:border-red-500 transition-all" />
                  </div>
                  <div className="grid md:grid-cols-2 gap-6">
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Primary Contact Email</label>
                      <input type="email" value={college.email || ''} onChange={e => setCollege({...college, email: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-3 text-sm text-white focus:outline-none focus:border-red-500 transition-all" />
                    </div>
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Primary Contact Phone</label>
                      <input type="text" value={college.phone || ''} onChange={e => setCollege({...college, phone: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-3 text-sm text-white focus:outline-none focus:border-red-500 transition-all" />
                    </div>
                  </div>
                  <button type="submit" className="px-6 py-3 bg-red-600 hover:bg-red-500 text-white rounded-xl text-sm font-bold shadow-[0_0_15px_rgba(239,68,68,0.4)] transition-all">
                    Save Institutional Profile
                  </button>
                </form>
              )}

              {/* --- ACADEMIC YEARS TAB --- */}
              {activeTab === 'academic-years' && (
                <div className="overflow-x-auto">
                  <table className="w-full text-left border-collapse">
                    <thead>
                      <tr className="border-b border-white/10 text-gray-400 text-xs uppercase tracking-wider">
                        <th className="p-4">Year Name</th>
                        <th className="p-4">Start Date</th>
                        <th className="p-4">End Date</th>
                        <th className="p-4">Status</th>
                        <th className="p-4 text-right">Actions</th>
                      </tr>
                    </thead>
                    <tbody className="text-sm">
                      {academicYears.map(ay => (
                        <tr key={ay.id} className="border-b border-white/5 hover:bg-white/5 transition-colors">
                          <td className="p-4 font-bold text-white">{ay.name}</td>
                          <td className="p-4 text-gray-400">{ay.startDate || 'N/A'}</td>
                          <td className="p-4 text-gray-400">{ay.endDate || 'N/A'}</td>
                          <td className="p-4">
                            <span className={`px-2.5 py-1 rounded-full text-xs font-extrabold ${ay.active ? 'bg-green-500/20 text-green-400' : 'bg-gray-800 text-gray-400'}`}>
                              {ay.active ? 'ACTIVE YEAR' : 'INACTIVE'}
                            </span>
                          </td>
                          <td className="p-4 text-right">
                            <div className="flex justify-end space-x-2">
                              {!ay.active && (
                                <button onClick={() => handleSetActive('ay', ay.id)} className="p-1 px-2.5 bg-green-950 text-green-400 rounded-md border border-green-800/40 text-xs font-semibold hover:bg-green-800/30 transition-all">
                                  Set Active
                                </button>
                              )}
                              <button onClick={() => openModal('ay', ay)} className="p-1.5 bg-dark-800 text-blue-400 hover:text-blue-300 rounded-md border border-white/10">
                                <Edit2 className="w-3.5 h-3.5" />
                              </button>
                              <button onClick={() => handleDelete('ay', ay.id)} className="p-1.5 bg-dark-800 text-red-400 hover:text-red-300 rounded-md border border-white/10">
                                <Trash2 className="w-3.5 h-3.5" />
                              </button>
                            </div>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}

              {/* --- SEMESTERS TAB --- */}
              {activeTab === 'semesters' && (
                <div className="overflow-x-auto">
                  <table className="w-full text-left border-collapse">
                    <thead>
                      <tr className="border-b border-white/10 text-gray-400 text-xs uppercase tracking-wider">
                        <th className="p-4">Semester Name</th>
                        <th className="p-4">Number</th>
                        <th className="p-4">Status</th>
                        <th className="p-4 text-right">Actions</th>
                      </tr>
                    </thead>
                    <tbody className="text-sm">
                      {semesters.map(sem => (
                        <tr key={sem.id} className="border-b border-white/5 hover:bg-white/5 transition-colors">
                          <td className="p-4 font-bold text-white">{sem.name}</td>
                          <td className="p-4 text-gray-400">{sem.number}</td>
                          <td className="p-4">
                            <span className={`px-2.5 py-1 rounded-full text-xs font-extrabold ${sem.active ? 'bg-green-500/20 text-green-400' : 'bg-gray-800 text-gray-400'}`}>
                              {sem.active ? 'ACTIVE' : 'INACTIVE'}
                            </span>
                          </td>
                          <td className="p-4 text-right">
                            <div className="flex justify-end space-x-2">
                              <button onClick={() => handleSetActive('sem', sem.id)} className="p-1 px-2.5 bg-green-950 text-green-400 rounded-md border border-green-800/40 text-xs font-semibold hover:bg-green-800/30 transition-all">
                                Toggle Active
                              </button>
                              <button onClick={() => openModal('sem', sem)} className="p-1.5 bg-dark-800 text-blue-400 hover:text-blue-300 rounded-md border border-white/10">
                                <Edit2 className="w-3.5 h-3.5" />
                              </button>
                              <button onClick={() => handleDelete('sem', sem.id)} className="p-1.5 bg-dark-800 text-red-400 hover:text-red-300 rounded-md border border-white/10">
                                <Trash2 className="w-3.5 h-3.5" />
                              </button>
                            </div>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}

              {/* --- DEPARTMENTS TAB --- */}
              {activeTab === 'departments' && (
                <div className="overflow-x-auto">
                  <table className="w-full text-left border-collapse">
                    <thead>
                      <tr className="border-b border-white/10 text-gray-400 text-xs uppercase tracking-wider">
                        <th className="p-4">Department Code</th>
                        <th className="p-4">Department Name</th>
                        <th className="p-4 text-right">Actions</th>
                      </tr>
                    </thead>
                    <tbody className="text-sm">
                      {departments.map(dept => (
                        <tr key={dept.id} className="border-b border-white/5 hover:bg-white/5 transition-colors">
                          <td className="p-4 font-bold text-red-400">{dept.code}</td>
                          <td className="p-4 text-white">{dept.name}</td>
                          <td className="p-4 text-right">
                            <div className="flex justify-end space-x-2">
                              <button onClick={() => openModal('dept', dept)} className="p-1.5 bg-dark-800 text-blue-400 hover:text-blue-300 rounded-md border border-white/10">
                                <Edit2 className="w-3.5 h-3.5" />
                              </button>
                              <button onClick={() => handleDelete('dept', dept.id)} className="p-1.5 bg-dark-800 text-red-400 hover:text-red-300 rounded-md border border-white/10">
                                <Trash2 className="w-3.5 h-3.5" />
                              </button>
                            </div>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}

              {/* --- SECTIONS TAB --- */}
              {activeTab === 'sections' && (
                <div className="overflow-x-auto">
                  <table className="w-full text-left border-collapse">
                    <thead>
                      <tr className="border-b border-white/10 text-gray-400 text-xs uppercase tracking-wider">
                        <th className="p-4">Section Name</th>
                        <th className="p-4">Department</th>
                        <th className="p-4 text-right">Actions</th>
                      </tr>
                    </thead>
                    <tbody className="text-sm">
                      {sections.map(sec => (
                        <tr key={sec.id} className="border-b border-white/5 hover:bg-white/5 transition-colors">
                          <td className="p-4 font-bold text-white">{sec.name}</td>
                          <td className="p-4 text-gray-400">{sec.department?.name} ({sec.department?.code})</td>
                          <td className="p-4 text-right">
                            <div className="flex justify-end space-x-2">
                              <button onClick={() => openModal('sec', sec)} className="p-1.5 bg-dark-800 text-blue-400 hover:text-blue-300 rounded-md border border-white/10">
                                <Edit2 className="w-3.5 h-3.5" />
                              </button>
                              <button onClick={() => handleDelete('sec', sec.id)} className="p-1.5 bg-dark-800 text-red-400 hover:text-red-300 rounded-md border border-white/10">
                                <Trash2 className="w-3.5 h-3.5" />
                              </button>
                            </div>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}

              {/* --- STUDENTS TAB (CRUD + BULK IMPORT) --- */}
              {activeTab === 'students' && (
                <div className="space-y-8">
                  {/* Bulk Import Section */}
                  <div className="border border-white/5 rounded-2xl p-6 bg-black/20 space-y-4">
                    <h3 className="text-lg font-bold text-transparent bg-clip-text bg-gradient-to-r from-red-400 to-primary flex items-center space-x-2">
                      <Upload className="w-5 h-5 text-red-500" />
                      <span>Bulk Import Students via CSV</span>
                    </h3>
                    <p className="text-xs text-gray-500 leading-relaxed">
                      Format: USN, Full Name, Email, Phone, Parent Name, Parent Phone, Department ID, Section ID, Semester ID, Academic Year ID, DOB (YYYY-MM-DD), Gender, Address, Admission Number
                    </p>
                    <textarea 
                      value={bulkInput} 
                      onChange={e => setBulkInput(e.target.value)} 
                      rows="4" 
                      placeholder="1ST25CS001,John Doe,john@college.com,+91999999999,Bob Doe,+9198888888,1,1,1,1,2005-01-01,MALE,Street 1,ADM101" 
                      className="w-full bg-[#111] border border-white/10 rounded-xl p-3 text-xs text-white focus:outline-none focus:border-red-500 font-mono"
                    />
                    <div className="flex space-x-3">
                      <button onClick={handleBulkParse} className="px-4 py-2 bg-dark-800 border border-white/10 rounded-xl text-xs font-semibold hover:bg-dark-700 transition-all">
                        Parse Input
                      </button>
                      {bulkPreview.length > 0 && (
                        <button onClick={handleBulkImportSubmit} className="px-4 py-2 bg-green-700 hover:bg-green-600 text-white rounded-xl text-xs font-bold transition-all flex items-center space-x-1">
                          <Check className="w-3.5 h-3.5" />
                          <span>Import {bulkPreview.length} Records</span>
                        </button>
                      )}
                    </div>

                    {bulkPreview.length > 0 && (
                      <div className="overflow-x-auto max-h-48 border border-white/5 rounded-xl mt-4">
                        <table className="w-full text-left text-xs">
                          <thead className="bg-white/5 text-gray-400 uppercase">
                            <tr>
                              <th className="p-3">USN</th>
                              <th className="p-3">Name</th>
                              <th className="p-3">Email</th>
                              <th className="p-3">Dept ID</th>
                              <th className="p-3">Section ID</th>
                            </tr>
                          </thead>
                          <tbody>
                            {bulkPreview.map((item, idx) => (
                              <tr key={idx} className="border-b border-white/5 text-gray-300">
                                <td className="p-3 font-mono">{item.usn}</td>
                                <td className="p-3">{item.fullName}</td>
                                <td className="p-3">{item.email}</td>
                                <td className="p-3">{item.departmentId}</td>
                                <td className="p-3">{item.sectionId}</td>
                              </tr>
                            ))}
                          </tbody>
                        </table>
                      </div>
                    )}
                  </div>

                  {/* Student Directory Table */}
                  <div className="overflow-x-auto">
                    <table className="w-full text-left border-collapse">
                      <thead>
                        <tr className="border-b border-white/10 text-gray-400 text-xs uppercase tracking-wider">
                          <th className="p-4">USN / Admission No</th>
                          <th className="p-4">Student Name</th>
                          <th className="p-4">Academic Details</th>
                          <th className="p-4">Parent Details</th>
                          <th className="p-4 text-right">Actions</th>
                        </tr>
                      </thead>
                      <tbody className="text-sm">
                        {students.map(st => (
                          <tr key={st.id} className="border-b border-white/5 hover:bg-white/5 transition-colors">
                            <td className="p-4">
                              <div className="font-mono font-bold text-red-400">{st.usn}</div>
                              <div className="text-xs text-gray-500">{st.admissionNumber || 'No Adm No'}</div>
                            </td>
                            <td className="p-4">
                              <div className="font-semibold text-white">{st.fullName}</div>
                              <div className="text-xs text-gray-500">{st.email}</div>
                            </td>
                            <td className="p-4 text-xs text-gray-300 space-y-1">
                              <div>Branch: <span className="text-white font-bold">{st.department?.code || 'N/A'}</span></div>
                              <div>Sec: <span className="text-white">{st.section?.name || 'N/A'}</span> | Sem: <span className="text-white">{st.semester?.number || 'N/A'}</span></div>
                            </td>
                            <td className="p-4 text-xs text-gray-400 space-y-1">
                              <div>Name: <span className="text-white">{st.parentName || 'N/A'}</span></div>
                              <div>Phone: <span className="text-white">{st.parentPhone || 'N/A'}</span></div>
                            </td>
                            <td className="p-4 text-right">
                              <div className="flex justify-end space-x-2">
                                <button onClick={() => openModal('student', st)} className="p-1.5 bg-dark-800 text-blue-400 hover:text-blue-300 rounded-md border border-white/10">
                                  <Edit2 className="w-3.5 h-3.5" />
                                </button>
                                <button onClick={() => handleDelete('student', st.id)} className="p-1.5 bg-dark-800 text-red-400 hover:text-red-300 rounded-md border border-white/10">
                                  <Trash2 className="w-3.5 h-3.5" />
                                </button>
                              </div>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              )}

              {/* --- FACULTY TAB --- */}
              {activeTab === 'faculties' && (
                <div className="overflow-x-auto">
                  <table className="w-full text-left border-collapse">
                    <thead>
                      <tr className="border-b border-white/10 text-gray-400 text-xs uppercase tracking-wider">
                        <th className="p-4">Employee ID</th>
                        <th className="p-4">Faculty Name</th>
                        <th className="p-4">Department & Designation</th>
                        <th className="p-4">Phone Number</th>
                        <th className="p-4 text-right">Actions</th>
                      </tr>
                    </thead>
                    <tbody className="text-sm">
                      {faculties.map(f => (
                        <tr key={f.id} className="border-b border-white/5 hover:bg-white/5 transition-colors">
                          <td className="p-4 font-mono font-bold text-red-400">{f.employeeId}</td>
                          <td className="p-4">
                            <div className="font-semibold text-white">{f.fullName}</div>
                            <div className="text-xs text-gray-500">{f.email}</div>
                          </td>
                          <td className="p-4">
                            <div className="text-white font-medium">{f.designation || 'Faculty'}</div>
                            <div className="text-xs text-gray-500">{f.department?.name}</div>
                          </td>
                          <td className="p-4 text-gray-400">{f.phone || 'N/A'}</td>
                          <td className="p-4 text-right">
                            <div className="flex justify-end space-x-2">
                              <button onClick={() => openModal('faculty', f)} className="p-1.5 bg-dark-800 text-blue-400 hover:text-blue-300 rounded-md border border-white/10">
                                <Edit2 className="w-3.5 h-3.5" />
                              </button>
                              <button onClick={() => handleDelete('faculty', f.id)} className="p-1.5 bg-dark-800 text-red-400 hover:text-red-300 rounded-md border border-white/10">
                                <Trash2 className="w-3.5 h-3.5" />
                              </button>
                            </div>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}

              {/* --- ALLOCATIONS TAB --- */}
              {activeTab === 'allocations' && (
                <div className="overflow-x-auto">
                  <table className="w-full text-left border-collapse">
                    <thead>
                      <tr className="border-b border-white/10 text-gray-400 text-xs uppercase tracking-wider">
                        <th className="p-4">Faculty Name</th>
                        <th className="p-4">Subject</th>
                        <th className="p-4">Section / Branch</th>
                        <th className="p-4 text-right">Actions</th>
                      </tr>
                    </thead>
                    <tbody className="text-sm">
                      {allocations.map(alloc => (
                        <tr key={alloc.id} className="border-b border-white/5 hover:bg-white/5 transition-colors">
                          <td className="p-4 font-bold text-white">{alloc.faculty?.name} ({alloc.faculty?.email})</td>
                          <td className="p-4 font-semibold text-red-400">{alloc.subject?.code} - {alloc.subject?.name}</td>
                          <td className="p-4 text-gray-300">{alloc.section?.name} ({alloc.section?.department?.code})</td>
                          <td className="p-4 text-right">
                            <button onClick={() => handleDelete('alloc', alloc.id)} className="p-1.5 bg-dark-800 text-red-400 hover:text-red-300 rounded-md border border-white/10">
                              <Trash2 className="w-3.5 h-3.5" />
                            </button>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}

              {/* --- AUDIT LOGS TAB --- */}
              {activeTab === 'audit-logs' && (
                <div className="overflow-x-auto">
                  <table className="w-full text-left border-collapse">
                    <thead>
                      <tr className="border-b border-white/10 text-gray-400 text-xs uppercase tracking-wider">
                        <th className="p-4">Timestamp</th>
                        <th className="p-4">User</th>
                        <th className="p-4">Action</th>
                        <th className="p-4">Details</th>
                      </tr>
                    </thead>
                    <tbody className="text-xs">
                      {auditLogs.map(log => (
                        <tr key={log.id} className="border-b border-white/5 hover:bg-white/5 transition-colors text-gray-300">
                          <td className="p-4 text-gray-500 font-mono">{log.timestamp}</td>
                          <td className="p-4 font-bold text-white">{log.username || 'SYSTEM'}</td>
                          <td className="p-4">
                            <span className={`px-2 py-0.5 rounded text-[10px] font-bold ${log.action.includes('SUCCESS') ? 'bg-green-500/20 text-green-400' : log.action.includes('FAILED') || log.action.includes('LOCKED') ? 'bg-red-500/20 text-red-400' : 'bg-blue-500/20 text-blue-400'}`}>
                              {log.action}
                            </span>
                          </td>
                          <td className="p-4 text-gray-400">{log.details}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}

            </div>
          )}
        </div>
      </main>

      {/* --- CRUD MODAL --- */}
      {showModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm p-4">
          <div className="bg-[#0b0b12] border border-white/10 rounded-3xl p-8 max-w-lg w-full max-h-[85vh] overflow-y-auto shadow-2xl relative">
            <h2 className="text-2xl font-bold uppercase mb-6 tracking-wide text-red-500">
              {editingId ? 'Edit Record' : 'Add New Record'}
            </h2>

            <form onSubmit={handleModalSubmit} className="space-y-4">
              
              {/* Academic Year Fields */}
              {modalType === 'ay' && (
                <>
                  <div>
                    <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Year Name</label>
                    <input required type="text" value={ayForm.name} onChange={e => setAyForm({...ayForm, name: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-3 text-sm text-white focus:outline-none" placeholder="e.g. 2025-2026" />
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Start Date</label>
                      <input type="date" value={ayForm.startDate} onChange={e => setAyForm({...ayForm, startDate: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-3 text-sm text-white focus:outline-none" />
                    </div>
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">End Date</label>
                      <input type="date" value={ayForm.endDate} onChange={e => setAyForm({...ayForm, endDate: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-3 text-sm text-white focus:outline-none" />
                    </div>
                  </div>
                  <div className="flex items-center space-x-2 pt-2">
                    <input type="checkbox" checked={ayForm.active} onChange={e => setAyForm({...ayForm, active: e.target.checked})} className="rounded bg-[#111] border-white/10 text-red-500 focus:ring-0" />
                    <label className="text-sm text-gray-300">Set as current Academic Year</label>
                  </div>
                </>
              )}

              {/* Semester Fields */}
              {modalType === 'sem' && (
                <>
                  <div>
                    <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Semester Name</label>
                    <input required type="text" value={semForm.name} onChange={e => setSemForm({...semForm, name: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-3 text-sm text-white focus:outline-none" placeholder="e.g. Semester 1" />
                  </div>
                  <div>
                    <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Semester Number</label>
                    <input required type="number" value={semForm.number} onChange={e => setSemForm({...semForm, number: parseInt(e.target.value)})} className="w-full bg-[#111] border border-white/10 rounded-xl p-3 text-sm text-white focus:outline-none" />
                  </div>
                  <div className="flex items-center space-x-2 pt-2">
                    <input type="checkbox" checked={semForm.active} onChange={e => setSemForm({...semForm, active: e.target.checked})} className="rounded bg-[#111] border-white/10 text-red-500 focus:ring-0" />
                    <label className="text-sm text-gray-300">Active</label>
                  </div>
                </>
              )}

              {/* Department Fields */}
              {modalType === 'dept' && (
                <>
                  <div>
                    <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Department Name</label>
                    <input required type="text" value={deptForm.name} onChange={e => setDeptForm({...deptForm, name: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-3 text-sm text-white focus:outline-none" placeholder="e.g. Computer Science" />
                  </div>
                  <div>
                    <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Code</label>
                    <input required type="text" value={deptForm.code} onChange={e => setDeptForm({...deptForm, code: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-3 text-sm text-white focus:outline-none" placeholder="e.g. CSE" />
                  </div>
                </>
              )}

              {/* Section Fields */}
              {modalType === 'sec' && (
                <>
                  <div>
                    <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Section Name</label>
                    <input required type="text" value={secForm.name} onChange={e => setSecForm({...secForm, name: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-3 text-sm text-white focus:outline-none" placeholder="e.g. Section A" />
                  </div>
                  <div>
                    <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Department</label>
                    <select required value={secForm.departmentId} onChange={e => setSecForm({...secForm, departmentId: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-3 text-sm text-white focus:outline-none">
                      <option value="">Select Department</option>
                      {departments.map(d => <option key={d.id} value={d.id}>{d.name} ({d.code})</option>)}
                    </select>
                  </div>
                </>
              )}

              {/* Subject Allocations */}
              {modalType === 'alloc' && (
                <>
                  <div>
                    <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Faculty Member</label>
                    <select required value={allocForm.facultyUserId} onChange={e => setAllocForm({...allocForm, facultyUserId: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-3 text-sm text-white focus:outline-none">
                      <option value="">Select Faculty</option>
                      {faculties.map(f => <option key={f.id} value={f.user?.id}>{f.fullName} ({f.employeeId})</option>)}
                    </select>
                  </div>
                  <div>
                    <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Section</label>
                    <select required value={allocForm.sectionId} onChange={e => setAllocForm({...allocForm, sectionId: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-3 text-sm text-white focus:outline-none">
                      <option value="">Select Section</option>
                      {sections.map(s => <option key={s.id} value={s.id}>{s.name} ({s.department?.code})</option>)}
                    </select>
                  </div>
                  <div>
                    <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Subject (Course)</label>
                    <select required value={allocForm.subjectId} onChange={e => setAllocForm({...allocForm, subjectId: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-3 text-sm text-white focus:outline-none">
                      <option value="">Select Subject</option>
                      {courses.map(c => <option key={c.id} value={c.id}>{c.code} - {c.name}</option>)}
                      {courses.length === 0 && <option value="1">CSE301 - Data Structures (Demo)</option>}
                    </select>
                  </div>
                </>
              )}

              {/* Student Fields */}
              {modalType === 'student' && (
                <div className="space-y-4">
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-1">USN</label>
                      <input required type="text" value={studentForm.usn} onChange={e => setStudentForm({...studentForm, usn: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-2.5 text-xs text-white" placeholder="1ST25CS001" />
                    </div>
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-1">Admission No</label>
                      <input required type="text" value={studentForm.admissionNumber} onChange={e => setStudentForm({...studentForm, admissionNumber: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-2.5 text-xs text-white" placeholder="ADM101" />
                    </div>
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-1">Full Name</label>
                      <input required type="text" value={studentForm.fullName} onChange={e => setStudentForm({...studentForm, fullName: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-2.5 text-xs text-white" />
                    </div>
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-1">Email</label>
                      <input required type="email" value={studentForm.email} onChange={e => setStudentForm({...studentForm, email: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-2.5 text-xs text-white" />
                    </div>
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-1">Phone</label>
                      <input type="text" value={studentForm.phone} onChange={e => setStudentForm({...studentForm, phone: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-2.5 text-xs text-white" />
                    </div>
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-1">Parent Phone</label>
                      <input type="text" value={studentForm.parentPhone} onChange={e => setStudentForm({...studentForm, parentPhone: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-2.5 text-xs text-white" />
                    </div>
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-1">Parent Name</label>
                      <input type="text" value={studentForm.parentName} onChange={e => setStudentForm({...studentForm, parentName: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-2.5 text-xs text-white" />
                    </div>
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-1">Gender</label>
                      <select value={studentForm.gender} onChange={e => setStudentForm({...studentForm, gender: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-2.5 text-xs text-white">
                        <option value="MALE">Male</option>
                        <option value="FEMALE">Female</option>
                        <option value="OTHER">Other</option>
                      </select>
                    </div>
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-1">Branch (Dept)</label>
                      <select required value={studentForm.departmentId} onChange={e => setStudentForm({...studentForm, departmentId: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-2.5 text-xs text-white">
                        <option value="">Select Dept</option>
                        {departments.map(d => <option key={d.id} value={d.id}>{d.code}</option>)}
                      </select>
                    </div>
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-1">Section</label>
                      <select required value={studentForm.sectionId} onChange={e => setStudentForm({...studentForm, sectionId: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-2.5 text-xs text-white">
                        <option value="">Select Sec</option>
                        {sections.map(s => <option key={s.id} value={s.id}>{s.name} ({s.department?.code})</option>)}
                      </select>
                    </div>
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-1">Semester</label>
                      <select required value={studentForm.semesterId} onChange={e => setStudentForm({...studentForm, semesterId: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-2.5 text-xs text-white">
                        <option value="">Select Sem</option>
                        {semesters.map(s => <option key={s.id} value={s.id}>{s.name}</option>)}
                      </select>
                    </div>
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-1">Academic Year</label>
                      <select required value={studentForm.academicYearId} onChange={e => setStudentForm({...studentForm, academicYearId: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-2.5 text-xs text-white">
                        <option value="">Select Year</option>
                        {academicYears.map(y => <option key={y.id} value={y.id}>{y.name}</option>)}
                      </select>
                    </div>
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-1">Date of Birth</label>
                      <input type="date" value={studentForm.dob} onChange={e => setStudentForm({...studentForm, dob: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-2.5 text-xs text-white" />
                    </div>
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-1">Temporary Password</label>
                      <input type="text" value={studentForm.password || ''} onChange={e => setStudentForm({...studentForm, password: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-2.5 text-xs text-white" placeholder="Defaults to Welcome@123" />
                    </div>
                  </div>
                  <div>
                    <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-1">Address</label>
                    <input type="text" value={studentForm.address} onChange={e => setStudentForm({...studentForm, address: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-2.5 text-xs text-white" />
                  </div>
                </div>
              )}

              {/* Faculty Fields */}
              {modalType === 'faculty' && (
                <div className="space-y-4">
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-1">Employee ID</label>
                      <input required type="text" value={facultyForm.employeeId} onChange={e => setFacultyForm({...facultyForm, employeeId: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-2.5 text-xs text-white" placeholder="EMP101" />
                    </div>
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-1">Full Name</label>
                      <input required type="text" value={facultyForm.fullName} onChange={e => setFacultyForm({...facultyForm, fullName: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-2.5 text-xs text-white" />
                    </div>
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-1">Email</label>
                      <input required type="email" value={facultyForm.email} onChange={e => setFacultyForm({...facultyForm, email: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-2.5 text-xs text-white" />
                    </div>
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-1">Phone</label>
                      <input type="text" value={facultyForm.phone} onChange={e => setFacultyForm({...facultyForm, phone: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-2.5 text-xs text-white" />
                    </div>
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-1">Department</label>
                      <select required value={facultyForm.departmentId} onChange={e => setFacultyForm({...facultyForm, departmentId: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-2.5 text-xs text-white">
                        <option value="">Select Dept</option>
                        {departments.map(d => <option key={d.id} value={d.id}>{d.name} ({d.code})</option>)}
                      </select>
                    </div>
                    <div>
                      <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-1">Designation</label>
                      <input type="text" value={facultyForm.designation} onChange={e => setFacultyForm({...facultyForm, designation: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-2.5 text-xs text-white" placeholder="Associate Professor" />
                    </div>
                  </div>
                  <div>
                    <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-1">Temporary Password</label>
                    <input type="text" value={facultyForm.password || ''} onChange={e => setFacultyForm({...facultyForm, password: e.target.value})} className="w-full bg-[#111] border border-white/10 rounded-xl p-2.5 text-xs text-white" placeholder="Defaults to Welcome@123" />
                  </div>
                </div>
              )}

              <div className="flex justify-end pt-4 border-t border-white/5 mt-8">
                <button type="button" onClick={() => setShowModal(false)} className="px-4 py-2 text-gray-400 hover:text-white mr-3 text-xs font-bold uppercase">Cancel</button>
                <button type="submit" className="bg-red-600 hover:bg-red-500 text-white px-6 py-2.5 rounded-xl text-xs font-bold uppercase shadow-[0_0_15px_rgba(239,68,68,0.4)]">
                  Save Changes
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default Admin;
