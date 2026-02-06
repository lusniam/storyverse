import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { useTheme } from '../context/ThemeContext';
import { useNavigate } from 'react-router-dom';
import { adminAPI } from '../services/api';
import toast from '../utils/customToast.jsx';
import { validatePassword, encryptPassword, getPasswordStrength, getPasswordRequirements } from '../utils/passwordUtils';
import OptimizedImage from '../components/OptimizedImage';
import { 
  Users, 
  BookOpen, 
  BarChart3, 
  Megaphone,
  Search,
  Ban,
  Trash2,
  Eye,
  EyeOff,
  Lock,
  Unlock,
  TrendingUp,
  Activity,
  RefreshCw,
  Calendar,
  Mail,
  Clock,
  Zap,
  Edit,
  X,
  Key,
  CheckCircle2,
  XCircle
} from 'lucide-react';
import {
  LineChart,
  Line,
  BarChart,
  Bar,
  PieChart,
  Pie,
  Cell,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  ResponsiveContainer
} from 'recharts';

const AdminPanelPage = () => {
  const { isAdmin } = useAuth();
  const { theme } = useTheme();
  const navigate = useNavigate();
  
  const [activeTab, setActiveTab] = useState('dashboard');
  const [loading, setLoading] = useState(false);

  // Dynamic colors based on theme
  const isDark = theme === 'dark';
  const chartColors = {
    tooltip: {
      bg: isDark ? '#1e293b' : '#ffffff',
      border: isDark ? '#334155' : '#e2e8f0',
      text: isDark ? '#f1f5f9' : '#1e293b'
    },
    axis: isDark ? '#94a3b8' : '#64748b',
    grid: isDark ? '#334155' : '#94a3b8'
  };

  // Dashboard state
  const [stats, setStats] = useState(null);

  // Users state
  const [users, setUsers] = useState([]);
  const [userSearch, setUserSearch] = useState('');
  const [filteredUsers, setFilteredUsers] = useState([]);
  const [userFilter, setUserFilter] = useState('all'); // all, active, banned, admin
  const [editingUser, setEditingUser] = useState(null);
  const [editUserForm, setEditUserForm] = useState({
    username: '',
    email: '',
    displayName: '',
    bio: '',
    role: 'user'
  });
  const [resetPasswordUser, setResetPasswordUser] = useState(null);
  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [showNewPassword, setShowNewPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const [passwordStrength, setPasswordStrength] = useState({ strength: '', percentage: 0, color: '' });

  // Stories state
  const [stories, setStories] = useState([]);
  const [storySearch, setStorySearch] = useState('');

  // Announcements state
  const [announcements, setAnnouncements] = useState([]);
  const [announcementForm, setAnnouncementForm] = useState({ title: '', content: '' });

  useEffect(() => {
    if (!isAdmin()) {
      navigate('/');
      toast.error('Brak uprawnień administratora');
    }
  }, [isAdmin, navigate]);

  useEffect(() => {
    if (activeTab === 'dashboard') {
      fetchStatistics();
    } else if (activeTab === 'users') {
      fetchUsers();
    } else if (activeTab === 'stories') {
      fetchStories();
    } else if (activeTab === 'announcements') {
      fetchAnnouncements();
    }
  }, [activeTab]);

  const fetchStatistics = async () => {
    setLoading(true);
    try {
      const response = await adminAPI.getStatistics();
      setStats(response.data);
    } catch (error) {
      console.error('Error fetching statistics:', error);
      toast.error('Nie udało się pobrać statystyk');
    } finally {
      setLoading(false);
    }
  };

  const fetchUsers = async () => {
    setLoading(true);
    try {
      const response = await adminAPI.getAllUsers(userSearch);
      setUsers(response.data);
      setFilteredUsers(response.data);
    } catch (error) {
      console.error('Error fetching users:', error);
      toast.error('Nie udało się pobrać użytkowników');
    } finally {
      setLoading(false);
    }
  };

  // Filter users based on selected filter
  useEffect(() => {
    if (users.length === 0) return;

    let filtered = users;
    
    switch (userFilter) {
      case 'active':
        filtered = users.filter(user => !user.isBanned);
        break;
      case 'banned':
        filtered = users.filter(user => user.isBanned);
        break;
      case 'admin':
        filtered = users.filter(user => user.role === 'admin');
        break;
      default:
        filtered = users;
    }

    setFilteredUsers(filtered);
  }, [userFilter, users]);

  const fetchStories = async () => {
    setLoading(true);
    try {
      const response = await adminAPI.getAllStories(storySearch);
      setStories(response.data);
    } catch (error) {
      console.error('Error fetching stories:', error);
      toast.error('Nie udało się pobrać opowiadań');
    } finally {
      setLoading(false);
    }
  };

  const fetchAnnouncements = async () => {
    setLoading(true);
    try {
      const response = await adminAPI.getAnnouncements();
      setAnnouncements(response.data);
    } catch (error) {
      console.error('Error fetching announcements:', error);
      toast.error('Nie udało się pobrać ogłoszeń');
    } finally {
      setLoading(false);
    }
  };

  const handleBanUser = async (userId, currentBanStatus) => {
    if (!window.confirm(`Czy na pewno chcesz ${currentBanStatus ? 'odbanować' : 'zbanować'} tego użytkownika?`)) {
      return;
    }

    try {
      if (currentBanStatus) {
        await adminAPI.unbanUser(userId);
        toast.success('Użytkownik odbanowany');
      } else {
        await adminAPI.banUser(userId);
        toast.success('Użytkownik zbanowany');
      }
      fetchUsers();
    } catch (error) {
      console.error('Error banning/unbanning user:', error);
      toast.error('Nie udało się zmienić statusu użytkownika');
    }
  };

  const handleEditUser = (user) => {
    setEditingUser(user);
    setEditUserForm({
      username: user.username,
      email: user.email,
      displayName: user.displayName || '',
      bio: user.bio || '',
      role: user.role || 'user'
    });
  };

  const handleUpdateUser = async (e) => {
    e.preventDefault();

    if (!editUserForm.username || !editUserForm.email) {
      toast.error('Nazwa użytkownika i email są wymagane');
      return;
    }

    try {
      await adminAPI.updateUser(editingUser.id, editUserForm);
      toast.success('Użytkownik zaktualizowany');
      setEditingUser(null);
      setEditUserForm({ username: '', email: '', displayName: '', bio: '', role: 'user' });
      fetchUsers();
    } catch (error) {
      console.error('Error updating user:', error);
      toast.error(error.response?.data?.message || 'Nie udało się zaktualizować użytkownika');
    }
  };

  const handleResetPassword = async (e) => {
    e.preventDefault();

    if (newPassword !== confirmPassword) {
      toast.error('Hasła nie są identyczne');
      return;
    }

    // Validate new password strength
    const passwordValidation = validatePassword(newPassword);
    if (!passwordValidation.valid) {
      toast.error(passwordValidation.errors[0]);
      return;
    }

    try {
      const encryptedPassword = encryptPassword(newPassword);
      await adminAPI.resetUserPassword(resetPasswordUser.id, encryptedPassword);
      toast.success('Hasło zostało zresetowane');
      setResetPasswordUser(null);
      setNewPassword('');
      setConfirmPassword('');
    } catch (error) {
      console.error('Error resetting password:', error);
      toast.error(error.response?.data?.message || 'Nie udało się zresetować hasła');
    }
  };

  const handleDeleteUser = async (userId) => {
    if (!window.confirm('Czy na pewno chcesz usunąć tego użytkownika? Ta operacja jest nieodwracalna!')) {
      return;
    }

    try {
      await adminAPI.deleteUser(userId);
      toast.success('Użytkownik usunięty');
      fetchUsers();
    } catch (error) {
      console.error('Error deleting user:', error);
      toast.error(error.response?.data?.message || 'Nie udało się usunąć użytkownika');
    }
  };

  const handleDeleteStory = async (storyId) => {
    if (!window.confirm('Czy na pewno chcesz usunąć to opowiadanie? Ta operacja jest nieodwracalna!')) {
      return;
    }

    try {
      await adminAPI.deleteStory(storyId);
      toast.success('Opowiadanie usunięte');
      fetchStories();
    } catch (error) {
      console.error('Error deleting story:', error);
      toast.error('Nie udało się usunąć opowiadania');
    }
  };

  const handleToggleStoryVisibility = async (storyId, currentVisibility) => {
    const newVisibility = currentVisibility === 'public_' ? 'private_' : 'public_';
    
    try {
      await adminAPI.updateStoryVisibility(storyId, newVisibility);
      toast.success('Widoczność zmieniona');
      fetchStories();
    } catch (error) {
      console.error('Error updating story visibility:', error);
      toast.error('Nie udało się zmienić widoczności');
    }
  };

  const handleCreateAnnouncement = async (e) => {
    e.preventDefault();
    
    if (!announcementForm.title || !announcementForm.content) {
      toast.error('Wypełnij wszystkie pola');
      return;
    }

    try {
      await adminAPI.createAnnouncement(announcementForm);
      toast.success('Ogłoszenie utworzone');
      setAnnouncementForm({ title: '', content: '' });
      fetchAnnouncements();
    } catch (error) {
      console.error('Error creating announcement:', error);
      toast.error('Nie udało się utworzyć ogłoszenia');
    }
  };

  const handleDeleteAnnouncement = async (id) => {
    if (!window.confirm('Czy na pewno chcesz usunąć to ogłoszenie?')) {
      return;
    }

    try {
      await adminAPI.deleteAnnouncement(id);
      // Update state immediately for better UX
      setAnnouncements(announcements.filter(a => a.id !== id));
      toast.success('Ogłoszenie usunięte');
    } catch (error) {
      console.error('Error deleting announcement:', error);
      toast.error('Nie udało się usunąć ogłoszenia');
      // Refresh on error to restore correct state
      fetchAnnouncements();
    }
  };

  return (
    <div className="py-8">
      <div className="container-custom">
        <div className="mb-8">
          <h1 className="text-4xl font-bold text-secondary-900 dark:text-secondary-100 mb-2">
            Panel Administratora
          </h1>
          <p className="text-secondary-600 dark:text-secondary-400">
            Zarządzanie platformą StoryVerse
          </p>
        </div>

        {/* Tabs */}
        <div className="flex flex-wrap gap-2 mb-6 border-b border-secondary-200 dark:border-secondary-700">
          <button
            onClick={() => setActiveTab('dashboard')}
            className={`px-6 py-3 font-medium flex items-center gap-2 border-b-2 transition-colors ${
              activeTab === 'dashboard'
                ? 'border-primary-600 text-primary-600 dark:text-primary-400'
                : 'border-transparent text-secondary-600 dark:text-secondary-400 hover:text-secondary-900 dark:hover:text-secondary-200'
            }`}
          >
            <BarChart3 className="h-5 w-5" />
            Dashboard
          </button>
          <button
            onClick={() => setActiveTab('users')}
            className={`px-6 py-3 font-medium flex items-center gap-2 border-b-2 transition-colors ${
              activeTab === 'users'
                ? 'border-primary-600 text-primary-600 dark:text-primary-400'
                : 'border-transparent text-secondary-600 dark:text-secondary-400 hover:text-secondary-900 dark:hover:text-secondary-200'
            }`}
          >
            <Users className="h-5 w-5" />
            Użytkownicy
          </button>
          <button
            onClick={() => setActiveTab('stories')}
            className={`px-6 py-3 font-medium flex items-center gap-2 border-b-2 transition-colors ${
              activeTab === 'stories'
                ? 'border-primary-600 text-primary-600 dark:text-primary-400'
                : 'border-transparent text-secondary-600 dark:text-secondary-400 hover:text-secondary-900 dark:hover:text-secondary-200'
            }`}
          >
            <BookOpen className="h-5 w-5" />
            Opowiadania
          </button>
          <button
            onClick={() => setActiveTab('announcements')}
            className={`px-6 py-3 font-medium flex items-center gap-2 border-b-2 transition-colors ${
              activeTab === 'announcements'
                ? 'border-primary-600 text-primary-600 dark:text-primary-400'
                : 'border-transparent text-secondary-600 dark:text-secondary-400 hover:text-secondary-900 dark:hover:text-secondary-200'
            }`}
          >
            <Megaphone className="h-5 w-5" />
            Ogłoszenia
          </button>
        </div>

        {/* Dashboard Tab */}
        {activeTab === 'dashboard' && (
          <div>
            {loading ? (
              <div className="flex justify-center py-12">
                <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600 dark:border-primary-400"></div>
              </div>
            ) : stats ? (
              <div className="space-y-6">
                {/* Time-based Quick Stats */}
                <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                  <div className="card p-4 bg-gradient-to-br from-blue-50 to-blue-100 dark:from-blue-950 dark:to-blue-900 border-blue-200 dark:border-blue-800">
                    <div className="flex items-center justify-between mb-2">
                      <Clock className="h-5 w-5 text-blue-600 dark:text-blue-300" />
                      <span className="text-xs font-semibold text-blue-700 dark:text-blue-300">DZIŚ</span>
                    </div>
                    <p className="text-2xl font-bold text-blue-900 dark:text-blue-100">
                      {stats.usersToday || 0} / {stats.storiesToday || 0}
                    </p>
                    <p className="text-xs text-blue-700 dark:text-blue-300 mt-1">Użytkownicy / Historie</p>
                  </div>

                  <div className="card p-4 bg-gradient-to-br from-green-50 to-green-100 dark:from-green-950 dark:to-green-900 border-green-200 dark:border-green-800">
                    <div className="flex items-center justify-between mb-2">
                      <Calendar className="h-5 w-5 text-green-600 dark:text-green-300" />
                      <span className="text-xs font-semibold text-green-700 dark:text-green-300">TEN TYDZIEŃ</span>
                    </div>
                    <p className="text-2xl font-bold text-green-900 dark:text-green-100">
                      {stats.usersThisWeek || 0} / {stats.storiesThisWeek || 0}
                    </p>
                    <p className="text-xs text-green-700 dark:text-green-300 mt-1">Użytkownicy / Historie</p>
                  </div>

                  <div className="card p-4 bg-gradient-to-br from-purple-50 to-purple-100 dark:from-purple-950 dark:to-purple-900 border-purple-200 dark:border-purple-800">
                    <div className="flex items-center justify-between mb-2">
                      <Zap className="h-5 w-5 text-purple-600 dark:text-purple-300" />
                      <span className="text-xs font-semibold text-purple-700 dark:text-purple-300">TEN MIESIĄC</span>
                    </div>
                    <p className="text-2xl font-bold text-purple-900 dark:text-purple-100">
                      {stats.usersThisMonth || 0} / {stats.storiesThisMonth || 0}
                    </p>
                    <p className="text-xs text-purple-700 dark:text-purple-300 mt-1">Użytkownicy / Historie</p>
                  </div>
                </div>

                {/* Main Stats Grid */}
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
                  {/* Total Users */}
                  <div className="card p-6">
                    <div className="flex items-center justify-between mb-4">
                      <div className="p-3 bg-blue-100 dark:bg-blue-900 rounded-lg">
                        <Users className="h-6 w-6 text-blue-600 dark:text-blue-300" />
                      </div>
                      <TrendingUp className="h-5 w-5 text-green-500" />
                    </div>
                    <h3 className="text-secondary-600 dark:text-secondary-400 text-sm font-medium mb-1">
                      Wszyscy użytkownicy
                    </h3>
                    <p className="text-3xl font-bold text-secondary-900 dark:text-secondary-100">
                      {stats.totalUsers}
                    </p>
                    <p className="text-sm text-green-600 dark:text-green-400 mt-2">
                      Aktywnych: {stats.activeUsers}
                    </p>
                  </div>

                  {/* Total Stories */}
                  <div className="card p-6">
                    <div className="flex items-center justify-between mb-4">
                      <div className="p-3 bg-purple-100 dark:bg-purple-900 rounded-lg">
                        <BookOpen className="h-6 w-6 text-purple-600 dark:text-purple-300" />
                      </div>
                      <Activity className="h-5 w-5 text-purple-500" />
                    </div>
                    <h3 className="text-secondary-600 dark:text-secondary-400 text-sm font-medium mb-1">
                      Wszystkie historie
                    </h3>
                    <p className="text-3xl font-bold text-secondary-900 dark:text-secondary-100">
                      {stats.totalStories}
                    </p>
                    <p className="text-sm text-secondary-500 dark:text-secondary-400 mt-2">
                      Publicznych: {stats.publicStories}
                    </p>
                  </div>

                  {/* Banned Users */}
                  <div className="card p-6">
                    <div className="flex items-center justify-between mb-4">
                      <div className="p-3 bg-red-100 dark:bg-red-900 rounded-lg">
                        <Ban className="h-6 w-6 text-red-600 dark:text-red-300" />
                      </div>
                    </div>
                    <h3 className="text-secondary-600 dark:text-secondary-400 text-sm font-medium mb-1">
                      Zbanowani
                    </h3>
                    <p className="text-3xl font-bold text-secondary-900 dark:text-secondary-100">
                      {stats.bannedUsers}
                    </p>
                    <p className="text-sm text-secondary-500 dark:text-secondary-400 mt-2">
                      {((stats.bannedUsers / stats.totalUsers) * 100).toFixed(1)}% użytkowników
                    </p>
                  </div>

                  {/* Avg Stories per User */}
                  <div className="card p-6">
                    <div className="flex items-center justify-between mb-4">
                      <div className="p-3 bg-indigo-100 dark:bg-indigo-900 rounded-lg">
                        <BarChart3 className="h-6 w-6 text-indigo-600 dark:text-indigo-300" />
                      </div>
                    </div>
                    <h3 className="text-secondary-600 dark:text-secondary-400 text-sm font-medium mb-1">
                      Średnio historii
                    </h3>
                    <p className="text-3xl font-bold text-secondary-900 dark:text-secondary-100">
                      {(stats.totalStories / stats.activeUsers).toFixed(1)}
                    </p>
                    <p className="text-sm text-secondary-500 dark:text-secondary-400 mt-2">
                      Na użytkownika
                    </p>
                  </div>
                </div>

                {/* Charts Section */}
                <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
                  {/* Monthly Growth Chart */}
                  <div className="card p-6">
                    <h3 className="text-lg font-semibold text-secondary-900 dark:text-secondary-100 mb-4 flex items-center gap-2">
                      <TrendingUp className="h-5 w-5 text-primary-600 dark:text-primary-400" />
                      Wzrost w ostatnich 6 miesiącach
                    </h3>
                    <ResponsiveContainer width="100%" height={300}>
                      <LineChart data={stats.monthlyGrowth || []}>
                        <CartesianGrid strokeDasharray="3 3" stroke={chartColors.grid} />
                        <XAxis 
                          dataKey="monthNumber" 
                          tickFormatter={(month) => {
                            const months = ['Sty', 'Lut', 'Mar', 'Kwi', 'Maj', 'Cze', 'Lip', 'Sie', 'Wrz', 'Paź', 'Lis', 'Gru'];
                            return months[month - 1];
                          }}
                          stroke={chartColors.axis}
                          style={{ fill: chartColors.axis }}
                        />
                        <YAxis stroke={chartColors.axis} style={{ fill: chartColors.axis }} />
                        <Tooltip 
                          contentStyle={{ 
                            backgroundColor: chartColors.tooltip.bg,
                            border: `1px solid ${chartColors.tooltip.border}`,
                            borderRadius: '0.5rem',
                            color: chartColors.tooltip.text
                          }}
                          labelStyle={{ color: chartColors.tooltip.text }}
                          itemStyle={{ color: chartColors.tooltip.text }}
                          labelFormatter={(month) => {
                            const months = ['Styczeń', 'Luty', 'Marzec', 'Kwiecień', 'Maj', 'Czerwiec', 'Lipiec', 'Sierpień', 'Wrzesień', 'Październik', 'Listopad', 'Grudzień'];
                            return months[month - 1];
                          }}
                        />
                        <Legend />
                        <Line 
                          type="monotone" 
                          dataKey="users" 
                          stroke="#3b82f6" 
                          strokeWidth={2}
                          name="Użytkownicy"
                          dot={{ fill: '#3b82f6' }}
                        />
                        <Line 
                          type="monotone" 
                          dataKey="stories" 
                          stroke="#a855f7" 
                          strokeWidth={2}
                          name="Historie"
                          dot={{ fill: '#a855f7' }}
                        />
                      </LineChart>
                    </ResponsiveContainer>
                  </div>

                  {/* Story Visibility Pie Chart */}
                  <div className="card p-6">
                    <h3 className="text-lg font-semibold text-secondary-900 dark:text-secondary-100 mb-4 flex items-center gap-2">
                      <Eye className="h-5 w-5 text-primary-600 dark:text-primary-400" />
                      Widoczność historii
                    </h3>
                    <ResponsiveContainer width="100%" height={300}>
                      <PieChart>
                        <Pie
                          data={[
                            { name: 'Publiczne', value: stats.publicStories, color: '#10b981' },
                            { name: 'Prywatne', value: stats.privateStories, color: '#f59e0b' }
                          ]}
                          cx="50%"
                          cy="50%"
                          labelLine={false}
                          label={({ name, percent }) => `${name}: ${(percent * 100).toFixed(0)}%`}
                          outerRadius={100}
                          fill="#8884d8"
                          dataKey="value"
                          style={{ fontSize: '14px', fontWeight: '600', fill: '#1e293b' }}
                        >
                          {[
                            { name: 'Publiczne', value: stats.publicStories, color: '#10b981' },
                            { name: 'Prywatne', value: stats.privateStories, color: '#f59e0b' }
                          ].map((entry, index) => (
                            <Cell key={`cell-${index}`} fill={entry.color} />
                          ))}
                        </Pie>
                        <Tooltip 
                          contentStyle={{ 
                            backgroundColor: chartColors.tooltip.bg,
                            border: `1px solid ${chartColors.tooltip.border}`,
                            borderRadius: '0.5rem',
                            color: chartColors.tooltip.text
                          }}
                          labelStyle={{ color: chartColors.tooltip.text }}
                          itemStyle={{ color: chartColors.tooltip.text }}
                        />
                        <Legend wrapperStyle={{ color: chartColors.axis }} />
                      </PieChart>
                    </ResponsiveContainer>
                  </div>

                  {/* User Status Bar Chart */}
                  <div className="card p-6">
                    <h3 className="text-lg font-semibold text-secondary-900 dark:text-secondary-100 mb-4 flex items-center gap-2">
                      <Users className="h-5 w-5 text-primary-600 dark:text-primary-400" />
                      Status użytkowników
                    </h3>
                    <ResponsiveContainer width="100%" height={300}>
                      <BarChart
                        data={[
                          { name: 'Aktywni', value: stats.activeUsers, color: '#10b981' },
                          { name: 'Zbanowani', value: stats.bannedUsers, color: '#ef4444' },
                          { name: 'Administratorzy', value: stats.adminCount || 0, color: '#6366f1' }
                        ]}
                      >
                        <CartesianGrid strokeDasharray="3 3" stroke={chartColors.grid} />
                        <XAxis dataKey="name" stroke={chartColors.axis} style={{ fill: chartColors.axis }} />
                        <YAxis stroke={chartColors.axis} style={{ fill: chartColors.axis }} />
                        <Tooltip 
                          contentStyle={{ 
                            backgroundColor: chartColors.tooltip.bg,
                            border: `1px solid ${chartColors.tooltip.border}`,
                            borderRadius: '0.5rem',
                            color: chartColors.tooltip.text
                          }}
                          labelStyle={{ color: chartColors.tooltip.text }}
                          itemStyle={{ color: chartColors.tooltip.text }}
                          formatter={(value) => value}
                        />
                        <Bar dataKey="value" fill="#8884d8" name="Liczba użytkowników">
                          {[
                            { name: 'Aktywni', value: stats.activeUsers, color: '#10b981' },
                            { name: 'Zbanowani', value: stats.bannedUsers, color: '#ef4444' },
                            { name: 'Administratorzy', value: stats.adminCount || 0, color: '#6366f1' }
                          ].map((entry, index) => (
                            <Cell key={`cell-${index}`} fill={entry.color} />
                          ))}
                        </Bar>
                      </BarChart>
                    </ResponsiveContainer>
                  </div>

                  {/* Time Period Comparison Bar Chart */}
                  <div className="card p-6">
                    <h3 className="text-lg font-semibold text-secondary-900 dark:text-secondary-100 mb-4 flex items-center gap-2">
                      <Activity className="h-5 w-5 text-primary-600 dark:text-primary-400" />
                      Porównanie okresów czasowych
                    </h3>
                    <ResponsiveContainer width="100%" height={300}>
                      <BarChart 
                        data={[
                          { 
                            period: 'Dzisiaj', 
                            Użytkownicy: stats.usersToday || 0, 
                            Historie: stats.storiesToday || 0 
                          },
                          { 
                            period: 'Ten tydzień', 
                            Użytkownicy: stats.usersThisWeek || 0, 
                            Historie: stats.storiesThisWeek || 0 
                          },
                          { 
                            period: 'Ten miesiąc', 
                            Użytkownicy: stats.usersThisMonth || 0, 
                            Historie: stats.storiesThisMonth || 0 
                          }
                        ]}
                      >
                        <CartesianGrid strokeDasharray="3 3" stroke={chartColors.grid} />
                        <XAxis 
                          dataKey="period"
                          stroke={chartColors.axis}
                          style={{ fill: chartColors.axis }}
                        />
                        <YAxis stroke={chartColors.axis} style={{ fill: chartColors.axis }} />
                        <Tooltip 
                          contentStyle={{ 
                            backgroundColor: chartColors.tooltip.bg,
                            border: `1px solid ${chartColors.tooltip.border}`,
                            borderRadius: '0.5rem',
                            color: chartColors.tooltip.text
                          }}
                          labelStyle={{ color: chartColors.tooltip.text }}
                          itemStyle={{ color: chartColors.tooltip.text }}
                        />
                        <Legend />
                        <Bar dataKey="Użytkownicy" fill="#3b82f6" />
                        <Bar dataKey="Historie" fill="#a855f7" />
                      </BarChart>
                    </ResponsiveContainer>
                  </div>
                </div>
              </div>
            ) : null}
          </div>
        )}

        {/* Users Tab */}
        {activeTab === 'users' && (
          <div>
            {/* Search and Filter */}
            <div className="card p-6 mb-6">
              <div className="flex flex-col gap-4">
                <div className="flex items-center gap-4">
                  <div className="flex-1 relative">
                    <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 h-5 w-5 text-secondary-400" />
                    <input
                      type="text"
                      placeholder="Szukaj po nazwie użytkownika lub emailu..."
                      value={userSearch}
                      onChange={(e) => setUserSearch(e.target.value)}
                      onKeyPress={(e) => e.key === 'Enter' && fetchUsers()}
                      className="w-full pl-10 pr-4 py-2 border border-secondary-300 dark:border-secondary-600 rounded-lg bg-white dark:bg-secondary-800 text-secondary-900 dark:text-secondary-100 focus:ring-2 focus:ring-primary-500 dark:focus:ring-primary-600 focus:border-transparent"
                    />
                  </div>
                  <button
                    onClick={fetchUsers}
                    className="btn-primary flex items-center gap-2"
                  >
                    <Search className="h-4 w-4" />
                    Szukaj
                  </button>
                  <button
                    onClick={() => {
                      setUserSearch('');
                      setUserFilter('all');
                      fetchUsers();
                    }}
                    className="btn-secondary flex items-center gap-2"
                    title="Odśwież listę"
                  >
                    <RefreshCw className="h-4 w-4" />
                  </button>
                </div>

                {/* Filter Buttons */}
                <div className="flex flex-wrap gap-2">
                  <button
                    onClick={() => setUserFilter('all')}
                    className={`px-4 py-2 rounded-lg text-sm font-medium transition-colors ${
                      userFilter === 'all'
                        ? 'bg-primary-600 text-white'
                        : 'bg-secondary-100 dark:bg-secondary-800 text-secondary-700 dark:text-secondary-300 hover:bg-secondary-200 dark:hover:bg-secondary-700'
                    }`}
                  >
                    Wszyscy ({users.length})
                  </button>
                  <button
                    onClick={() => setUserFilter('active')}
                    className={`px-4 py-2 rounded-lg text-sm font-medium transition-colors ${
                      userFilter === 'active'
                        ? 'bg-green-600 text-white'
                        : 'bg-secondary-100 dark:bg-secondary-800 text-secondary-700 dark:text-secondary-300 hover:bg-secondary-200 dark:hover:bg-secondary-700'
                    }`}
                  >
                    Aktywni ({users.filter(u => !u.isBanned).length})
                  </button>
                  <button
                    onClick={() => setUserFilter('banned')}
                    className={`px-4 py-2 rounded-lg text-sm font-medium transition-colors ${
                      userFilter === 'banned'
                        ? 'bg-red-600 text-white'
                        : 'bg-secondary-100 dark:bg-secondary-800 text-secondary-700 dark:text-secondary-300 hover:bg-secondary-200 dark:hover:bg-secondary-700'
                    }`}
                  >
                    Zbanowani ({users.filter(u => u.isBanned).length})
                  </button>
                  <button
                    onClick={() => setUserFilter('admin')}
                    className={`px-4 py-2 rounded-lg text-sm font-medium transition-colors ${
                      userFilter === 'admin'
                        ? 'bg-purple-600 text-white'
                        : 'bg-secondary-100 dark:bg-secondary-800 text-secondary-700 dark:text-secondary-300 hover:bg-secondary-200 dark:hover:bg-secondary-700'
                    }`}
                  >
                    Administratorzy ({users.filter(u => u.role === 'admin').length})
                  </button>
                </div>
              </div>
            </div>

            {loading ? (
              <div className="flex justify-center py-12">
                <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600 dark:border-primary-400"></div>
              </div>
            ) : (
              <>
                {/* Users Summary */}
                {users.length > 0 && (
                  <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-6">
                    <div className="card p-4">
                      <div className="flex items-center gap-3">
                        <div className="p-2 bg-blue-100 dark:bg-blue-900 rounded-lg">
                          <Users className="h-5 w-5 text-blue-600 dark:text-blue-300" />
                        </div>
                        <div>
                          <p className="text-sm text-secondary-600 dark:text-secondary-400">Wyświetlono</p>
                          <p className="text-xl font-bold text-secondary-900 dark:text-secondary-100">
                            {filteredUsers.length}
                          </p>
                        </div>
                      </div>
                    </div>
                    <div className="card p-4">
                      <div className="flex items-center gap-3">
                        <div className="p-2 bg-green-100 dark:bg-green-900 rounded-lg">
                          <Activity className="h-5 w-5 text-green-600 dark:text-green-300" />
                        </div>
                        <div>
                          <p className="text-sm text-secondary-600 dark:text-secondary-400">Aktywnych</p>
                          <p className="text-xl font-bold text-secondary-900 dark:text-secondary-100">
                            {users.filter(u => !u.isBanned).length}
                          </p>
                        </div>
                      </div>
                    </div>
                    <div className="card p-4">
                      <div className="flex items-center gap-3">
                        <div className="p-2 bg-red-100 dark:bg-red-900 rounded-lg">
                          <Ban className="h-5 w-5 text-red-600 dark:text-red-300" />
                        </div>
                        <div>
                          <p className="text-sm text-secondary-600 dark:text-secondary-400">Zbanowanych</p>
                          <p className="text-xl font-bold text-secondary-900 dark:text-secondary-100">
                            {users.filter(u => u.isBanned).length}
                          </p>
                        </div>
                      </div>
                    </div>
                    <div className="card p-4">
                      <div className="flex items-center gap-3">
                        <div className="p-2 bg-purple-100 dark:bg-purple-900 rounded-lg">
                          <Lock className="h-5 w-5 text-purple-600 dark:text-purple-300" />
                        </div>
                        <div>
                          <p className="text-sm text-secondary-600 dark:text-secondary-400">Adminów</p>
                          <p className="text-xl font-bold text-secondary-900 dark:text-secondary-100">
                            {users.filter(u => u.role === 'admin').length}
                          </p>
                        </div>
                      </div>
                    </div>
                  </div>
                )}

                <div className="card overflow-hidden">
                <div className="overflow-x-auto">
                  <table className="w-full">
                    <thead className="bg-secondary-50 dark:bg-secondary-800">
                      <tr>
                        <th className="px-6 py-3 text-left text-xs font-medium text-secondary-500 dark:text-secondary-400 uppercase tracking-wider">
                          Użytkownik
                        </th>
                        <th className="px-6 py-3 text-left text-xs font-medium text-secondary-500 dark:text-secondary-400 uppercase tracking-wider">
                          Email
                        </th>
                        <th className="px-6 py-3 text-left text-xs font-medium text-secondary-500 dark:text-secondary-400 uppercase tracking-wider">
                          Rola
                        </th>
                        <th className="px-6 py-3 text-left text-xs font-medium text-secondary-500 dark:text-secondary-400 uppercase tracking-wider">
                          Opowiadania
                        </th>
                        <th className="px-6 py-3 text-left text-xs font-medium text-secondary-500 dark:text-secondary-400 uppercase tracking-wider">
                          Data rejestracji
                        </th>
                        <th className="px-6 py-3 text-left text-xs font-medium text-secondary-500 dark:text-secondary-400 uppercase tracking-wider">
                          Status
                        </th>
                        <th className="px-6 py-3 text-left text-xs font-medium text-secondary-500 dark:text-secondary-400 uppercase tracking-wider">
                          Akcje
                        </th>
                      </tr>
                    </thead>
                    <tbody className="bg-white dark:bg-secondary-900 divide-y divide-secondary-200 dark:divide-secondary-700">
                      {filteredUsers.map((user) => (
                        <tr key={user.id}>
                          <td className="px-6 py-4 whitespace-nowrap">
                            <div className="flex items-center">
                              <div className="h-10 w-10 flex-shrink-0 rounded-full overflow-hidden">
                                {user.avatar ? (
                                  <OptimizedImage
                                    src={user.avatar}
                                    alt={user.username}
                                    className="h-10 w-10 rounded-full object-cover"
                                    placeholder={
                                      <div className="h-10 w-10 rounded-full bg-primary-600 flex items-center justify-center">
                                        <span className="text-white font-medium">
                                          {user.username.charAt(0).toUpperCase()}
                                        </span>
                                      </div>
                                    }
                                  />
                                ) : (
                                  <div className="h-10 w-10 rounded-full bg-primary-600 flex items-center justify-center">
                                    <span className="text-white font-medium">
                                      {user.username.charAt(0).toUpperCase()}
                                    </span>
                                  </div>
                                )}
                              </div>
                              <div className="ml-4">
                                <div className="text-sm font-medium text-secondary-900 dark:text-secondary-100">
                                  {user.displayName || user.username}
                                </div>
                                <div className="text-sm text-secondary-500 dark:text-secondary-400">
                                  @{user.username} · ID: {user.id}
                                </div>
                              </div>
                            </div>
                          </td>
                          <td className="px-6 py-4 whitespace-nowrap text-sm text-secondary-500 dark:text-secondary-400">
                            {user.email}
                          </td>
                          <td className="px-6 py-4 whitespace-nowrap">
                            <span className={`px-2 py-1 inline-flex text-xs leading-5 font-semibold rounded-full ${
                              user.role === 'admin'
                                ? 'bg-purple-100 text-purple-800 dark:bg-purple-900 dark:text-purple-200'
                                : 'bg-green-100 text-green-800 dark:bg-green-900 dark:text-green-200'
                            }`}>
                              {user.role === 'admin' ? 'Administrator' : 'Użytkownik'}
                            </span>
                          </td>
                          <td className="px-6 py-4 whitespace-nowrap text-sm text-secondary-500 dark:text-secondary-400">
                            <div className="flex items-center gap-1">
                              <BookOpen className="h-4 w-4" />
                              {user.storyCount}
                            </div>
                          </td>
                          <td className="px-6 py-4 whitespace-nowrap text-sm text-secondary-500 dark:text-secondary-400">
                            <div className="flex items-center gap-1" title={new Date(user.createdAt).toLocaleString('pl-PL')}>
                              <Calendar className="h-4 w-4" />
                              {new Date(user.createdAt).toLocaleDateString('pl-PL')}
                            </div>
                          </td>
                          <td className="px-6 py-4 whitespace-nowrap">
                            <span className={`px-2 py-1 inline-flex text-xs leading-5 font-semibold rounded-full ${
                              user.isBanned
                                ? 'bg-red-100 text-red-800 dark:bg-red-900 dark:text-red-200'
                                : 'bg-green-100 text-green-800 dark:bg-green-900 dark:text-green-200'
                            }`}>
                              {user.isBanned ? 'Zbanowany' : 'Aktywny'}
                            </span>
                          </td>
                          <td className="px-6 py-4 whitespace-nowrap text-sm font-medium">
                            <div className="flex items-center gap-2">
                              <button
                                onClick={() => navigate(`/profile/${user.username}`)}
                                className="p-2 text-blue-600 hover:text-blue-900 dark:text-blue-400 dark:hover:text-blue-300 hover:bg-blue-50 dark:hover:bg-blue-900/30 rounded-lg transition-colors"
                                title="Zobacz profil użytkownika"
                              >
                                <Eye className="h-5 w-5" />
                              </button>
                              <button
                                onClick={() => handleEditUser(user)}
                                className="p-2 text-purple-600 hover:text-purple-900 dark:text-purple-400 dark:hover:text-purple-300 hover:bg-purple-50 dark:hover:bg-purple-900/30 rounded-lg transition-colors"
                                title="Edytuj użytkownika"
                              >
                                <Edit className="h-5 w-5" />
                              </button>
                              <button
                                onClick={() => setResetPasswordUser(user)}
                                className="p-2 text-orange-600 hover:text-orange-900 dark:text-orange-400 dark:hover:text-orange-300 hover:bg-orange-50 dark:hover:bg-orange-900/30 rounded-lg transition-colors"
                                title="Resetuj hasło użytkownika"
                              >
                                <Key className="h-5 w-5" />
                              </button>
                              <button
                                onClick={() => handleBanUser(user.id, user.isBanned)}
                                className={`p-2 rounded-lg transition-colors ${
                                  user.isBanned
                                    ? 'text-green-600 hover:text-green-900 dark:text-green-400 dark:hover:text-green-300 hover:bg-green-50 dark:hover:bg-green-900/30'
                                    : 'text-yellow-600 hover:text-yellow-900 dark:text-yellow-400 dark:hover:text-yellow-300 hover:bg-yellow-50 dark:hover:bg-yellow-900/30'
                                }`}
                                title={user.isBanned ? 'Odbanuj użytkownika' : 'Zbanuj użytkownika'}
                              >
                                {user.isBanned ? <Unlock className="h-5 w-5" /> : <Lock className="h-5 w-5" />}
                              </button>
                              {user.role !== 'admin' && (
                                <button
                                  onClick={() => handleDeleteUser(user.id)}
                                  className="p-2 text-red-600 hover:text-red-900 dark:text-red-400 dark:hover:text-red-300 hover:bg-red-50 dark:hover:bg-red-900/30 rounded-lg transition-colors"
                                  title="Usuń użytkownika (nieodwracalne)"
                                >
                                  <Trash2 className="h-5 w-5" />
                                </button>
                              )}
                            </div>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
                {filteredUsers.length === 0 && !loading && (
                  <div className="text-center py-12">
                    <Users className="mx-auto h-12 w-12 text-secondary-400" />
                    <h3 className="mt-2 text-sm font-medium text-secondary-900 dark:text-secondary-100">
                      Brak użytkowników
                    </h3>
                    <p className="mt-1 text-sm text-secondary-500 dark:text-secondary-400">
                      {userFilter === 'all' 
                        ? 'Nie znaleziono użytkowników spełniających kryteria wyszukiwania.'
                        : `Brak użytkowników w kategorii "${
                          userFilter === 'active' ? 'Aktywni' :
                          userFilter === 'banned' ? 'Zbanowani' :
                          userFilter === 'admin' ? 'Administratorzy' : ''
                        }"`
                      }
                    </p>
                  </div>
                )}
              </div>
              </>
            )}
          </div>
        )}

        {/* Stories Tab */}
        {activeTab === 'stories' && (
          <div>
            <div className="card p-6 mb-6">
              <div className="flex items-center gap-4">
                <div className="flex-1 relative">
                  <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 h-5 w-5 text-secondary-400" />
                  <input
                    type="text"
                    placeholder="Szukaj opowiadania..."
                    value={storySearch}
                    onChange={(e) => setStorySearch(e.target.value)}
                    className="w-full pl-10 pr-4 py-2 border border-secondary-300 dark:border-secondary-600 rounded-lg bg-white dark:bg-secondary-800 text-secondary-900 dark:text-secondary-100 focus:ring-2 focus:ring-primary-500 dark:focus:ring-primary-600 focus:border-transparent"
                  />
                </div>
                <button
                  onClick={fetchStories}
                  className="btn-primary"
                >
                  Szukaj
                </button>
              </div>
            </div>

            {loading ? (
              <div className="flex justify-center py-12">
                <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600 dark:border-primary-400"></div>
              </div>
            ) : (
              <div className="grid grid-cols-1 gap-6">
                {stories.map((story) => (
                  <div key={story.id} className="card p-6">
                    <div className="flex gap-6">
                      {/* Cover */}
                      <div className="flex-shrink-0 w-32 h-48">
                        {story.coverImage ? (
                          <OptimizedImage
                            src={story.coverImage}
                            alt={story.title}
                            className="w-32 h-48 object-cover rounded-lg"
                            placeholder={
                              <BookOpen className="h-12 w-12 text-secondary-400" />
                            }
                          />
                        ) : (
                          <div className="w-32 h-48 bg-secondary-200 dark:bg-secondary-700 rounded-lg flex items-center justify-center">
                            <BookOpen className="h-12 w-12 text-secondary-400" />
                          </div>
                        )}
                      </div>

                      {/* Content */}
                      <div className="flex-1">
                        <div className="flex items-start justify-between mb-2">
                          <div>
                            <h3 className="text-xl font-bold text-secondary-900 dark:text-secondary-100 mb-1">
                              {story.title}
                            </h3>
                            <p className="text-sm text-secondary-600 dark:text-secondary-400">
                              Autor: {story.author} • Wyświetlenia: {story.viewCount}
                            </p>
                          </div>
                          <div className="flex items-center gap-2">
                            <span className={`px-3 py-1 text-xs font-semibold rounded-full ${
                              story.visibility === 'public_'
                                ? 'bg-green-100 text-green-800 dark:bg-green-900 dark:text-green-200'
                                : 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900 dark:text-yellow-200'
                            }`}>
                              {story.visibility === 'public_' ? 'Publiczne' : 'Prywatne'}
                            </span>
                          </div>
                        </div>
                        
                        <p className="text-secondary-600 dark:text-secondary-400 mb-4 line-clamp-2">
                          {story.description}
                        </p>

                        <div className="flex items-center gap-2">
                          <button
                            onClick={() => navigate(`/story/${story.id}`)}
                            className="px-4 py-2 bg-blue-600 hover:bg-blue-700 dark:bg-blue-700 dark:hover:bg-blue-600 text-white rounded-lg transition-colors text-sm flex items-center gap-2"
                          >
                            <Eye className="h-4 w-4" />
                            Zobacz
                          </button>
                          <button
                            onClick={() => handleToggleStoryVisibility(story.id, story.visibility)}
                            className={`px-4 py-2 rounded-lg transition-colors text-sm flex items-center gap-2 ${
                              story.visibility === 'public_'
                                ? 'bg-yellow-600 hover:bg-yellow-700 dark:bg-yellow-700 dark:hover:bg-yellow-600 text-white'
                                : 'bg-green-600 hover:bg-green-700 dark:bg-green-700 dark:hover:bg-green-600 text-white'
                            }`}
                          >
                            {story.visibility === 'public_' ? (
                              <>
                                <EyeOff className="h-4 w-4" />
                                Ustaw prywatne
                              </>
                            ) : (
                              <>
                                <Eye className="h-4 w-4" />
                                Ustaw publiczne
                              </>
                            )}
                          </button>
                          <button
                            onClick={() => handleDeleteStory(story.id)}
                            className="px-4 py-2 bg-red-600 hover:bg-red-700 dark:bg-red-700 dark:hover:bg-red-600 text-white rounded-lg transition-colors text-sm flex items-center gap-2"
                          >
                            <Trash2 className="h-4 w-4" />
                            Usuń
                          </button>
                        </div>
                      </div>
                    </div>
                  </div>
                ))}

                {stories.length === 0 && (
                  <div className="card p-12 text-center">
                    <BookOpen className="mx-auto h-12 w-12 text-secondary-400" />
                    <h3 className="mt-2 text-sm font-medium text-secondary-900 dark:text-secondary-100">
                      Brak opowiadań
                    </h3>
                    <p className="mt-1 text-sm text-secondary-500 dark:text-secondary-400">
                      Nie znaleziono opowiadań spełniających kryteria wyszukiwania.
                    </p>
                  </div>
                )}
              </div>
            )}
          </div>
        )}

        {/* Announcements Tab */}
        {activeTab === 'announcements' && (
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            {/* Create Announcement Form */}
            <div className="card p-6">
              <h2 className="text-xl font-bold text-secondary-900 dark:text-secondary-100 mb-4">
                Nowe ogłoszenie
              </h2>
              <form onSubmit={handleCreateAnnouncement} className="space-y-4">
                <div>
                  <label className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-1">
                    Tytuł
                  </label>
                  <input
                    type="text"
                    value={announcementForm.title}
                    onChange={(e) => setAnnouncementForm({ ...announcementForm, title: e.target.value })}
                    className="input-field"
                    placeholder="Wprowadź tytuł ogłoszenia"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-1">
                    Treść
                  </label>
                  <textarea
                    value={announcementForm.content}
                    onChange={(e) => setAnnouncementForm({ ...announcementForm, content: e.target.value })}
                    rows={5}
                    className="input-field"
                    placeholder="Wprowadź treść ogłoszenia"
                  />
                </div>
                <button type="submit" className="btn-primary w-full">
                  Utwórz ogłoszenie
                </button>
              </form>
            </div>

            {/* Announcements List */}
            <div className="card p-6">
              <h2 className="text-xl font-bold text-secondary-900 dark:text-secondary-100 mb-4">
                Aktywne ogłoszenia
              </h2>
              {loading ? (
                <div className="flex justify-center py-8">
                  <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600 dark:border-primary-400"></div>
                </div>
              ) : announcements.length === 0 ? (
                <div className="text-center py-8">
                  <Megaphone className="mx-auto h-12 w-12 text-secondary-400" />
                  <p className="mt-2 text-sm text-secondary-500 dark:text-secondary-400">
                    Brak aktywnych ogłoszeń
                  </p>
                </div>
              ) : (
                <div className="space-y-4">
                  {announcements.map((announcement) => (
                    <div
                      key={announcement.id}
                      className="p-4 border border-secondary-200 dark:border-secondary-700 rounded-lg"
                    >
                      <div className="flex items-start justify-between mb-2">
                        <h3 className="font-semibold text-secondary-900 dark:text-secondary-100">
                          {announcement.title}
                        </h3>
                        <button
                          onClick={() => handleDeleteAnnouncement(announcement.id)}
                          className="text-red-600 hover:text-red-900 dark:text-red-400 dark:hover:text-red-300"
                        >
                          <Trash2 className="h-5 w-5" />
                        </button>
                      </div>
                      <p className="text-sm text-secondary-600 dark:text-secondary-400 mb-2">
                        {announcement.content}
                      </p>
                      <p className="text-xs text-secondary-500 dark:text-secondary-400">
                        {new Date(announcement.createdAt).toLocaleDateString('pl-PL')}
                      </p>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        )}
      </div>

      {/* Edit User Modal */}
      {editingUser && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center p-4 z-50">
          <div className="bg-white dark:bg-secondary-800 rounded-lg shadow-xl max-w-2xl w-full max-h-[90vh] overflow-y-auto">
            <div className="p-6">
              <div className="flex items-center justify-between mb-6">
                <h2 className="text-2xl font-bold text-secondary-900 dark:text-secondary-100">
                  Edytuj użytkownika
                </h2>
                <button
                  onClick={() => setEditingUser(null)}
                  className="p-2 text-secondary-500 hover:text-secondary-700 dark:text-secondary-400 dark:hover:text-secondary-200 rounded-lg hover:bg-secondary-100 dark:hover:bg-secondary-700 transition-colors"
                >
                  <X className="h-6 w-6" />
                </button>
              </div>

              <form onSubmit={handleUpdateUser} className="space-y-6">
                {/* Username */}
                <div>
                  <label className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                    Nazwa użytkownika *
                  </label>
                  <input
                    type="text"
                    value={editUserForm.username}
                    onChange={(e) => setEditUserForm({ ...editUserForm, username: e.target.value })}
                    className="w-full px-4 py-2 border border-secondary-300 dark:border-secondary-600 rounded-lg bg-white dark:bg-secondary-900 text-secondary-900 dark:text-secondary-100 focus:ring-2 focus:ring-primary-500 dark:focus:ring-primary-600 focus:border-transparent"
                    required
                  />
                </div>

                {/* Email */}
                <div>
                  <label className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                    Email *
                  </label>
                  <input
                    type="email"
                    value={editUserForm.email}
                    onChange={(e) => setEditUserForm({ ...editUserForm, email: e.target.value })}
                    className="w-full px-4 py-2 border border-secondary-300 dark:border-secondary-600 rounded-lg bg-white dark:bg-secondary-900 text-secondary-900 dark:text-secondary-100 focus:ring-2 focus:ring-primary-500 dark:focus:ring-primary-600 focus:border-transparent"
                    required
                  />
                </div>

                {/* Display Name */}
                <div>
                  <label className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                    Wyświetlana nazwa
                  </label>
                  <input
                    type="text"
                    value={editUserForm.displayName}
                    onChange={(e) => setEditUserForm({ ...editUserForm, displayName: e.target.value })}
                    className="w-full px-4 py-2 border border-secondary-300 dark:border-secondary-600 rounded-lg bg-white dark:bg-secondary-900 text-secondary-900 dark:text-secondary-100 focus:ring-2 focus:ring-primary-500 dark:focus:ring-primary-600 focus:border-transparent"
                  />
                </div>

                {/* Bio */}
                <div>
                  <label className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                    Biografia
                  </label>
                  <textarea
                    value={editUserForm.bio}
                    onChange={(e) => setEditUserForm({ ...editUserForm, bio: e.target.value })}
                    rows="3"
                    className="w-full px-4 py-2 border border-secondary-300 dark:border-secondary-600 rounded-lg bg-white dark:bg-secondary-900 text-secondary-900 dark:text-secondary-100 focus:ring-2 focus:ring-primary-500 dark:focus:ring-primary-600 focus:border-transparent resize-none"
                  />
                </div>

                {/* Role */}
                <div>
                  <label className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                    Rola
                  </label>
                  <select
                    value={editUserForm.role}
                    onChange={(e) => setEditUserForm({ ...editUserForm, role: e.target.value })}
                    className="w-full px-4 py-2 border border-secondary-300 dark:border-secondary-600 rounded-lg bg-white dark:bg-secondary-900 text-secondary-900 dark:text-secondary-100 focus:ring-2 focus:ring-primary-500 dark:focus:ring-primary-600 focus:border-transparent"
                  >
                    <option value="user">Użytkownik</option>
                    <option value="admin">Administrator</option>
                  </select>
                </div>

                {/* User Info */}
                <div className="p-4 bg-secondary-50 dark:bg-secondary-900 rounded-lg">
                  <p className="text-sm text-secondary-600 dark:text-secondary-400">
                    <span className="font-medium">ID użytkownika:</span> {editingUser.id}
                  </p>
                  <p className="text-sm text-secondary-600 dark:text-secondary-400 mt-1">
                    <span className="font-medium">Data rejestracji:</span>{' '}
                    {new Date(editingUser.createdAt).toLocaleDateString('pl-PL')}
                  </p>
                  <p className="text-sm text-secondary-600 dark:text-secondary-400 mt-1">
                    <span className="font-medium">Status:</span>{' '}
                    <span className={editingUser.isBanned ? 'text-red-600 dark:text-red-400' : 'text-green-600 dark:text-green-400'}>
                      {editingUser.isBanned ? 'Zbanowany' : 'Aktywny'}
                    </span>
                  </p>
                </div>

                {/* Actions */}
                <div className="flex gap-3 pt-4">
                  <button
                    type="submit"
                    className="flex-1 btn-primary"
                  >
                    Zapisz zmiany
                  </button>
                  <button
                    type="button"
                    onClick={() => setEditingUser(null)}
                    className="flex-1 btn-secondary"
                  >
                    Anuluj
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}

      {/* Reset Password Modal */}
      {resetPasswordUser && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center p-4 z-50">
          <div className="bg-white dark:bg-secondary-800 rounded-lg shadow-xl max-w-md w-full">
            <div className="p-6">
              <div className="flex items-center justify-between mb-6">
                <h2 className="text-2xl font-bold text-secondary-900 dark:text-secondary-100">
                  Resetuj hasło
                </h2>
                <button
                  onClick={() => {
                    setResetPasswordUser(null);
                    setNewPassword('');
                    setConfirmPassword('');
                  }}
                  className="p-2 text-secondary-500 hover:text-secondary-700 dark:text-secondary-400 dark:hover:text-secondary-200 rounded-lg hover:bg-secondary-100 dark:hover:bg-secondary-700 transition-colors"
                >
                  <X className="h-6 w-6" />
                </button>
              </div>

              <div className="mb-6 p-4 bg-orange-50 dark:bg-orange-900/20 border border-orange-200 dark:border-orange-800 rounded-lg">
                <p className="text-sm text-orange-800 dark:text-orange-200 mb-2">
                  <strong>Uwaga:</strong> Resetujesz hasło dla użytkownika:
                </p>
                <p className="text-sm font-semibold text-orange-900 dark:text-orange-100">
                  {resetPasswordUser.username} ({resetPasswordUser.email})
                </p>
              </div>

              <form onSubmit={handleResetPassword} className="space-y-4">
                <div>
                  <label className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                    Nowe hasło *
                  </label>
                  <div className="relative">
                    <input
                      type={showNewPassword ? "text" : "password"}
                      value={newPassword}
                      onChange={(e) => {
                        setNewPassword(e.target.value);
                        setPasswordStrength(getPasswordStrength(e.target.value));
                      }}
                      placeholder="Wprowadź nowe hasło"
                      className="w-full px-4 py-2 pr-10 border border-secondary-300 dark:border-secondary-600 rounded-lg bg-white dark:bg-secondary-900 text-secondary-900 dark:text-secondary-100 focus:ring-2 focus:ring-primary-500 dark:focus:ring-primary-600 focus:border-transparent"
                      required
                    />
                    <button
                      type="button"
                      onClick={() => setShowNewPassword(!showNewPassword)}
                      className="absolute right-3 top-1/2 -translate-y-1/2 text-secondary-500 hover:text-secondary-700 dark:text-secondary-400 dark:hover:text-secondary-200"
                    >
                      {showNewPassword ? <EyeOff className="h-5 w-5" /> : <Eye className="h-5 w-5" />}
                    </button>
                  </div>

                  {/* Password Strength Indicator */}
                  {newPassword && (
                    <div className="mt-2">
                      <div className="flex justify-between items-center mb-1">
                        <span className="text-xs text-secondary-600 dark:text-secondary-400">
                          Siła hasła:
                        </span>
                        <span className={`text-xs font-semibold ${
                          passwordStrength.strength === 'Bardzo silne' ? 'text-green-600 dark:text-green-400' :
                          passwordStrength.strength === 'Dobre' ? 'text-blue-600 dark:text-blue-400' :
                          passwordStrength.strength === 'Średnie' ? 'text-yellow-600 dark:text-yellow-400' :
                          'text-red-600 dark:text-red-400'
                        }`}>
                          {passwordStrength.strength}
                        </span>
                      </div>
                      <div className="w-full bg-secondary-200 dark:bg-secondary-700 rounded-full h-2">
                        <div
                          className={`h-2 rounded-full transition-all duration-300 ${passwordStrength.color}`}
                          style={{ width: `${passwordStrength.percentage}%` }}
                        />
                      </div>
                    </div>
                  )}

                  {/* Password Requirements Checklist */}
                  {newPassword && (
                    <div className="mt-3 space-y-1">
                      {getPasswordRequirements().map((requirement, index) => {
                        let isMet = false;
                        if (index === 0) isMet = newPassword.length >= 12;
                        else if (index === 1) isMet = /[A-Z]/.test(newPassword);
                        else if (index === 2) isMet = /[a-z]/.test(newPassword);
                        else if (index === 3) isMet = /[0-9]/.test(newPassword);
                        else if (index === 4) isMet = /[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(newPassword);
                        
                        return (
                          <div key={index} className="flex items-center gap-2 text-xs">
                            {isMet ? (
                              <CheckCircle2 className="h-4 w-4 text-green-500 dark:text-green-400 flex-shrink-0" />
                            ) : (
                              <XCircle className="h-4 w-4 text-red-500 dark:text-red-400 flex-shrink-0" />
                            )}
                            <span className={isMet ? 'text-green-600 dark:text-green-400' : 'text-secondary-600 dark:text-secondary-400'}>
                              {requirement}
                            </span>
                          </div>
                        );
                      })}
                    </div>
                  )}
                </div>

                <div>
                  <label className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                    Potwierdź hasło *
                  </label>
                  <div className="relative">
                    <input
                      type={showConfirmPassword ? "text" : "password"}
                      value={confirmPassword}
                      onChange={(e) => setConfirmPassword(e.target.value)}
                      placeholder="Wpisz hasło ponownie"
                      className="w-full px-4 py-2 pr-10 border border-secondary-300 dark:border-secondary-600 rounded-lg bg-white dark:bg-secondary-900 text-secondary-900 dark:text-secondary-100 focus:ring-2 focus:ring-primary-500 dark:focus:ring-primary-600 focus:border-transparent"
                      required
                    />
                    <button
                      type="button"
                      onClick={() => setShowConfirmPassword(!showConfirmPassword)}
                      className="absolute right-3 top-1/2 -translate-y-1/2 text-secondary-500 hover:text-secondary-700 dark:text-secondary-400 dark:hover:text-secondary-200"
                    >
                      {showConfirmPassword ? <EyeOff className="h-5 w-5" /> : <Eye className="h-5 w-5" />}
                    </button>
                  </div>
                </div>

                <div className="flex gap-3 pt-4">
                  <button
                    type="submit"
                    className="flex-1 btn-primary flex items-center justify-center gap-2"
                  >
                    <Key className="h-4 w-4" />
                    Zresetuj hasło
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      setResetPasswordUser(null);
                      setNewPassword('');
                      setConfirmPassword('');
                      setShowNewPassword(false);
                      setShowConfirmPassword(false);
                      setPasswordStrength({ strength: '', percentage: 0, color: '' });
                    }}
                    className="flex-1 btn-secondary"
                  >
                    Anuluj
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default AdminPanelPage;
