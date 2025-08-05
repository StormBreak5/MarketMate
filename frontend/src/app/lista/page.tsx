'use client';

import { useState, useRef, useEffect } from 'react';
import { toast } from 'sonner';
import Header from '@/components/Header';
import Footer from '@/components/Footer';

interface ShoppingItem {
  id: string;
  name: string;
  quantity: string;
  checked: boolean;
}

const ListaPage = () => {
  const [items, setItems] = useState<ShoppingItem[]>([]);
  const [newItemName, setNewItemName] = useState('');
  const [newItemQuantity, setNewItemQuantity] = useState('');
  const [listName, setListName] = useState('Minha Lista de Compras');
  const printRef = useRef<HTMLDivElement>(null);

  // Toast de boas-vindas
  useEffect(() => {
    const hasVisited = localStorage.getItem('marketmate_visited');
    if (!hasVisited) {
      setTimeout(() => {
        toast.success('Bem-vindo ao MarketMate! 🎉', {
          description: 'Comece adicionando itens à sua lista de compras',
        });
        localStorage.setItem('marketmate_visited', 'true');
      }, 1000);
    }
  }, []);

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
      toast.success(`"${newItem.name}" adicionado à lista! 🛒`);
      
      // Dica para o primeiro item
      if (items.length === 0) {
        setTimeout(() => {
          toast.info('💡 Dica: Você pode pressionar Enter para adicionar itens mais rapidamente!');
        }, 2000);
      }
    } else {
      toast.error('Por favor, digite o nome do item');
    }
  };

  const removeItem = (id: string) => {
    const itemToRemove = items.find(item => item.id === id);
    setItems(items.filter(item => item.id !== id));
    if (itemToRemove) {
      toast.success(`"${itemToRemove.name}" removido da lista 🗑️`);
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
        toast.success(`"${item.name}" marcado como comprado ✅`);
        
        // Verificar se todos os itens foram marcados
        const allChecked = updatedItems.every(item => item.checked);
        if (allChecked && updatedItems.length > 0) {
          setTimeout(() => {
            toast.success('Parabéns! Você completou sua lista de compras! 🎉', {
              description: 'Todas as compras foram concluídas',
            });
          }, 500);
        }
      } else {
        toast.info(`"${item.name}" desmarcado`);
      }
    }
  };

  const clearList = () => {
    if (items.length === 0) {
      toast.info('A lista já está vazia');
      return;
    }
    
    const itemCount = items.length;
    setItems([]);
    toast.success(`Lista limpa! ${itemCount} ${itemCount === 1 ? 'item removido' : 'itens removidos'} 🧹`);
  };

  const handlePrint = () => {
    if (items.length === 0) {
      toast.error('Adicione alguns itens antes de imprimir a lista');
      return;
    }
    
    toast.info('Preparando lista para impressão... 🖨️');
    setTimeout(() => {
      window.print();
    }, 500);
  };

  const handleKeyPress = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter') {
      addItem();
    }
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <Header />
      
      <main className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Header da Lista */}
        <div className="bg-white rounded-lg shadow-sm p-6 mb-6">
          <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
            <div className="flex-1">
              <input
                type="text"
                value={listName}
                onChange={(e) => setListName(e.target.value)}
                className="text-2xl font-bold text-gray-900 bg-transparent border-none outline-none focus:ring-0 w-full"
                placeholder="Nome da sua lista"
              />
              <p className="text-gray-600 mt-1">
                {items.length} {items.length === 1 ? 'item' : 'itens'} • {items.filter(item => item.checked).length} marcados
              </p>
            </div>
            
            <div className="flex gap-2">
              <button
                onClick={handlePrint}
                disabled={items.length === 0}
                className="bg-blue-600 hover:bg-blue-700 disabled:bg-gray-300 text-white px-4 py-2 rounded-md font-medium transition-colors flex items-center space-x-2"
              >
                <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M17 17h2a2 2 0 002-2v-4a2 2 0 00-2-2H5a2 2 0 00-2 2v4a2 2 0 002 2h2m2 4h6a2 2 0 002-2v-4a2 2 0 00-2-2H9a2 2 0 00-2 2v4a2 2 0 002 2zm8-12V9a2 2 0 00-2-2H9a2 2 0 00-2 2v4h10z" />
                </svg>
                <span>Imprimir</span>
              </button>
              
              <button
                onClick={clearList}
                disabled={items.length === 0}
                className="border border-gray-300 hover:border-gray-400 disabled:border-gray-200 disabled:text-gray-400 text-gray-700 px-4 py-2 rounded-md font-medium transition-colors"
              >
                Limpar Lista
              </button>
            </div>
          </div>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* Formulário para Adicionar Itens */}
          <div className="lg:col-span-1">
            <div className="bg-white rounded-lg shadow-sm p-6">
              <h3 className="text-lg font-semibold text-gray-900 mb-4">Adicionar Item</h3>
              
              <div className="space-y-4">
                <div>
                  <label htmlFor="itemName" className="block text-sm font-medium text-gray-700 mb-1">
                    Nome do Item
                  </label>
                  <input
                    id="itemName"
                    type="text"
                    value={newItemName}
                    onChange={(e) => setNewItemName(e.target.value)}
                    onKeyPress={handleKeyPress}
                    placeholder="Ex: Leite, Pão, Arroz..."
                    className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  />
                </div>
                
                <div>
                  <label htmlFor="itemQuantity" className="block text-sm font-medium text-gray-700 mb-1">
                    Quantidade
                  </label>
                  <input
                    id="itemQuantity"
                    type="text"
                    value={newItemQuantity}
                    onChange={(e) => setNewItemQuantity(e.target.value)}
                    onKeyPress={handleKeyPress}
                    placeholder="Ex: 2, 1kg, 500g..."
                    className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  />
                </div>
                
                <button
                  onClick={addItem}
                  disabled={!newItemName.trim()}
                  className="w-full bg-blue-600 hover:bg-blue-700 disabled:bg-gray-300 text-white px-4 py-2 rounded-md font-medium transition-colors"
                >
                  Adicionar Item
                </button>
              </div>
              
              {items.length === 0 && (
                <div className="mt-6 p-4 bg-gray-50 rounded-md">
                  <p className="text-sm text-gray-600 text-center">
                    🛒 Sua lista está vazia.<br />
                    Comece adicionando alguns itens!
                  </p>
                </div>
              )}
            </div>
          </div>

          {/* Lista de Itens */}
          <div className="lg:col-span-2">
            <div className="bg-white rounded-lg shadow-sm p-6">
              <h3 className="text-lg font-semibold text-gray-900 mb-4">Itens da Lista</h3>
              
              {items.length > 0 ? (
                <div className="space-y-2">
                  {items.map((item) => (
                    <div
                      key={item.id}
                      className={`flex items-center p-3 rounded-lg border transition-colors ${
                        item.checked 
                          ? 'bg-gray-50 border-gray-200' 
                          : 'bg-white border-gray-200 hover:border-gray-300'
                      }`}
                    >
                      <button
                        onClick={() => toggleItem(item.id)}
                        className="flex-shrink-0 mr-3"
                      >
                        <div className={`w-5 h-5 rounded border-2 flex items-center justify-center transition-colors ${
                          item.checked 
                            ? 'bg-green-500 border-green-500' 
                            : 'border-gray-300 hover:border-gray-400'
                        }`}>
                          {item.checked && (
                            <svg className="w-3 h-3 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
                            </svg>
                          )}
                        </div>
                      </button>
                      
                      <div className="flex-1">
                        <span className={`font-medium ${item.checked ? 'line-through text-gray-500' : 'text-gray-900'}`}>
                          {item.name}
                        </span>
                        <span className={`ml-2 text-sm ${item.checked ? 'text-gray-400' : 'text-gray-600'}`}>
                          ({item.quantity})
                        </span>
                      </div>
                      
                      <button
                        onClick={() => removeItem(item.id)}
                        className="flex-shrink-0 ml-3 text-gray-400 hover:text-red-500 transition-colors"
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
                  <div className="w-16 h-16 bg-gray-100 rounded-full flex items-center justify-center mx-auto mb-4">
                    <svg className="w-8 h-8 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M16 11V7a4 4 0 00-8 0v4M5 9h14l1 12H4L5 9z" />
                    </svg>
                  </div>
                  <p className="text-gray-500">Nenhum item adicionado ainda</p>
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
              Lista criada em {new Date().toLocaleDateString('pt-BR')} • {items.length} {items.length === 1 ? 'item' : 'itens'}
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
              Lista gerada pelo MarketMate • Sua lista de compras inteligente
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