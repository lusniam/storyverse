import React, { createContext, useState, useContext, useEffect } from 'react';
import { authAPI } from '../services/api';
import toast from '../utils/customToast.jsx';
import { encryptPassword } from '../utils/passwordUtils';

const AuthContext = createContext();

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within AuthProvider');
  }
  return context;
};

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [token, setToken] = useState(localStorage.getItem('token'));

  useEffect(() => {
    let isMounted = true;

    const initAuth = async () => {
      const storedToken = localStorage.getItem('token');
      if (storedToken && isMounted) {
        try {
          const response = await authAPI.getCurrentUser();
          if (isMounted) {
            const { userId, username, displayName, role, avatarUrl } = response.data;
            setUser({ id: userId, username, displayName, role, avatarUrl });
          }
        } catch (error) {
          // Silently clear invalid tokens (400/401/403) without logging
          if (error.response && (error.response.status === 400 || error.response.status === 401 || error.response.status === 403)) {
            if (isMounted) {
              localStorage.removeItem('token');
              setToken(null);
              setUser(null);
            }
          } else {
            // Only log actual network errors or server errors (5xx)
            console.error('Error fetching current user:', error);
          }
        }
      }
      if (isMounted) {
        setLoading(false);
      }
    };

    initAuth();

    return () => {
      isMounted = false;
    };
  }, []); // Empty dependency array - only run once on mount

  const fetchCurrentUser = async () => {
    try {
      const response = await authAPI.getCurrentUser();
      const { userId, username, displayName, role, avatarUrl } = response.data;
      setUser({ id: userId, username, displayName, role, avatarUrl });
    } catch (error) {
      console.error('Error fetching current user:', error);
      if (error.response && (error.response.status === 401 || error.response.status === 403 || error.response.status === 400)) {
        logout();
      }
    }
  };

  const login = async (username, password) => {
    try {
      const encryptedPassword = encryptPassword(password);
      const response = await authAPI.login({ usernameOrEmail: username, password: encryptedPassword });
      const { token, userId, username: userName, displayName, role, avatarUrl } = response.data;
      
      localStorage.setItem('token', token);
      setToken(token);
      setUser({ id: userId, username: userName, displayName, role, avatarUrl });
      
      toast.success('Zalogowano pomyślnie!');
      return { success: true };
    } catch (error) {
      const message = error.response?.data?.message || 'Błąd logowania';
      toast.error(message);
      return { success: false, message };
    }
  };

  const register = async (username, email, password, displayName) => {
    try {
      const encryptedPassword = encryptPassword(password);
      const response = await authAPI.register({ username, email, password: encryptedPassword, displayName });
      const { token, userId, username: userName, displayName: userDisplayName, role, avatarUrl } = response.data;
      
      localStorage.setItem('token', token);
      setToken(token);
      setUser({ id: userId, username: userName, displayName: userDisplayName, role, avatarUrl });
      
      toast.success('Konto utworzone pomyślnie!');
      return { success: true };
    } catch (error) {
      const message = error.response?.data?.message || 'Błąd rejestracji';
      toast.error(message);
      return { success: false, message };
    }
  };

  const logout = () => {
    localStorage.removeItem('token');
    setToken(null);
    setUser(null);
    toast.success('Wylogowano pomyślnie');
  };

  const isAuthenticated = () => {
    return !!user && !!token;
  };

  const isAdmin = () => {
    return user?.role === 'admin';
  };

  const value = {
    user,
    loading,
    login,
    register,
    logout,
    isAuthenticated,
    isAdmin,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};
