import React, { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { ChevronLeft, ChevronRight, Star, StarOff, MessageSquare, MessageCircleOff, Edit2, Trash2, X, Check } from 'lucide-react';
import { chapterAPI, commentAPI, ratingAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import toast from '../utils/customToast.jsx';
import RatingListModal from '../components/RatingListModal';

const ChapterReaderPage = () => {
  const { storyId, chapterId } = useParams();
  const navigate = useNavigate();
  const { isAuthenticated, user, isAdmin } = useAuth();
  const [chapter, setChapter] = useState(null);
  const [chapters, setChapters] = useState([]);
  const [comments, setComments] = useState([]);
  const [newComment, setNewComment] = useState('');
  const [editingCommentId, setEditingCommentId] = useState(null);
  const [editingContent, setEditingContent] = useState('');
  const [rating, setRating] = useState(0);
  const [averageRating, setAverageRating] = useState(0);
  const [totalRatings, setTotalRatings] = useState(0);
  const [loading, setLoading] = useState(true);
  const [authorSettings, setAuthorSettings] = useState({
    allowComments: true,
    allowRatings: true,
  });
  const [ratingModalOpen, setRatingModalOpen] = useState(false);

  useEffect(() => {
    // Reset states when chapter changes
    setRating(0);
    setAverageRating(0);
    setTotalRatings(0);
    
    fetchChapter();
    fetchAllChapters();
    fetchComments();
    fetchAverageRating();
    if (isAuthenticated()) {
      fetchUserRating();
    }
  }, [chapterId, user]);

  const fetchChapter = async () => {
    try {
      const response = await chapterAPI.getChapter(chapterId);
      setChapter(response.data);
      
      // Fetch author settings
      if (response.data.authorId) {
        fetchAuthorSettings(response.data.authorId);
      }
    } catch (error) {
      toast.error('Nie udało się załadować rozdziału');
    } finally {
      setLoading(false);
    }
  };

  const fetchAuthorSettings = async (authorId) => {
    try {
      const { userAPI } = await import('../services/api');
      const response = await userAPI.getUserSettings(authorId);
      setAuthorSettings({
        allowComments: response.data.allowComments ?? true,
        allowRatings: response.data.allowRatings ?? true,
      });
    } catch (error) {
      // Default to allowing both
    }
  };

  const fetchAllChapters = async () => {
    try {
      const response = await chapterAPI.getChaptersByStory(storyId);
      // Handle both array and paginated response
      const chaptersData = Array.isArray(response.data) 
        ? response.data 
        : (response.data?.content || []);
      setChapters(chaptersData);
    } catch (error) {
      setChapters([]);
    }
  };

  const fetchComments = async () => {
    try {
      const response = await commentAPI.getCommentsByChapter(chapterId);
      // Handle both array and paginated response
      const commentsData = Array.isArray(response.data) 
        ? response.data 
        : (response.data?.content || []);
      setComments(commentsData);
    } catch (error) {
      setComments([]);
    }
  };

  const fetchUserRating = async () => {
    try {
      const response = await ratingAPI.getMyRating(chapterId);
      
      if (response.data && response.data.rating !== undefined && response.data.rating !== null) {
        setRating(response.data.rating);
      } else {
        setRating(0);
      }
    } catch (error) {
      // 404 means user hasn't rated yet, which is fine
      if (error.response?.status === 404) {
        setRating(0);
      } else {
        setRating(0);
      }
    }
  };

  const fetchAverageRating = async () => {
    try {
      const [avgResponse, allRatingsResponse] = await Promise.all([
        ratingAPI.getAverageRating(chapterId),
        ratingAPI.getChapterRatings(chapterId)
      ]);
      
      if (avgResponse.data) {
        setAverageRating(avgResponse.data.averageRating || 0);
      }
      
      if (allRatingsResponse.data) {
        setTotalRatings(allRatingsResponse.data.length || 0);
      }
    } catch (error) {
      // Silently handle error
    }
  };

  const handleRating = async (value) => {
    if (!authorSettings.allowRatings) {
      toast.error('Autor wyłączył możliwość oceniania');
      return;
    }

    if (!isAuthenticated()) {
      toast.error('Musisz być zalogowany');
      navigate('/login');
      return;
    }

    try {
      await ratingAPI.rateChapter(chapterId, value);
      setRating(value);
      toast.success('Ocena zapisana');
      // Refresh average rating after user rates
      fetchAverageRating();
    } catch (error) {
      const errorMessage = error.response?.data?.message || 'Nie udało się zapisać oceny';
      toast.error(errorMessage);
    }
  };

  const handleCommentSubmit = async (e) => {
    e.preventDefault();
    
    if (!authorSettings.allowComments) {
      toast.error('Autor wyłączył możliwość komentowania');
      return;
    }

    if (!isAuthenticated()) {
      toast.error('Musisz być zalogowany');
      navigate('/login');
      return;
    }

    if (!newComment.trim()) return;

    try {
      await commentAPI.createComment(chapterId, { content: newComment });
      setNewComment('');
      fetchComments();
      toast.success('Komentarz dodany');
    } catch (error) {
      toast.error('Nie udało się dodać komentarza');
    }
  };

  const handleEditComment = (comment) => {
    setEditingCommentId(comment.id);
    setEditingContent(comment.content);
  };

  const handleCancelEdit = () => {
    setEditingCommentId(null);
    setEditingContent('');
  };

  const handleUpdateComment = async (commentId) => {
    if (!editingContent.trim()) {
      toast.error('Komentarz nie może być pusty');
      return;
    }

    try {
      await commentAPI.updateComment(commentId, { content: editingContent });
      setEditingCommentId(null);
      setEditingContent('');
      fetchComments();
      toast.success('Komentarz zaktualizowany');
    } catch (error) {
      toast.error('Nie udało się zaktualizować komentarza');
    }
  };

  const handleDeleteComment = async (commentId) => {
    if (!window.confirm('Czy na pewno chcesz usunąć ten komentarz?')) {
      return;
    }

    try {
      await commentAPI.deleteComment(commentId);
      fetchComments();
      toast.success('Komentarz usunięty');
    } catch (error) {
      toast.error('Nie udało się usunąć komentarza');
    }
  };

  const currentIndex = chapters.findIndex(ch => ch.id === parseInt(chapterId));
  const prevChapter = currentIndex > 0 ? chapters[currentIndex - 1] : null;
  const nextChapter = currentIndex < chapters.length - 1 ? chapters[currentIndex + 1] : null;

  // Check if user can edit this chapter
  const isAuthor = user?.id === chapter?.authorId;
  const canEdit = isAuthor || isAdmin();

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600 dark:border-primary-400"></div>
      </div>
    );
  }

  if (!chapter) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="text-center">
          <h2 className="text-2xl font-bold text-secondary-900 dark:text-secondary-100 mb-4">Rozdział nie został znaleziony</h2>
          <Link to={`/story/${storyId}`} className="btn-primary">
            Powrót do historii
          </Link>
        </div>
      </div>
    );
  }

  return (
    <div className="py-8">
      <div className="container-custom max-w-4xl">
        {/* Header */}
        <div className="mb-6">
          <Link to={`/story/${storyId}`} className="text-primary-600 dark:text-primary-400 hover:text-primary-700 dark:hover:text-primary-300 mb-2 inline-block">
            ← Powrót do historii
          </Link>
          <div className="flex items-start justify-between gap-4">
            <div className="flex-1">
              <h1 className="text-3xl font-bold text-secondary-900 dark:text-secondary-100 mb-2">{chapter?.title}</h1>
              <div className="text-secondary-600 dark:text-secondary-400">
                Rozdział {currentIndex + 1} z {chapters.length}
              </div>
            </div>
            {canEdit && (
              <Link
                to={`/story/${storyId}/chapter/${chapterId}/edit`}
                className="btn-secondary flex items-center gap-2"
              >
                <Edit2 className="h-4 w-4" />
                Edytuj
              </Link>
            )}
          </div>
        </div>

        {/* Content */}
        <div className="card mb-6">
          <div className="p-8">
            <div 
              className="prose prose-lg dark:prose-invert max-w-none"
              dangerouslySetInnerHTML={{ __html: chapter?.content || '' }}
            />
          </div>
        </div>

        {/* Navigation */}
        <div className="flex justify-between mb-8">
          {prevChapter ? (
            <Link 
              to={`/story/${storyId}/chapter/${prevChapter.id}`}
              className="btn-secondary flex items-center gap-2"
            >
              <ChevronLeft className="h-5 w-5" />
              Poprzedni rozdział
            </Link>
          ) : <div />}
          {nextChapter && (
            <Link 
              to={`/story/${storyId}/chapter/${nextChapter.id}`}
              className="btn-primary flex items-center gap-2"
            >
              Następny rozdział
              <ChevronRight className="h-5 w-5" />
            </Link>
          )}
        </div>

        {/* Rating */}
        <div className="card mb-6">
          <div className="p-6">
            <div className="flex items-center justify-between mb-4">
              <h2 className="text-xl font-bold text-secondary-900 dark:text-secondary-100">Oceń ten rozdział</h2>
              {totalRatings > 0 && (
                <div 
                  className={`flex items-center gap-2 ${
                    (user?.userId === chapter?.authorId || isAdmin()) 
                      ? 'cursor-pointer hover:text-primary-600 dark:hover:text-primary-400 transition-colors' 
                      : ''
                  }`}
                  onClick={(user?.userId === chapter?.authorId || isAdmin()) ? () => setRatingModalOpen(true) : undefined}
                  role={(user?.userId === chapter?.authorId || isAdmin()) ? 'button' : undefined}
                  tabIndex={(user?.userId === chapter?.authorId || isAdmin()) ? 0 : undefined}
                >
                  <Star className="h-5 w-5 text-yellow-500 fill-yellow-500" />
                  <span className="text-lg font-semibold text-secondary-900 dark:text-secondary-100">
                    {averageRating.toFixed(1)}
                  </span>
                  <span className="text-sm text-secondary-600 dark:text-secondary-400">
                    ({totalRatings} {totalRatings === 1 ? 'ocena' : 'ocen'})
                  </span>
                  {(user?.userId === chapter?.authorId || isAdmin()) && (
                    <span className="text-xs text-secondary-500 dark:text-secondary-400">kliknij aby zobaczyć</span>
                  )}
                </div>
              )}
            </div>
            {authorSettings.allowRatings ? (
              <>
                <div className="flex gap-2">
                  {[1, 2, 3, 4, 5].map((value) => {
                    const isFilled = value <= rating;
                    return (
                      <button
                        key={value}
                        onClick={() => handleRating(value)}
                        className="p-2 hover:scale-110 transition-transform"
                        title={`Oceń na ${value}`}
                      >
                        <Star 
                          className={`h-8 w-8 ${isFilled ? 'text-yellow-500 fill-yellow-500' : 'text-secondary-300 dark:text-secondary-600'}`}
                        />
                      </button>
                    );
                  })}
                </div>
                {rating > 0 && (
                  <p className="text-sm text-secondary-600 dark:text-secondary-400 mt-2">
                    Twoja ocena: {rating}/5
                  </p>
                )}
                {!isAuthenticated() && (
                  <p className="text-sm text-secondary-600 dark:text-secondary-400 mt-2">
                    Zaloguj się, aby ocenić ten rozdział
                  </p>
                )}
              </>
            ) : (
              <div className="px-3 py-2 bg-secondary-100 dark:bg-secondary-800 text-secondary-600 dark:text-secondary-400 rounded-lg text-sm flex items-center gap-2">
                <StarOff className="h-5 w-5" />
                Autor wyłączył możliwość oceniania
              </div>
            )}
          </div>
        </div>

        {/* Comments */}
        <div className="card">
          <div className="p-6">
            <h2 className="text-xl font-bold mb-4 flex items-center gap-2 text-secondary-900 dark:text-secondary-100">
              <MessageSquare className="h-6 w-6" />
              Komentarze ({comments.length})
            </h2>

            {/* Add Comment */}
            {isAuthenticated() && (
              authorSettings.allowComments ? (
                <form onSubmit={handleCommentSubmit} className="mb-6">
                  <textarea
                    className="input-field min-h-24"
                    placeholder="Dodaj komentarz..."
                    value={newComment}
                    onChange={(e) => setNewComment(e.target.value)}
                  />
                  <button type="submit" className="btn-primary mt-2">
                    Dodaj komentarz
                  </button>
                </form>
              ) : (
                <div className="px-3 py-2 bg-secondary-100 dark:bg-secondary-800 text-secondary-600 dark:text-secondary-400 rounded-lg text-sm mb-6 flex items-center gap-2">
                  <MessageCircleOff className="h-5 w-5" />
                  Autor wyłączył możliwość komentowania
                </div>
              )
            )}

            {/* Comments List */}
            <div className="space-y-4">
              {comments.map((comment) => (
                <div key={comment.id} className="border-b border-secondary-200 dark:border-secondary-600 pb-4 last:border-0">
                  <div className="flex items-center justify-between mb-2">
                    <div className="flex items-center gap-2">
                      <span className="font-semibold text-secondary-900 dark:text-secondary-100">
                        {comment.displayName || comment.username || 'Anonim'}
                      </span>
                      <span className="text-sm text-secondary-500 dark:text-secondary-400">
                        {new Date(comment.createdAt).toLocaleDateString('pl-PL', {
                          year: 'numeric',
                          month: 'long',
                          day: 'numeric',
                          hour: '2-digit',
                          minute: '2-digit'
                        })}
                      </span>
                    </div>
                    {user && (user.userId === comment.userId || isAdmin()) && (
                      <div className="flex gap-2">
                        {editingCommentId !== comment.id && (
                          <>
                            <button
                              onClick={() => handleEditComment(comment)}
                              className="text-primary-600 dark:text-primary-400 hover:text-primary-700 dark:hover:text-primary-300 p-1"
                              title="Edytuj"
                            >
                              <Edit2 className="h-4 w-4" />
                            </button>
                            <button
                              onClick={() => handleDeleteComment(comment.id)}
                              className="text-red-600 dark:text-red-400 hover:text-red-700 dark:hover:text-red-300 p-1"
                              title="Usuń"
                            >
                              <Trash2 className="h-4 w-4" />
                            </button>
                          </>
                        )}
                      </div>
                    )}
                  </div>
                  
                  {editingCommentId === comment.id ? (
                    <div className="mt-2">
                      <textarea
                        className="input-field min-h-20 w-full"
                        value={editingContent}
                        onChange={(e) => setEditingContent(e.target.value)}
                      />
                      <div className="flex gap-2 mt-2">
                        <button
                          onClick={() => handleUpdateComment(comment.id)}
                          className="btn-primary flex items-center gap-1 text-sm"
                        >
                          <Check className="h-4 w-4" />
                          Zapisz
                        </button>
                        <button
                          onClick={handleCancelEdit}
                          className="btn-secondary flex items-center gap-1 text-sm"
                        >
                          <X className="h-4 w-4" />
                          Anuluj
                        </button>
                      </div>
                    </div>
                  ) : (
                    <p className="text-secondary-700 dark:text-secondary-300 whitespace-pre-wrap">{comment.content}</p>
                  )}
                </div>
              ))}
              {comments.length === 0 && (
                <p className="text-secondary-600 dark:text-secondary-400 text-center py-4">Brak komentarzy</p>
              )}
            </div>
          </div>
        </div>
      </div>

      {/* Rating List Modal */}
      <RatingListModal
        isOpen={ratingModalOpen}
        onClose={() => setRatingModalOpen(false)}
        chapterId={parseInt(chapterId)}
        type="chapter"
      />
    </div>
  );
};

export default ChapterReaderPage;
