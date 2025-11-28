import { Button } from './ui/button';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuTrigger,
} from './ui/dropdown-menu';
import { ChevronDown } from 'lucide-react';

type Screen = 'dashboard' | 'dqr-service' | 'static-qr' | 'edc-service' | 'payment-link' | 'collect-call' | 'payment-gateway';

interface HeaderProps {
  currentScreen: Screen;
  onNavigate: (screen: Screen) => void;
}

export function Header({ currentScreen, onNavigate }: HeaderProps) {
  return (
    <header className="bg-white border-b border-gray-200">
      <div className="container mx-auto px-4">
        <div className="flex items-center justify-between h-16">
          <div className="flex items-center gap-8">
            <button onClick={() => onNavigate('dashboard')} className="flex items-center gap-2">
              <span className="text-teal-600">finx</span>
              <span className="text-gray-800">bridge</span>
            </button>
            
            <nav className="flex items-center gap-6">
              <DropdownMenu>
                <DropdownMenuTrigger asChild>
                  <Button variant="ghost" className="gap-2">
                    Products <ChevronDown className="h-4 w-4" />
                  </Button>
                </DropdownMenuTrigger>
                <DropdownMenuContent align="start">
                  <DropdownMenuItem onClick={() => onNavigate('dqr-service')}>
                    DQR Service
                  </DropdownMenuItem>
                  <DropdownMenuItem onClick={() => onNavigate('static-qr')}>
                    Static QR
                  </DropdownMenuItem>
                  <DropdownMenuItem onClick={() => onNavigate('edc-service')}>
                    EDC Service
                  </DropdownMenuItem>
                  <DropdownMenuItem onClick={() => onNavigate('payment-link')}>
                    Payment Link
                  </DropdownMenuItem>
                  <DropdownMenuItem onClick={() => onNavigate('collect-call')}>
                    Collect Call
                  </DropdownMenuItem>
                  <DropdownMenuItem onClick={() => onNavigate('payment-gateway')}>
                    Payment Gateway
                  </DropdownMenuItem>
                </DropdownMenuContent>
              </DropdownMenu>
              
              <Button variant="ghost" onClick={() => onNavigate('dashboard')}>
                About
              </Button>
            </nav>
          </div>

          <Button className="bg-cyan-500 hover:bg-cyan-600 text-white">
            Sign In
          </Button>
        </div>
      </div>
    </header>
  );
}
