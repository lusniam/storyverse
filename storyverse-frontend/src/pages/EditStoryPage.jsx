import React, { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { storyAPI, chapterAPI } from '../services/api';
import toast from '../utils/customToast.jsx';
import { Plus, Edit, Trash2, BookOpen } from 'lucide-react';
import ImageUpload from '../components/ImageUpload';
import TagInput from '../components/TagInput';

const EditStoryPage = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [formData, setFormData] = useState({
    title: '',
    description: '',
    category: '',
    coverImage: '',
    visibility: 'public_',
    tags: [],
  });
  const [chapters, setChapters] = useState([]);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    fetchStory();
    fetchChapters();
  }, [id]);

  const fetchStory = async () => {
    try {
      const response = await storyAPI.getStory(id);
      const story = response.data;
      setFormData({
        title: story.title || '',
        description: story.description || '',
        category: story.categories?.[0] || '',
        coverImage: story.coverImage || '',
        visibility: story.visibility || 'public_',
        tags: Array.from(story.tags || []),
      });
    } catch (error) {
      console.error('Error fetching story:', error);
      toast.error('Nie udało się załadować historii');
      navigate('/');
    } finally {
      setLoading(false);
    }
  };

  const fetchChapters = async () => {
    try {
      const response = await chapterAPI.getChaptersByStory(id);
      setChapters(response.data || []);
    } catch (error) {
      console.error('Error fetching chapters:', error);
    }
  };

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!formData.title.trim() || !formData.description.trim() || !formData.category.trim()) {
      toast.error('Wypełnij wszystkie wymagane pola');
      return;
    }

    if (formData.description.length < 10) {
      toast.error('Opis musi mieć co najmniej 10 znaków');
      return;
    }

    setSubmitting(true);
    try {
      const requestData = {
        title: formData.title,
        description: formData.description,
        category: formData.category,
        coverImageUrl: formData.coverImage || null,
        visibility: formData.visibility,
        tags: formData.tags,
      };
      await storyAPI.updateStory(id, requestData);
      toast.success('Historia została zaktualizowana');
      navigate(`/story/${id}`);
    } catch (error) {
      console.error('Error updating story:', error);
      toast.error('Nie udało się zaktualizować historii');
    } finally {
      setSubmitting(false);
    }
  };

  const handleDeleteChapter = async (chapterId) => {
    if (!window.confirm('Czy na pewno chcesz usunąć ten rozdział?')) {
      return;
    }

    try {
      console.log('Deleting chapter:', chapterId);
      const response = await chapterAPI.deleteChapter(chapterId);
      console.log('Delete response:', response);
      toast.success('Rozdział został usunięty');
      fetchChapters();
    } catch (error) {
      console.error('Error deleting chapter:', error);
      console.error('Error response:', error.response?.data);
      const errorMessage = error.response?.data?.message || 'Nie udało się usunąć rozdziału';
      toast.error(errorMessage);
    }
  };

  const handleDelete = async () => {
    if (!window.confirm('Czy na pewno chcesz usunąć tę historię? Ta operacja jest nieodwracalna.')) {
      return;
    }

    try {
      await storyAPI.deleteStory(id);
      toast.success('Historia została usunięta');
      navigate('/');
    } catch (error) {
      console.error('Error deleting story:', error);
      toast.error('Nie udało się usunąć historii');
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
      <div className="container-custom">
        <h1 className="text-4xl font-bold text-secondary-900 dark:text-secondary-100 mb-6">Edytuj historię</h1>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Left Column: Edit Form */}
          <div className="lg:col-span-2">
            <form onSubmit={handleSubmit} className="card">
              <div className="p-6 space-y-6">
                <div>
              <label htmlFor="title" className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                Tytuł <span className="text-red-500 dark:text-red-400">*</span>
              </label>
              <input
                type="text"
                id="title"
                name="title"
                required
                className="input-field"
                placeholder="Wprowadź tytuł historii"
                value={formData.title}
                onChange={handleChange}
              />
            </div>

            <div>
              <label htmlFor="description" className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                Opis <span className="text-red-500 dark:text-red-400">*</span>
              </label>
              <textarea
                id="description"
                name="description"
                required
                rows="6"
                className="input-field"
                placeholder="Opisz swoją historię... (min. 10 znaków)"
                value={formData.description}
                onChange={handleChange}
              />
              <p className="text-sm text-secondary-500 dark:text-secondary-400 mt-1">
                {formData.description.length} / 2000 znaków
              </p>
            </div>

            <div>
              <label htmlFor="category" className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                Kategoria <span className="text-red-500 dark:text-red-400">*</span>
              </label>
              <select
                id="category"
                name="category"
                required
                className="input-field"
                value={formData.category}
                onChange={handleChange}
              >
                <option value="">Wybierz kategorię...</option>
                <option value="Fantasy">Fantasy</option>
                <option value="Science Fiction">Science Fiction</option>
                <option value="Romans">Romans</option>
                <option value="Thriller">Thriller</option>
                <option value="Horror">Horror</option>
                <option value="Przygodowa">Przygodowa</option>
                <option value="Historyczna">Historyczna</option>
                <option value="Młodzieżowa">Młodzieżowa</option>
                <option value="Kryminał">Kryminał</option>
                <option value="Dramat">Dramat</option>
                <option value="Komedia">Komedia</option>
                <option value="Paranormal">Paranormal</option>
                <option value="Dystopia">Dystopia</option>
                <option value="Fanfiction">Fanfiction</option>
                <option value="Poezja">Poezja</option>
                <option value="Inne">Inne</option>
              </select>
            </div>

            <div>
              <label htmlFor="visibility" className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                Widoczność historii
              </label>
              <select
                id="visibility"
                name="visibility"
                value={formData.visibility}
                onChange={handleChange}
                className="input-field"
              >
                <option value="public_">Publiczna</option>
                <option value="private_">Prywatna</option>
              </select>
              <p className="text-sm text-secondary-500 dark:text-secondary-400 mt-1">
                {formData.visibility === 'private_' 
                  ? 'Historia jest ukryta przed innymi użytkownikami - tylko Ty możesz ją zobaczyć'
                  : 'Historia jest widoczna dla wszystkich użytkowników'}
              </p>
            </div>

            <div>
              <label className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                Tagi
              </label>
              <TagInput
                tags={formData.tags}
                onChange={(newTags) => setFormData({ ...formData, tags: newTags })}
                placeholder="Dodaj tag (np. fantasy, magia, przygoda)"
              />
              <p className="text-sm text-secondary-500 dark:text-secondary-400 mt-1">
                Dodaj tagi aby ułatwić czytelnikom znalezienie Twojej historii
              </p>
            </div>

            <ImageUpload
              currentImage={formData.coverImage}
              onImageChange={(url) => setFormData({ ...formData, coverImage: url })}
              type="covers"
              label="Okładka historii"
              aspectRatio="aspect-[3/4]"
              className="mb-6"
            />

            <div className="flex justify-between pt-4">
              <div className="flex gap-3">
                <button
                  type="submit"
                  disabled={submitting}
                  className="btn-primary disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  {submitting ? 'Zapisywanie...' : 'Zapisz zmiany'}
                </button>
                <button
                  type="button"
                  onClick={() => navigate(`/story/${id}`)}
                  className="btn-secondary"
                >
                  Anuluj
                </button>
              </div>
              <button
                type="button"
                onClick={handleDelete}
                className="btn-danger"
              >
                Usuń historię
              </button>
            </div>
          </div>
        </form>
          </div>

          {/* Right Column: Chapters Management */}
          <div className="lg:col-span-1">
            <div className="card sticky top-4">
              <div className="p-6">
                <div className="flex flex-col gap-4 mb-6">
                  <h2 className="text-2xl font-bold text-secondary-900 dark:text-secondary-100">Rozdziały</h2>
                  <Link
                    to={`/story/${id}/chapter/new/edit`}
                    className="btn-primary flex items-center justify-center gap-2"
                  >
                    <Plus className="h-5 w-5" />
                    Dodaj rozdział
                  </Link>
                </div>

                {chapters.length === 0 ? (
                  <div className="text-center py-8 text-secondary-600 dark:text-secondary-400">
                    <BookOpen className="h-12 w-12 mx-auto mb-3 text-secondary-300 dark:text-secondary-600" />
                    <p className="text-sm">Brak rozdziałów. Dodaj pierwszy rozdział aby rozpocząć pisanie.</p>
                  </div>
                ) : (
                  <div className="space-y-3 max-h-[600px] overflow-y-auto pr-2">
                    {chapters.map((chapter, index) => (
                      <div
                        key={chapter.id}
                        className="p-3 bg-secondary-50 dark:bg-secondary-800 rounded-lg hover:bg-secondary-100 dark:hover:bg-secondary-700 transition-colors"
                      >
                        <div className="mb-2">
                          <div className="flex items-start gap-2 mb-1">
                            <h3 className="font-semibold text-secondary-900 dark:text-secondary-100 text-sm flex-1 line-clamp-2">
                              {index + 1}. {chapter.title}
                            </h3>
                            {chapter.visibility === 'draft' && (
                              <span className="px-1.5 py-0.5 bg-yellow-100 dark:bg-yellow-900 text-yellow-800 dark:text-yellow-300 text-xs font-medium rounded">
                                Prywatny
                              </span>
                            )}
                          </div>
                          <p className="text-xs text-secondary-600 dark:text-secondary-400">
                            {new Date(chapter.createdAt).toLocaleDateString('pl-PL')}
                          </p>
                        </div>
                        <div className="flex gap-2">
                          <Link
                            to={`/story/${id}/chapter/${chapter.id}/edit`}
                            className="btn-secondary flex-1 flex items-center justify-center gap-1 text-sm py-1.5"
                          >
                            <Edit className="h-3.5 w-3.5" />
                            Edytuj
                          </Link>
                          <button
                            onClick={() => handleDeleteChapter(chapter.id)}
                            className="btn-danger flex items-center justify-center gap-1 text-sm py-1.5 px-3"
                          >
                            <Trash2 className="h-3.5 w-3.5" />
                          </button>
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default EditStoryPage;
