'use client';

import { useState, useEffect } from 'react';
import { toast } from 'sonner';
import ReactCountryFlag from 'react-country-flag';

const LanguageToggle = () => {
  const [currentLang, setCurrentLang] = useState('pt');
  const [mounted, setMounted] = useState(false);

  useEffect(() => {
    setMounted(true);
    // Pegar idioma do localStorage ou usar português como padrão
    const savedLang = localStorage.getItem('marketmate-language') || 'pt';
    setCurrentLang(savedLang);
  }, []);

  const toggleLanguage = () => {
    const newLang = currentLang === 'pt' ? 'en' : 'pt';
    const languageName = newLang === 'pt' ? 'Português' : 'English';
    
    setCurrentLang(newLang);
    localStorage.setItem('marketmate-language', newLang);
    
    toast.success(`Idioma alterado para ${languageName}! 🌍`);
    
    // Recarregar a página para aplicar as mudanças
    setTimeout(() => {
      window.location.reload();
    }, 1000);
  };

  if (!mounted) {
    return (
      <div className="w-12 h-12 bg-gray-200 dark:bg-gray-700 rounded-lg animate-pulse" />
    );
  }

  const languages = {
    pt: { cca2: 'BR', label: 'Português (BR)' },
    en: { cca2: 'US', label: 'English (US)' },
  } as const;

  const current = languages[currentLang as keyof typeof languages];
  const next = languages[currentLang === 'pt' ? 'en' : 'pt'];

  return (
    <div className="relative group">
      <button
        onClick={toggleLanguage}
        className="p-2.5 rounded-lg bg-gray-100 hover:bg-gray-200 dark:bg-gray-800 dark:hover:bg-gray-700 transition-all duration-200 hover:scale-105 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-offset-2 dark:focus:ring-offset-gray-900"
        aria-label={`Mudar idioma para ${next.name}`}
        title={`Mudar para ${next.name}`}
      >
        <span className="inline-flex items-center gap-2">
          <ReactCountryFlag svg countryCode={current.cca2} style={{ width: '1.25rem', height: '1.25rem' }} />
          <span className="hidden sm:inline text-sm text-gray-700 dark:text-gray-300">
            {currentLang.toUpperCase()}
          </span>
        </span>
      </button>
      
      {/* Tooltip aprimorado */}
      <div className="absolute top-full left-1/2 transform -translate-x-1/2 mt-2 px-3 py-2 bg-gray-900 dark:bg-gray-700 text-white text-sm rounded-lg shadow-lg opacity-0 group-hover:opacity-100 transition-opacity pointer-events-none whitespace-nowrap z-50">
        <div className="flex items-center space-x-2">
          <ReactCountryFlag svg countryCode={next.cca2} style={{ width: '1rem', height: '1rem' }} />
          <span>{next.label}</span>
        </div>
        {/* Seta do tooltip */}
        <div className="absolute -top-1 left-1/2 transform -translate-x-1/2 w-2 h-2 bg-gray-900 dark:bg-gray-700 rotate-45"></div>
      </div>
    </div>
  );
};

export default LanguageToggle;
