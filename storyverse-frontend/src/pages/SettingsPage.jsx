import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useTheme } from '../context/ThemeContext';
import { userAPI } from '../services/api';
import toast from '../utils/customToast.jsx';
import { User, Lock, Shield, Settings, Bell, Eye, EyeOff, CheckCircle2, XCircle } from 'lucide-react';
import ImageUpload from '../components/ImageUpload';
import { validatePassword, getPasswordStrength, encryptPassword, getPasswordRequirements } from '../utils/passwordUtils';

const SettingsPage = () => {
  const { user, logout } = useAuth();
  const { theme, setTheme } = useTheme();
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState('profile');
  const [settingsLoading, setSettingsLoading] = useState(true);
  
  const [profileData, setProfileData] = useState({
    displayName: user?.displayName || '',
    username: user?.username || '',
    email: user?.email || '',
    avatar: user?.avatarUrl || '',
    bio: '',
  });

  const [passwordData, setPasswordData] = useState({
    currentPassword: '',
    newPassword: '',
    confirmPassword: '',
  });

  const [showCurrentPassword, setShowCurrentPassword] = useState(false);
  const [showNewPassword, setShowNewPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const [passwordStrength, setPasswordStrength] = useState({ strength: 'Brak', percentage: 0, color: 'bg-secondary-300' });

  const [appSettings, setAppSettings] = useState({
    theme: 'light',
    privacy: 'public_',
    showEmail: false,
    allowComments: true,
    allowRatings: true,
    showReadingList: true,
    allowFollowers: true,
    notifyComments: true,
    notifyRatings: true,
    notifyFollowers: true,
    notifyChapterUpdates: true,
  });

  const [loading, setLoading] = useState(false);

  useEffect(() => {
    fetchSettings();
    fetchProfile();
  }, []);

  const fetchProfile = async () => {
    try {
      if (user?.username) {
        const response = await userAPI.getProfile(user.username);
        setProfileData({
          displayName: response.data.displayName || '',
          username: response.data.username || '',
          email: response.data.email || '',
          avatar: response.data.avatar || '',
          bio: response.data.bio || '',
        });
      }
    } catch (error) {
      console.error('Error fetching profile:', error);
    }
  };

  const fetchSettings = async () => {
    try {
      const response = await userAPI.getSettings();
      const fetchedTheme = response.data.theme || 'light';
      setAppSettings({
        theme: fetchedTheme,
        privacy: response.data.privacy || 'public_',
        showEmail: response.data.showEmail ?? false,
        allowComments: response.data.allowComments ?? true,
        allowRatings: response.data.allowRatings ?? true,
        showReadingList: response.data.showReadingList ?? true,
        allowFollowers: response.data.allowFollowers ?? true,
        notifyComments: response.data.notifyComments ?? true,
        notifyRatings: response.data.notifyRatings ?? true,
        notifyFollowers: response.data.notifyFollowers ?? true,
        notifyChapterUpdates: response.data.notifyChapterUpdates ?? true,
      });
      
      // Sync theme with ThemeContext
      if (fetchedTheme && fetchedTheme !== theme) {
        setTheme(fetchedTheme);
      }
    } catch (error) {
      console.error('Error fetching settings:', error);
    } finally {
      setSettingsLoading(false);
    }
  };

  const handleProfileChange = (e) => {
    setProfileData({
      ...profileData,
      [e.target.name]: e.target.value,
    });
  };

  const handlePasswordChange = (e) => {
    const { name, value } = e.target;
    setPasswordData({
      ...passwordData,
      [name]: value,
    });
    
    // Update password strength for new password
    if (name === 'newPassword') {
      const strength = getPasswordStrength(value);
      setPasswordStrength(strength);
    }
  };

  const handleProfileSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);

    try {
      await userAPI.updateProfile({
        displayName: profileData.displayName,
        bio: profileData.bio,
        avatarUrl: profileData.avatar,
      });
      toast.success('Profil zaktualizowany');
      // Refresh profile data
      fetchProfile();
    } catch (error) {
      console.error('Error updating profile:', error);
      toast.error('Nie udało się zaktualizować profilu');
    } finally {
      setLoading(false);
    }
  };

  const handlePasswordSubmit = async (e) => {
    e.preventDefault();

    if (passwordData.newPassword !== passwordData.confirmPassword) {
      toast.error('Nowe hasła nie są identyczne');
      return;
    }

    // Validate new password strength
    const passwordValidation = validatePassword(passwordData.newPassword);
    if (!passwordValidation.valid) {
      toast.error(passwordValidation.errors[0]);
      return;
    }

    setLoading(true);

    try {
      await userAPI.changePassword({
        currentPassword: encryptPassword(passwordData.currentPassword),
        newPassword: encryptPassword(passwordData.newPassword),
      });
      toast.success('Hasło zmienione pomyślnie');
      setPasswordData({
        currentPassword: '',
        newPassword: '',
        confirmPassword: '',
      });
      setPasswordStrength({ strength: 'Brak', percentage: 0, color: 'bg-secondary-300' });
    } catch (error) {
      console.error('Error changing password:', error);
      toast.error(error.response?.data?.message || 'Nie udało się zmienić hasła');
    } finally {
      setLoading(false);
    }
  };

  const handleSettingsSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);

    try {
      await userAPI.updateSettings(appSettings);
      toast.success('Ustawienia zaktualizowane');
    } catch (error) {
      console.error('Error updating settings:', error);
      toast.error('Nie udało się zaktualizować ustawień');
    } finally {
      setLoading(false);
    }
  };

  const handleSettingChange = (field, value) => {
    setAppSettings({
      ...appSettings,
      [field]: value,
    });
    
    // If theme is changed, update the ThemeContext immediately
    if (field === 'theme') {
      setTheme(value);
    }
  };

  return (
    <div className="py-8">
      <div className="container-custom max-w-4xl">
        <h1 className="text-4xl font-bold text-secondary-900 dark:text-secondary-100 mb-6">Ustawienia</h1>

        <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
          {/* Sidebar */}
          <div className="md:col-span-1">
            <div className="card p-4 space-y-1">
              <button
                onClick={() => setActiveTab('profile')}
                className={`w-full text-left px-4 py-3 rounded-lg flex items-center gap-3 transition-colors ${
                  activeTab === 'profile' ? 'bg-primary-100 text-primary-700 dark:bg-primary-900 dark:text-primary-300' : 'text-secondary-700 dark:text-secondary-300 hover:bg-secondary-50 dark:hover:bg-secondary-700'
                }`}
              >
                <User className="h-6 w-6" />
                Profil
              </button>
              <button
                onClick={() => setActiveTab('password')}
                className={`w-full text-left px-4 py-3 rounded-lg flex items-center gap-3 transition-colors ${
                  activeTab === 'password' ? 'bg-primary-100 text-primary-700 dark:bg-primary-900 dark:text-primary-300' : 'text-secondary-700 dark:text-secondary-300 hover:bg-secondary-50 dark:hover:bg-secondary-700'
                }`}
              >
                <Lock className="h-6 w-6" />
                Hasło
              </button>
              <button
                onClick={() => setActiveTab('privacy')}
                className={`w-full text-left px-4 py-3 rounded-lg flex items-center gap-3 transition-colors ${
                  activeTab === 'privacy' ? 'bg-primary-100 text-primary-700 dark:bg-primary-900 dark:text-primary-300' : 'text-secondary-700 dark:text-secondary-300 hover:bg-secondary-50 dark:hover:bg-secondary-700'
                }`}
              >
                <Shield className="h-6 w-6" />
                Prywatność
              </button>
              <button
                onClick={() => setActiveTab('notifications')}
                className={`w-full text-left px-4 py-3 rounded-lg flex items-center gap-3 transition-colors ${
                  activeTab === 'notifications' ? 'bg-primary-100 text-primary-700 dark:bg-primary-900 dark:text-primary-300' : 'text-secondary-700 dark:text-secondary-300 hover:bg-secondary-50 dark:hover:bg-secondary-700'
                }`}
              >
                <span className="inline-flex items-center justify-center" style={{ width: '24px', height: '24px' }}>
                  <Bell style={{ width: '28px', height: '28px', strokeWidth: '2.5px' }} />
                </span>
                Powiadomienia
              </button>
              <button
                onClick={() => setActiveTab('application')}
                className={`w-full text-left px-4 py-3 rounded-lg flex items-center gap-3 transition-colors ${
                  activeTab === 'application' ? 'bg-primary-100 text-primary-700 dark:bg-primary-900 dark:text-primary-300' : 'text-secondary-700 dark:text-secondary-300 hover:bg-secondary-50 dark:hover:bg-secondary-700'
                }`}
              >
                <Settings className="h-6 w-6" />
                Aplikacja
              </button>
            </div>
          </div>

          {/* Content */}
          <div className="md:col-span-3">
            {activeTab === 'profile' && (
              <div className="card">
                <div className="p-6">
                  <h2 className="text-2xl font-bold text-secondary-900 dark:text-secondary-100 mb-6 flex items-center gap-2">
                    <User className="h-6 w-6" />
                    Dane profilu
                  </h2>
                  <form onSubmit={handleProfileSubmit} className="space-y-4">
                    <ImageUpload
                      currentImage={profileData.avatar}
                      onImageChange={(url) => setProfileData({ ...profileData, avatar: url })}
                      type="avatars"
                      label="Zdjęcie profilowe"
                      aspectRatio="aspect-square"
                      className="mb-6"
                    />
                    <div>
                      <label className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                        Wyświetlana nazwa
                      </label>
                      <input
                        type="text"
                        name="displayName"
                        className="input-field"
                        value={profileData.displayName}
                        onChange={handleProfileChange}
                        placeholder="Jak chcesz się nazywać?"
                        required
                      />
                      <p className="mt-1 text-xs text-secondary-500 dark:text-secondary-400">
                        Ta nazwa będzie widoczna dla innych użytkowników
                      </p>
                    </div>
                    <div>
                      <label className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                        Nazwa użytkownika
                      </label>
                      <input
                        type="text"
                        name="username"
                        className="input-field bg-secondary-50 dark:bg-secondary-800"
                        value={profileData.username}
                        disabled
                        title="Nazwa użytkownika nie może być zmieniona"
                      />
                      <p className="mt-1 text-xs text-secondary-500 dark:text-secondary-400">
                        Nazwa użytkownika nie może być zmieniona
                      </p>
                    </div>
                    <div>
                      <label className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                        Email
                      </label>
                      <input
                        type="email"
                        name="email"
                        className="input-field bg-secondary-50 dark:bg-secondary-800"
                        value={profileData.email}
                        disabled
                        title="Email nie może być zmieniony"
                      />
                      <p className="mt-1 text-xs text-secondary-500 dark:text-secondary-400">
                        Email nie może być zmieniony
                      </p>
                    </div>
                    <div>
                      <label className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                        Bio
                      </label>
                      <textarea
                        name="bio"
                        className="input-field"
                        value={profileData.bio}
                        onChange={handleProfileChange}
                        rows="4"
                        placeholder="Opowiedz coś o sobie..."
                        maxLength="500"
                      />
                      <p className="mt-1 text-xs text-secondary-500 dark:text-secondary-400">
                        {profileData.bio.length}/500 znaków
                      </p>
                    </div>
                    <button
                      type="submit"
                      disabled={loading}
                      className="btn-primary disabled:opacity-50"
                    >
                      {loading ? 'Zapisywanie...' : 'Zapisz zmiany'}
                    </button>
                  </form>
                </div>
              </div>
            )}

            {activeTab === 'password' && (
              <div className="card">
                <div className="p-6">
                  <h2 className="text-2xl font-bold text-secondary-900 dark:text-secondary-100 mb-6 flex items-center gap-2">
                    <Lock className="h-6 w-6" />
                    Zmiana hasła
                  </h2>
                  <form onSubmit={handlePasswordSubmit} className="space-y-4">
                    <div>
                      <label className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                        Obecne hasło
                      </label>
                      <div className="relative">
                        <input
                          type={showCurrentPassword ? 'text' : 'password'}
                          name="currentPassword"
                          className="input-field pr-10"
                          value={passwordData.currentPassword}
                          onChange={handlePasswordChange}
                          required
                        />
                        <button
                          type="button"
                          onClick={() => setShowCurrentPassword(!showCurrentPassword)}
                          className="absolute right-3 top-1/2 -translate-y-1/2 text-secondary-500 hover:text-secondary-700 dark:text-secondary-400 dark:hover:text-secondary-200"
                        >
                          {showCurrentPassword ? <EyeOff className="h-5 w-5" /> : <Eye className="h-5 w-5" />}
                        </button>
                      </div>
                    </div>
                    
                    <div>
                      <label className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                        Nowe hasło
                      </label>
                      <div className="relative">
                        <input
                          type={showNewPassword ? 'text' : 'password'}
                          name="newPassword"
                          className="input-field pr-10"
                          value={passwordData.newPassword}
                          onChange={handlePasswordChange}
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
                      
                      {/* Password strength indicator */}
                      {passwordData.newPassword && (
                        <div className="mt-2">
                          <div className="flex justify-between items-center mb-1">
                            <span className="text-xs text-secondary-600 dark:text-secondary-400">Siła hasła:</span>
                            <span className="text-xs font-medium text-secondary-700 dark:text-secondary-300">{passwordStrength.strength}</span>
                          </div>
                          <div className="w-full bg-secondary-200 dark:bg-secondary-700 rounded-full h-2">
                            <div
                              className={`${passwordStrength.color} h-2 rounded-full transition-all duration-300`}
                              style={{ width: `${passwordStrength.percentage}%` }}
                            />
                          </div>
                        </div>
                      )}
                      
                      {/* Password requirements */}
                      <div className="mt-2 space-y-1">
                        {getPasswordRequirements().map((req, index) => {
                          const isValid = passwordData.newPassword && (() => {
                            if (req.includes('12 znaków')) return passwordData.newPassword.length >= 12;
                            if (req.includes('wielka litera')) return /[A-Z]/.test(passwordData.newPassword);
                            if (req.includes('mała litera')) return /[a-z]/.test(passwordData.newPassword);
                            if (req.includes('cyfra')) return /[0-9]/.test(passwordData.newPassword);
                            if (req.includes('znak specjalny')) return /[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(passwordData.newPassword);
                            return false;
                          })();
                          
                          return (
                            <div key={index} className="flex items-center gap-2 text-xs">
                              {isValid ? (
                                <CheckCircle2 className="h-4 w-4 text-green-500" />
                              ) : (
                                <XCircle className="h-4 w-4 text-secondary-400 dark:text-secondary-600" />
                              )}
                              <span className={isValid ? 'text-green-600 dark:text-green-400' : 'text-secondary-600 dark:text-secondary-400'}>
                                {req}
                              </span>
                            </div>
                          );
                        })}
                      </div>
                    </div>
                    
                    <div>
                      <label className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                        Potwierdź nowe hasło
                      </label>
                      <div className="relative">
                        <input
                          type={showConfirmPassword ? 'text' : 'password'}
                          name="confirmPassword"
                          className="input-field pr-10"
                          value={passwordData.confirmPassword}
                          onChange={handlePasswordChange}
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
                    
                    <button
                      type="submit"
                      disabled={loading}
                      className="btn-primary disabled:opacity-50"
                    >
                      {loading ? 'Zmiana hasła...' : 'Zmień hasło'}
                    </button>
                  </form>
                </div>
              </div>
            )}

            {activeTab === 'privacy' && (
              <div className="card">
                <div className="p-6">
                  <h2 className="text-2xl font-bold text-secondary-900 dark:text-secondary-100 mb-6 flex items-center gap-2">
                    <Shield className="h-6 w-6" />
                    Ustawienia prywatności
                  </h2>
                  {settingsLoading ? (
                    <div className="flex justify-center py-8">
                      <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600 dark:border-primary-400"></div>
                    </div>
                  ) : (
                    <form onSubmit={handleSettingsSubmit} className="space-y-6">
                      {/* Profile Privacy */}
                      <div>
                        <label className="block text-sm font-medium text-secondary-900 dark:text-secondary-100 mb-3">
                          Widoczność profilu
                        </label>
                        <div className="space-y-2">
                          <label className="flex items-center gap-3 p-3 border border-secondary-200 dark:border-secondary-600 rounded-lg cursor-pointer hover:bg-secondary-50 dark:hover:bg-secondary-700">
                            <input
                              type="radio"
                              name="privacy"
                              value="public_"
                              checked={appSettings.privacy === 'public_'}
                              onChange={(e) => handleSettingChange('privacy', e.target.value)}
                              className="w-4 h-4 text-primary-600"
                            />
                            <div>
                              <div className="font-medium text-secondary-900 dark:text-secondary-100">Publiczny</div>
                              <div className="text-sm text-secondary-600 dark:text-secondary-400">Każdy może zobaczyć Twój profil</div>
                            </div>
                          </label>
                          <label className="flex items-center gap-3 p-3 border border-secondary-200 dark:border-secondary-600 rounded-lg cursor-pointer hover:bg-secondary-50 dark:hover:bg-secondary-700">
                            <input
                              type="radio"
                              name="privacy"
                              value="private_"
                              checked={appSettings.privacy === 'private_'}
                              onChange={(e) => handleSettingChange('privacy', e.target.value)}
                              className="w-4 h-4 text-primary-600"
                            />
                            <div>
                              <div className="font-medium text-secondary-900 dark:text-secondary-100">Prywatny</div>
                              <div className="text-sm text-secondary-600 dark:text-secondary-400">Tylko obserwujący mogą zobaczyć Twój profil</div>
                            </div>
                          </label>
                        </div>
                      </div>

                      <hr className="border-secondary-200 dark:border-secondary-600" />

                      {/* Privacy Toggles */}
                      <div className="space-y-4">
                        <div className="flex items-center justify-between">
                          <div>
                            <div className="font-medium text-secondary-900 dark:text-secondary-100">Pokaż email</div>
                            <div className="text-sm text-secondary-600 dark:text-secondary-400">Czy inni użytkownicy mogą widzieć Twój adres email</div>
                          </div>
                          <label className="relative inline-flex items-center cursor-pointer">
                            <input
                              type="checkbox"
                              checked={appSettings.showEmail}
                              onChange={(e) => handleSettingChange('showEmail', e.target.checked)}
                              className="sr-only peer"
                            />
                            <div className="w-11 h-6 bg-secondary-200 dark:bg-secondary-700 peer-focus:outline-none peer-focus:ring-4 peer-focus:ring-primary-300 dark:peer-focus:ring-primary-800 rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-secondary-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-primary-600"></div>
                          </label>
                        </div>

                        <div className="flex items-center justify-between">
                          <div>
                            <div className="font-medium text-secondary-900 dark:text-secondary-100">Zezwalaj na komentarze</div>
                            <div className="text-sm text-secondary-600 dark:text-secondary-400">Czy użytkownicy mogą komentować Twoje historie</div>
                          </div>
                          <label className="relative inline-flex items-center cursor-pointer">
                            <input
                              type="checkbox"
                              checked={appSettings.allowComments}
                              onChange={(e) => handleSettingChange('allowComments', e.target.checked)}
                              className="sr-only peer"
                            />
                            <div className="w-11 h-6 bg-secondary-200 dark:bg-secondary-700 peer-focus:outline-none peer-focus:ring-4 peer-focus:ring-primary-300 dark:peer-focus:ring-primary-800 rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-secondary-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-primary-600"></div>
                          </label>
                        </div>

                        <div className="flex items-center justify-between">
                          <div>
                            <div className="font-medium text-secondary-900 dark:text-secondary-100">Zezwalaj na oceny</div>
                            <div className="text-sm text-secondary-600 dark:text-secondary-400">Czy użytkownicy mogą oceniać Twoje historie</div>
                          </div>
                          <label className="relative inline-flex items-center cursor-pointer">
                            <input
                              type="checkbox"
                              checked={appSettings.allowRatings}
                              onChange={(e) => handleSettingChange('allowRatings', e.target.checked)}
                              className="sr-only peer"
                            />
                            <div className="w-11 h-6 bg-secondary-200 dark:bg-secondary-700 peer-focus:outline-none peer-focus:ring-4 peer-focus:ring-primary-300 dark:peer-focus:ring-primary-800 rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-secondary-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-primary-600"></div>
                          </label>
                        </div>

                        <div className="flex items-center justify-between">
                          <div>
                            <div className="font-medium text-secondary-900 dark:text-secondary-100">Pokaż listę lektur</div>
                            <div className="text-sm text-secondary-600 dark:text-secondary-400">Czy inni mogą widzieć Twoją bibliotekę</div>
                          </div>
                          <label className="relative inline-flex items-center cursor-pointer">
                            <input
                              type="checkbox"
                              checked={appSettings.showReadingList}
                              onChange={(e) => handleSettingChange('showReadingList', e.target.checked)}
                              className="sr-only peer"
                            />
                            <div className="w-11 h-6 bg-secondary-200 dark:bg-secondary-700 peer-focus:outline-none peer-focus:ring-4 peer-focus:ring-primary-300 dark:peer-focus:ring-primary-800 rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-secondary-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-primary-600"></div>
                          </label>
                        </div>

                        <div className="flex items-center justify-between">
                          <div>
                            <div className="font-medium text-secondary-900 dark:text-secondary-100">Zezwalaj na obserwowanie</div>
                            <div className="text-sm text-secondary-600 dark:text-secondary-400">Czy inni użytkownicy mogą Cię obserwować</div>
                          </div>
                          <label className="relative inline-flex items-center cursor-pointer">
                            <input
                              type="checkbox"
                              checked={appSettings.allowFollowers}
                              onChange={(e) => handleSettingChange('allowFollowers', e.target.checked)}
                              className="sr-only peer"
                            />
                            <div className="w-11 h-6 bg-secondary-200 dark:bg-secondary-700 peer-focus:outline-none peer-focus:ring-4 peer-focus:ring-primary-300 dark:peer-focus:ring-primary-800 rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-secondary-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-primary-600"></div>
                          </label>
                        </div>
                      </div>

                      <button
                        type="submit"
                        disabled={loading}
                        className="btn-primary disabled:opacity-50"
                      >
                        {loading ? 'Zapisywanie...' : 'Zapisz zmiany'}
                      </button>
                    </form>
                  )}
                </div>
              </div>
            )}

            {activeTab === 'notifications' && (
              <div className="card">
                <div className="p-6">
                  <h2 className="text-2xl font-bold text-secondary-900 dark:text-secondary-100 mb-6 flex items-center gap-2">
                    <Bell className="h-6 w-6" />
                    Preferencje powiadomień
                  </h2>
                  {settingsLoading ? (
                    <div className="flex justify-center py-8">
                      <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600 dark:border-primary-400"></div>
                    </div>
                  ) : (
                    <>
                      <div className="flex gap-3 mb-6">
                        <button
                          type="button"
                          onClick={() => {
                            setAppSettings(prev => ({
                              ...prev,
                              notifyComments: true,
                              notifyRatings: true,
                              notifyFollowers: true,
                              notifyChapterUpdates: true
                            }));
                          }}
                          className="px-4 py-2 bg-primary-600 dark:bg-primary-700 text-white rounded-lg hover:bg-primary-700 dark:hover:bg-primary-600 transition-colors text-sm"
                        >
                          Włącz wszystkie
                        </button>
                        <button
                          type="button"
                          onClick={() => {
                            setAppSettings(prev => ({
                              ...prev,
                              notifyComments: false,
                              notifyRatings: false,
                              notifyFollowers: false,
                              notifyChapterUpdates: false
                            }));
                          }}
                          className="px-4 py-2 bg-secondary-200 dark:bg-secondary-700 text-secondary-700 dark:text-secondary-300 rounded-lg hover:bg-secondary-300 dark:hover:bg-secondary-600 transition-colors text-sm"
                        >
                          Wyłącz wszystkie
                        </button>
                      </div>
                      <form onSubmit={handleSettingsSubmit} className="space-y-4">
                      <div className="flex items-center justify-between">
                        <div>
                          <div className="font-medium text-secondary-900 dark:text-secondary-100">Powiadomienia o komentarzach</div>
                          <div className="text-sm text-secondary-600 dark:text-secondary-400">Otrzymuj powiadomienia gdy ktoś skomentuje Twoją historię</div>
                        </div>
                        <label className="relative inline-flex items-center cursor-pointer">
                          <input
                            type="checkbox"
                            checked={appSettings.notifyComments}
                            onChange={(e) => handleSettingChange('notifyComments', e.target.checked)}
                            className="sr-only peer"
                          />
                          <div className="w-11 h-6 bg-secondary-200 dark:bg-secondary-700 peer-focus:outline-none peer-focus:ring-4 peer-focus:ring-primary-300 dark:peer-focus:ring-primary-800 rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-secondary-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-primary-600"></div>
                        </label>
                      </div>

                      <div className="flex items-center justify-between">
                        <div>
                          <div className="font-medium text-secondary-900 dark:text-secondary-100">Powiadomienia o ocenach</div>
                          <div className="text-sm text-secondary-600 dark:text-secondary-400">Otrzymuj powiadomienia gdy ktoś oceni Twoją historię</div>
                        </div>
                        <label className="relative inline-flex items-center cursor-pointer">
                          <input
                            type="checkbox"
                            checked={appSettings.notifyRatings}
                            onChange={(e) => handleSettingChange('notifyRatings', e.target.checked)}
                            className="sr-only peer"
                          />
                          <div className="w-11 h-6 bg-secondary-200 dark:bg-secondary-700 peer-focus:outline-none peer-focus:ring-4 peer-focus:ring-primary-300 dark:peer-focus:ring-primary-800 rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-secondary-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-primary-600"></div>
                        </label>
                      </div>

                      <div className="flex items-center justify-between">
                        <div>
                          <div className="font-medium text-secondary-900 dark:text-secondary-100">Powiadomienia o obserwujących</div>
                          <div className="text-sm text-secondary-600 dark:text-secondary-400">Otrzymuj powiadomienia gdy ktoś zacznie Cię obserwować</div>
                        </div>
                        <label className="relative inline-flex items-center cursor-pointer">
                          <input
                            type="checkbox"
                            checked={appSettings.notifyFollowers}
                            onChange={(e) => handleSettingChange('notifyFollowers', e.target.checked)}
                            className="sr-only peer"
                          />
                          <div className="w-11 h-6 bg-secondary-200 dark:bg-secondary-700 peer-focus:outline-none peer-focus:ring-4 peer-focus:ring-primary-300 dark:peer-focus:ring-primary-800 rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-secondary-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-primary-600"></div>
                        </label>
                      </div>

                      <div className="flex items-center justify-between">
                        <div>
                          <div className="font-medium text-secondary-900 dark:text-secondary-100">Powiadomienia o nowych rozdziałach</div>
                          <div className="text-sm text-secondary-600 dark:text-secondary-400">Otrzymuj powiadomienia gdy obserwowani autorzy dodają nowe rozdziały</div>
                        </div>
                        <label className="relative inline-flex items-center cursor-pointer">
                          <input
                            type="checkbox"
                            checked={appSettings.notifyChapterUpdates}
                            onChange={(e) => handleSettingChange('notifyChapterUpdates', e.target.checked)}
                            className="sr-only peer"
                          />
                          <div className="w-11 h-6 bg-secondary-200 dark:bg-secondary-700 peer-focus:outline-none peer-focus:ring-4 peer-focus:ring-primary-300 dark:peer-focus:ring-primary-800 rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-secondary-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-primary-600"></div>
                        </label>
                      </div>

                      <button
                        type="submit"
                        disabled={loading}
                        className="btn-primary disabled:opacity-50 mt-6"
                      >
                        {loading ? 'Zapisywanie...' : 'Zapisz zmiany'}
                      </button>
                    </form>
                    </>
                  )}
                </div>
              </div>
            )}

            {activeTab === 'application' && (
              <div className="card">
                <div className="p-6">
                  <h2 className="text-2xl font-bold text-secondary-900 dark:text-secondary-100 mb-6 flex items-center gap-2">
                    <Settings className="h-6 w-6" />
                    Ustawienia aplikacji
                  </h2>
                  {settingsLoading ? (
                    <div className="flex justify-center py-8">
                      <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600 dark:border-primary-400"></div>
                    </div>
                  ) : (
                    <form onSubmit={handleSettingsSubmit} className="space-y-6">
                      <div>
                        <label className="block text-sm font-medium text-secondary-900 dark:text-secondary-100 mb-3">
                          Motyw
                        </label>
                        <div className="space-y-2">
                          <label className="flex items-center gap-3 p-3 border border-secondary-200 dark:border-secondary-600 rounded-lg cursor-pointer hover:bg-secondary-50 dark:hover:bg-secondary-700">
                            <input
                              type="radio"
                              name="theme"
                              value="light"
                              checked={appSettings.theme === 'light'}
                              onChange={(e) => handleSettingChange('theme', e.target.value)}
                              className="w-4 h-4 text-primary-600"
                            />
                            <div>
                              <div className="font-medium text-secondary-900 dark:text-secondary-100">Jasny</div>
                              <div className="text-sm text-secondary-600 dark:text-secondary-400">Używaj jasnego motywu</div>
                            </div>
                          </label>
                          <label className="flex items-center gap-3 p-3 border border-secondary-200 dark:border-secondary-600 rounded-lg cursor-pointer hover:bg-secondary-50 dark:hover:bg-secondary-700">
                            <input
                              type="radio"
                              name="theme"
                              value="dark"
                              checked={appSettings.theme === 'dark'}
                              onChange={(e) => handleSettingChange('theme', e.target.value)}
                              className="w-4 h-4 text-primary-600"
                            />
                            <div>
                              <div className="font-medium text-secondary-900 dark:text-secondary-100">Ciemny</div>
                              <div className="text-sm text-secondary-600 dark:text-secondary-400">Używaj ciemnego motywu</div>
                            </div>
                          </label>
                        </div>
                      </div>

                      <button
                        type="submit"
                        disabled={loading}
                        className="btn-primary disabled:opacity-50"
                      >
                        {loading ? 'Zapisywanie...' : 'Zapisz zmiany'}
                      </button>
                    </form>
                  )}
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default SettingsPage;
