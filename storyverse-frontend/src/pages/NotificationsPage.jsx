import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { Bell, Trash2, Check, CheckCheck, Star, MessageCircle, UserPlus, BookOpen, Megaphone } from 'lucide-react';
import { notificationAPI, announcementAPI } from '../services/api';
import { useNotifications } from '../context/NotificationContext';
import toast from '../utils/customToast.jsx';

const NotificationsPage = () => {
  const [notifications, setNotifications] = useState([]);
  const [announcements, setAnnouncements] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const { refreshUnreadCount, decrementUnreadCount } = useNotifications();

  useEffect(() => {
    fetchNotifications();
    fetchAnnouncements();
  }, [page]);

  const fetchNotifications = async () => {
    setLoading(page === 0);
    try {
      const response = await notificationAPI.getMyNotifications({ page, size: 20 });
      setNotifications(response.data.content || []);
      setTotalPages(response.data.totalPages || 0);
    } catch (error) {
      console.error('Error fetching notifications:', error);
      toast.error('Nie udało się załadować powiadomień');
    } finally {
      setLoading(false);
    }
  };

  const fetchAnnouncements = async () => {
    try {
      const response = await announcementAPI.getActiveAnnouncements();
      setAnnouncements(response.data || []);
    } catch (error) {
      console.error('Error fetching announcements:', error);
    }
  };

  const handleMarkAsRead = async (id) => {
    try {
      const notification = notifications.find(n => n.id === id);
      await notificationAPI.markAsRead(id);
      setNotifications(notifications.map(n => 
        n.id === id ? { ...n, isRead: true } : n
      ));
      // Only decrement if notification was unread
      if (notification && !notification.isRead) {
        decrementUnreadCount(1);
      }
      toast.success('Oznaczono jako przeczytane');
    } catch (error) {
      console.error('Error marking notification as read:', error);
      toast.error('Nie udało się oznaczyć jako przeczytane');
    }
  };

  const handleMarkAllAsRead = async () => {
    try {
      const unreadNotifications = notifications.filter(n => !n.isRead);
      await notificationAPI.markAllAsRead();
      setNotifications(notifications.map(n => ({ ...n, isRead: true })));
      // Refresh the count from server to be accurate
      refreshUnreadCount();
      toast.success('Wszystkie powiadomienia oznaczone jako przeczytane');
    } catch (error) {
      console.error('Error marking all as read:', error);
      toast.error('Nie udało się oznaczyć wszystkich jako przeczytane');
    }
  };

  const handleDelete = async (id) => {
    try {
      const notification = notifications.find(n => n.id === id);
      await notificationAPI.deleteNotification(id);
      setNotifications(notifications.filter(n => n.id !== id));
      // If deleted notification was unread, decrement count
      if (notification && !notification.isRead) {
        decrementUnreadCount(1);
      }
      toast.success('Powiadomienie usunięte');
    } catch (error) {
      console.error('Error deleting notification:', error);
      toast.error('Nie udało się usunąć powiadomienia');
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
        // Navigate to the new chapter
        if (notification.chapterId && notification.storyId) {
          return `/story/${notification.storyId}/chapter/${notification.chapterId}`;
        }
        if (notification.storyId) {
          return `/story/${notification.storyId}`;
        }
        return null;
      
      case 'comment':
        // Navigate to the chapter with the comment
        if (notification.chapterId && notification.storyId) {
          return `/story/${notification.storyId}/chapter/${notification.chapterId}`;
        }
        return null;
      
      case 'rating':
        // Navigate to the rated chapter or story
        if (notification.chapterId && notification.storyId) {
          return `/story/${notification.storyId}/chapter/${notification.chapterId}`;
        }
        if (notification.storyId) {
          return `/story/${notification.storyId}`;
        }
        return null;
      
      case 'follow':
        // Navigate to the user profile who followed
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
      
      default:
        return null;
    }
  };

  const handleNotificationClick = async (notification) => {
    // Mark as read when clicked
    if (!notification.isRead) {
      try {
        await notificationAPI.markAsRead(notification.id);
        decrementUnreadCount(1);
      } catch (error) {
        console.error('Error marking notification as read:', error);
      }
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600 dark:border-primary-400"></div>
      </div>
    );
  }

  return (
    <div className="py-8">
      <div className="container-custom max-w-4xl">
        <div className="flex justify-between items-center mb-6">
          <h1 className="text-4xl font-bold text-secondary-900 dark:text-secondary-100 flex items-center gap-3">
            <Bell className="h-8 w-8" />
            Powiadomienia
          </h1>
          {notifications.some(n => !n.isRead) && (
            <button
              onClick={handleMarkAllAsRead}
              className="btn-secondary flex items-center gap-2"
            >
              <CheckCheck className="h-5 w-5" />
              Oznacz wszystkie
            </button>
          )}
        </div>

        {/* Announcements Section */}
        {announcements.length > 0 && (
          <div className="mb-6">
            <h2 className="text-xl font-semibold text-secondary-900 dark:text-secondary-100 mb-3 flex items-center gap-2">
              <Megaphone className="h-5 w-5 text-primary-600 dark:text-primary-400" />
              Ogłoszenia
            </h2>
            <div className="space-y-3">
              {announcements.map((announcement) => (
                <div 
                  key={announcement.id}
                  className="card p-4 bg-gradient-to-r from-primary-50 to-purple-50 dark:from-primary-900/20 dark:to-purple-900/20 border-l-4 border-primary-600 dark:border-primary-400"
                >
                  <div className="flex items-start gap-4">
                    <div className="flex-shrink-0 mt-1">
                      <Megaphone className="h-6 w-6 text-primary-600 dark:text-primary-400" />
                    </div>
                    
                    <div className="flex-1 min-w-0">
                      <h3 className="text-lg font-semibold text-secondary-900 dark:text-secondary-100 mb-2">
                        {announcement.title}
                      </h3>
                      <p className="text-secondary-700 dark:text-secondary-300 whitespace-pre-wrap">
                        {announcement.content}
                      </p>
                      <p className="text-sm text-secondary-500 dark:text-secondary-400 mt-2">
                        {new Date(announcement.createdAt).toLocaleDateString('pl-PL', {
                          year: 'numeric',
                          month: 'long',
                          day: 'numeric',
                          hour: '2-digit',
                          minute: '2-digit'
                        })}
                      </p>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Notifications Section */}
        <h2 className="text-xl font-semibold text-secondary-900 dark:text-secondary-100 mb-3 flex items-center gap-2">
          <Bell className="h-5 w-5 text-primary-600 dark:text-primary-400" />
          Twoje powiadomienia
        </h2>

        {notifications.length === 0 ? (
          <div className="card text-center py-12">
            <Bell className="h-16 w-16 mx-auto mb-4 text-secondary-300 dark:text-secondary-600" />
            <h2 className="text-xl font-semibold text-secondary-900 dark:text-secondary-100 mb-2">
              Brak powiadomień
            </h2>
            <p className="text-secondary-600 dark:text-secondary-400">
              Tutaj zobaczysz powiadomienia o komentarzach, ocenach i nowych obserwujących
            </p>
          </div>
        ) : (
          <div className="space-y-3">
            {notifications.map((notification) => {
              const notificationLink = getNotificationLink(notification);
              const NotificationWrapper = notificationLink ? Link : 'div';
              
              return (
                <div 
                  key={notification.id}
                  className={`card p-4 ${!notification.isRead ? 'bg-primary-50 dark:bg-primary-950 border-l-4 border-primary-600 dark:border-primary-400' : ''}`}
                >
                  <div className="flex items-start gap-4">
                    <div className="flex-shrink-0 mt-1">
                      {getNotificationIcon(notification.type)}
                    </div>
                    
                    <NotificationWrapper 
                      {...(notificationLink ? { 
                        to: notificationLink,
                        onClick: () => handleNotificationClick(notification),
                        className: "flex-1 min-w-0 cursor-pointer hover:underline hover:text-primary-600 dark:hover:text-primary-400 transition-colors"
                      } : {
                        className: "flex-1 min-w-0"
                      })}
                    >
                      <p className={`text-secondary-900 dark:text-secondary-100 ${!notification.isRead ? 'font-semibold' : ''}`}>
                        {notification.message}
                        {notificationLink && (
                          <span className="ml-2 text-primary-600 dark:text-primary-400 text-xs">→</span>
                        )}
                      </p>
                      <p className="text-sm text-secondary-500 dark:text-secondary-400 mt-1">
                        {formatDate(notification.createdAt)}
                      </p>
                    </NotificationWrapper>

                    <div className="flex items-center gap-2">
                      {!notification.isRead && (
                        <button
                          onClick={() => handleMarkAsRead(notification.id)}
                          className="p-2 hover:bg-secondary-100 dark:hover:bg-secondary-700 rounded-lg transition-colors"
                          title="Oznacz jako przeczytane"
                        >
                          <Check className="h-5 w-5 text-secondary-600 dark:text-secondary-400" />
                        </button>
                      )}
                      <button
                        onClick={() => handleDelete(notification.id)}
                        className="p-2 hover:bg-red-50 dark:hover:bg-red-950 rounded-lg transition-colors"
                        title="Usuń"
                      >
                        <Trash2 className="h-5 w-5 text-red-600 dark:text-red-400" />
                      </button>
                    </div>
                  </div>
                </div>
              );
            })}
          </div>
        )}

        {/* Pagination */}
        {totalPages > 1 && (
          <div className="flex justify-center gap-2 mt-8">
            <button
              onClick={() => setPage(Math.max(0, page - 1))}
              disabled={page === 0}
              className="btn-secondary disabled:opacity-50 disabled:cursor-not-allowed"
            >
              Poprzednia
            </button>
            <span className="flex items-center px-4 text-secondary-700 dark:text-secondary-300">
              Strona {page + 1} z {totalPages}
            </span>
            <button
              onClick={() => setPage(Math.min(totalPages - 1, page + 1))}
              disabled={page >= totalPages - 1}
              className="btn-secondary disabled:opacity-50 disabled:cursor-not-allowed"
            >
              Następna
            </button>
          </div>
        )}
      </div>
    </div>
  );
};

export default NotificationsPage;
