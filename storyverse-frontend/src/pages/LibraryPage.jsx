import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { BookOpen, Trash2, Search } from 'lucide-react';
import { libraryAPI } from '../services/api';
import toast from '../utils/customToast.jsx';
import OptimizedImage from '../components/OptimizedImage';

const LibraryPage = () => {
  const navigate = useNavigate();
  const [library, setLibrary] = useState([]);
  const [loading, setLoading] = useState(true);
  const [filter, setFilter] = useState('ALL');
  const [searchQuery, setSearchQuery] = useState('');
  const [sortBy, setSortBy] = useState('date_added'); // date_added, title_asc, title_desc, author_asc, author_desc

  useEffect(() => {
    fetchLibrary();
  }, []);

  const fetchLibrary = async () => {
    try {
      const response = await libraryAPI.getMyLibrary();
      setLibrary(response.data || []);
    } catch (error) {
      console.error('Error fetching library:', error);
      toast.error('Nie udało się załadować biblioteki');
    } finally {
      setLoading(false);
    }
  };

  const handleRemove = async (libraryItem) => {
    try {
      await libraryAPI.removeFromLibrary(libraryItem.story.id);
      setLibrary(library.filter(item => item.story.id !== libraryItem.story.id));
      toast.success('Usunięto z biblioteki');
      fetchLibrary(); // Refresh the library
    } catch (error) {
      console.error('Error removing from library:', error);
      toast.error('Nie udało się usunąć');
    }
  };

  const handleStatusChange = async (libraryItem, newStatus) => {
    try {
      await libraryAPI.updateLibraryItem(libraryItem.story.id, newStatus);
      fetchLibrary(); // Refresh the library
      toast.success('Status zaktualizowany');
    } catch (error) {
      console.error('Error updating status:', error);
      toast.error('Nie udało się zaktualizować');
    }
  };

  // Apply filters and search
  const filteredLibrary = library
    .filter(item => {
      // Status filter
      if (filter !== 'ALL' && item.status.toUpperCase() !== filter) {
        return false;
      }
      
      // Search filter
      if (searchQuery) {
        const query = searchQuery.toLowerCase();
        const titleMatch = item.story?.title?.toLowerCase().includes(query);
        const authorMatch = item.story?.authorName?.toLowerCase().includes(query);
        const descMatch = item.story?.description?.toLowerCase().includes(query);
        
        if (!titleMatch && !authorMatch && !descMatch) {
          return false;
        }
      }
      
      return true;
    })
    .sort((a, b) => {
      switch (sortBy) {
        case 'title_asc':
          return (a.story?.title || '').localeCompare(b.story?.title || '');
        case 'title_desc':
          return (b.story?.title || '').localeCompare(a.story?.title || '');
        case 'author_asc':
          return (a.story?.authorName || '').localeCompare(b.story?.authorName || '');
        case 'author_desc':
          return (b.story?.authorName || '').localeCompare(a.story?.authorName || '');
        case 'date_added':
        default:
          // Newer items first (assuming library items are ordered by creation date)
          return 0;
      }
    });

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600 dark:border-primary-400"></div>
      </div>
    );
  }

  return (
    <div className="py-8">
      <div className="container-custom">
        <h1 className="text-4xl font-bold text-secondary-900 dark:text-secondary-100 mb-6">Moja biblioteka</h1>

        {/* Search Bar */}
        <div className="card p-4 mb-6">
          <div className="relative">
            <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 h-5 w-5 text-secondary-400" />
            <input
              type="text"
              placeholder="Szukaj według tytułu, autora lub opisu..."
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              className="input-field pl-10 w-full"
            />
          </div>
        </div>

        {/* Status Filters */}
        <div className="flex flex-wrap gap-2 mb-4">
          <button
            onClick={() => setFilter('ALL')}
            className={`px-4 py-2 rounded-lg font-medium transition-colors ${
              filter === 'ALL' 
                ? 'bg-primary-600 dark:bg-primary-700 text-white' 
                : 'bg-white dark:bg-secondary-800 text-secondary-700 dark:text-secondary-300 border border-secondary-300 dark:border-secondary-600 hover:bg-secondary-50 dark:hover:bg-secondary-700'
            }`}
          >
            Wszystkie
          </button>
          <button
            onClick={() => setFilter('TO_READ')}
            className={`px-4 py-2 rounded-lg font-medium transition-colors ${
              filter === 'TO_READ' 
                ? 'bg-primary-600 dark:bg-primary-700 text-white' 
                : 'bg-white dark:bg-secondary-800 text-secondary-700 dark:text-secondary-300 border border-secondary-300 dark:border-secondary-600 hover:bg-secondary-50 dark:hover:bg-secondary-700'
            }`}
          >
            Do przeczytania
          </button>
          <button
            onClick={() => setFilter('READING')}
            className={`px-4 py-2 rounded-lg font-medium transition-colors ${
              filter === 'READING' 
                ? 'bg-primary-600 dark:bg-primary-700 text-white' 
                : 'bg-white dark:bg-secondary-800 text-secondary-700 dark:text-secondary-300 border border-secondary-300 dark:border-secondary-600 hover:bg-secondary-50 dark:hover:bg-secondary-700'
            }`}
          >
            Czytam
          </button>
          <button
            onClick={() => setFilter('READ')}
            className={`px-4 py-2 rounded-lg font-medium transition-colors ${
              filter === 'READ' 
                ? 'bg-primary-600 dark:bg-primary-700 text-white' 
                : 'bg-white dark:bg-secondary-800 text-secondary-700 dark:text-secondary-300 border border-secondary-300 dark:border-secondary-600 hover:bg-secondary-50 dark:hover:bg-secondary-700'
            }`}
          >
            Przeczytane
          </button>
        </div>

        {/* Sorting and Results Count */}
        <div className="flex items-center justify-between mb-6 flex-wrap gap-4">
          <div className="text-secondary-600 dark:text-secondary-400">
            Znaleziono: <span className="font-semibold text-secondary-900 dark:text-secondary-100">{filteredLibrary.length}</span> {filteredLibrary.length === 1 ? 'historia' : 'historii'}
          </div>
          <div className="flex items-center gap-2">
            <label className="text-sm text-secondary-700 dark:text-secondary-300">Sortuj:</label>
            <select
              value={sortBy}
              onChange={(e) => setSortBy(e.target.value)}
              className="input-field w-auto"
            >
              <option value="date_added">Data dodania</option>
              <option value="title_asc">Tytuł (A-Z)</option>
              <option value="title_desc">Tytuł (Z-A)</option>
              <option value="author_asc">Autor (A-Z)</option>
              <option value="author_desc">Autor (Z-A)</option>
            </select>
          </div>
        </div>

        {/* Library Items */}
        {filteredLibrary.length === 0 ? (
          <div className="text-center py-12">
            <BookOpen className="h-16 w-16 text-secondary-300 dark:text-secondary-600 mx-auto mb-4" />
            <p className="text-secondary-600 dark:text-secondary-400 text-lg">
              {library.length === 0 
                ? 'Twoja biblioteka jest pusta' 
                : 'Nie znaleziono historii pasujących do filtrów'}
            </p>
            {library.length === 0 && (
              <Link to="/browse" className="btn-primary mt-4 inline-block">
                Przeglądaj historie
              </Link>
            )}
            {library.length > 0 && (
              <button 
                onClick={() => {
                  setSearchQuery('');
                  setFilter('ALL');
                  setSortBy('date_added');
                }}
                className="btn-primary mt-4"
              >
                Wyczyść filtry
              </button>
            )}
          </div>
        ) : (
          <div className="space-y-4">
            {filteredLibrary.map((item, index) => (
              <div 
                key={`${item.story?.id}-${index}`} 
                onClick={() => navigate(`/story/${item.story?.id}`)}
                className="card block hover:shadow-lg transition-shadow cursor-pointer"
              >
                <div className="p-4 flex gap-4">
                  <div className="w-24 aspect-[3/4] flex-shrink-0">
                    {item.story?.coverImage ? (
                      <OptimizedImage
                        src={item.story.coverImage}
                        alt={item.story.title}
                        className="w-full h-full object-cover rounded"
                        placeholder={
                          <BookOpen className="h-8 w-8 text-white opacity-50" />
                        }
                      />
                    ) : (
                      <div className="w-full h-full bg-gradient-to-br from-primary-400 to-primary-600 rounded flex items-center justify-center">
                        <BookOpen className="h-8 w-8 text-white opacity-50" />
                      </div>
                    )}
                  </div>
                  <div className="flex-1">
                    <h3 className="text-xl font-semibold text-secondary-900 dark:text-secondary-100 hover:text-primary-600 dark:hover:text-primary-400 mb-2">
                      {item.story?.title}
                    </h3>
                    <p className="text-secondary-600 dark:text-secondary-400 text-sm mb-3">
                      by{' '}
                      <Link 
                        to={`/profile/${item.story?.authorName}`}
                        onClick={(e) => {
                          e.stopPropagation();
                        }}
                        className="hover:text-primary-600 dark:hover:text-primary-400 hover:underline"
                      >
                        {item.story?.authorDisplayName || item.story?.authorName || 'Unknown'}
                      </Link>
                    </p>
                    <p className="text-secondary-700 dark:text-secondary-300 mb-4 line-clamp-2">
                      {item.story?.description}
                    </p>
                    <div className="flex items-center gap-3" onClick={(e) => e.stopPropagation()}>
                      <select
                        value={item.status}
                        onChange={(e) => { e.stopPropagation(); handleStatusChange(item, e.target.value); }}
                        onClick={(e) => e.stopPropagation()}
                        className="input-field w-auto"
                      >
                        <option value="to_read">Do przeczytania</option>
                        <option value="reading">Czytam</option>
                        <option value="read">Przeczytane</option>
                      </select>
                      <button
                        onClick={(e) => { e.stopPropagation(); handleRemove(item); }}
                        className="btn-danger"
                      >
                        <Trash2 className="h-5 w-5" />
                      </button>
                    </div>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};

export default LibraryPage;
