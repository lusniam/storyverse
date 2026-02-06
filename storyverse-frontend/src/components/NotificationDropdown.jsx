import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { Bell, Star, MessageCircle, UserPlus, BookOpen, X } from 'lucide-react';
import { notificationAPI } from '../services/api';
import { useNotifications } from '../context/NotificationContext';
import toast from '../utils/customToast.jsx';

const NotificationDropdown = ({ isOpen, onClose }) => {
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(false);
  const { refreshUnreadCount, decrementUnreadCount } = useNotifications();

  useEffect(() => {
    if (isOpen) {
      fetchNotifications();
    }
  }, [isOpen]);

  const fetchNotifications = async () => {
    setLoading(true);
    try {
      const response = await notificationAPI.getMyNotifications({ page: 0, size: 5 });
      setNotifications(response.data.content || []);
    } catch (error) {
      console.error('Error fetching notifications:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleMarkAsRead = async (id, e) => {
    e.preventDefault();
    e.stopPropagation();
    
    try {
      const notification = notifications.find(n => n.id === id);
      await notificationAPI.markAsRead(id);
      setNotifications(notifications.map(n => 
        n.id === id ? { ...n, isRead: true } : n
      ));
      if (notification && !notification.isRead) {
        decrementUnreadCount(1);
      }
    } catch (error) {
      console.error('Error marking notification as read:', error);
      toast.error('Nie udało się oznaczyć jako przeczytane');
    }
  };

  const getNotificationIcon = (type) => {
    switch (type) {
      case 'rating':
        return <Star className="h-5 w-5 text-yellow-500" />;
      case 'comment':
        return <MessageCircle className="h-5 w-5 text-blue-500" />;
      case 'follow':
        return <UserPlus className="h-5 w-5 text-green-500" />;
      case 'story_update':
        return <BookOpen className="h-5 w-5 text-purple-500" />;
      case 'announcement':
        return <Bell className="h-5 w-5 text-orange-500" />;
      default:
        return <Bell className="h-5 w-5 text-secondary-500 dark:text-secondary-400" />;
    }
  };

  const formatDate = (dateString) => {
    const date = new Date(dateString);
    const now = new Date();
    const diffInMs = now - date;
    const diffInMinutes = Math.floor(diffInMs / 60000);
    const diffInHours = Math.floor(diffInMs / 3600000);
    const diffInDays = Math.floor(diffInMs / 86400000);

    if (diffInMinutes < 1) return 'Teraz';
    if (diffInMinutes < 60) return `${diffInMinutes} min temu`;
    if (diffInHours < 24) return `${diffInHours} godz. temu`;
    if (diffInDays < 7) return `${diffInDays} dni temu`;
    return date.toLocaleDateString('pl-PL');
  };

  const getNotificationLink = (notification) => {
    switch (notification.type) {
      case 'story_update':
        if (notification.chapterId && notification.storyId) {
          return `/story/${notification.storyId}/chapter/${notification.chapterId}`;
        }
        if (notification.storyId) {
          return `/story/${notification.storyId}`;
        }
        return null;
      
      case 'comment':
        if (notification.chapterId && notification.storyId) {
          return `/story/${notification.storyId}/chapter/${notification.chapterId}`;
        }
        return null;
      
      case 'rating':
        if (notification.chapterId && notification.storyId) {
          return `/story/${notification.storyId}/chapter/${notification.chapterId}`;
        }
        if (notification.storyId) {
          return `/story/${notification.storyId}`;
        }
        return null;
      
      case 'follow':
        if (notification.targetUsername) {
          return `/profile/${notification.targetUsername}`;
        }
        // Fallback: try to extract username from message "DisplayName (username)" or "username"
        const matchWithParens = notification.message.match(/\(([^)]+)\)\s+zaczął/);
        if (matchWithParens && matchWithParens[1]) {
          return `/profile/${matchWithParens[1]}`;
        }
        const matchSimple = notification.message.match(/^(\S+)\s+zaczął/);
        if (matchSimple && matchSimple[1]) {
          return `/profile/${matchSimple[1]}`;
        }
        return null;
      
      case 'announcement':
        return '/notifications';
      
      default:
        return null;
    }
  };

  const handleNotificationClick = async (notification) => {
    if (!notification.isRead) {
      try {
        await notificationAPI.markAsRead(notification.id);
        decrementUnreadCount(1);
      } catch (error) {
        console.error('Error marking notification as read:', error);
      }
    }
    onClose();
  };

  if (!isOpen) return null;

  return (
    <>
      {/* Backdrop */}
      <div 
        className="fixed inset-0 z-40" 
        onClick={onClose}
      />
      
      {/* Dropdown */}
      <div className="absolute right-0 mt-2 w-96 bg-white dark:bg-secondary-800 rounded-lg shadow-xl border border-secondary-200 dark:border-secondary-700 z-50">
        {/* Header */}
        <div className="flex items-center justify-between p-4 border-b border-secondary-200 dark:border-secondary-700">
          <h3 className="text-lg font-semibold text-secondary-900 dark:text-secondary-100">
            Powiadomienia
          </h3>
          <button
            onClick={onClose}
            className="text-secondary-500 hover:text-secondary-700 dark:text-secondary-400 dark:hover:text-secondary-200"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        {/* Notifications List */}
        <div className="max-h-96 overflow-y-auto">
          {loading ? (
            <div className="flex items-center justify-center p-8">
              <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600 dark:border-primary-400"></div>
            </div>
          ) : notifications.length === 0 ? (
            <div className="text-center py-8 px-4">
              <Bell className="h-12 w-12 mx-auto mb-3 text-secondary-300 dark:text-secondary-600" />
              <p className="text-secondary-600 dark:text-secondary-400 text-sm">
                Brak nowych powiadomień
              </p>
            </div>
          ) : (
            <div className="divide-y divide-secondary-200 dark:divide-secondary-700">
              {notifications.map((notification) => {
                const notificationLink = getNotificationLink(notification);
                const NotificationWrapper = notificationLink ? Link : 'div';
                
                return (
                  <div
                    key={notification.id}
                    className={`${
                      !notification.isRead ? 'bg-primary-50 dark:bg-primary-900/20' : ''
                    }`}
                  >
                    <NotificationWrapper
                      {...(notificationLink ? {
                        to: notificationLink,
                        onClick: () => handleNotificationClick(notification),
                        className: "block p-4 hover:bg-secondary-50 dark:hover:bg-secondary-700 transition-colors cursor-pointer"
                      } : {
                        className: "block p-4 hover:bg-secondary-50 dark:hover:bg-secondary-700 transition-colors"
                      })}
                    >
                      <div className="flex items-start gap-3">
                        <div className="flex-shrink-0 mt-1">
                          {getNotificationIcon(notification.type)}
                        </div>
                        
                        <div className="flex-1 min-w-0">
                          <p className={`text-sm text-secondary-900 dark:text-secondary-100 ${
                            !notification.isRead ? 'font-semibold' : ''
                          }`}>
                            {notification.message}
                            {notificationLink && (
                              <span className="ml-1 text-primary-600 dark:text-primary-400 text-xs">→</span>
                            )}
                          </p>
                          <p className="text-xs text-secondary-500 dark:text-secondary-400 mt-1">
                            {formatDate(notification.createdAt)}
                          </p>
                        </div>

                        {!notification.isRead && (
                          <button
                            onClick={(e) => handleMarkAsRead(notification.id, e)}
                            className="flex-shrink-0 w-2 h-2 bg-primary-600 dark:bg-primary-400 rounded-full"
                            title="Oznacz jako przeczytane"
                          />
                        )}
                      </div>
                    </NotificationWrapper>
                  </div>
                );
              })}
            </div>
          )}
        </div>

        {/* Footer */}
        {notifications.length > 0 && (
          <div className="p-3 border-t border-secondary-200 dark:border-secondary-700">
            <Link
              to="/notifications"
              onClick={onClose}
              className="block text-center text-sm text-primary-600 dark:text-primary-400 hover:text-primary-700 dark:hover:text-primary-300 font-medium"
            >
              Zobacz wszystkie powiadomienia
            </Link>
          </div>
        )}
      </div>
    </>
  );
};

export default NotificationDropdown;
