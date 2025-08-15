'use client';

import { useState } from 'react';
import Header from '@/components/Header';
import Footer from '@/components/Footer';
import { toast } from 'sonner';

type CreateUserRequest = {
	name: string;
	email: string;
	password: string;
};

const CadastroPage = () => {
	const apiBase = process.env.NEXT_PUBLIC_API_BASE_URL ?? 'http://localhost:8080';
	const [form, setForm] = useState<CreateUserRequest>({ name: '', email: '', password: '' });
	const [isSubmitting, setIsSubmitting] = useState(false);

	const handleChange = (field: keyof CreateUserRequest) => (e: React.ChangeEvent<HTMLInputElement>) => {
		setForm(prev => ({ ...prev, [field]: e.target.value }));
	};

	const handleSubmit = async (e: React.FormEvent) => {
		e.preventDefault();
		if (!form.name || !form.email || !form.password) {
			toast.error('Preencha todos os campos');
			return;
		}
		setIsSubmitting(true);
		try {
			const res = await fetch(`${apiBase}/api/users`, {
				method: 'POST',
				headers: { 'Content-Type': 'application/json' },
				body: JSON.stringify(form),
			});
			if (!res.ok) {
				const msg = await res.text();
				throw new Error(msg || 'Falha ao cadastrar');
			}
			toast.success('Cadastro realizado com sucesso! 🎉');
			setForm({ name: '', email: '', password: '' });
		} catch (err: any) {
			toast.error(err.message || 'Erro ao cadastrar');
		} finally {
			setIsSubmitting(false);
		}
	};

	return (
		<div className="min-h-screen bg-white dark:bg-gray-900">
			<Header />
			<main className="max-w-md mx-auto px-4 sm:px-6 lg:px-8 py-8">
				<h1 className="text-2xl font-bold text-gray-900 dark:text-white mb-6">Criar conta</h1>
				<form onSubmit={handleSubmit} className="bg-white dark:bg-gray-800 rounded-lg shadow-sm p-6 space-y-4">
					<div>
						<label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">Nome</label>
						<input
							type="text"
							value={form.name}
							onChange={handleChange('name')}
							className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 bg-white dark:bg-gray-700 text-gray-900 dark:text-white rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
							placeholder="Seu nome"
						/>
					</div>
					<div>
						<label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">Email</label>
						<input
							type="email"
							value={form.email}
							onChange={handleChange('email')}
							className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 bg-white dark:bg-gray-700 text-gray-900 dark:text-white rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
							placeholder="voce@email.com"
						/>
					</div>
					<div>
						<label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">Senha</label>
						<input
							type="password"
							value={form.password}
							onChange={handleChange('password')}
							className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 bg-white dark:bg-gray-700 text-gray-900 dark:text-white rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
							placeholder="Mínimo 6 caracteres"
						/>
					</div>
					<button
						type="submit"
						disabled={isSubmitting}
						className="w-full bg-blue-600 hover:bg-blue-700 disabled:bg-gray-400 text-white px-4 py-2 rounded-md font-medium"
					>
						{isSubmitting ? 'Enviando...' : 'Cadastrar'}
					</button>
				</form>
			</main>
			<Footer />
		</div>
	);
};

export default CadastroPage;


