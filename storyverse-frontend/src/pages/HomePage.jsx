import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { BookOpen, Star, TrendingUp, ArrowRight, Eye } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { storyAPI } from '../services/api';
import toast from '../utils/customToast.jsx';
import OptimizedImage from '../components/OptimizedImage';

const HomePage = () => {
  const { isAuthenticated } = useAuth();
  const navigate = useNavigate();
  const [featuredStories, setFeaturedStories] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchFeaturedStories();
  }, []);

  const handleStoryClick = (storyId) => {
    if (!isAuthenticated()) {
      toast.error('Musisz być zalogowany, aby zobaczyć tę historię');
      navigate('/login', { state: { from: `/story/${storyId}` } });
      return;
    }
    navigate(`/story/${storyId}`);
  };

  const fetchFeaturedStories = async () => {
    try {
      const response = await storyAPI.getPublicStories({ page: 0, size: 6 });
      setFeaturedStories(response.data.content || []);
    } catch (error) {
      console.error('Error fetching stories:', error);
      toast.error('Nie udało się załadować historii');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      {/* Hero Section */}
      <section className="bg-gradient-to-r from-primary-600 to-primary-800 text-white py-20">
        <div className="container-custom">
          <div className="max-w-3xl">
            <h1 className="text-5xl font-bold mb-6">
              Witaj w StoryVerse
            </h1>
            <p className="text-xl mb-8 text-primary-100">
              Odkryj niesamowite historie napisane przez utalentowanych autorów z całego świata. 
              Dołącz do naszej społeczności i zacznij tworzyć własne opowieści.
            </p>
            <div className="flex flex-wrap gap-4">
              <Link to="/browse" className="bg-white text-primary-600 px-8 py-3 rounded-lg font-semibold hover:bg-primary-50 transition-colors">
                Przeglądaj historie
              </Link>
              {!isAuthenticated() && (
                <Link to="/register" className="bg-primary-700 text-white px-8 py-3 rounded-lg font-semibold hover:bg-primary-800 transition-colors border-2 border-white">
                  Zacznij pisać
                </Link>
              )}
              {isAuthenticated() && (
                <Link to="/create" className="bg-primary-700 text-white px-8 py-3 rounded-lg font-semibold hover:bg-primary-800 transition-colors border-2 border-white">
                  Utwórz historię
                </Link>
              )}
            </div>
          </div>
        </div>
      </section>

      {/* Features Section */}
      <section className="py-16 bg-white dark:bg-secondary-800 transition-colors">
        <div className="container-custom">
          <h2 className="text-3xl font-bold text-center mb-12 text-secondary-900 dark:text-secondary-100">
            Dlaczego StoryVerse?
          </h2>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
            <div className="text-center p-6">
              <div className="bg-primary-100 dark:bg-primary-900 w-16 h-16 rounded-full flex items-center justify-center mx-auto mb-4">
                <BookOpen className="h-8 w-8 text-primary-600 dark:text-primary-400" />
              </div>
              <h3 className="text-xl font-semibold mb-3 text-secondary-900 dark:text-secondary-100">Czytaj za darmo</h3>
              <p className="text-secondary-600 dark:text-secondary-400">
                Dostęp do tysięcy historii bez żadnych opłat. Czytaj kiedy chcesz i gdzie chcesz.
              </p>
            </div>
            <div className="text-center p-6">
              <div className="bg-primary-100 dark:bg-primary-900 w-16 h-16 rounded-full flex items-center justify-center mx-auto mb-4">
                <TrendingUp className="h-8 w-8 text-primary-600 dark:text-primary-400" />
              </div>
              <h3 className="text-xl font-semibold mb-3 text-secondary-900 dark:text-secondary-100">Twórz i publikuj</h3>
              <p className="text-secondary-600 dark:text-secondary-400">
                Podziel się swoją kreatywnością. Publikuj rozdziały i buduj swoją społeczność czytelników.
              </p>
            </div>
            <div className="text-center p-6">
              <div className="bg-primary-100 dark:bg-primary-900 w-16 h-16 rounded-full flex items-center justify-center mx-auto mb-4">
                <Star className="h-8 w-8 text-primary-600 dark:text-primary-400" />
              </div>
              <h3 className="text-xl font-semibold mb-3 text-secondary-900 dark:text-secondary-100">Społeczność</h3>
              <p className="text-secondary-600 dark:text-secondary-400">
                Komentuj, oceniaj i dyskutuj z innymi czytelnikami i autorami.
              </p>
            </div>
          </div>
        </div>
      </section>

      {/* Featured Stories Section */}
      <section className="py-16 bg-secondary-50 dark:bg-secondary-900 transition-colors">
        <div className="container-custom">
          <div className="flex justify-between items-center mb-8">
            <h2 className="text-3xl font-bold text-secondary-900 dark:text-secondary-100">Popularne historie</h2>
            <Link to="/browse" className="text-primary-600 dark:text-primary-400 hover:text-primary-700 dark:hover:text-primary-300 flex items-center gap-2">
              Zobacz wszystkie
              <ArrowRight className="h-5 w-5" />
            </Link>
          </div>

          {loading ? (
            <div className="flex justify-center py-12">
              <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
              {featuredStories.map((story) => (
                <div 
                  key={story.id} 
                  onClick={() => handleStoryClick(story.id)}
                  className="card card-hover cursor-pointer"
                >
                  <OptimizedImage
                    src={story.coverImage}
                    alt={story.title}
                    className="w-full aspect-[3/4] object-cover rounded-t-lg"
                    placeholder={
                      <BookOpen className="h-16 w-16 text-white opacity-50" />
                    }
                  />
                  <div className="p-6">
                    <h3 className="text-xl font-semibold mb-2 text-secondary-900 dark:text-secondary-100 line-clamp-2">
                      {story.title}
                    </h3>
                    <p className="text-secondary-600 dark:text-secondary-400 text-sm mb-2">
                      by {story.authorDisplayName || story.authorName || 'Nieznany'}
                    </p>
                    
                    {/* Tags */}
                    {story.tags?.length > 0 && (
                      <div className="flex flex-wrap gap-1 mb-3">
                        {Array.from(story.tags).slice(0, 3).map((tag, index) => (
                          <span
                            key={index}
                            className="inline-block px-2 py-0.5 bg-primary-100 dark:bg-primary-900 text-primary-800 dark:text-primary-300 rounded text-xs"
                          >
                            #{tag}
                          </span>
                        ))}
                        {story.tags.length > 3 && (
                          <span className="inline-block px-2 py-0.5 bg-secondary-100 dark:bg-secondary-700 text-secondary-600 dark:text-secondary-300 rounded text-xs">
                            +{story.tags.length - 3}
                          </span>
                        )}
                      </div>
                    )}
                    
                    <p className="text-secondary-700 dark:text-secondary-300 mb-4 line-clamp-2">
                      {story.description}
                    </p>
                    <div className="flex items-center justify-between text-sm text-secondary-500 dark:text-secondary-400">
                      <div className="flex items-center gap-3">
                        <span>{story.chapterCount || 0} rozdziałów</span>
                        {story.views > 0 && (
                          <span className="flex items-center gap-1">
                            <Eye className="h-4 w-4" />
                            {story.views}
                          </span>
                        )}
                      </div>
                      <span className="flex items-center gap-1">
                        <Star className="h-4 w-4 text-yellow-500 fill-yellow-500" />
                        {story.averageRating?.toFixed(1) || 'Brak'}
                      </span>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </section>

      {/* CTA Section - Only show if user is not authenticated */}
      {!isAuthenticated() && (
        <section className="py-16 bg-primary-600 text-white">
          <div className="container-custom text-center">
            <h2 className="text-3xl font-bold mb-4">
              Gotowy, aby zacząć swoją przygodę?
            </h2>
            <p className="text-xl mb-8 text-primary-100">
              Dołącz do tysięcy autorów i czytelników już dziś
            </p>
            <Link 
              to="/register" 
              className="bg-white text-primary-600 px-8 py-3 rounded-lg font-semibold hover:bg-primary-50 transition-colors inline-block"
            >
              Zarejestruj się za darmo
            </Link>
          </div>
        </section>
      )}
    </div>
  );
};

export default HomePage;
