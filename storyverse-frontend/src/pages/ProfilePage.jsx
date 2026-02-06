import React, { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import { User, Calendar, BookOpen, UserX, Mail } from 'lucide-react';
import { userAPI, storyAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import toast from '../utils/customToast.jsx';
import { Link } from 'react-router-dom';
import FollowListModal from '../components/FollowListModal';
import AdminBadge from '../components/AdminBadge';
import OptimizedImage from '../components/OptimizedImage';

const ProfilePage = () => {
  const { username } = useParams();
  const { user: currentUser, isAuthenticated } = useAuth();
  const [profile, setProfile] = useState(null);
  const [stories, setStories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [isFollowing, setIsFollowing] = useState(false);
  const [modalOpen, setModalOpen] = useState(false);
  const [modalType, setModalType] = useState('followers'); // 'followers' or 'following'
  const [allowFollowers, setAllowFollowers] = useState(true);
  const [showEmail, setShowEmail] = useState(true);

  useEffect(() => {
    fetchProfile();
  }, [username]);

  const fetchProfile = async () => {
    try {
      const response = await userAPI.getProfile(username);
      setProfile(response.data);
      // Jackson serializes boolean isFollowing as 'following' in JSON
      setIsFollowing(response.data.following || false);
      
      // Fetch stories and settings after we have the profile ID
      if (response.data.id) {
        fetchUserStories(response.data.id);
        fetchUserSettings(response.data.id);
      }
    } catch (error) {
      console.error('Error fetching profile:', error);
      toast.error('Nie udało się załadować profilu');
    } finally {
      setLoading(false);
    }
  };

  const fetchUserSettings = async (userId) => {
    try {
      const response = await userAPI.getUserSettings(userId);
      setAllowFollowers(response.data.allowFollowers ?? true);
      setShowEmail(response.data.showEmail ?? true);
    } catch (error) {
      console.error('Error fetching user settings:', error);
      // Default to true if error
      setAllowFollowers(true);
      setShowEmail(true);
    }
  };

  const fetchUserStories = async (authorId) => {
    try {
      const response = await storyAPI.getStoriesByAuthor(authorId, { page: 0, size: 20 });
      setStories(response.data.content || []);
    } catch (error) {
      console.error('Error fetching stories:', error);
    }
  };

  const handleFollow = async () => {
    if (!isAuthenticated()) {
      toast.error('Musisz być zalogowany');
      return;
    }

    try {
      if (isFollowing) {
        await userAPI.unfollowUser(profile.id);
        setIsFollowing(false);
        toast.success('Przestałeś obserwować');
      } else {
        await userAPI.followUser(profile.id);
        setIsFollowing(true);
        toast.success('Obserwujesz użytkownika');
      }
      // Refresh profile to update follower counts
      fetchProfile();
    } catch (error) {
      const errorMessage = error.response?.data?.message || 'Wystąpił błąd';
      toast.error(errorMessage);
      // Refresh profile to get the correct following state
      fetchProfile();
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600 dark:border-primary-400"></div>
      </div>
    );
  }

  const isOwnProfile = currentUser?.username === username;

  return (
    <div className="py-8">
      <div className="container-custom">
        <div className="card mb-8">
          <div className="p-6">
            <div className="flex items-start gap-6">
              <div className="w-24 h-24 bg-primary-100 dark:bg-primary-900 rounded-full flex items-center justify-center overflow-hidden">
                {profile?.avatar ? (
                  <OptimizedImage
                    src={profile.avatar}
                    alt={profile.username}
                    className="w-full h-full object-cover"
                    placeholder={<User className="h-12 w-12 text-primary-600 dark:text-primary-400" />}
                  />
                ) : (
                  <User className="h-12 w-12 text-primary-600 dark:text-primary-400" />
                )}
              </div>
              <div className="flex-1">
                <div className="flex items-center gap-3 mb-2">
                  <h1 className="text-3xl font-bold text-secondary-900 dark:text-secondary-100">{profile?.displayName || profile?.username}</h1>
                  {profile?.role === 'admin' && <AdminBadge />}
                </div>
                {profile?.username && (
                  <p className="text-secondary-600 dark:text-secondary-400 text-sm mb-2">@{profile.username}</p>
                )}
                {profile?.email && showEmail && (
                  <p className="text-secondary-600 dark:text-secondary-400 text-sm mb-2 flex items-center gap-1">
                    <Mail className="h-4 w-4" />
                    {profile.email}
                  </p>
                )}
                {profile?.bio && (
                  <p className="text-secondary-700 dark:text-secondary-300 mb-3">{profile.bio}</p>
                )}
                <p className="text-secondary-500 dark:text-secondary-400 text-sm mb-4">
                  Dołączył {profile?.createdAt && new Date(profile.createdAt).toLocaleDateString('pl-PL')}
                </p>
                <div className="flex gap-4 mb-4">
                  <div>
                    <span className="font-semibold text-secondary-900 dark:text-secondary-100">{profile?.totalStories || 0}</span>
                    <span className="text-secondary-600 dark:text-secondary-400 ml-1">Historii</span>
                  </div>
                  <button 
                    onClick={() => {
                      setModalType('followers');
                      setModalOpen(true);
                    }}
                    className="hover:text-primary-600 dark:hover:text-primary-400 transition-colors text-left"
                  >
                    <span className="font-semibold text-secondary-900 dark:text-secondary-100">{profile?.followersCount || 0}</span>
                    <span className="text-secondary-600 dark:text-secondary-400 ml-1">Obserwujących</span>
                  </button>
                  <button 
                    onClick={() => {
                      setModalType('following');
                      setModalOpen(true);
                    }}
                    className="hover:text-primary-600 dark:hover:text-primary-400 transition-colors text-left"
                  >
                    <span className="font-semibold text-secondary-900 dark:text-secondary-100">{profile?.followingCount || 0}</span>
                    <span className="text-secondary-600 dark:text-secondary-400 ml-1">Obserwowanych</span>
                  </button>
                </div>
                <div className="flex gap-3">
                  {isOwnProfile ? (
                    <Link to="/settings" className="btn-primary">
                      Edytuj profil
                    </Link>
                  ) : isAuthenticated() && allowFollowers && (
                    <button
                      onClick={handleFollow}
                      className={isFollowing ? 'btn-secondary' : 'btn-primary'}
                    >
                      {isFollowing ? 'Przestań obserwować' : 'Obserwuj'}
                    </button>
                  )}
                  {!isOwnProfile && !allowFollowers && (
                    <div className="px-4 py-2 bg-secondary-100 dark:bg-secondary-800 text-secondary-600 dark:text-secondary-400 rounded-lg text-sm flex items-center gap-2">
                      <UserX className="h-5 w-5" />
                      Ten użytkownik wyłączył możliwość obserwowania
                    </div>
                  )}
                </div>
              </div>
            </div>
          </div>
        </div>

        <h2 className="text-2xl font-bold text-secondary-900 dark:text-secondary-100 mb-4">Historie użytkownika</h2>
        {stories.length === 0 ? (
          <div className="text-center py-12 text-secondary-600 dark:text-secondary-400">
            Brak opublikowanych historii
          </div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {stories.map((story) => (
              <Link key={story.id} to={`/story/${story.id}`} className="card card-hover">
                <OptimizedImage
                  src={story.coverImage}
                  alt={story.title}
                  className="w-full aspect-[3/4] object-cover rounded-t-lg"
                  placeholder={
                    <div className="w-full aspect-[3/4] bg-gradient-to-br from-primary-400 to-primary-600 rounded-t-lg flex items-center justify-center">
                      <BookOpen className="h-16 w-16 text-white opacity-50" />
                    </div>
                  }
                />
                <div className="p-6">
                  <div className="flex items-center gap-2 mb-2">
                    <h3 className="text-lg font-semibold text-secondary-900 dark:text-secondary-100 flex-1 line-clamp-1">{story.title}</h3>
                    {story.visibility === 'private_' && (
                      <span className="px-2 py-1 bg-yellow-100 dark:bg-yellow-900 text-yellow-800 dark:text-yellow-300 text-xs font-medium rounded">
                        Prywatna
                      </span>
                    )}
                  </div>
                  <p className="text-secondary-700 dark:text-secondary-300 text-sm line-clamp-3">{story.description}</p>
                </div>
              </Link>
            ))}
          </div>
        )}
      </div>

      {/* Follow List Modal */}
      <FollowListModal
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        userId={profile?.id}
        type={modalType}
        onFollowChange={fetchProfile}
      />
    </div>
  );
};

export default ProfilePage;
