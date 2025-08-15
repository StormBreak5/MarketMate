'use client';

import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import Header from '@/components/Header';
import Footer from '@/components/Footer';
import { useAuth } from '@/contexts/AuthContext';
import { useTranslations } from '@/hooks/useTranslations';
import { toast } from 'sonner';

type ShoppingListResponse = {
  id: number;
  name: string;
  description: string;
  status: 'ACTIVE' | 'COMPLETED' | 'ARCHIVED';
  createdAt: string;
  updatedAt: string;
  totalItems: number;
  purchasedItems: number;
  user: {
    id: number;
    name: string;
    email: string;
  };
};

const MinhasListasPage = () => {
  const { t } = useTranslations();
  const { user, isAuthenticated } = useAuth();
  const router = useRouter();
  const [lists, setLists] = useState<ShoppingListResponse[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  const apiBase = process.env.NEXT_PUBLIC_API_BASE_URL ?? 'http://localhost:8080';

  useEffect(() => {
    if (!isAuthenticated) {
      router.push('/login');
      return;
    }

    if (user) {
      fetchLists();
    }
  }, [isAuthenticated, user, router]);

  const fetchLists = async () => {
    if (!user) return;

    try {
      setIsLoading(true);
      const response = await fetch(`${apiBase}/api/shopping-lists/user/${user.id}`);
      
      if (response.ok) {
        const data = await response.json();
        // Ordenar por data de criação decrescente (mais recentes primeiro)
        const sortedLists = data.sort((a: ShoppingListResponse, b: ShoppingListResponse) => 
          new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
        );
        setLists(sortedLists);
      } else {
        toast.error('Erro ao carregar suas listas');
      }
    } catch (error) {
      toast.error('Erro ao conectar com o servidor');
    } finally {
      setIsLoading(false);
    }
  };

  const formatDate = (dateString: string) => {
    const date = new Date(dateString);
    return date.toLocaleDateString(t.currentLang === 'pt' ? 'pt-BR' : 'en-US', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'COMPLETED':
        return 'bg-green-100 text-green-800 dark:bg-green-900 dark:text-green-200';
      case 'ARCHIVED':
        return 'bg-gray-100 text-gray-800 dark:bg-gray-700 dark:text-gray-200';
      default:
        return 'bg-blue-100 text-blue-800 dark:bg-blue-900 dark:text-blue-200';
    }
  };

  const getStatusText = (status: string) => {
    const statusMap = {
      ACTIVE: t.currentLang === 'pt' ? 'Ativa' : 'Active',
      COMPLETED: t.currentLang === 'pt' ? 'Concluída' : 'Completed',
      ARCHIVED: t.currentLang === 'pt' ? 'Arquivada' : 'Archived'
    };
    return statusMap[status as keyof typeof statusMap] || status;
  };

  if (!isAuthenticated) {
    return null; // Redirecionamento em andamento
  }

  return (
    <div className="min-h-screen bg-gray-50 dark:bg-gray-900">
      <Header />
      
      <main className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-gray-900 dark:text-white mb-2">
            {t.currentLang === 'pt' ? 'Minhas Listas de Compras' : 'My Shopping Lists'}
          </h1>
          <p className="text-gray-600 dark:text-gray-300">
            {t.currentLang === 'pt' 
              ? 'Todas as suas listas salvas, organizadas por data de criação' 
              : 'All your saved lists, organized by creation date'}
          </p>
        </div>

        {isLoading ? (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {Array.from({ length: 6 }).map((_, i) => (
              <div key={i} className="bg-white dark:bg-gray-800 rounded-lg shadow-sm p-6 animate-pulse">
                <div className="h-6 bg-gray-200 dark:bg-gray-700 rounded mb-4"></div>
                <div className="h-4 bg-gray-200 dark:bg-gray-700 rounded mb-2"></div>
                <div className="h-4 bg-gray-200 dark:bg-gray-700 rounded w-3/4"></div>
              </div>
            ))}
          </div>
        ) : lists.length === 0 ? (
          <div className="text-center py-12">
            <div className="w-16 h-16 bg-gray-100 dark:bg-gray-700 rounded-full flex items-center justify-center mx-auto mb-4">
              <svg className="w-8 h-8 text-gray-400 dark:text-gray-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5H7a2 2 0 00-2 2v10a2 2 0 002 2h8a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2" />
              </svg>
            </div>
            <h3 className="text-lg font-medium text-gray-900 dark:text-white mb-2">
              {t.currentLang === 'pt' ? 'Nenhuma lista encontrada' : 'No lists found'}
            </h3>
            <p className="text-gray-600 dark:text-gray-300 mb-6">
              {t.currentLang === 'pt' 
                ? 'Crie sua primeira lista de compras e ela aparecerá aqui automaticamente'
                : 'Create your first shopping list and it will appear here automatically'}
            </p>
            <button
              onClick={() => router.push('/lista')}
              className="bg-blue-600 hover:bg-blue-700 text-white px-6 py-3 rounded-lg font-medium transition-colors"
            >
              {t.currentLang === 'pt' ? 'Criar primeira lista' : 'Create first list'}
            </button>
          </div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {lists.map((list) => (
              <div key={list.id} className="bg-white dark:bg-gray-800 rounded-lg shadow-sm p-6 hover:shadow-md transition-shadow">
                <div className="flex items-start justify-between mb-4">
                  <h3 className="text-lg font-semibold text-gray-900 dark:text-white truncate">
                    {list.name}
                  </h3>
                  <span className={`px-2 py-1 text-xs font-medium rounded-full ${getStatusColor(list.status)}`}>
                    {getStatusText(list.status)}
                  </span>
                </div>
                
                <p className="text-gray-600 dark:text-gray-300 text-sm mb-4 line-clamp-2">
                  {list.description || (t.currentLang === 'pt' ? 'Sem descrição' : 'No description')}
                </p>
                
                <div className="flex items-center justify-between text-sm text-gray-500 dark:text-gray-400 mb-4">
                  <span>
                    {list.totalItems} {list.totalItems === 1 
                      ? (t.currentLang === 'pt' ? 'item' : 'item')
                      : (t.currentLang === 'pt' ? 'itens' : 'items')}
                  </span>
                  <span>
                    {list.purchasedItems || 0}/{list.totalItems} {t.currentLang === 'pt' ? 'comprados' : 'purchased'}
                  </span>
                </div>
                
                <div className="text-xs text-gray-500 dark:text-gray-400 mb-4">
                  {t.currentLang === 'pt' ? 'Criada em' : 'Created on'}: {formatDate(list.createdAt)}
                </div>
                
                <div className="flex gap-2">
                  <button
                    onClick={() => router.push(`/lista?id=${list.id}`)}
                    className="flex-1 bg-blue-600 hover:bg-blue-700 text-white px-3 py-2 rounded-md text-sm font-medium transition-colors"
                  >
                    {t.currentLang === 'pt' ? 'Abrir' : 'Open'}
                  </button>
                  <button
                    onClick={() => {
                      // Implementar funcionalidade de duplicar lista
                      toast.info(t.currentLang === 'pt' ? 'Funcionalidade em breve' : 'Feature coming soon');
                    }}
                    className="px-3 py-2 border border-gray-300 dark:border-gray-600 text-gray-700 dark:text-gray-300 rounded-md text-sm font-medium hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors"
                  >
                    {t.currentLang === 'pt' ? 'Duplicar' : 'Duplicate'}
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </main>
      
      <Footer />
    </div>
  );
};

export default MinhasListasPage;
