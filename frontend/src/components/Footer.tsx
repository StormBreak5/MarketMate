const Footer = () => {
  return (
    <footer className="bg-gray-50 border-t border-gray-200">
      <div className="max-w-7xl mx-auto py-12 px-4 sm:px-6 lg:px-8">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
          <div>
            <div className="flex items-center space-x-2 mb-4">
              <div className="w-8 h-8 bg-blue-600 rounded-lg flex items-center justify-center">
                <span className="text-white font-bold text-sm">M</span>
              </div>
              <span className="text-xl font-bold text-gray-900">MarketMate</span>
            </div>
            <p className="text-gray-600 text-sm">
              Sua lista de compras inteligente. Organize, planeje e economize tempo nas suas compras.
            </p>
          </div>
          
          <div>
            <h3 className="text-sm font-semibold text-gray-900 tracking-wider uppercase mb-4">
              Funcionalidades
            </h3>
            <ul className="space-y-2">
              <li>
                <span className="text-gray-600 hover:text-gray-900 text-sm">
                  Criar Listas de Compras
                </span>
              </li>
              <li>
                <span className="text-gray-600 hover:text-gray-900 text-sm">
                  Imprimir Listas
                </span>
              </li>
              <li>
                <span className="text-gray-600 hover:text-gray-900 text-sm">
                  Organizar por Categorias
                </span>
              </li>
            </ul>
          </div>
          
          <div>
            <h3 className="text-sm font-semibold text-gray-900 tracking-wider uppercase mb-4">
              Sobre
            </h3>
            <p className="text-gray-600 text-sm">
              MarketMate é uma ferramenta simples e eficiente para criar e gerenciar suas listas de compras.
            </p>
          </div>
        </div>
        
        <div className="mt-8 border-t border-gray-200 pt-8">
          <p className="text-center text-gray-500 text-sm">
            © 2024 MarketMate. Todos os direitos reservados.
          </p>
        </div>
      </div>
    </footer>
  );
};

export default Footer;