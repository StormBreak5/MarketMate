import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  async rewrites() {
    return [
      {
        source: '/api/:path*', // Captura todas as rotas que começam com /api
        destination: 'http://localhost:8080/api/:path*', // Redireciona para o seu backend Spring Boot
      },
    ]
  },
};

export default nextConfig;
