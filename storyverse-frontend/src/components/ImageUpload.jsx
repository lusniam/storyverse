import React, { useState, useRef, useEffect } from 'react';
import { Upload, X, Image as ImageIcon, RotateCw, ZoomIn, ZoomOut, Check } from 'lucide-react';
import { fileAPI } from '../services/api';
import toast from '../utils/customToast.jsx';
import { getImageUrl } from '../utils/imageUtils';

const ImageUpload = ({ 
  currentImage, 
  onImageChange, 
  type = 'general', 
  label = 'Zdjęcie',
  className = '',
  aspectRatio = 'aspect-square', // aspect-square, aspect-video, aspect-[3/4], etc.
  maxSizeMB = 10 
}) => {
  const [uploading, setUploading] = useState(false);
  const [preview, setPreview] = useState(currentImage || null);
  const [editMode, setEditMode] = useState(false);
  const [selectedFile, setSelectedFile] = useState(null);
  const [rotation, setRotation] = useState(0);
  const [zoom, setZoom] = useState(1);
  const fileInputRef = useRef(null);
  const canvasRef = useRef(null);
  const imageRef = useRef(null);

  // Render canvas preview when rotation or zoom changes
  useEffect(() => {
    if (!editMode || !imageRef.current || !canvasRef.current) return;

    const canvas = canvasRef.current;
    const ctx = canvas.getContext('2d');
    const img = imageRef.current;

    // Determine canvas size based on rotation
    const isRotated = rotation === 90 || rotation === 270;
    const canvasWidth = isRotated ? img.height : img.width;
    const canvasHeight = isRotated ? img.width : img.height;

    canvas.width = canvasWidth * zoom;
    canvas.height = canvasHeight * zoom;

    // Clear canvas
    ctx.clearRect(0, 0, canvas.width, canvas.height);

    // Save context state
    ctx.save();

    // Move to center
    ctx.translate(canvas.width / 2, canvas.height / 2);

    // Apply rotation
    ctx.rotate((rotation * Math.PI) / 180);

    // Apply zoom and draw image
    ctx.drawImage(
      img,
      (-img.width / 2) * zoom,
      (-img.height / 2) * zoom,
      img.width * zoom,
      img.height * zoom
    );

    // Restore context
    ctx.restore();
  }, [editMode, rotation, zoom]);

  const handleFileSelect = (e) => {
    const file = e.target.files?.[0];
    if (!file) return;

    // Validate file type
    if (!file.type.startsWith('image/')) {
      toast.error('Proszę wybrać plik obrazu');
      return;
    }

    // Validate file size
    if (file.size > maxSizeMB * 1024 * 1024) {
      toast.error(`Rozmiar pliku nie może przekraczać ${maxSizeMB}MB`);
      return;
    }

    // Create preview URL and enter edit mode
    const reader = new FileReader();
    reader.onload = (e) => {
      const img = new Image();
      img.onload = () => {
        imageRef.current = img;
        setSelectedFile(file);
        setEditMode(true);
        setRotation(0);
        setZoom(1);
      };
      img.src = e.target.result;
    };
    reader.readAsDataURL(file);
  };

  const rotateImage = () => {
    setRotation((prev) => (prev + 90) % 360);
  };

  const handleZoomIn = () => {
    setZoom((prev) => Math.min(prev + 0.1, 3));
  };

  const handleZoomOut = () => {
    setZoom((prev) => Math.max(prev - 0.1, 0.5));
  };

  const applyTransformations = async () => {
    if (!imageRef.current || !canvasRef.current) return;

    const canvas = canvasRef.current;
    const ctx = canvas.getContext('2d');
    const img = imageRef.current;

    // Determine canvas size based on rotation
    const isRotated = rotation === 90 || rotation === 270;
    const canvasWidth = isRotated ? img.height : img.width;
    const canvasHeight = isRotated ? img.width : img.height;

    canvas.width = canvasWidth * zoom;
    canvas.height = canvasHeight * zoom;

    // Clear canvas
    ctx.clearRect(0, 0, canvas.width, canvas.height);

    // Save context state
    ctx.save();

    // Move to center
    ctx.translate(canvas.width / 2, canvas.height / 2);

    // Apply rotation
    ctx.rotate((rotation * Math.PI) / 180);

    // Apply zoom and draw image
    ctx.drawImage(
      img,
      (-img.width / 2) * zoom,
      (-img.height / 2) * zoom,
      img.width * zoom,
      img.height * zoom
    );

    // Restore context
    ctx.restore();

    // Convert canvas to blob and upload
    canvas.toBlob(async (blob) => {
      if (!blob) {
        toast.error('Nie udało się przetworzyć zdjęcia');
        return;
      }

      setUploading(true);
      try {
        // Create a new File object from the blob
        const processedFile = new File([blob], selectedFile.name, {
          type: selectedFile.type,
        });

        const response = await fileAPI.uploadFile(processedFile, type);
        const fileUrl = response.data.fileUrl;

        setPreview(fileUrl);
        onImageChange(fileUrl);
        setEditMode(false);
        setSelectedFile(null);
        toast.success('Zdjęcie zostało przesłane');
      } catch (error) {
        console.error('Error uploading file:', error);
        toast.error('Nie udało się przesłać zdjęcia');
      } finally {
        setUploading(false);
      }
    }, selectedFile.type);
  };

  const cancelEdit = () => {
    setEditMode(false);
    setSelectedFile(null);
    setRotation(0);
    setZoom(1);
    if (fileInputRef.current) {
      fileInputRef.current.value = '';
    }
  };

  const handleRemove = () => {
    setPreview(null);
    onImageChange(null);
    if (fileInputRef.current) {
      fileInputRef.current.value = '';
    }
  };

  return (
    <div className={className}>
      <label className="block text-sm font-medium text-secondary-700 dark:text-secondary-300 mb-2">
        {label}
      </label>
      
      {/* Edit Modal */}
      {editMode && (
        <div className="fixed inset-0 bg-black bg-opacity-75 flex items-center justify-center z-50 p-4">
          <div className="bg-white dark:bg-secondary-800 rounded-lg shadow-xl max-w-4xl w-full max-h-[90vh] flex flex-col">
            {/* Header */}
            <div className="flex items-center justify-between p-4 border-b border-secondary-200 dark:border-secondary-700">
              <h3 className="text-lg font-semibold text-secondary-900 dark:text-secondary-100">
                Edytuj zdjęcie
              </h3>
              <button
                onClick={cancelEdit}
                className="text-secondary-500 dark:text-secondary-400 hover:text-secondary-700 dark:hover:text-secondary-200"
              >
                <X className="h-6 w-6" />
              </button>
            </div>

            {/* Canvas Preview */}
            <div className="flex-1 overflow-auto p-6 bg-secondary-100 dark:bg-secondary-900">
              <div className="flex items-center justify-center min-h-full">
                <canvas
                  ref={canvasRef}
                  className="max-w-full max-h-full border border-secondary-300 dark:border-secondary-600 rounded"
                />
              </div>
            </div>

            {/* Controls */}
            <div className="p-4 border-t border-secondary-200 dark:border-secondary-700 bg-white dark:bg-secondary-800">
              <div className="flex flex-wrap items-center justify-center gap-3 mb-4">
                <button
                  type="button"
                  onClick={rotateImage}
                  className="btn-secondary flex items-center gap-2"
                  title="Obróć o 90°"
                >
                  <RotateCw className="h-5 w-5" />
                  Obróć
                </button>
                
                <button
                  type="button"
                  onClick={handleZoomOut}
                  className="btn-secondary flex items-center gap-2"
                  title="Oddal"
                >
                  <ZoomOut className="h-5 w-5" />
                  Oddal
                </button>
                
                <span className="text-sm text-secondary-600 dark:text-secondary-400 font-medium">
                  {Math.round(zoom * 100)}%
                </span>
                
                <button
                  type="button"
                  onClick={handleZoomIn}
                  className="btn-secondary flex items-center gap-2"
                  title="Przybliż"
                >
                  <ZoomIn className="h-5 w-5" />
                  Przybliż
                </button>
              </div>

              <div className="flex gap-3 justify-center">
                <button
                  type="button"
                  onClick={cancelEdit}
                  className="btn-secondary"
                >
                  Anuluj
                </button>
                <button
                  type="button"
                  onClick={applyTransformations}
                  disabled={uploading}
                  className="btn-primary flex items-center gap-2"
                >
                  <Check className="h-5 w-5" />
                  {uploading ? 'Przesyłanie...' : 'Zapisz i prześlij'}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Preview / Upload Area */}
      <div className={`relative w-full ${aspectRatio} max-w-md mx-auto bg-secondary-100 dark:bg-secondary-800 rounded-lg overflow-hidden border-2 border-dashed border-secondary-300 dark:border-secondary-600 hover:border-primary-500 dark:hover:border-primary-400 transition-colors`}>
        {preview ? (
          <>
            <img 
              src={getImageUrl(preview)} 
              alt="Preview" 
              className="w-full h-full object-cover"
            />
            <button
              type="button"
              onClick={handleRemove}
              className="absolute top-2 right-2 p-2 bg-red-500 text-white rounded-full hover:bg-red-600 transition-colors shadow-lg"
              title="Usuń zdjęcie"
            >
              <X className="h-4 w-4" />
            </button>
          </>
        ) : (
          <div className="absolute inset-0 flex flex-col items-center justify-center p-6 text-center">
            <ImageIcon className="h-12 w-12 text-secondary-400 dark:text-secondary-500 mb-3" />
            <p className="text-sm text-secondary-600 dark:text-secondary-300 mb-2">
              Kliknij aby wybrać zdjęcie
            </p>
            <p className="text-xs text-secondary-500 dark:text-secondary-400">
              PNG, JPG, GIF do {maxSizeMB}MB
            </p>
          </div>
        )}
        
        <input
          ref={fileInputRef}
          type="file"
          accept="image/*"
          onChange={handleFileSelect}
          disabled={uploading || editMode}
          className="absolute inset-0 w-full h-full opacity-0 cursor-pointer disabled:cursor-not-allowed"
        />
        
        {uploading && (
          <div className="absolute inset-0 bg-black bg-opacity-50 flex items-center justify-center">
            <div className="text-white flex flex-col items-center">
              <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-white mb-2"></div>
              <p className="text-sm">Przesyłanie...</p>
            </div>
          </div>
        )}
      </div>
      
      <p className="text-xs text-secondary-500 dark:text-secondary-400 mt-2 text-center">
        Zalecany rozmiar: {aspectRatio === 'aspect-square' ? '400x400px' : aspectRatio === 'aspect-video' ? '1200x675px' : '800x600px'}
      </p>
    </div>
  );
};

export default ImageUpload;
