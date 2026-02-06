import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { storyAPI } from '../services/api';
import toast from '../utils/customToast.jsx';
import ImageUpload from '../components/ImageUpload';
import TagInput from '../components/TagInput';

const CreateStoryPage = () => {
  const navigate = useNavigate();
  const [formData, setFormData] = useState({
    title: '',
    description: '',
    category: '',
    coverImage: '',
    visibility: 'public_',
    tags: [],
  });
  const [loading, setLoading] = useState(false);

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

    setLoading(true);
    try {
      // Mapuj coverImage -> coverImageUrl dla backendu
      const requestData = {
        title: formData.title,
        description: formData.description,
        category: formData.category,
        coverImageUrl: formData.coverImage || null,
        visibility: formData.visibility,
        tags: formData.tags,
      };
      
      const response = await storyAPI.createStory(requestData);
      toast.success('Historia została utworzona');
      navigate(`/story/${response.data.id}`);
    } catch (error) {
      console.error('Error creating story:', error);
      const message = error.response?.data?.message || 'Nie udało się utworzyć historii';
      toast.error(message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="py-8">
      <div className="container-custom max-w-3xl">
        <h1 className="text-4xl font-bold text-secondary-900 dark:text-secondary-100 mb-6">Utwórz nową historię</h1>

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
                  ? 'Historia będzie ukryta przed innymi użytkownikami - tylko Ty będziesz mógł ją zobaczyć'
                  : 'Historia będzie widoczna dla wszystkich użytkowników'}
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

            <div>
              <ImageUpload
                currentImage={formData.coverImage}
                onImageChange={(url) => setFormData({ ...formData, coverImage: url })}
                type="covers"
                label="Okładka historii"
                aspectRatio="aspect-[3/4]"
              />
            </div>

            <div className="flex gap-3 pt-4">
              <button
                type="submit"
                disabled={loading}
                className="btn-primary disabled:opacity-50 disabled:cursor-not-allowed"
              >
                {loading ? 'Tworzenie...' : 'Utwórz historię'}
              </button>
              <button
                type="button"
                onClick={() => navigate(-1)}
                className="btn-secondary"
              >
                Anuluj
              </button>
            </div>
          </div>
        </form>
      </div>
    </div>
  );
};

export default CreateStoryPage;
