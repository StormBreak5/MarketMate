'use client';

import { useState, useRef, useEffect } from 'react';
import { toast } from 'sonner';
import Header from '@/components/Header';
import Footer from '@/components/Footer';
import { useTranslations } from '@/hooks/useTranslations';
import { useAuth } from '@/contexts/AuthContext';

interface ShoppingItem {
  id: string;
  name: string;
  quantity: string;
  checked: boolean;
}

const ListaPage = () => {
  const { t, mounted } = useTranslations();
  const { user, isAuthenticated } = useAuth();
  const [items, setItems] = useState<ShoppingItem[]>([]);
  const [newItemName, setNewItemName] = useState('');
  const [newItemQuantity, setNewItemQuantity] = useState('');
  const [listName, setListName] = useState('');
  const [savedListId, setSavedListId] = useState<number | null>(null);
  const printRef = useRef<HTMLDivElement>(null);

  const apiBase = process.env.NEXT_PUBLIC_API_BASE_URL ?? 'http://localhost:8080';

  // Inicializar nome da lista com tradução
  useEffect(() => {
    if (mounted && !listName) {
      setListName(t.myShoppingList);
    }
  }, [mounted, t, listName]);

  // Toast de boas-vindas
  useEffect(() => {
    if (!mounted) return;
    
    const hasVisited = localStorage.getItem('marketmate_visited');
    if (!hasVisited) {
      setTimeout(() => {
        toast.success(t.welcomeToast, {
          description: t.welcomeDescription,
        });
        localStorage.setItem('marketmate_visited', 'true');
      }, 1000);
    }
  }, [mounted, t]);

  // Função para salvar a lista no backend
  const saveListToBackend = async () => {
    if (!isAuthenticated || !user || items.length === 0) return;

    try {
      if (savedListId) {
        // Atualizar lista existente
        await fetch(`${apiBase}/api/shopping-lists/${savedListId}`, {
          method: 'PUT',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({
            name: listName,
            description: `Lista com ${items.length} ${items.length === 1 ? 'item' : 'itens'}`
          }),
        });
      } else {
        // Criar nova lista
        const response = await fetch(`${apiBase}/api/shopping-lists/user/${user.id}`, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({
            name: listName,
            description: `Lista com ${items.length} ${items.length === 1 ? 'item' : 'itens'}`
          }),
        });
        
        if (response.ok) {
          const savedList = await response.json();
          setSavedListId(savedList.id);
          toast.success('Lista salva automaticamente! 💾');
        }
      }
    } catch (error) {
      console.error('Erro ao salvar lista:', error);
    }
  };

  // Salvar automaticamente quando houver mudanças na lista
  useEffect(() => {
    if (isAuthenticated && items.length > 0) {
      const timeoutId = setTimeout(saveListToBackend, 2000); // Salvar após 2 segundos de inatividade
      return () => clearTimeout(timeoutId);
    }
  }, [items, listName, isAuthenticated]);

  const addItem = () => {
    if (newItemName.trim()) {
      const newItem: ShoppingItem = {
        id: Date.now().toString(),
        name: newItemName.trim(),
        quantity: newItemQuantity.trim() || '1',
        checked: false,
      };
      setItems([...items, newItem]);
      setNewItemName('');
      setNewItemQuantity('');
      toast.success(`"${newItem.name}" ${t.itemAddedToast}`);
      
      // Dica para o primeiro item
      if (items.length === 0) {
        setTimeout(() => {
          toast.info(t.firstItemTip);
        }, 2000);
      }
    } else {
      toast.error(t.pleaseEnterItem);
    }
  };

  const removeItem = (id: string) => {
    const itemToRemove = items.find(item => item.id === id);
    setItems(items.filter(item => item.id !== id));
    if (itemToRemove) {
      toast.success(`"${itemToRemove.name}" ${t.itemRemovedToast}`);
    }
  };

  const toggleItem = (id: string) => {
    const item = items.find(item => item.id === id);
    const updatedItems = items.map(item => 
      item.id === id ? { ...item, checked: !item.checked } : item
    );
    setItems(updatedItems);
    
    if (item) {
      if (!item.checked) {
        toast.success(`"${item.name}" ${t.itemMarkedToast}`);
        
        // Verificar se todos os itens foram marcados
        const allChecked = updatedItems.every(item => item.checked);
        if (allChecked && updatedItems.length > 0) {
          setTimeout(() => {
            toast.success(t.allItemsComplete, {
              description: t.allShoppingDone,
            });
          }, 500);
        }
      } else {
        toast.info(`"${item.name}" ${t.itemUnmarkedToast}`);
      }
    }
  };

  const clearList = () => {
    if (items.length === 0) {
      toast.info(t.listAlreadyEmpty);
      return;
    }
    
    const itemCount = items.length;
    setItems([]);
    const itemText = itemCount === 1 ? t.itemRemoved : t.itemsRemoved;
    toast.success(`${t.listClearedToast} ${itemCount} ${itemText} ${t.cleanIcon}`);
  };

  const handlePrint = () => {
    if (items.length === 0) {
      toast.error(t.addItemsBeforePrint);
      return;
    }
    
    toast.info(t.preparingPrint);
    setTimeout(() => {
      window.print();
    }, 500);
  };

  const handleKeyPress = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter') {
      addItem();
    }
  };

  if (!mounted) {
    return (
      <div className="min-h-screen bg-gray-50 dark:bg-gray-900">
        <Header />
        <main className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
          <div className="animate-pulse">
            <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm p-6 mb-6">
              <div className="h-8 bg-gray-200 dark:bg-gray-700 rounded mb-2 max-w-md"></div>
              <div className="h-4 bg-gray-200 dark:bg-gray-700 rounded max-w-xs"></div>
            </div>
            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
              <div className="lg:col-span-1">
                <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm p-6">
                  <div className="h-6 bg-gray-200 dark:bg-gray-700 rounded mb-4 max-w-xs"></div>
                  <div className="space-y-4">
                    <div className="h-12 bg-gray-200 dark:bg-gray-700 rounded"></div>
                    <div className="h-12 bg-gray-200 dark:bg-gray-700 rounded"></div>
                    <div className="h-10 bg-gray-200 dark:bg-gray-700 rounded"></div>
                  </div>
                </div>
              </div>
              <div className="lg:col-span-2">
                <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm p-6">
                  <div className="h-6 bg-gray-200 dark:bg-gray-700 rounded mb-4 max-w-xs"></div>
                  <div className="h-32 bg-gray-200 dark:bg-gray-700 rounded"></div>
                </div>
              </div>
            </div>
          </div>
        </main>
        <Footer />
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50 dark:bg-gray-900">
      <Header />
      
      <main className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Header da Lista */}
        <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm p-6 mb-6">
          <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
            <div className="flex-1">
              <input
                type="text"
                value={listName}
                onChange={(e) => setListName(e.target.value)}
                className="text-2xl font-bold text-gray-900 dark:text-white bg-transparent border-none outline-none focus:ring-0 w-full placeholder-gray-400 dark:placeholder-gray-500"
                placeholder={t.listNamePlaceholder}
              />
              <p className="text-gray-600 dark:text-gray-300 mt-1">
                {items.length} {items.length === 1 ? t.item : t.items} • {items.filter(item => item.checked).length} {t.marked}
                {isAuthenticated && items.length > 0 && (
                  <span className="ml-2 text-green-600 dark:text-green-400 text-xs">
                    • {t.currentLang === 'pt' ? 'Salvo automaticamente' : 'Auto-saved'}
                  </span>
                )}
              </p>
            </div>
            
            <div className="flex gap-2">
              <button
                onClick={handlePrint}
                disabled={items.length === 0}
                className="bg-blue-600 hover:bg-blue-700 disabled:bg-gray-300 dark:disabled:bg-gray-600 text-white px-4 py-2 rounded-md font-medium transition-colors flex items-center space-x-2"
              >
                <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M17 17h2a2 2 0 002-2v-4a2 2 0 00-2-2H5a2 2 0 00-2 2v4a2 2 0 002 2h2m2 4h6a2 2 0 002-2v-4a2 2 0 00-2-2H9a2 2 0 00-2 2v4a2 2 0 002 2zm8-12V9a2 2 0 00-2-2H9a2 2 0 00-2 2v4h10z" />
                </svg>
                <span>{t.printBtn}</span>
              </button>
              
              <button
                onClick={clearList}
                disabled={items.length === 0}
                className="border border-gray-300 dark:border-gray-600 hover:border-gray-400 dark:hover:border-gray-500 disabled:border-gray-200 dark:disabled:border-gray-700 disabled:text-gray-400 dark:disabled:text-gray-600 text-gray-700 dark:text-gray-300 px-4 py-2 rounded-md font-medium transition-colors"
              >
                {t.clearListBtn}
              </button>
            </div>
          </div>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* Formulário para Adicionar Itens */}
          <div className="lg:col-span-1">
            <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm p-6">
              <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-4">{t.addItemTitle}</h3>
              
              <div className="space-y-4">
                <div>
                  <label htmlFor="itemName" className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">
                    {t.itemNameLabel}
                  </label>
                  <input
                    id="itemName"
                    type="text"
                    value={newItemName}
                    onChange={(e) => setNewItemName(e.target.value)}
                    onKeyPress={handleKeyPress}
                    placeholder={t.itemNamePlaceholder}
                    className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 bg-white dark:bg-gray-700 text-gray-900 dark:text-white placeholder-gray-500 dark:placeholder-gray-400 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 dark:focus:ring-blue-400 focus:border-transparent"
                  />
                </div>
                
                <div>
                  <label htmlFor="itemQuantity" className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">
                    {t.quantityLabel}
                  </label>
                  <input
                    id="itemQuantity"
                    type="text"
                    value={newItemQuantity}
                    onChange={(e) => setNewItemQuantity(e.target.value)}
                    onKeyPress={handleKeyPress}
                    placeholder={t.quantityPlaceholder}
                    className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 bg-white dark:bg-gray-700 text-gray-900 dark:text-white placeholder-gray-500 dark:placeholder-gray-400 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 dark:focus:ring-blue-400 focus:border-transparent"
                  />
                </div>
                
                <button
                  onClick={addItem}
                  disabled={!newItemName.trim()}
                  className="w-full bg-blue-600 hover:bg-blue-700 disabled:bg-gray-300 dark:disabled:bg-gray-600 text-white px-4 py-2 rounded-md font-medium transition-colors"
                >
                  {t.addItemBtn}
                </button>
              </div>
              
              {items.length === 0 && (
                <div className="mt-6 p-4 bg-gray-50 dark:bg-gray-700 rounded-md">
                  <p className="text-sm text-gray-600 dark:text-gray-300 text-center whitespace-pre-line">
                    {t.emptyListMessage}
                  </p>
                </div>
              )}
            </div>
          </div>

          {/* Lista de Itens */}
          <div className="lg:col-span-2">
            <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm p-6">
              <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-4">{t.itemsListTitle}</h3>
              
              {items.length > 0 ? (
                <div className="space-y-2">
                  {items.map((item) => (
                    <div
                      key={item.id}
                      className={`flex items-center p-3 rounded-lg border transition-colors ${
                        item.checked 
                          ? 'bg-gray-50 dark:bg-gray-700 border-gray-200 dark:border-gray-600' 
                          : 'bg-white dark:bg-gray-800 border-gray-200 dark:border-gray-600 hover:border-gray-300 dark:hover:border-gray-500'
                      }`}
                    >
                      <button
                        onClick={() => toggleItem(item.id)}
                        className="flex-shrink-0 mr-3"
                      >
                        <div className={`w-5 h-5 rounded border-2 flex items-center justify-center transition-colors ${
                          item.checked 
                            ? 'bg-green-500 border-green-500' 
                            : 'border-gray-300 dark:border-gray-600 hover:border-gray-400 dark:hover:border-gray-500'
                        }`}>
                          {item.checked && (
                            <svg className="w-3 h-3 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
                            </svg>
                          )}
                        </div>
                      </button>
                      
                      <div className="flex-1">
                        <span className={`font-medium ${item.checked ? 'line-through text-gray-500 dark:text-gray-400' : 'text-gray-900 dark:text-white'}`}>
                          {item.name}
                        </span>
                        <span className={`ml-2 text-sm ${item.checked ? 'text-gray-400 dark:text-gray-500' : 'text-gray-600 dark:text-gray-300'}`}>
                          ({item.quantity})
                        </span>
                      </div>
                      
                      <button
                        onClick={() => removeItem(item.id)}
                        className="flex-shrink-0 ml-3 text-gray-400 dark:text-gray-500 hover:text-red-500 dark:hover:text-red-400 transition-colors"
                      >
                        <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                        </svg>
                      </button>
                    </div>
                  ))}
                </div>
              ) : (
                <div className="text-center py-12">
                  <div className="w-16 h-16 bg-gray-100 dark:bg-gray-700 rounded-full flex items-center justify-center mx-auto mb-4">
                    <svg className="w-8 h-8 text-gray-400 dark:text-gray-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M16 11V7a4 4 0 00-8 0v4M5 9h14l1 12H4L5 9z" />
                    </svg>
                  </div>
                  <p className="text-gray-500 dark:text-gray-400">{t.noItemsAdded}</p>
                </div>
              )}
            </div>
          </div>
        </div>
      </main>

      <Footer />

      {/* Versão para Impressão */}
      <div ref={printRef} className="hidden print:block print:p-8">
        <div className="max-w-2xl mx-auto">
          <div className="text-center mb-8 border-b-2 border-gray-800 pb-4">
            <h1 className="text-3xl font-bold text-gray-900 mb-2">{listName}</h1>
            <p className="text-gray-600">
              {t.listCreatedOn} {new Date().toLocaleDateString(t.currentLang === 'pt' ? 'pt-BR' : 'en-US')} • {items.length} {items.length === 1 ? t.item : t.items}
            </p>
          </div>

          <div className="space-y-4">
            {items.map((item, index) => (
              <div key={item.id} className="flex items-center border-b border-gray-300 pb-2">
                <div className="w-6 h-6 border-2 border-gray-400 rounded mr-4 flex-shrink-0"></div>
                <span className="flex-1 text-lg">{item.name}</span>
                <span className="text-gray-600 ml-4">({item.quantity})</span>
              </div>
            ))}
          </div>

          <div className="mt-8 pt-4 border-t-2 border-gray-800 text-center">
            <p className="text-sm text-gray-600">
              {t.generatedBy}
            </p>
          </div>
        </div>
      </div>

      <style jsx global>{`
        @media print {
          body * {
            visibility: hidden;
          }
          .print\\:block, .print\\:block * {
            visibility: visible;
          }
          .print\\:block {
            position: absolute;
            left: 0;
            top: 0;
            width: 100%;
          }
        }
      `}</style>
    </div>
  );
};

export default ListaPage;