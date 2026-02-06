import CryptoJS from 'crypto-js';

const ENCRYPTION_KEY = 'StoryVerse2025SecurePasswordKey!@';

/**
 * Validates password against strong requirements
 * @param {string} password - The password to validate
 * @returns {object} - { valid: boolean, errors: string[] }
 */
export const validatePassword = (password) => {
  const errors = [];

  if (!password) {
    errors.push('Hasło jest wymagane');
    return { valid: false, errors };
  }

  if (password.length < 12) {
    errors.push('Hasło musi mieć co najmniej 12 znaków');
  }

  if (!/[A-Z]/.test(password)) {
    errors.push('Hasło musi zawierać co najmniej jedną wielką literę');
  }

  if (!/[a-z]/.test(password)) {
    errors.push('Hasło musi zawierać co najmniej jedną małą literę');
  }

  if (!/[0-9]/.test(password)) {
    errors.push('Hasło musi zawierać co najmniej jedną cyfrę');
  }

  if (!/[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(password)) {
    errors.push('Hasło musi zawierać co najmniej jeden znak specjalny');
  }

  return {
    valid: errors.length === 0,
    errors
  };
};

/**
 * Gets password strength indicator
 * @param {string} password - The password to check
 * @returns {object} - { strength: string, percentage: number, color: string }
 */
export const getPasswordStrength = (password) => {
  if (!password) {
    return { strength: 'Brak', percentage: 0, color: 'bg-secondary-300' };
  }

  let score = 0;
  
  // Length
  if (password.length >= 12) score += 25;
  else if (password.length >= 8) score += 15;
  else score += 5;

  // Uppercase
  if (/[A-Z]/.test(password)) score += 15;
  
  // Lowercase
  if (/[a-z]/.test(password)) score += 15;
  
  // Numbers
  if (/[0-9]/.test(password)) score += 15;
  
  // Special characters
  if (/[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(password)) score += 20;
  
  // Variety bonus
  const hasUpper = /[A-Z]/.test(password);
  const hasLower = /[a-z]/.test(password);
  const hasNumber = /[0-9]/.test(password);
  const hasSpecial = /[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(password);
  const variety = [hasUpper, hasLower, hasNumber, hasSpecial].filter(Boolean).length;
  
  if (variety === 4) score += 10;

  let strength, color;
  
  if (score < 40) {
    strength = 'Słabe';
    color = 'bg-red-500';
  } else if (score < 60) {
    strength = 'Średnie';
    color = 'bg-yellow-500';
  } else if (score < 80) {
    strength = 'Dobre';
    color = 'bg-blue-500';
  } else {
    strength = 'Bardzo silne';
    color = 'bg-green-500';
  }

  return { strength, percentage: score, color };
};

/**
 * Encrypts password for transmission
 * @param {string} password - The password to encrypt
 * @returns {string} - Encrypted password
 */
export const encryptPassword = (password) => {
  try {
    return CryptoJS.AES.encrypt(password, ENCRYPTION_KEY).toString();
  } catch (error) {
    console.error('Error encrypting password:', error);
    throw new Error('Encryption failed');
  }
};

/**
 * Gets password requirements as array for display
 * @returns {array} - Array of requirement strings
 */
export const getPasswordRequirements = () => {
  return [
    'Co najmniej 12 znaków',
    'Co najmniej jedna wielka litera (A-Z)',
    'Co najmniej jedna mała litera (a-z)',
    'Co najmniej jedna cyfra (0-9)',
    'Co najmniej jeden znak specjalny (!@#$%^&* etc.)'
  ];
};
