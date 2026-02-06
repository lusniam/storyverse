/**
 * Get the full URL for an image path
 * @param {string} imagePath - Can be a full URL or a relative path like /api/files/...
 * @returns {string} Full URL with domain
 */
export const getImageUrl = (imagePath) => {
  if (!imagePath) return null;
  
  // If it's already a full URL (starts with http:// or https://), return as is
  if (imagePath.startsWith('http://') || imagePath.startsWith('https://')) {
    return imagePath;
  }
  
  // If it's a relative path, prepend the base URL
  const baseUrl = 'http://localhost:8080';//'https://story-backend.wwservices.org';
  return `${baseUrl}${imagePath}`;
};

/**
 * Extract the relative path from a full URL or return the path as is
 * @param {string} imageUrl - Can be a full URL or a relative path
 * @returns {string} Relative path like /api/files/...
 */
export const getRelativePath = (imageUrl) => {
  if (!imageUrl) return null;
  
  // If it's already a relative path (starts with /), return as is
  if (imageUrl.startsWith('/')) {
    return imageUrl;
  }
  
  // If it's a full URL, extract the path
  try {
    const url = new URL(imageUrl);
    return url.pathname;
  } catch (e) {
    // If URL parsing fails, assume it's already a path
    return imageUrl;
  }
};
