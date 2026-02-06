import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { chapterAPI, storyAPI } from '../services/api';
import toast from '../utils/customToast.jsx';
import { useEditor, EditorContent } from '@tiptap/react';
import StarterKit from '@tiptap/starter-kit';
import Placeholder from '@tiptap/extension-placeholder';
import { 
  Bold, Italic, List, ListOrdered, Heading1, Heading2, 
  Undo, Redo, Quote 
} from 'lucide-react';

const ChapterEditorPage = () => {
  const { storyId, chapterId } = useParams();
  const navigate = useNavigate();
  const [title, setTitle] = useState('');
  const [visibility, setVisibility] = useState('published');
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [story, setStory] = useState(null);
  const [contentLength, setContentLength] = useState(0);
  const [initialContent, setInitialContent] = useState(null);

  const editor = useEditor({
    extensions: [
      StarterKit,
      Placeholder.configure({
        placeholder: 'Zacznij pisać swój rozdział...',
      }),
    ],
    content: '<p></p>',
    editorProps: {
      attributes: {
        class: 'prose prose-sm sm:prose lg:prose-lg xl:prose-xl dark:prose-invert focus:outline-none min-h-[400px] max-w-none p-4',
      },
    },
    onUpdate: ({ editor }) => {
      setContentLength(editor.getHTML().length);
    },
  });

  // Load initial data
  useEffect(() => {
    fetchStory();
    if (chapterId && chapterId !== 'new') {
      fetchChapter();
    } else {
      setLoading(false);
    }
  }, [storyId, chapterId]);

  // Set content to editor when both editor and content are ready
  useEffect(() => {
    if (editor && initialContent) {
      editor.commands.setContent(initialContent);
      setContentLength(initialContent.length);
    }
  }, [editor, initialContent]);

  const fetchStory = async () => {
    try {
      const response = await storyAPI.getStory(storyId);
      setStory(response.data);
    } catch (error) {
      console.error('Error fetching story:', error);
      toast.error('Nie udało się załadować historii');
    }
  };

  const fetchChapter = async () => {
    try {
      const response = await chapterAPI.getChapter(chapterId);
      const chapter = response.data;
      setTitle(chapter.title || '');
      setVisibility(chapter.visibility || 'published');
      if (chapter.content) {
        setInitialContent(chapter.content);
      }
    } catch (error) {
      console.error('Error fetching chapter:', error);
      toast.error('Nie udało się załadować rozdziału');
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!title.trim()) {
      toast.error('Tytuł rozdziału jest wymagany');
      return;
    }

    if (!editor || editor.isEmpty) {
      toast.error('Treść rozdziału nie może być pusta');
      return;
    }

    const content = editor.getHTML();
    
    // Validate minimum content length (backend requires at least 100 characters)
    if (content.length < 100) {
      toast.error('Treść rozdziału musi mieć co najmniej 100 znaków (obecnie: ' + content.length + ')');
      return;
    }

    setSubmitting(true);
    try {
      const chapterData = { 
        title, 
        content,
        visibility 
      };

      if (chapterId && chapterId !== 'new') {
        await chapterAPI.updateChapter(chapterId, chapterData);
        toast.success('Rozdział został zaktualizowany');
      } else {
        await chapterAPI.createChapter(storyId, chapterData);
        toast.success('Rozdział został utworzony');
      }
      
      navigate(`/story/${storyId}/edit`);
    } catch (error) {
      console.error('Error saving chapter:', error);
      const errorMessage = error.response?.data?.message || error.response?.data?.content || 'Nie udało się zapisać rozdziału';
      toast.error(errorMessage);
    } finally {
      setSubmitting(false);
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
      <div className="container-custom max-w-4xl">
        <div className="mb-6">
          <h1 className="text-3xl font-bold text-secondary-900 dark:text-secondary-100">
            {chapterId && chapterId !== 'new' ? 'Edytuj rozdział' : 'Nowy rozdział'}
          </h1>
          {story && (
            <p className="text-secondary-600 dark:text-secondary-400 mt-2">
              Historia: <span className="font-semibold">{story.title}</span>
            </p>
          )}
        </div>

        <form onSubmit={handleSubmit} className="card">
          <div className="p-6 space-y-6">
            <div>
              <label htmlFor="title" className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                Tytuł rozdziału <span className="text-red-500 dark:text-red-400">*</span>
              </label>
              <input
                type="text"
                id="title"
                required
                className="input-field"
                placeholder="Wprowadź tytuł rozdziału"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
              />
            </div>

            <div>
              <label className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                Widoczność rozdziału
              </label>
              <select
                value={visibility}
                onChange={(e) => setVisibility(e.target.value)}
                className="input-field"
              >
                <option value="published">Publiczny</option>
                <option value="draft">Prywatny</option>
              </select>
              <p className="text-sm text-secondary-500 dark:text-secondary-400 mt-1">
                {visibility === 'draft' 
                  ? 'Rozdział jest ukryty przed czytelnikiami - użyj tego do rozdziałów w trakcie pisania'
                  : 'Rozdział jest widoczny dla wszystkich czytelników'}
              </p>
            </div>

            <div>
              <label className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
                Treść rozdziału <span className="text-red-500 dark:text-red-400">*</span>
              </label>
              
              {/* Editor Toolbar */}
              {editor && (
                <div className="border border-secondary-300 dark:border-secondary-600 rounded-t-lg bg-secondary-50 dark:bg-secondary-800 p-2 flex flex-wrap gap-1">
                  <button
                    type="button"
                    onClick={() => editor.chain().focus().toggleBold().run()}
                    className={`p-2 rounded hover:bg-secondary-200 dark:hover:bg-secondary-700 text-secondary-700 dark:text-secondary-200 ${
                      editor.isActive('bold') ? 'bg-secondary-300 dark:bg-secondary-600' : ''
                    }`}
                    title="Pogrubienie"
                  >
                    <Bold className="h-4 w-4" />
                  </button>
                  <button
                    type="button"
                    onClick={() => editor.chain().focus().toggleItalic().run()}
                    className={`p-2 rounded hover:bg-secondary-200 dark:hover:bg-secondary-700 text-secondary-700 dark:text-secondary-200 ${
                      editor.isActive('italic') ? 'bg-secondary-300 dark:bg-secondary-600' : ''
                    }`}
                    title="Kursywa"
                  >
                    <Italic className="h-4 w-4" />
                  </button>
                  <div className="w-px bg-secondary-300 dark:bg-secondary-600 mx-1"></div>
                  <button
                    type="button"
                    onClick={() => editor.chain().focus().toggleHeading({ level: 1 }).run()}
                    className={`p-2 rounded hover:bg-secondary-200 dark:hover:bg-secondary-700 text-secondary-700 dark:text-secondary-200 ${
                      editor.isActive('heading', { level: 1 }) ? 'bg-secondary-300 dark:bg-secondary-600' : ''
                    }`}
                    title="Nagłówek 1"
                  >
                    <Heading1 className="h-4 w-4" />
                  </button>
                  <button
                    type="button"
                    onClick={() => editor.chain().focus().toggleHeading({ level: 2 }).run()}
                    className={`p-2 rounded hover:bg-secondary-200 dark:hover:bg-secondary-700 text-secondary-700 dark:text-secondary-200 ${
                      editor.isActive('heading', { level: 2 }) ? 'bg-secondary-300 dark:bg-secondary-600' : ''
                    }`}
                    title="Nagłówek 2"
                  >
                    <Heading2 className="h-4 w-4" />
                  </button>
                  <div className="w-px bg-secondary-300 dark:bg-secondary-600 mx-1"></div>
                  <button
                    type="button"
                    onClick={() => editor.chain().focus().toggleBulletList().run()}
                    className={`p-2 rounded hover:bg-secondary-200 dark:hover:bg-secondary-700 text-secondary-700 dark:text-secondary-200 ${
                      editor.isActive('bulletList') ? 'bg-secondary-300 dark:bg-secondary-600' : ''
                    }`}
                    title="Lista punktowana"
                  >
                    <List className="h-4 w-4" />
                  </button>
                  <button
                    type="button"
                    onClick={() => editor.chain().focus().toggleOrderedList().run()}
                    className={`p-2 rounded hover:bg-secondary-200 dark:hover:bg-secondary-700 text-secondary-700 dark:text-secondary-200 ${
                      editor.isActive('orderedList') ? 'bg-secondary-300 dark:bg-secondary-600' : ''
                    }`}
                    title="Lista numerowana"
                  >
                    <ListOrdered className="h-4 w-4" />
                  </button>
                  <button
                    type="button"
                    onClick={() => editor.chain().focus().toggleBlockquote().run()}
                    className={`p-2 rounded hover:bg-secondary-200 dark:hover:bg-secondary-700 text-secondary-700 dark:text-secondary-200 ${
                      editor.isActive('blockquote') ? 'bg-secondary-300 dark:bg-secondary-600' : ''
                    }`}
                    title="Cytat"
                  >
                    <Quote className="h-4 w-4" />
                  </button>
                  <div className="w-px bg-secondary-300 dark:bg-secondary-600 mx-1"></div>
                  <button
                    type="button"
                    onClick={() => editor.chain().focus().undo().run()}
                    disabled={!editor.can().undo()}
                    className="p-2 rounded hover:bg-secondary-200 dark:hover:bg-secondary-700 text-secondary-700 dark:text-secondary-200 disabled:opacity-30"
                    title="Cofnij"
                  >
                    <Undo className="h-4 w-4" />
                  </button>
                  <button
                    type="button"
                    onClick={() => editor.chain().focus().redo().run()}
                    disabled={!editor.can().redo()}
                    className="p-2 rounded hover:bg-secondary-200 dark:hover:bg-secondary-700 text-secondary-700 dark:text-secondary-200 disabled:opacity-30"
                    title="Ponów"
                  >
                    <Redo className="h-4 w-4" />
                  </button>
                </div>
              )}

              {/* Editor Content */}
              <div className="border border-secondary-300 dark:border-secondary-600 border-t-0 rounded-b-lg bg-white dark:bg-secondary-900">
                <EditorContent editor={editor} />
              </div>
              
              {/* Character Counter */}
              <p className={`text-sm mt-2 ${contentLength < 100 ? 'text-red-600 dark:text-red-400' : 'text-green-600 dark:text-green-400'}`}>
                Długość treści: {contentLength} znaków (min. 100 wymagane)
              </p>
            </div>

            <div className="flex gap-3 pt-4">
              <button
                type="submit"
                disabled={submitting}
                className="btn-primary disabled:opacity-50 disabled:cursor-not-allowed"
              >
                {submitting ? 'Zapisywanie...' : 'Zapisz rozdział'}
              </button>
              <button
                type="button"
                onClick={() => navigate(`/story/${storyId}/edit`)}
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

export default ChapterEditorPage;
