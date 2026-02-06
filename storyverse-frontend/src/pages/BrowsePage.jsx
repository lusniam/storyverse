import React, { useState, useEffect } from 'react';
import { Link, useSearchParams, useNavigate } from 'react-router-dom';
import { Search, Star, BookOpen, Filter, X, SlidersHorizontal, Eye } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { storyAPI } from '../services/api';
import toast from '../utils/customToast.jsx';
import OptimizedImage from '../components/OptimizedImage';

const CATEGORIES = [
  'Fantasy', 'Science Fiction', 'Romans', 'Thriller', 'Horror',
  'Przygodowa', 'Historyczna', 'Młodzieżowa', 'Kryminał', 'Dramat',
  'Komedia', 'Paranormal', 'Dystopia', 'Fanfiction', 'Poezja', 'Inne'
];

const SORT_OPTIONS = [
  { value: 'newest', label: 'Najnowsze' },
  { value: 'updated', label: 'Ostatnio zaktualizowane' },
  { value: 'best_rated', label: 'Najlepiej ocenione' },
  { value: 'popular', label: 'Najpopularniejsze' },
  { value: 'oldest', label: 'Najstarsze' },
  { value: 'title_asc', label: 'Tytuł (A-Z)' },
  { value: 'title_desc', label: 'Tytuł (Z-A)' },
];

const PAGE_SIZE_OPTIONS = [12, 24, 36, 48];

const BrowsePage = () => {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const { isAuthenticated } = useAuth();
  const [stories, setStories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [pageSize, setPageSize] = useState(12);
  const [sortBy, setSortBy] = useState('newest');
  const [selectedCategory, setSelectedCategory] = useState('');
  const [authorFilter, setAuthorFilter] = useState('');
  const [tagFilter, setTagFilter] = useState('');
  const [showFilters, setShowFilters] = useState(false);
  
  // Debounced versions of text filters
  const [debouncedAuthorFilter, setDebouncedAuthorFilter] = useState('');
  const [debouncedTagFilter, setDebouncedTagFilter] = useState('');

  // Initialize filters from URL params
  useEffect(() => {
    const categoryParam = searchParams.get('category');
    const tagParam = searchParams.get('tag');
    const authorParam = searchParams.get('author');
    
    if (categoryParam) {
      setSelectedCategory(categoryParam);
      setShowFilters(true);
    }
    if (tagParam) {
      setTagFilter(tagParam);
      setDebouncedTagFilter(tagParam);
      setShowFilters(true);
    }
    if (authorParam) {
      setAuthorFilter(authorParam);
      setDebouncedAuthorFilter(authorParam);
      setShowFilters(true);
    }
  }, [searchParams]);

  // Debounce author filter
  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedAuthorFilter(authorFilter);
    }, 500);

    return () => clearTimeout(timer);
  }, [authorFilter]);

  // Debounce tag filter
  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedTagFilter(tagFilter);
    }, 500);

    return () => clearTimeout(timer);
  }, [tagFilter]);

  useEffect(() => {
    fetchStories();
  }, [page, pageSize, sortBy, selectedCategory, debouncedAuthorFilter, debouncedTagFilter]);

  const handleStoryClick = (storyId) => {
    if (!isAuthenticated()) {
      toast.error('Musisz być zalogowany, aby zobaczyć tę historię');
      navigate('/login', { state: { from: `/story/${storyId}` } });
      return;
    }
    navigate(`/story/${storyId}`);
  };

  const fetchStories = async () => {
    setLoading(true);
    try {
      const params = {
        page,
        size: pageSize,
        sortBy,
      };

      if (searchTerm.trim()) {
        params.keyword = searchTerm;
      }
      if (selectedCategory) {
        params.category = selectedCategory;
      }
      if (debouncedAuthorFilter.trim()) {
        params.author = debouncedAuthorFilter;
      }
      if (debouncedTagFilter.trim()) {
        params.tag = debouncedTagFilter;
      }

      const response = await storyAPI.searchStories(params);
      setStories(response.data.content || []);
      setTotalPages(response.data.totalPages || 0);
    } catch (error) {
      console.error('Error fetching stories:', error);
      toast.error('Nie udało się załadować historii');
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = (e) => {
    e.preventDefault();
    setPage(0);
    fetchStories();
  };

  const handleClearFilters = () => {
    setSearchTerm('');
    setSelectedCategory('');
    setAuthorFilter('');
    setTagFilter('');
    setDebouncedAuthorFilter('');
    setDebouncedTagFilter('');
    setSortBy('newest');
    setPage(0);
  };

  const hasActiveFilters = searchTerm || selectedCategory || debouncedAuthorFilter || debouncedTagFilter || sortBy !== 'newest';

  return (
    <div className="py-8">
      <div className="container-custom">
        {/* Header */}
        <div className="mb-8">
          <h1 className="text-4xl font-bold text-secondary-900 dark:text-secondary-100 mb-4">Przeglądaj historie</h1>
          <p className="text-secondary-600 dark:text-secondary-400">Odkryj niesamowite opowieści napisane przez naszą społeczność</p>
        </div>

        {/* Search Bar */}
        <form onSubmit={handleSearch} className="mb-6">
          <div className="relative max-w-2xl">
            <input
              type="text"
              placeholder="Szukaj po tytule, opisie..."
              className="input-field pl-12"
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
            />
            <Search className="absolute left-4 top-1/2 transform -translate-y-1/2 h-5 w-5 text-secondary-400" />
            <button type="submit" className="absolute right-2 top-1/2 transform -translate-y-1/2 btn-primary">
              Szukaj
            </button>
          </div>
        </form>

        {/* Filters & Sort Bar */}
        <div className="mb-6 flex flex-wrap gap-4 items-center justify-between">
          <div className="flex flex-wrap gap-3 items-center">
            <button
              onClick={() => setShowFilters(!showFilters)}
              className="btn-secondary flex items-center gap-2"
            >
              <SlidersHorizontal className="h-4 w-4" />
              Filtry
              {hasActiveFilters && (
                <span className="bg-primary-600 text-white text-xs rounded-full px-2 py-0.5">
                  !
                </span>
              )}
            </button>

            {hasActiveFilters && (
              <button
                onClick={handleClearFilters}
                className="text-sm text-secondary-600 dark:text-secondary-400 hover:text-secondary-900 dark:hover:text-secondary-200 flex items-center gap-1"
              >
                <X className="h-4 w-4" />
                Wyczyść filtry
              </button>
            )}
          </div>

          <div className="flex gap-3 items-center">
            <label className="text-sm text-secondary-700 dark:text-secondary-300">Sortuj:</label>
            <select
              value={sortBy}
              onChange={(e) => { setSortBy(e.target.value); setPage(0); }}
              className="input-field py-2 text-sm"
            >
              {SORT_OPTIONS.map(option => (
                <option key={option.value} value={option.value}>
                  {option.label}
                </option>
              ))}
            </select>

            <label className="text-sm text-secondary-700 dark:text-secondary-300 whitespace-nowrap">Na stronie:</label>
            <select
              value={pageSize}
              onChange={(e) => { setPageSize(Number(e.target.value)); setPage(0); }}
              className="input-field py-2 text-sm"
            >
              {PAGE_SIZE_OPTIONS.map(size => (
                <option key={size} value={size}>
                  {size}
                </option>
              ))}
            </select>
          </div>
        </div>

        {/* Advanced Filters Panel */}
        {showFilters && (
          <div className="card p-6 mb-6">
            <h3 className="text-lg font-semibold text-secondary-900 dark:text-secondary-100 mb-4 flex items-center gap-2">
              <Filter className="h-5 w-5" />
              Zaawansowane filtry
            </h3>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div>
                <label className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                  Kategoria
                </label>
                <select
                  value={selectedCategory}
                  onChange={(e) => { setSelectedCategory(e.target.value); setPage(0); }}
                  className="input-field"
                >
                  <option value="">Wszystkie kategorie</option>
                  {CATEGORIES.map(category => (
                    <option key={category} value={category}>
                      {category}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                  Autor
                </label>
                <input
                  type="text"
                  placeholder="Nazwa użytkownika autora"
                  value={authorFilter}
                  onChange={(e) => { setAuthorFilter(e.target.value); setPage(0); }}
                  className="input-field"
                />
                <p className="text-xs text-secondary-500 dark:text-secondary-500 mt-1">
                  Wyszukiwanie automatyczne po zaprzestaniu pisania
                </p>
              </div>

              <div>
                <label className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                  Tag
                </label>
                <input
                  type="text"
                  placeholder="Nazwa tagu"
                  value={tagFilter}
                  onChange={(e) => { setTagFilter(e.target.value); setPage(0); }}
                  className="input-field"
                />
                <p className="text-xs text-secondary-500 dark:text-secondary-500 mt-1">
                  Wyszukiwanie automatyczne po zaprzestaniu pisania
                </p>
              </div>
            </div>
          </div>
        )}

        {/* Active Filters Display */}
        {hasActiveFilters && (
          <div className="mb-6 flex flex-wrap gap-2">
            <span className="text-sm text-secondary-600 dark:text-secondary-400">Aktywne filtry:</span>
            {searchTerm && (
              <span className="inline-flex items-center gap-1 px-3 py-1 bg-primary-100 dark:bg-primary-900 text-primary-800 dark:text-primary-300 rounded-full text-sm">
                Szukaj: "{searchTerm}"
                <button onClick={() => { setSearchTerm(''); setPage(0); }} className="hover:text-primary-900 dark:hover:text-primary-200">
                  <X className="h-3 w-3" />
                </button>
              </span>
            )}
            {selectedCategory && (
              <span className="inline-flex items-center gap-1 px-3 py-1 bg-primary-100 dark:bg-primary-900 text-primary-800 dark:text-primary-300 rounded-full text-sm">
                Kategoria: {selectedCategory}
                <button onClick={() => { setSelectedCategory(''); setPage(0); }} className="hover:text-primary-900 dark:hover:text-primary-200">
                  <X className="h-3 w-3" />
                </button>
              </span>
            )}
            {debouncedAuthorFilter && (
              <span className="inline-flex items-center gap-1 px-3 py-1 bg-primary-100 dark:bg-primary-900 text-primary-800 dark:text-primary-300 rounded-full text-sm">
                Autor: {debouncedAuthorFilter}
                <button onClick={() => { setAuthorFilter(''); setDebouncedAuthorFilter(''); setPage(0); }} className="hover:text-primary-900 dark:hover:text-primary-200">
                  <X className="h-3 w-3" />
                </button>
              </span>
            )}
            {debouncedTagFilter && (
              <span className="inline-flex items-center gap-1 px-3 py-1 bg-primary-100 dark:bg-primary-900 text-primary-800 dark:text-primary-300 rounded-full text-sm">
                Tag: {debouncedTagFilter}
                <button onClick={() => { setTagFilter(''); setDebouncedTagFilter(''); setPage(0); }} className="hover:text-primary-900 dark:hover:text-primary-200">
                  <X className="h-3 w-3" />
                </button>
              </span>
            )}
          </div>
        )}

        {/* Stories Grid */}
        {loading ? (
          <div className="flex justify-center py-12">
            <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600 dark:border-primary-400"></div>
          </div>
        ) : stories.length === 0 ? (
          <div className="text-center py-12">
            <p className="text-secondary-600 dark:text-secondary-400 text-lg">Nie znaleziono historii</p>
          </div>
        ) : (
          <>
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
              {stories.map((story) => (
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
                      <div className="w-full aspect-[3/4] bg-gradient-to-br from-primary-400 to-primary-600 rounded-t-lg flex items-center justify-center">
                        <BookOpen className="h-16 w-16 text-white opacity-50" />
                      </div>
                    }
                  />
                  <div className="p-6">
                    <h3 className="text-lg font-semibold mb-2 text-secondary-900 dark:text-secondary-100 line-clamp-2">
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
                          <span className="inline-block px-2 py-0.5 bg-secondary-100 dark:bg-secondary-800 text-secondary-600 dark:text-secondary-400 rounded text-xs">
                            +{story.tags.length - 3}
                          </span>
                        )}
                      </div>
                    )}
                    
                    <p className="text-secondary-700 dark:text-secondary-300 text-sm mb-4 line-clamp-2">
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

            {/* Pagination */}
            {totalPages > 1 && (
              <div className="mt-8">
                <div className="flex justify-center gap-2">
                  <button
                    onClick={() => setPage(Math.max(0, page - 1))}
                    disabled={page === 0}
                    className="btn-secondary disabled:opacity-50 disabled:cursor-not-allowed"
                  >
                    Poprzednia
                  </button>
                  <span className="px-4 py-2 text-secondary-700 dark:text-secondary-300 flex items-center">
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
                <div className="text-center mt-3 text-sm text-secondary-600">
                  Pokazano {stories.length} historii na stronie
                </div>
              </div>
            )}
          </>
        )}
      </div>
    </div>
  );
};

export default BrowsePage;
