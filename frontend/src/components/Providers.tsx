'use client';

import { ThemeProvider } from 'next-themes';
import { Toaster } from 'sonner';
import { AuthProvider } from '@/contexts/AuthContext';
import React from 'react';

type ProvidersProps = {
	children: React.ReactNode;
};

const Providers = ({ children }: ProvidersProps) => {
	return (
		<ThemeProvider
			attribute="class"
			defaultTheme="light"
			enableSystem={false}
			storageKey="marketmate-theme"
			themes={['light', 'dark']}
		>
			<AuthProvider>
				{children}
				<Toaster
					position="top-right"
					richColors
					closeButton
					toastOptions={{
						style: {
							fontSize: '14px',
						},
					}}
				/>
			</AuthProvider>
		</ThemeProvider>
	);
};

export default Providers;


