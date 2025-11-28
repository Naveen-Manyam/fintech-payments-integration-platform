import { useState } from 'react';
import { Card } from '../components/ui/card';
import { Button } from '../components/ui/button';
import { Input } from '../components/ui/input';
import { Label } from '../components/ui/label';
import { CheckCircle } from 'lucide-react';
import { postData } from '../utils/api';

type Page = 'home' | 'dashboard' | 'dqr' | 'static-qr' | 'edc' | 'payment-link' | 'collect-call' | 'signin' | 'signup';

interface SignUpPageProps {
  onSignUp: (email: string, name: string) => void;
  onNavigate: (page: Page) => void;
}

export function SignUpPage({ onSignUp, onNavigate }: SignUpPageProps) {
  const [email, setEmail] = useState('');
  const [fullName, setFullName] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [error, setError] = useState('');

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');

    if (password !== confirmPassword) {
      setError('Passwords do not match');
      return;
    }

    if (password.length < 6) {
      setError('Password must be at least 6 characters');
      return;
    }

    try {
      const response = await postData('auth/signup', { fullName, email, password, confirmPassword });
      if (response.success) {
        onSignUp(email, fullName);
      } else {
        setError(response.message || 'An unknown error occurred during sign up.');
      }
    } catch (error: any) {
      setError(error.message);
    }
  };

  return (
    <div className="min-h-[80vh] flex items-center justify-center relative py-12">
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
          <h2 className="text-[#0A2540] mb-2">Create your account</h2>
          <p className="text-gray-600">Start accepting payments in minutes</p>
        </div>

        <form onSubmit={handleSubmit} className="space-y-5">
          <div className="space-y-2">
            <Label htmlFor="fullName">Full Name</Label>
            <Input
              id="fullName"
              type="text"
              value={fullName}
              onChange={(e) => setFullName(e.target.value)}
              className="rounded-lg focus:ring-[#00D2C3] focus:border-[#00D2C3] border-2"
              required
            />
            <p className="text-sm text-gray-500 mt-1">Ex: John Doe</p>
          </div>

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
            <p className="text-sm text-gray-500 mt-1">Ex: Minimum 6 characters</p>
          </div>

          <div className="space-y-2">
            <Label htmlFor="confirmPassword">Confirm Password</Label>
            <Input
              id="confirmPassword"
              type="password"
              value={confirmPassword}
              onChange={(e) => setConfirmPassword(e.target.value)}
              className="rounded-lg focus:ring-[#00D2C3] focus:border-[#00D2C3] border-2"
              required
            />
            <p className="text-sm text-gray-500 mt-1">Ex: Re-enter your password</p>
          </div>

          {error && (
            <div className="bg-red-50 border border-red-200 text-red-600 px-4 py-3 rounded-lg text-sm">
              {error}
            </div>
          )}

          <div className="bg-gray-50 rounded-lg p-4 space-y-2">
            <div className="flex items-center gap-2 text-sm text-gray-600">
              <CheckCircle className="h-4 w-4 text-green-500" />
              <span>Free to get started</span>
            </div>
            <div className="flex items-center gap-2 text-sm text-gray-600">
              <CheckCircle className="h-4 w-4 text-green-500" />
              <span>No credit card required</span>
            </div>
            <div className="flex items-center gap-2 text-sm text-gray-600">
              <CheckCircle className="h-4 w-4 text-green-500" />
              <span>Setup in minutes</span>
            </div>
          </div>

          <Button 
            type="submit" 
            className="w-full bg-gradient-to-r from-[#00D2C3] to-[#00b8ab] hover:from-[#00b8ab] hover:to-[#00D2C3] text-white rounded-lg py-6 text-lg shadow-lg hover:shadow-xl transition-all"
          >
            Create Account
          </Button>
        </form>

        <div className="mt-6 text-center">
          <p className="text-sm text-gray-600">
            Already have an account?{' '}
            <button 
              onClick={() => onNavigate('signin')}
              className="text-[#00D2C3] hover:underline font-medium"
            >
              Sign in
            </button>
          </p>
        </div>

        <p className="text-xs text-gray-500 text-center mt-6">
          By creating an account, you agree to our Terms of Service and Privacy Policy
        </p>
      </Card>
    </div>
  );
}