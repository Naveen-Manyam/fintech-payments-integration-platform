import { useState, useRef, useEffect } from 'react';
import { Button } from './ui/button';
import { ChevronDown, LogOut, User } from 'lucide-react';

type Page = 'home' | 'dashboard' | 'dqr' | 'static-qr' | 'edc' | 'payment-link' | 'collect-call' | 'signin' | 'signup' | 'reports';

interface NavigationBarProps {
  currentPage: Page;
  onNavigate: (page: Page) => void;
  isAuthenticated: boolean;
  user: { name: string; email: string } | null;
  onSignOut: () => void;
}

export function NavigationBar({ currentPage, onNavigate, isAuthenticated, user, onSignOut }: NavigationBarProps) {
  const [isDropdownOpen, setIsDropdownOpen] = useState(false);
  const [isUserMenuOpen, setIsUserMenuOpen] = useState(false);
  const dropdownRef = useRef<HTMLDivElement>(null);
  const userMenuRef = useRef<HTMLDivElement>(null);

  const handleProductClick = (page: Page) => {
    onNavigate(page);
    setIsDropdownOpen(false);
  };

  useEffect(() => {
    function handleClickOutside(event: MouseEvent) {
      if (dropdownRef.current && !dropdownRef.current.contains(event.target as Node)) {
        setIsDropdownOpen(false);
      }
      if (userMenuRef.current && !userMenuRef.current.contains(event.target as Node)) {
        setIsUserMenuOpen(false);
      }
    }

    document.addEventListener("mousedown", handleClickOutside);
    return () => {
      document.removeEventListener("mousedown", handleClickOutside);
    };
  }, [dropdownRef, userMenuRef]);

  return (
    <header className="bg-transparent backdrop-blur-md border-b border-gray-200/30 relative z-50 sticky top-0">
      <div className="container mx-auto px-4">
        <div className="flex items-center justify-between h-16">
          <div className="flex items-center gap-8 -ml-20">
            <button
              onClick={() => onNavigate(isAuthenticated ? 'dashboard' : 'home')}
              className="flex items-center gap-2 hover:opacity-80 transition-opacity"
            >
              <img src="/FinxBridgelogo.png" alt="FinxBridge Logo" className="h-8 w-auto" />
            </button>
          </div>
          
          <nav className="flex items-center gap-4">
            {isAuthenticated && (
                <>
                  <Button
                    variant="ghost"
                    onClick={() => onNavigate('dashboard')}
                    className={currentPage === 'home' ? "text-white font-bold hover:text-[#00D2C3]" : "text-[#0A2540] hover:text-[#00D2C3] hover:bg-gray-50"}
                  >
                    Dashboard
                  </Button>
                  {/* Products Dropdown */}
                  <div className="relative" ref={dropdownRef}>
                    <Button
                      variant="ghost"
                      className={currentPage === 'home' ? "gap-2 text-white font-bold hover:text-[#00D2C3]" : "gap-2 text-[#0A2540] hover:text-[#00D2C3] hover:bg-gray-50"}
                      onClick={() => setIsDropdownOpen(!isDropdownOpen)}
                    >
                      Products <ChevronDown className="h-4 w-4" />
                    </Button>
                    
                    {isDropdownOpen && (
                      <div 
                        className="absolute top-full left-0 mt-2 w-64 bg-white/95 backdrop-blur-lg border border-gray-200/50 rounded-xl shadow-xl py-2 z-50"
                      >
                        <button
                          onClick={() => handleProductClick('dqr')}
                          className="w-full text-left px-4 py-3 hover:bg-gradient-to-r hover:from-[#00D2C3]/10 hover:to-transparent text-[#0A2540] transition-all"
                        >
                          <div className="font-medium">Dynamic QR Service</div>
                          <div className="text-xs text-gray-600">Generate unique QR codes</div>
                        </button>
                        <button
                          onClick={() => handleProductClick('static-qr')}
                          className="w-full text-left px-4 py-3 hover:bg-gradient-to-r hover:from-[#00D2C3]/10 hover:to-transparent text-[#0A2540] transition-all"
                        >
                          <div className="font-medium">Static QR Service</div>
                          <div className="text-xs text-gray-600">Permanent QR codes for stores</div>
                        </button>
                        <button
                          onClick={() => handleProductClick('edc')}
                          className="w-full text-left px-4 py-3 hover:bg-gradient-to-r hover:from-[#00D2C3]/10 hover:to-transparent text-[#0A2540] transition-all"
                        >
                          <div className="font-medium">EDC Service</div>
                          <div className="text-xs text-gray-600">Physical terminal payments</div>
                        </button>
                        <button
                          onClick={() => handleProductClick('payment-link')}
                          className="w-full text-left px-4 py-3 hover:bg-gradient-to-r hover:from-[#00D2C3]/10 hover:to-transparent text-[#0A2540] transition-all"
                        >
                          <div className="font-medium">Payment Link</div>
                          <div className="text-xs text-gray-600">Send payment requests via SMS</div>
                        </button>
                        <button
                          onClick={() => handleProductClick('collect-call')}
                          className="w-full text-left px-4 py-3 hover:bg-gradient-to-r hover:from-[#00D2C3]/10 hover:to-transparent text-[#0A2540] transition-all"
                        >
                          <div className="font-medium">Collect Call Service</div>
                          <div className="text-xs text-gray-600">UPI collect requests</div>
                        </button>
                      </div>
                    )}
                  </div>
                </>
              )}
              <Button
                variant="ghost"
                onClick={() => onNavigate('reports')}
                className={currentPage === 'home' ? "text-white font-bold hover:text-[#00D2C3]" : "text-[#0A2540] hover:text-[#00D2C3] hover:bg-gray-50"}
              >
                Reports
              </Button>
            <Button
              variant="ghost"
              onClick={() => window.open('https://finxbridge.com/about/', '_blank')}
              className={currentPage === 'home' ? "text-white font-bold hover:text-[#00D2C3]" : "text-[#0A2540] hover:text-[#00D2C3] hover:bg-gray-50"}
            >
              About
            </Button>

            <Button
              variant="ghost"
              onClick={() => window.open('https://finxbridge.com/contact-us/', '_blank')}
              className={currentPage === 'home' ? "text-white font-bold hover:text-[#00D2C3]" : "text-[#0A2540] hover:text-[#00D2C3] hover:bg-gray-50"}
            >
              Contact Us
            </Button>

            {isAuthenticated && user ? (
              <div className="relative" ref={userMenuRef}>
                <Button
                  variant="ghost"
                  className="gap-2 text-[#0A2540] hover:bg-gray-50"
                  onClick={() => setIsUserMenuOpen(!isUserMenuOpen)}
                >
                  <User className="h-4 w-4" />
                  {user.name}
                  <ChevronDown className="h-4 w-4" />
                </Button>
                
                {isUserMenuOpen && (
                  <div className="absolute top-full right-0 mt-2 w-56 bg-white/95 backdrop-blur-lg border border-gray-200/50 rounded-xl shadow-xl py-2 z-50">
                    <div className="px-4 py-2 border-b border-gray-200">
                      <p className="text-sm font-medium text-[#0A2540]">{user.name}</p>
                      <p className="text-xs text-gray-600">{user.email}</p>
                    </div>
                    <button
                      onClick={() => {
                        setIsUserMenuOpen(false);
                        onSignOut();
                      }}
                      className="w-full text-left px-4 py-2 hover:bg-gray-100 text-red-600 transition-colors flex items-center gap-2"
                    >
                      <LogOut className="h-4 w-4" />
                      Sign Out
                    </button>
                  </div>
                )}
              </div>
            ) : (
              <div className="flex items-center gap-2">
                <Button
                  onClick={() => onNavigate('signin')}
                  variant="ghost"
                  className={currentPage === 'home' ? "text-white font-bold hover:text-[#00D2C3]" : "text-[#0A2540] hover:text-[#00D2C3] hover:bg-gray-50"}
                >
                  Sign In
                </Button>
                <Button
                  onClick={() => onNavigate('signup')}
                  className="bg-gradient-to-r from-[#00D2C3] to-[#00b8ab] hover:from-[#00b8ab] hover:to-[#00D2C3] text-white rounded-full px-6 shadow-lg hover:shadow-xl transition-all"
                >
                  Sign Up
                </Button>
              </div>
            )}
          </nav>
        </div>
      </div>
    </header>
  );
}
