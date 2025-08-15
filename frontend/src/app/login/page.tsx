'use client';

import { useState } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import Header from '@/components/Header';
import Footer from '@/components/Footer';
import { useAuth } from '@/contexts/AuthContext';
import { useTranslations } from '@/hooks/useTranslations';

const LoginPage = () => {
  const { t } = useTranslations();
  const { login, isLoading } = useAuth();
  const router = useRouter();
  const [form, setForm] = useState({ email: '', password: '' });

  const handleChange = (field: 'email' | 'password') => (e: React.ChangeEvent<HTMLInputElement>) => {
    setForm(prev => ({ ...prev, [field]: e.target.value }));
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!form.email || !form.password) {
      return;
    }

    const success = await login(form);
    if (success) {
      router.push('/minhas-listas');
    }
  };

  return (
    <div className="min-h-screen bg-white dark:bg-gray-900">
      <Header />
      <main className="max-w-md mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="text-center mb-6">
          <h1 className="text-2xl font-bold text-gray-900 dark:text-white mb-2">
            {t.currentLang === 'pt' ? 'Entrar' : 'Sign In'}
          </h1>
          <p className="text-gray-600 dark:text-gray-300">
            {t.currentLang === 'pt' 
              ? 'Acesse sua conta para salvar suas listas' 
              : 'Access your account to save your lists'}
          </p>
        </div>

        <form onSubmit={handleSubmit} className="bg-white dark:bg-gray-800 rounded-lg shadow-sm p-6 space-y-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">
              Email
            </label>
            <input
              type="email"
              value={form.email}
              onChange={handleChange('email')}
              className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 bg-white dark:bg-gray-700 text-gray-900 dark:text-white rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
              placeholder="voce@email.com"
              required
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">
              {t.currentLang === 'pt' ? 'Senha' : 'Password'}
            </label>
            <input
              type="password"
              value={form.password}
              onChange={handleChange('password')}
              className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 bg-white dark:bg-gray-700 text-gray-900 dark:text-white rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
              placeholder={t.currentLang === 'pt' ? 'Sua senha' : 'Your password'}
              required
            />
          </div>
          <button
            type="submit"
            disabled={isLoading || !form.email || !form.password}
            className="w-full bg-blue-600 hover:bg-blue-700 disabled:bg-gray-400 text-white px-4 py-2 rounded-md font-medium transition-colors"
          >
            {isLoading 
              ? (t.currentLang === 'pt' ? 'Entrando...' : 'Signing in...') 
              : (t.currentLang === 'pt' ? 'Entrar' : 'Sign In')}
          </button>
        </form>

        <p className="text-center text-gray-600 dark:text-gray-300 text-sm mt-6">
          {t.currentLang === 'pt' ? 'Não tem uma conta?' : "Don't have an account?"}{' '}
          <Link href="/cadastro" className="text-blue-600 hover:text-blue-700 font-medium">
            {t.currentLang === 'pt' ? 'Cadastre-se' : 'Sign up'}
          </Link>
        </p>
      </main>
      <Footer />
    </div>
  );
};

export default LoginPage;
