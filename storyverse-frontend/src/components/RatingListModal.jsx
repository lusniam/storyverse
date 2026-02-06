import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { Star, ChevronLeft, ChevronRight } from 'lucide-react';
import { ratingAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import OptimizedImage from './OptimizedImage';

const RatingListModal = ({ isOpen, onClose, storyId, chapterId, type = 'story' }) => {
  const [ratings, setRatings] = useState([]);
  const [loading, setLoading] = useState(false);
  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [averageRating, setAverageRating] = useState(0);
  const { isAdmin } = useAuth();

  const pageSize = 10;

  useEffect(() => {
    if (isOpen && (storyId || chapterId)) {
      fetchRatings();
    }
  }, [isOpen, storyId, chapterId, currentPage, type]);

  const fetchRatings = async () => {
    setLoading(true);
    try {
      const response = type === 'story'
        ? await ratingAPI.getStoryRatings(storyId, currentPage, pageSize)
        : await ratingAPI.getChapterRatings(chapterId, currentPage, pageSize);
      
      setRatings(response.data.content || []);
      setTotalPages(response.data.totalPages || 0);
      setTotalElements(response.data.totalElements || 0);
      setAverageRating(response.data.averageRating || 0);
    } catch (error) {
      console.error('Error fetching ratings:', error);
    } finally {
      setLoading(false);
    }
  };

  const handlePreviousPage = () => {
    if (currentPage > 0) {
      setCurrentPage(currentPage - 1);
    }
  };

  const handleNextPage = () => {
    if (currentPage < totalPages - 1) {
      setCurrentPage(currentPage + 1);
    }
  };

  const renderStars = (rating) => {
    return (
      <div className="flex gap-1">
        {[1, 2, 3, 4, 5].map((star) => (
          <Star
            key={star}
            className={`h-4 w-4 ${
              star <= rating
                ? 'fill-yellow-400 text-yellow-400'
                : 'text-secondary-300 dark:text-secondary-600'
            }`}
          />
        ))}
      </div>
    );
  };

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
      <div className="bg-white dark:bg-secondary-800 rounded-lg shadow-xl max-w-2xl w-full max-h-[80vh] flex flex-col">
        {/* Header */}
        <div className="flex items-center justify-between p-4 border-b border-secondary-200 dark:border-secondary-700">
          <div>
            <h2 className="text-xl font-bold text-secondary-900 dark:text-secondary-100">
              Oceny {type === 'story' ? 'historii' : 'rozdziału'}
            </h2>
            <div className="flex items-center gap-3 mt-2">
              <div className="flex items-center gap-2">
                <Star className="h-5 w-5 fill-yellow-400 text-yellow-400" />
                <span className="text-lg font-semibold text-secondary-900 dark:text-secondary-100">
                  {averageRating.toFixed(1)}
                </span>
              </div>
              <span className="text-sm text-secondary-500 dark:text-secondary-400">
                ({totalElements} {totalElements === 1 ? 'ocena' : totalElements < 5 ? 'oceny' : 'ocen'})
              </span>
            </div>
          </div>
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
          ) : ratings.length === 0 ? (
            <div className="text-center py-8 text-secondary-500 dark:text-secondary-400">
              Brak ocen
            </div>
          ) : (
            <div className="space-y-3">
              {ratings.map((rating) => (
                <div
                  key={rating.id}
                  className="flex items-start gap-3 p-4 rounded-lg bg-secondary-50 dark:bg-secondary-700/50 border border-secondary-100 dark:border-secondary-600"
                >
                  {/* Avatar */}
                  <Link to={`/profile/${rating.username}`} onClick={onClose}>
                    <OptimizedImage
                      src={rating.userAvatar}
                      alt={rating.username}
                      className="w-10 h-10 rounded-full object-cover flex-shrink-0"
                      placeholder={
                        <div className="w-10 h-10 rounded-full bg-primary-600 flex items-center justify-center">
                          <span className="text-white font-medium">
                            {rating.username?.charAt(0).toUpperCase()}
                          </span>
                        </div>
                      }
                    />
                  </Link>

                  {/* Rating Info */}
                  <div className="flex-1 min-w-0">
                    <div className="flex items-center justify-between gap-2 mb-1">
                      <Link
                        to={`/profile/${rating.username}`}
                        onClick={onClose}
                        className="font-semibold text-secondary-900 dark:text-secondary-100 hover:text-primary-600 dark:hover:text-primary-400 truncate"
                      >
                        {rating.displayName || rating.username}
                      </Link>
                      <span className="text-xs text-secondary-500 dark:text-secondary-400 whitespace-nowrap">
                        {new Date(rating.createdAt).toLocaleDateString('pl-PL', {
                          year: 'numeric',
                          month: 'short',
                          day: 'numeric'
                        })}
                      </span>
                    </div>
                    
                    {rating.displayName && (
                      <p className="text-xs text-secondary-500 dark:text-secondary-400 mb-2">
                        @{rating.username}
                      </p>
                    )}
                    
                    <div className="flex items-center gap-2">
                      {renderStars(rating.rating)}
                      <span className="text-sm font-medium text-secondary-700 dark:text-secondary-300">
                        {rating.rating}/5
                      </span>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Pagination */}
        {totalPages > 1 && (
          <div className="flex items-center justify-between p-4 border-t border-secondary-200 dark:border-secondary-700">
            <button
              onClick={handlePreviousPage}
              disabled={currentPage === 0}
              className="flex items-center gap-2 px-4 py-2 rounded-lg font-medium transition-colors disabled:opacity-50 disabled:cursor-not-allowed bg-secondary-100 dark:bg-secondary-700 text-secondary-700 dark:text-secondary-200 hover:bg-secondary-200 dark:hover:bg-secondary-600 disabled:hover:bg-secondary-100 dark:disabled:hover:bg-secondary-700"
            >
              <ChevronLeft className="h-4 w-4" />
              Poprzednia
            </button>
            
            <span className="text-sm text-secondary-600 dark:text-secondary-400">
              Strona {currentPage + 1} z {totalPages}
            </span>
            
            <button
              onClick={handleNextPage}
              disabled={currentPage >= totalPages - 1}
              className="flex items-center gap-2 px-4 py-2 rounded-lg font-medium transition-colors disabled:opacity-50 disabled:cursor-not-allowed bg-secondary-100 dark:bg-secondary-700 text-secondary-700 dark:text-secondary-200 hover:bg-secondary-200 dark:hover:bg-secondary-600 disabled:hover:bg-secondary-100 dark:disabled:hover:bg-secondary-700"
            >
              Następna
              <ChevronRight className="h-4 w-4" />
            </button>
          </div>
        )}
      </div>
    </div>
  );
};

export default RatingListModal;
