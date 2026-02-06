import React from 'react';
import { Link } from 'react-router-dom';
import { BookOpen } from 'lucide-react';

const Footer = () => {
  return (
    <footer className="bg-secondary-900 dark:bg-black text-secondary-300 dark:text-secondary-400 mt-auto transition-colors">
      <div className="container-custom py-12">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
          {/* Brand */}
          <div className="space-y-4">
            <div className="flex items-center space-x-2">
              <BookOpen className="h-8 w-8 text-primary-400" />
              <span className="text-xl font-bold text-white dark:text-secondary-100">StoryVerse</span>
            </div>
            <p className="text-sm">
              Platforma dla twórców i miłośników opowieści. Pisz, czytaj i dziel się swoją kreatywnością.
            </p>
          </div>

          {/* Navigation */}
          <div>
            <h3 className="text-white dark:text-secondary-100 font-semibold mb-4">Nawigacja</h3>
            <ul className="space-y-2">
              <li>
                <Link to="/" className="hover:text-primary-400 transition-colors">
                  Strona główna
                </Link>
              </li>
              <li>
                <Link to="/browse" className="hover:text-primary-400 transition-colors">
                  Przeglądaj historie
                </Link>
              </li>
              <li>
                <Link to="/create" className="hover:text-primary-400 transition-colors">
                  Utwórz historię
                </Link>
              </li>
              <li>
                <Link to="/library" className="hover:text-primary-400 transition-colors">
                  Moja biblioteka
                </Link>
              </li>
            </ul>
          </div>

          {/* Account */}
          <div>
            <h3 className="text-white dark:text-secondary-100 font-semibold mb-4">Konto</h3>
            <ul className="space-y-2">
              <li>
                <Link to="/settings" className="hover:text-primary-400 transition-colors">
                  Ustawienia
                </Link>
              </li>
              <li>
                <Link to="/notifications" className="hover:text-primary-400 transition-colors">
                  Powiadomienia
                </Link>
              </li>
              <li>
                <Link to="/login" className="hover:text-primary-400 transition-colors">
                  Zaloguj się
                </Link>
              </li>
              <li>
                <Link to="/register" className="hover:text-primary-400 transition-colors">
                  Zarejestruj się
                </Link>
              </li>
            </ul>
          </div>
        </div>

        {/* Bottom Bar */}
        <div className="border-t border-secondary-800 dark:border-secondary-700 mt-8 pt-8 text-center">
          <p className="text-sm text-secondary-400 dark:text-secondary-500">
            © {new Date().getFullYear()} StoryVerse. Wszystkie prawa zastrzeżone.
          </p>
        </div>
      </div>
    </footer>
  );
};

export default Footer;
