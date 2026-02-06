import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { userAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import OptimizedImage from './OptimizedImage';

const FollowListModal = ({ isOpen, onClose, userId, type, onFollowChange }) => {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(false);
  const [followingUsers, setFollowingUsers] = useState(new Set());
  const { user: currentUser } = useAuth();

  useEffect(() => {
    if (isOpen && userId) {
      fetchUsers();
    }
  }, [isOpen, userId, type]);

  const fetchUsers = async () => {
    setLoading(true);
    try {
      const response = type === 'followers' 
        ? await userAPI.getFollowers(userId)
        : await userAPI.getFollowing(userId);
      
      setUsers(response.data);
      
      // Inicjalizuj set użytkowników, których obserwuję
      const following = new Set();
      response.data.forEach(u => {
        if (u.following) {
          following.add(u.id);
        }
      });
      setFollowingUsers(following);
    } catch (error) {
      console.error('Error fetching users:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleFollow = async (targetUserId) => {
    try {
      if (followingUsers.has(targetUserId)) {
        await userAPI.unfollowUser(targetUserId);
        setFollowingUsers(prev => {
          const newSet = new Set(prev);
          newSet.delete(targetUserId);
          return newSet;
        });
      } else {
        await userAPI.followUser(targetUserId);
        setFollowingUsers(prev => new Set(prev).add(targetUserId));
      }
      
      // Powiadom rodzica o zmianie
      if (onFollowChange) {
        onFollowChange();
      }
    } catch (error) {
      console.error('Error following/unfollowing user:', error);
    }
  };

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
      <div className="bg-white dark:bg-secondary-800 rounded-lg shadow-xl max-w-md w-full max-h-[80vh] flex flex-col">
        {/* Header */}
        <div className="flex items-center justify-between p-4 border-b border-secondary-200 dark:border-secondary-700">
          <h2 className="text-xl font-bold text-secondary-900 dark:text-secondary-100">
            {type === 'followers' ? 'Obserwujący' : 'Obserwowani'}
          </h2>
          <button
            onClick={onClose}
            className="text-secondary-500 dark:text-secondary-400 hover:text-secondary-700 dark:hover:text-secondary-200 text-2xl leading-none"
          >
            ×
          </button>
        </div>

        {/* Content */}
        <div className="flex-1 overflow-y-auto p-4">
          {loading ? (
            <div className="flex justify-center py-8">
              <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600"></div>
            </div>
          ) : users.length === 0 ? (
            <div className="text-center py-8 text-secondary-500 dark:text-secondary-400">
              {type === 'followers' ? 'Brak obserwujących' : 'Nie obserwuje nikogo'}
            </div>
          ) : (
            <div className="space-y-3">
              {users.map((user) => (
                <div key={user.id} className="flex items-center gap-3 p-3 rounded-lg hover:bg-secondary-50 dark:hover:bg-secondary-700 transition-colors">
                  {/* Avatar */}
                  <Link to={`/profile/${user.username}`} onClick={onClose} className="flex-shrink-0">
                    <div className="w-12 h-12 rounded-full overflow-hidden">
                      <OptimizedImage
                        src={user.avatar}
                        alt={user.username}
                        className="w-12 h-12 rounded-full object-cover"
                        placeholder={
                          <div className="w-12 h-12 rounded-full bg-primary-600 flex items-center justify-center">
                            <span className="text-white font-medium">
                              {user.username.charAt(0).toUpperCase()}
                            </span>
                          </div>
                        }
                      />
                    </div>
                  </Link>

                  {/* User Info */}
                  <div className="flex-1 min-w-0">
                    <Link 
                      to={`/profile/${user.username}`} 
                      onClick={onClose}
                      className="font-semibold text-secondary-900 dark:text-secondary-100 hover:text-primary-600 dark:hover:text-primary-400 block truncate"
                    >
                      {user.displayName || user.username}
                    </Link>
                    {user.displayName && (
                      <p className="text-xs text-secondary-500 dark:text-secondary-400">@{user.username}</p>
                    )}
                    <div className="text-xs text-secondary-500 dark:text-secondary-400 mt-1">
                      {user.followersCount} obserwujących
                    </div>
                  </div>

                  {/* Follow Button */}
                  {currentUser && !user.me && (
                    <button
                      onClick={() => handleFollow(user.id)}
                      className={`px-4 py-2 rounded-lg font-medium transition-colors whitespace-nowrap ${
                        followingUsers.has(user.id)
                          ? 'bg-secondary-200 dark:bg-secondary-600 text-secondary-700 dark:text-secondary-200 hover:bg-secondary-300 dark:hover:bg-secondary-500'
                          : 'bg-primary-600 text-white hover:bg-primary-700'
                      }`}
                    >
                      {followingUsers.has(user.id) ? 'Obserwujesz' : 'Obserwuj'}
                    </button>
                  )}
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default FollowListModal;
