import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useNotifications } from '../context/NotificationContext';
import { useTheme } from '../context/ThemeContext';
import { Menu, X, Bell, BookOpen, User, LogOut, Search, Moon, Sun } from 'lucide-react';
import NotificationDropdown from './NotificationDropdown';

const Navbar = () => {
  const { user, isAuthenticated, logout } = useAuth();
  const { unreadCount } = useNotifications();
  const { theme, toggleTheme } = useTheme();
  const navigate = useNavigate();
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const [userMenuOpen, setUserMenuOpen] = useState(false);
  const [notificationDropdownOpen, setNotificationDropdownOpen] = useState(false);
  const [closeTimeout, setCloseTimeout] = useState(null);

  const handleMenuEnter = () => {
    if (closeTimeout) {
      clearTimeout(closeTimeout);
      setCloseTimeout(null);
    }
    setUserMenuOpen(true);
  };

  const handleMenuLeave = () => {
    const timeout = setTimeout(() => {
      setUserMenuOpen(false);
    }, 200);
    setCloseTimeout(timeout);
  };

  const handleLogout = () => {
    logout();
    navigate('/');
    setMobileMenuOpen(false);
  };

  return (
    <nav className="bg-white dark:bg-secondary-800 shadow-md sticky top-0 z-50 transition-colors">
      <div className="container-custom">
        <div className="flex justify-between items-center h-16">
          {/* Logo */}
          <Link to="/" className="flex items-center space-x-2">
            <BookOpen className="h-8 w-8 text-primary-600 dark:text-primary-400" />
            <span className="text-xl font-bold text-secondary-900 dark:text-secondary-100">StoryVerse</span>
          </Link>

          {/* Desktop Navigation */}
          <div className="hidden md:flex items-center space-x-8">
            <Link to="/browse" className="text-secondary-700 hover:text-primary-600 dark:text-secondary-300 dark:hover:text-primary-400 transition-colors">
              Przeglądaj
            </Link>
            
            {isAuthenticated() ? (
              <>
                <Link to="/create" className="text-secondary-700 hover:text-primary-600 dark:text-secondary-300 dark:hover:text-primary-400 transition-colors">
                  Utwórz
                </Link>
                <Link to="/library" className="text-secondary-700 hover:text-primary-600 dark:text-secondary-300 dark:hover:text-primary-400 transition-colors">
                  Biblioteka
                </Link>
                <div className="relative">
                  <button
                    onClick={() => setNotificationDropdownOpen(!notificationDropdownOpen)}
                    className="relative text-secondary-700 hover:text-primary-600 dark:text-secondary-300 dark:hover:text-primary-400 transition-colors"
                  >
                    <Bell className="h-5 w-5" />
                    {unreadCount > 0 && (
                      <span className="absolute -top-1 -right-1 bg-red-500 text-white text-xs rounded-full h-4 w-4 flex items-center justify-center">
                        {unreadCount}
                      </span>
                    )}
                  </button>
                  <NotificationDropdown 
                    isOpen={notificationDropdownOpen} 
                    onClose={() => setNotificationDropdownOpen(false)} 
                  />
                </div>
                <button
                  onClick={toggleTheme}
                  className="text-secondary-700 hover:text-primary-600 dark:text-secondary-300 dark:hover:text-primary-400 transition-colors"
                  title={theme === 'dark' ? 'Tryb jasny' : 'Tryb ciemny'}
                >
                  {theme === 'dark' ? <Sun className="h-5 w-5" /> : <Moon className="h-5 w-5" />}
                </button>
                <div 
                  className="relative"
                  onMouseEnter={handleMenuEnter}
                  onMouseLeave={handleMenuLeave}
                >
                  <button className="flex items-center space-x-2 text-secondary-700 dark:text-secondary-300 hover:text-primary-600 dark:hover:text-primary-400 transition-colors py-2">
                    <User className="h-5 w-5" />
                    <span>{user?.displayName || user?.username}</span>
                  </button>
                  {userMenuOpen && (
                    <div className="absolute right-0 top-full pt-1 w-48">
                      <div className="bg-white dark:bg-secondary-800 rounded-md shadow-lg py-1 border border-secondary-200 dark:border-secondary-700">
                        <Link
                          to={`/profile/${user?.username}`}
                          className="block px-4 py-2 text-sm text-secondary-700 dark:text-secondary-300 hover:bg-secondary-100 dark:hover:bg-secondary-700"
                          onClick={() => {
                            setUserMenuOpen(false);
                            if (closeTimeout) clearTimeout(closeTimeout);
                          }}
                        >
                          Mój profil
                        </Link>
                        <Link
                          to="/settings"
                          className="block px-4 py-2 text-sm text-secondary-700 dark:text-secondary-300 hover:bg-secondary-100 dark:hover:bg-secondary-700"
                          onClick={() => {
                            setUserMenuOpen(false);
                            if (closeTimeout) clearTimeout(closeTimeout);
                          }}
                        >
                          Ustawienia
                        </Link>
                        {user?.role === 'admin' && (
                          <Link
                            to="/admin"
                            className="block px-4 py-2 text-sm text-purple-600 dark:text-purple-400 hover:bg-secondary-100 dark:hover:bg-secondary-700 font-medium"
                            onClick={() => {
                              setUserMenuOpen(false);
                              if (closeTimeout) clearTimeout(closeTimeout);
                            }}
                          >
                            Panel Administratora
                          </Link>
                        )}
                        <button
                          onClick={() => {
                            if (closeTimeout) clearTimeout(closeTimeout);
                            setUserMenuOpen(false);
                            handleLogout();
                          }}
                          className="block w-full text-left px-4 py-2 text-sm text-secondary-700 dark:text-secondary-300 hover:bg-secondary-100 dark:hover:bg-secondary-700"
                        >
                          Wyloguj
                        </button>
                      </div>
                    </div>
                  )}
                </div>
              </>
            ) : (
              <>
                <Link to="/login" className="text-secondary-700 hover:text-primary-600 dark:text-secondary-300 dark:hover:text-primary-400 transition-colors">
                  Zaloguj
                </Link>
                <Link to="/register" className="btn-primary">
                  Zarejestruj się
                </Link>
                <button
                  onClick={toggleTheme}
                  className="text-secondary-700 hover:text-primary-600 dark:text-secondary-300 dark:hover:text-primary-400 transition-colors"
                  title={theme === 'dark' ? 'Tryb jasny' : 'Tryb ciemny'}
                >
                  {theme === 'dark' ? <Sun className="h-5 w-5" /> : <Moon className="h-5 w-5" />}
                </button>
              </>
            )}
          </div>

          {/* Mobile menu button */}
          <button
            className="md:hidden p-2 rounded-md text-secondary-700 dark:text-secondary-300 hover:bg-secondary-100 dark:hover:bg-secondary-700"
            onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
          >
            {mobileMenuOpen ? <X className="h-6 w-6" /> : <Menu className="h-6 w-6" />}
          </button>
        </div>

        {/* Mobile menu */}
        {mobileMenuOpen && (
          <div className="md:hidden py-4 space-y-2 border-t border-secondary-200 dark:border-secondary-700">
            <Link
              to="/browse"
              className="block px-4 py-2 text-secondary-700 dark:text-secondary-300 hover:bg-secondary-100 dark:hover:bg-secondary-700 rounded-md"
              onClick={() => setMobileMenuOpen(false)}
            >
              Przeglądaj
            </Link>
            
            {isAuthenticated() ? (
              <>
                <Link
                  to="/create"
                  className="block px-4 py-2 text-secondary-700 dark:text-secondary-300 hover:bg-secondary-100 dark:hover:bg-secondary-700 rounded-md"
                  onClick={() => setMobileMenuOpen(false)}
                >
                  Utwórz
                </Link>
                <Link
                  to="/library"
                  className="block px-4 py-2 text-secondary-700 dark:text-secondary-300 hover:bg-secondary-100 dark:hover:bg-secondary-700 rounded-md"
                  onClick={() => setMobileMenuOpen(false)}
                >
                  Biblioteka
                </Link>
                <Link
                  to="/notifications"
                  className="block px-4 py-2 text-secondary-700 dark:text-secondary-300 hover:bg-secondary-100 dark:hover:bg-secondary-700 rounded-md"
                  onClick={() => setMobileMenuOpen(false)}
                >
                  Powiadomienia {unreadCount > 0 && `(${unreadCount})`}
                </Link>
                <Link
                  to={`/profile/${user?.username}`}
                  className="block px-4 py-2 text-secondary-700 dark:text-secondary-300 hover:bg-secondary-100 dark:hover:bg-secondary-700 rounded-md"
                  onClick={() => setMobileMenuOpen(false)}
                >
                  Mój profil
                </Link>
                <Link
                  to="/settings"
                  className="block px-4 py-2 text-secondary-700 dark:text-secondary-300 hover:bg-secondary-100 dark:hover:bg-secondary-700 rounded-md"
                  onClick={() => setMobileMenuOpen(false)}
                >
                  Ustawienia
                </Link>
                {user?.role === 'admin' && (
                  <Link
                    to="/admin"
                    className="block px-4 py-2 text-purple-600 dark:text-purple-400 hover:bg-secondary-100 dark:hover:bg-secondary-700 rounded-md font-medium"
                    onClick={() => setMobileMenuOpen(false)}
                  >
                    Panel Administratora
                  </Link>
                )}
                <button
                  onClick={toggleTheme}
                  className="block w-full text-left px-4 py-2 text-secondary-700 dark:text-secondary-300 hover:bg-secondary-100 dark:hover:bg-secondary-700 rounded-md flex items-center gap-2"
                >
                  {theme === 'dark' ? <Sun className="h-5 w-5" /> : <Moon className="h-5 w-5" />}
                  {theme === 'dark' ? 'Tryb jasny' : 'Tryb ciemny'}
                </button>
                <button
                  onClick={handleLogout}
                  className="block w-full text-left px-4 py-2 text-secondary-700 dark:text-secondary-300 hover:bg-secondary-100 dark:hover:bg-secondary-700 rounded-md"
                >
                  Wyloguj
                </button>
              </>
            ) : (
              <>
                <Link
                  to="/login"
                  className="block px-4 py-2 text-secondary-700 dark:text-secondary-300 hover:bg-secondary-100 dark:hover:bg-secondary-700 rounded-md"
                  onClick={() => setMobileMenuOpen(false)}
                >
                  Zaloguj
                </Link>
                <Link
                  to="/register"
                  className="block px-4 py-2 bg-primary-600 text-white hover:bg-primary-700 rounded-md text-center"
                  onClick={() => setMobileMenuOpen(false)}
                >
                  Zarejestruj się
                </Link>
                <button
                  onClick={toggleTheme}
                  className="block w-full text-left px-4 py-2 text-secondary-700 dark:text-secondary-300 hover:bg-secondary-100 dark:hover:bg-secondary-700 rounded-md flex items-center gap-2"
                >
                  {theme === 'dark' ? <Sun className="h-5 w-5" /> : <Moon className="h-5 w-5" />}
                  {theme === 'dark' ? 'Tryb jasny' : 'Tryb ciemny'}
                </button>
              </>
            )}
          </div>
        )}
      </div>
    </nav>
  );
};

export default Navbar;
