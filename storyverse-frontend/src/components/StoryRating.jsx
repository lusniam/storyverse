import React, { useState, useEffect } from 'react';
import { Star, StarOff } from 'lucide-react';
import { ratingAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import toast from '../utils/customToast.jsx';
import { useNavigate } from 'react-router-dom';

const StoryRating = ({ storyId, allowRatings = true, onAverageClick, showClickableAverage = false }) => {
  const { isAuthenticated, user } = useAuth();
  const navigate = useNavigate();
  const [userRating, setUserRating] = useState(0);
  const [averageRating, setAverageRating] = useState(0);
  const [totalRatings, setTotalRatings] = useState(0);
  const [hoveredStar, setHoveredStar] = useState(0);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchRatings();
  }, [storyId, user]);

  const fetchRatings = async () => {
    try {
      // Get average rating and total count
      const avgResponse = await ratingAPI.getStoryAverageRating(storyId);
      setAverageRating(avgResponse.data.averageRating || 0);

      const ratingsResponse = await ratingAPI.getStoryRatings(storyId, 0, 1);
      // Handle paginated response
      setTotalRatings(ratingsResponse.data.totalElements || 0);

      // Get user's rating if authenticated
      if (isAuthenticated() && user) {
        try {
          const myRatingResponse = await ratingAPI.getMyStoryRating(storyId);
          setUserRating(myRatingResponse.data.rating || 0);
        } catch (error) {
          // User hasn't rated yet
          setUserRating(0);
        }
      }
    } catch (error) {
      console.error('Error fetching ratings:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleRate = async (rating) => {
    if (!allowRatings) {
      toast.error('Autor wyłączył możliwość oceniania tej historii');
      return;
    }

    if (!isAuthenticated()) {
      toast.error('Musisz być zalogowany, aby ocenić historię');
      navigate('/login');
      return;
    }

    try {
      await ratingAPI.rateStory(storyId, rating);
      setUserRating(rating);
      toast.success('Ocena została zapisana');
      // Refresh ratings
      fetchRatings();
    } catch (error) {
      console.error('Error rating story:', error);
      const errorMessage = error.response?.data?.message || 'Nie udało się zapisać oceny';
      toast.error(errorMessage);
    }
  };

  if (loading) {
    return (
      <div className="flex items-center gap-2">
        <div className="animate-pulse flex gap-1">
          {[1, 2, 3, 4, 5].map((star) => (
            <Star key={star} className="h-6 w-6 text-secondary-300" />
          ))}
        </div>
      </div>
    );
  }

  const displayRating = hoveredStar || userRating;

  return (
    <div className="space-y-2">
      {/* Star Rating Input */}
      {allowRatings ? (
        <div className="flex items-center gap-2">
          <div className="flex gap-1">
            {[1, 2, 3, 4, 5].map((star) => (
              <button
                key={star}
                type="button"
                onClick={() => handleRate(star)}
                onMouseEnter={() => setHoveredStar(star)}
                onMouseLeave={() => setHoveredStar(0)}
                className="transition-transform hover:scale-110 focus:outline-none"
                disabled={!isAuthenticated()}
              >
                <Star
                  className={`h-6 w-6 ${
                    star <= displayRating
                      ? 'fill-yellow-500 text-yellow-500'
                      : 'text-secondary-300'
                  } ${!isAuthenticated() ? 'cursor-not-allowed opacity-50' : 'cursor-pointer'}`}
                />
              </button>
            ))}
          </div>
          {userRating > 0 && (
            <span className="text-sm text-secondary-600 dark:text-secondary-400">
              Twoja ocena: {userRating}/5
            </span>
          )}
        </div>
      ) : (
        <div className="px-3 py-2 bg-secondary-100 dark:bg-secondary-800 text-secondary-600 dark:text-secondary-400 rounded-lg text-sm flex items-center gap-2">
          <StarOff className="h-5 w-5" />
          Autor wyłączył możliwość oceniania
        </div>
      )}

      {/* Average Rating Display */}
      <div 
        className={`flex items-center gap-2 text-sm text-secondary-600 dark:text-secondary-400 ${
          showClickableAverage && totalRatings > 0 ? 'cursor-pointer hover:text-primary-600 dark:hover:text-primary-400 transition-colors' : ''
        }`}
        onClick={showClickableAverage && totalRatings > 0 ? onAverageClick : undefined}
        role={showClickableAverage && totalRatings > 0 ? 'button' : undefined}
        tabIndex={showClickableAverage && totalRatings > 0 ? 0 : undefined}
      >
        <Star className="h-4 w-4 fill-yellow-500 text-yellow-500" />
        <span className="font-medium">
          {averageRating > 0 ? averageRating.toFixed(1) : 'Brak ocen'}
        </span>
        {totalRatings > 0 && (
          <span>
            ({totalRatings} {totalRatings === 1 ? 'ocena' : totalRatings < 5 ? 'oceny' : 'ocen'})
          </span>
        )}
        {showClickableAverage && totalRatings > 0 && (
          <span className="text-xs">kliknij aby zobaczyć</span>
        )}
      </div>

      {allowRatings && !isAuthenticated() && (
        <p className="text-xs text-secondary-500 dark:text-secondary-400">
          Zaloguj się, aby ocenić tę historię
        </p>
      )}
    </div>
  );
};

export default StoryRating;
