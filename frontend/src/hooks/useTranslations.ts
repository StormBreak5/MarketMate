'use client';

import { useState, useEffect } from 'react';
import { getTranslations, type Language } from '@/lib/translations';

export const useTranslations = () => {
  const [currentLang, setCurrentLang] = useState<Language>('pt');
  const [mounted, setMounted] = useState(false);

  useEffect(() => {
    setMounted(true);
    // Pegar idioma do localStorage ou usar português como padrão
    const savedLang = (localStorage.getItem('marketmate-language') || 'pt') as Language;
    setCurrentLang(savedLang);
  }, []);

  const t = getTranslations(currentLang);
  
  return {
    t: { ...t, currentLang },
    currentLang,
    mounted
  };
};
