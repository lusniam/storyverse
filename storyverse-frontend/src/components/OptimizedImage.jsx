import React, { useState, useEffect, useRef } from 'react';
import { getImageUrl } from '../utils/imageUtils';

/**
 * Optimized image component with lazy loading and caching
 * @param {string} src - Image source (can be relative or full URL)
 * @param {string} alt - Alt text
 * @param {string} className - CSS classes
 * @param {React.ReactNode} placeholder - Placeholder component while loading
 * @param {function} onLoad - Callback when image loads
 * @param {function} onError - Callback on error
 */
const OptimizedImage = ({ 
  src, 
  alt, 
  className = '', 
  placeholder = null,
  onLoad,
  onError,
  ...props 
}) => {
  const [isLoaded, setIsLoaded] = useState(false);
  const [isInView, setIsInView] = useState(false);
  const [hasError, setHasError] = useState(false);
  const imgRef = useRef(null);
  const observerRef = useRef(null);

  // Intersection Observer for lazy loading
  useEffect(() => {
    if (!imgRef.current) return;

    observerRef.current = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            setIsInView(true);
            observerRef.current?.disconnect();
          }
        });
      },
      {
        rootMargin: '50px', // Start loading 50px before image enters viewport
      }
    );

    observerRef.current.observe(imgRef.current);

    return () => {
      observerRef.current?.disconnect();
    };
  }, []);

  const handleLoad = (e) => {
    setIsLoaded(true);
    if (onLoad) onLoad(e);
  };

  const handleError = (e) => {
    setHasError(true);
    if (onError) onError(e);
  };

  // If no src provided, just show placeholder
  if (!src) {
    return placeholder ? (
      <div ref={imgRef} className={`relative ${className}`}>
        <div className="absolute inset-0 flex items-center justify-center bg-secondary-100 dark:bg-secondary-800">
          {placeholder}
        </div>
      </div>
    ) : null;
  }

  const imageUrl = getImageUrl(src);

  return (
    <div ref={imgRef} className={`relative ${className}`}>
      {!isLoaded && !hasError && placeholder && (
        <div className="absolute inset-0 flex items-center justify-center bg-secondary-100 dark:bg-secondary-800">
          {placeholder}
        </div>
      )}
      
      {isInView && !hasError && (
        <img
          src={imageUrl}
          alt={alt}
          className={`${className} transition-opacity duration-300 ${isLoaded ? 'opacity-100' : 'opacity-0'}`}
          onLoad={handleLoad}
          onError={handleError}
          loading="lazy"
          decoding="async"
          {...props}
        />
      )}

      {hasError && placeholder && (
        <div className="absolute inset-0 flex items-center justify-center bg-secondary-100 dark:bg-secondary-800">
          {placeholder}
        </div>
      )}
    </div>
  );
};

export default OptimizedImage;
