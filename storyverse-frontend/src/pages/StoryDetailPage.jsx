import React, { useState, useEffect } from 'react';
import { useParams, Link, useNavigate } from 'react-router-dom';
import { User, Calendar, BookOpen, Star, Heart, Bookmark, Eye } from 'lucide-react';
import { storyAPI, chapterAPI, libraryAPI, userAPI, ratingAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import toast from '../utils/customToast.jsx';
import StoryRating from '../components/StoryRating';
import RatingListModal from '../components/RatingListModal';
import OptimizedImage from '../components/OptimizedImage';

const StoryDetailPage = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { isAuthenticated, user, isAdmin, loading: authLoading } = useAuth();
  const [story, setStory] = useState(null);
  const [chapters, setChapters] = useState([]);
  const [loading, setLoading] = useState(true);
  const [inLibrary, setInLibrary] = useState(false);
  const [authorSettings, setAuthorSettings] = useState({
    allowComments: true,
    allowRatings: true,
  });
  const [ratingModalOpen, setRatingModalOpen] = useState(false);
  const [selectedChapterId, setSelectedChapterId] = useState(null);
  const [chapterRatings, setChapterRatings] = useState({});

  useEffect(() => {
    // Wait for auth to finish loading before checking authentication
    if (authLoading) {
      return;
    }

    // Redirect to login if not authenticated
    if (!isAuthenticated()) {
      toast.error('Musisz być zalogowany, aby zobaczyć tę historię');
      navigate('/login', { state: { from: `/story/${id}` } });
      return;
    }

    fetchStoryDetails();
    fetchChapters();
    checkLibraryStatus();
  }, [id, isAuthenticated, navigate, authLoading]);

  const fetchStoryDetails = async () => {
    try {
      const response = await storyAPI.getStory(id);
      setStory(response.data);
      // Fetch author settings
      if (response.data.authorId) {
        fetchAuthorSettings(response.data.authorId);
      }
    } catch (error) {
      console.error('Error fetching story:', error);
      toast.error('Nie udało się załadować historii');
    } finally {
      setLoading(false);
    }
  };

  const fetchAuthorSettings = async (authorId) => {
    try {
      const response = await userAPI.getUserSettings(authorId);
      setAuthorSettings({
        allowComments: response.data.allowComments ?? true,
        allowRatings: response.data.allowRatings ?? true,
      });
    } catch (error) {
      console.error('Error fetching author settings:', error);
    }
  };

  const fetchChapters = async () => {
    try {
      const response = await chapterAPI.getChaptersByStory(id);
      const chaptersData = response.data || [];
      setChapters(chaptersData);
      
      // Fetch ratings for each chapter
      fetchChapterRatings(chaptersData);
    } catch (error) {
      console.error('Error fetching chapters:', error);
    }
  };

  const fetchChapterRatings = async (chaptersData) => {
    const ratingsMap = {};
    
    for (const chapter of chaptersData) {
      try {
        const [avgResponse, ratingsResponse] = await Promise.all([
          ratingAPI.getAverageRating(chapter.id),
          ratingAPI.getChapterRatings(chapter.id, 0, 1)
        ]);
        
        ratingsMap[chapter.id] = {
          average: avgResponse.data.averageRating || 0,
          total: ratingsResponse.data.totalElements || 0
        };
      } catch (error) {
        console.error(`Error fetching ratings for chapter ${chapter.id}:`, error);
        ratingsMap[chapter.id] = { average: 0, total: 0 };
      }
    }
    
    setChapterRatings(ratingsMap);
  };

  const checkLibraryStatus = async () => {
    try {
      const response = await libraryAPI.getMyLibrary();
      const libraryItems = response.data || [];
      setInLibrary(libraryItems.some(item => item.story?.id === parseInt(id)));
    } catch (error) {
      console.error('Error checking library status:', error);
    }
  };

  const handleAddToLibrary = async () => {
    if (!isAuthenticated()) {
      toast.error('Musisz być zalogowany');
      navigate('/login');
      return;
    }

    try {
      await libraryAPI.addToLibrary(parseInt(id), 'TO_READ');
      setInLibrary(true);
      toast.success('Dodano do biblioteki');
    } catch (error) {
      console.error('Error adding to library:', error);
      toast.error('Nie udało się dodać do biblioteki');
    }
  };

  const isAuthor = user?.id === story?.authorId;
  const canEdit = isAuthor || isAdmin();

  // Show loading spinner while auth is loading or story is loading
  if (authLoading || loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600 dark:border-primary-400"></div>
      </div>
    );
  }

  if (!story) {
    return (
      <div className="container-custom py-12 text-center">
        <h2 className="text-2xl font-bold text-secondary-900 dark:text-secondary-100">Historia nie znaleziona</h2>
      </div>
    );
  }

  return (
    <div className="py-8">
      <div className="container-custom">
        {/* Return Button */}
        <button 
          onClick={() => navigate('/browse')}
          className="btn-secondary mb-6"
        >
          ← Powrót
        </button>

        {/* Main Grid Layout */}
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Left Column: Story Info + Chapters */}
          <div className="lg:col-span-2 space-y-8">
            {/* Story Info */}
            <div className="card">
              <div className="p-6">
                <div className="flex items-center gap-3 mb-4">
                  <h1 className="text-3xl font-bold text-secondary-900 dark:text-secondary-100">{story.title}</h1>
                  {story.visibility === 'private_' && (
                    <span className="px-3 py-1 bg-yellow-100 dark:bg-yellow-900 text-yellow-800 dark:text-yellow-300 text-sm font-medium rounded-full">
                      Prywatna
                    </span>
                  )}
                </div>
                
                <div className="flex flex-wrap gap-4 mb-6 text-secondary-600 dark:text-secondary-400">
                  <div className="flex items-center gap-2">
                    <User className="h-5 w-5" />
                    <Link to={`/profile/${story.authorName}`} className="hover:text-primary-600 dark:hover:text-primary-400">
                      {story.authorDisplayName || story.authorName}
                    </Link>
                  </div>
                  <div className="flex items-center gap-2">
                    <Calendar className="h-5 w-5" />
                    {new Date(story.createdAt).toLocaleDateString('pl-PL')}
                  </div>
                  <div className="flex items-center gap-2">
                    <BookOpen className="h-5 w-5" />
                    {chapters.length} rozdziałów
                  </div>
                  {story.views > 0 && (
                    <div className="flex items-center gap-2">
                      <Eye className="h-5 w-5" />
                      {story.views} wyświetleń
                    </div>
                  )}
                </div>

                {/* Categories and Tags */}
                {(story.categories?.length > 0 || story.tags?.length > 0) && (
                  <div className="mb-6 space-y-2">
                    {story.categories?.length > 0 && (
                      <div className="flex items-center gap-2 flex-wrap">
                        <span className="text-sm font-medium text-secondary-700 dark:text-secondary-300">Kategoria:</span>
                        {Array.from(story.categories).map((category, index) => (
                          <Link
                            key={index}
                            to={`/browse?category=${encodeURIComponent(category)}`}
                            className="px-3 py-1 bg-secondary-100 dark:bg-secondary-800 text-secondary-800 dark:text-secondary-300 rounded-full text-sm font-medium hover:bg-secondary-200 dark:hover:bg-secondary-700 transition-colors"
                          >
                            {category}
                          </Link>
                        ))}
                      </div>
                    )}
                    {story.tags?.length > 0 && (
                      <div className="flex items-center gap-2 flex-wrap">
                        <span className="text-sm font-medium text-secondary-700 dark:text-secondary-300">Tagi:</span>
                        {Array.from(story.tags).map((tag, index) => (
                          <Link
                            key={index}
                            to={`/browse?tag=${encodeURIComponent(tag)}`}
                            className="px-3 py-1 bg-primary-100 dark:bg-primary-900 text-primary-800 dark:text-primary-300 rounded-full text-sm font-medium hover:bg-primary-200 dark:hover:bg-primary-800 transition-colors"
                          >
                            #{tag}
                          </Link>
                        ))}
                      </div>
                    )}
                  </div>
                )}

                {/* Story Rating */}
                <div className="mb-6">
                  <StoryRating 
                    storyId={parseInt(id)} 
                    allowRatings={authorSettings.allowRatings}
                    onAverageClick={() => setRatingModalOpen(true)}
                    showClickableAverage={canEdit}
                  />
                </div>

                <div className="prose max-w-none mb-6">
                  <h2 className="text-xl font-semibold mb-2 text-secondary-900 dark:text-secondary-100">Opis</h2>
                  <p className="text-secondary-700 dark:text-secondary-300 whitespace-pre-wrap">{story.description}</p>
                </div>

                <div className="flex gap-3">
                  {chapters.length > 0 && (
                    <Link 
                      to={`/story/${id}/chapter/${chapters[0].id}`}
                      className="btn-primary"
                    >
                      Zacznij czytać
                    </Link>
                  )}
                  {!inLibrary && (
                    <button onClick={handleAddToLibrary} className="btn-secondary">
                      <Bookmark className="h-5 w-5 mr-2" />
                      Dodaj do biblioteki
                    </button>
                  )}
                  {canEdit && (
                    <Link to={`/story/${id}/edit`} className="btn-secondary">
                      Edytuj
                    </Link>
                  )}
                </div>
              </div>
            </div>

            {/* Chapters List */}
            <div className="card">
              <div className="p-6">
                <h2 className="text-xl font-bold text-secondary-900 dark:text-secondary-100 mb-4">Rozdziały</h2>
                {chapters.length === 0 ? (
                  <p className="text-secondary-600 dark:text-secondary-400">Brak rozdziałów</p>
                ) : (
                  <div className="space-y-2">
                    {chapters.map((chapter, index) => {
                      const chapterRating = chapterRatings[chapter.id] || { average: 0, total: 0 };
                      
                      return (
                        <div
                          key={chapter.id}
                          className="p-3 hover:bg-secondary-50 dark:hover:bg-secondary-700 rounded-lg transition-colors"
                        >
                          <Link
                            to={`/story/${id}/chapter/${chapter.id}`}
                            className="block"
                          >
                            <div className="font-medium text-secondary-900 dark:text-secondary-100 mb-1">
                              Rozdział {index + 1}: {chapter.title}
                            </div>
                            <div className="text-sm text-secondary-600 dark:text-secondary-400">
                              {new Date(chapter.createdAt).toLocaleDateString('pl-PL')}
                            </div>
                          </Link>
                          
                          {/* Chapter Rating */}
                          {chapterRating.total > 0 && (
                            <div 
                              className={`flex items-center gap-2 mt-2 text-sm text-secondary-600 dark:text-secondary-400 ${
                                canEdit ? 'cursor-pointer hover:text-primary-600 dark:hover:text-primary-400 transition-colors' : ''
                              }`}
                              onClick={(e) => {
                                if (canEdit) {
                                  e.preventDefault();
                                  e.stopPropagation();
                                  setSelectedChapterId(chapter.id);
                                  setRatingModalOpen(true);
                                }
                              }}
                              role={canEdit ? 'button' : undefined}
                              tabIndex={canEdit ? 0 : undefined}
                            >
                              <Star className="h-4 w-4 fill-yellow-500 text-yellow-500" />
                              <span className="font-medium">
                                {chapterRating.average.toFixed(1)}
                              </span>
                              <span>
                                ({chapterRating.total} {chapterRating.total === 1 ? 'ocena' : chapterRating.total < 5 ? 'oceny' : 'ocen'})
                              </span>
                              {canEdit && (
                                <span className="text-xs">kliknij aby zobaczyć</span>
                              )}
                            </div>
                          )}
                        </div>
                      );
                    })}
                  </div>
                )}
              </div>
            </div>
          </div>

          {/* Right Column: Story Cover */}
          <div className="lg:col-span-1">
            <div className="card sticky top-4">
              <OptimizedImage
                src={story.coverImage}
                alt={story.title}
                className="w-full aspect-[3/4] object-cover rounded-lg"
                placeholder={
                  <div className="w-full aspect-[3/4] bg-gradient-to-br from-primary-400 to-primary-600 rounded-lg flex items-center justify-center">
                    <BookOpen className="h-24 w-24 text-white opacity-50" />
                  </div>
                }
              />
            </div>
          </div>
        </div>
      </div>

      {/* Rating List Modal */}
      <RatingListModal
        isOpen={ratingModalOpen}
        onClose={() => {
          setRatingModalOpen(false);
          setSelectedChapterId(null);
        }}
        storyId={selectedChapterId ? null : parseInt(id)}
        chapterId={selectedChapterId}
        type={selectedChapterId ? "chapter" : "story"}
      />
    </div>
  );
};

export default StoryDetailPage;
