import { useState } from 'react';
import { Card } from '../components/ui/card';
import { Button } from '../components/ui/button';
import { Input } from '../components/ui/input';
import { Label } from '../components/ui/label';
import { postData } from '../utils/api';

type Page = 'home' | 'dashboard' | 'dqr' | 'static-qr' | 'edc' | 'payment-link' | 'collect-call' | 'signin' | 'signup';

interface SignInPageProps {
  onSignIn: (email: string, name: string) => void;
  onNavigate: (page: Page) => void;
}

export function SignInPage({ onSignIn, onNavigate }: SignInPageProps) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<string | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    try {
      const response = await postData('auth/signin', { username: email, password });
      if (response.success) {
        const name = email.split('@')[0];
        onSignIn(email, name);
      } else {
        setError(response.message || 'An unknown error occurred during sign in.');
      }
    } catch (error: any) {
      setError(error.message);
    }
  };

  return (
    <div className="min-h-[80vh] flex items-center justify-center relative">
      {/* Background */}
      <div className="absolute inset-0 -z-10">
        <div className="absolute top-1/4 left-1/3 w-96 h-96 bg-[#00D2C3]/20 rounded-full blur-3xl"></div>
        <div className="absolute bottom-1/4 right-1/3 w-96 h-96 bg-[#0A2540]/10 rounded-full blur-3xl"></div>
      </div>

      <Card className="w-full max-w-md p-8 border-2 border-gray-200/50 bg-white/90 backdrop-blur-xl shadow-2xl" style={{ borderRadius: '16px' }}>
        <div className="text-center mb-8">
          <div className="inline-flex items-center gap-2 mb-4">
            <div className="w-12 h-12 bg-gradient-to-br from-[#00D2C3] to-[#0A2540] rounded-xl flex items-center justify-center">
              <span className="text-white">FB</span>
            </div>
          </div>
          <h2 className="text-[#0A2540] mb-2">Welcome back</h2>
          <p className="text-gray-600">Sign in to your FinxBridge account</p>
        </div>

        <form onSubmit={handleSubmit} className="space-y-6">
          <div className="space-y-2">
            <Label htmlFor="email">Email Address</Label>
            <Input
              id="email"
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className="rounded-lg focus:ring-[#00D2C3] focus:border-[#00D2C3] border-2"
              required
            />
            <p className="text-sm text-gray-500 mt-1">Ex: you@example.com</p>
          </div>

          <div className="space-y-2">
            <Label htmlFor="password">Password</Label>
            <Input
              id="password"
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              className="rounded-lg focus:ring-[#00D2C3] focus:border-[#00D2C3] border-2"
              required
            />
            <p className="text-sm text-gray-500 mt-1">Ex: Enter your password</p>
          </div>

          <div className="flex items-center">
            <label className="flex items-center gap-2 text-sm text-gray-600">
              <input type="checkbox" className="rounded" />
              Remember me
            </label>
          </div>

          {error && (
            <div className="bg-red-50 border border-red-200 px-4 py-3 rounded-lg text-sm" style={{ color: '#dc2626', borderColor: '#fecaca', backgroundColor: '#fef2f2' }}>
              {error}
            </div>
          )}

          <Button
            type="submit"
            className="w-full bg-gradient-to-r from-[#00D2C3] to-[#00b8ab] hover:from-[#00b8ab] hover:to-[#00D2C3] text-white rounded-lg py-6 text-lg shadow-lg hover:shadow-xl transition-all"
          >
            Sign In
          </Button>
        </form>
        <div className="mt-6 text-center">
          <p className="text-sm text-gray-600">
            Don't have an account?{' '}
            <button 
              onClick={() => onNavigate('signup')}
              className="text-[#00D2C3] hover:underline font-medium"
            >
              Sign up for free
            </button>
          </p>
        </div>
      </Card>
    </div>
  );
}