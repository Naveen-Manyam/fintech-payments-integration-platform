import { useState, useEffect } from 'react';
import { NavigationBar } from './components/NavigationBar';
import { HomePage } from './pages/HomePage';
import { DashboardPage } from './pages/DashboardPage';
import { DqrPage } from './pages/DqrPage';
import { StaticQrPage } from './pages/StaticQrPage';
import { EdcPage } from './pages/EdcPage';
import { PaymentLinkPage } from './pages/PaymentLinkPage';
import { CollectCallPage } from './pages/CollectCallPage';
import { SignInPage } from './pages/SignInPage';
import { SignUpPage } from './pages/SignUpPage';
import { ReportsPage } from './pages/ReportsPage';

type Page = 'home' | 'dashboard' | 'dqr' | 'static-qr' | 'edc' | 'payment-link' | 'collect-call' | 'signin' | 'signup' | 'reports';

export default function App() {
  const [currentPage, setCurrentPage] = useState<Page>('home');
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const [user, setUser] = useState<{ name: string; email: string } | null>(null);

  useEffect(() => {
    const storedUser = localStorage.getItem('user');
    if (storedUser) {
      const { email, name } = JSON.parse(storedUser);
      setIsAuthenticated(true);
      setUser({ email, name });
      setCurrentPage('dashboard');
    }
  }, []);

  const handleSignIn = (email: string, name: string) => {
    setIsAuthenticated(true);
    setUser({ email, name });
    localStorage.setItem('user', JSON.stringify({ email, name }));
    setCurrentPage('dashboard');
  };

  const handleSignUp = (email: string, name: string) => {
    setIsAuthenticated(true);
    setUser({ email, name });
    localStorage.setItem('user', JSON.stringify({ email, name }));
    setCurrentPage('dashboard');
  };

  const handleSignOut = () => {
    setIsAuthenticated(false);
    setUser(null);
    localStorage.removeItem('user');
    setCurrentPage('home');
  };

  const handleNavigate = (page: Page) => {
    const protectedPages: Page[] = ['dashboard', 'dqr', 'static-qr', 'edc', 'payment-link', 'collect-call'];
    
    if (protectedPages.includes(page) && !isAuthenticated) {
      setCurrentPage('signin');
      return;
    }
    
    setCurrentPage(page);
  };

  const renderPage = () => {
    switch (currentPage) {
      case 'home':
        return <HomePage onNavigate={handleNavigate} />;
      case 'dashboard':
        return isAuthenticated ? <DashboardPage onNavigate={handleNavigate} /> : <SignInPage onSignIn={handleSignIn} onNavigate={handleNavigate} />;
      case 'dqr':
        return isAuthenticated ? <DqrPage /> : <SignInPage onSignIn={handleSignIn} onNavigate={handleNavigate} />;
      case 'static-qr':
        return isAuthenticated ? <StaticQrPage /> : <SignInPage onSignIn={handleSignIn} onNavigate={handleNavigate} />;
      case 'edc':
        return isAuthenticated ? <EdcPage /> : <SignInPage onSignIn={handleSignIn} onNavigate={handleNavigate} />;
      case 'payment-link':
        return isAuthenticated ? <PaymentLinkPage /> : <SignInPage onSignIn={handleSignIn} onNavigate={handleNavigate} />;
      case 'collect-call':
        return isAuthenticated ? <CollectCallPage /> : <SignInPage onSignIn={handleSignIn} onNavigate={handleNavigate} />;
      case 'reports':
        return <ReportsPage />;
      case 'signin':
        return <SignInPage onSignIn={handleSignIn} onNavigate={handleNavigate} />;
      case 'signup':
        return <SignUpPage onSignUp={handleSignUp} onNavigate={handleNavigate} />;
      default:
        return <HomePage onNavigate={handleNavigate} />;
    }
  };

  return (
    <div className="min-h-screen">
      <NavigationBar
        currentPage={currentPage}
        onNavigate={handleNavigate}
        isAuthenticated={isAuthenticated}
        user={user}
        onSignOut={handleSignOut}
      />
      <main className={currentPage === 'home' ? '' : 'container mx-auto px-4 py-8 bg-[#F6F9FC]'}>
        {renderPage()}
      </main>
    </div>
  );
}