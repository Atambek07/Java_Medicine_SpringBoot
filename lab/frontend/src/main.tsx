import React from 'react';
import { createRoot } from 'react-dom/client';
import { ToastStack } from './components/ToastStack';
import App from './App';
import './styles.css';

const rootElement = document.getElementById('root');
if (!rootElement) {
  throw new Error('Элемент #root не найден в index.html');
}

createRoot(rootElement).render(
  <React.StrictMode>
    <ToastStack>
      <App />
    </ToastStack>
  </React.StrictMode>,
);
