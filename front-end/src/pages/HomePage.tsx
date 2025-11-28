import { Button } from '../components/ui/button';
import { Card } from '../components/ui/card';
import { ArrowRight, Shield, Zap, Globe, TrendingUp, Users } from 'lucide-react';
import React from 'react';

type Page = 'home' | 'dashboard' | 'dqr' | 'static-qr' | 'edc' | 'payment-link' | 'collect-call' | 'signin' | 'signup' | 'about';

interface HomePageProps {
  onNavigate: (page: Page) => void;
}

export function HomePage({ onNavigate }: HomePageProps) {
  const features = [
    {
      icon: Shield,
      title: 'Bank-grade security',
      description: 'Enterprise-level encryption and PCI DSS compliance to protect every transaction.'
    },
    {
      icon: Zap,
      title: 'Lightning fast',
      description: 'Sub-second response times ensuring seamless payment experiences for your customers.'
    },
    {
      icon: Globe,
      title: 'Multi-provider',
      description: 'Connect with multiple payment providers through one unified API integration.'
    },
    {
      icon: TrendingUp,
      title: 'Scale effortlessly',
      description: 'Built to handle millions of transactions with 99.9% uptime guarantee.'
    },
    {
      icon: Users,
      title: 'Expert support',
      description: '24/7 dedicated support team and account manager for enterprise clients.'
    },
  ];

  return (
    <div className="relative overflow-hidden min-h-screen">
      {/* Background Image */}
      <div className="fixed inset-0 -z-10 w-screen h-screen bg-gradient-to-br from-[#0A2540] via-[#1e3a5f] to-[#00D2C3]">
        <picture className="w-full h-full">
          <source srcSet="/home.webp" type="image/webp" />
          <img
            src="/home.png"
            alt="Background"
            className="w-full h-full object-cover object-center absolute inset-0"
            style={{ minHeight: '100vh', minWidth: '100vw', filter: 'brightness(1.15)' }}
            loading="eager"
            fetchPriority="high"
          />
        </picture>
        {/* Overall brightness overlay */}
        <div className="absolute inset-0 bg-white/10 pointer-events-none"></div>
        {/* Lightening overlay for dark violet area on top-right */}
        <div className="absolute inset-0 bg-gradient-to-bl from-white/50 via-transparent to-transparent pointer-events-none"></div>
      </div>

      <div className="space-y-24 pb-24">
        {/* Hero Section */}
        <section className="pt-24 pb-16 px-4 relative">
          <div className="max-w-6xl mx-auto text-center">
            <h1 className="text-black mb-6 text-6xl leading-tight max-w-4xl mx-auto font-bold">
              Modern payment infrastructure for ambitious businesses
            </h1>
            <p className="text-xl text-black mb-10 max-w-3xl mx-auto leading-relaxed">
              Accept payments seamlessly with our unified API platform. Built for developers,
              designed for businesses, and trusted by thousands of merchants across India.
            </p>
            <div className="flex items-center justify-center">
              <Button
                onClick={() => onNavigate('signup')}
                className="bg-gradient-to-r from-[#00D2C3] to-[#00b8ab] hover:from-[#00b8ab] hover:to-[#00D2C3] text-white rounded-lg px-10 py-7 text-lg shadow-2xl hover:shadow-[#00D2C3]/50 transition-all transform hover:scale-105"
              >
                Get started free <ArrowRight className="ml-2 h-5 w-5" />
              </Button>
            </div>
          </div>
        </section>



        {/* Features Section */}
        <section className="px-4">
          <div className="max-w-6xl mx-auto">
            <div className="text-center mb-16">
              <h2 className="text-black mb-4 text-4xl font-bold">Built for the modern economy</h2>
              <p className="text-black text-xl max-w-2xl mx-auto">
                Everything you need to accept, process, and manage payments at scale
              </p>
            </div>
            
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-5 gap-8 max-w-7xl mx-auto">
              {features.map((feature, index) => (
                <Card 
                  key={index} 
                  className="p-8 border-2 border-gray-200/50 bg-white/80 backdrop-blur-sm hover:shadow-2xl hover:border-[#00D2C3]/30 transition-all hover:-translate-y-2 group"
                  style={{ borderRadius: '16px' }}
                >
                  <div className="flex flex-col items-start gap-4">
                    <div className="p-4 bg-gradient-to-br from-[#00D2C3]/10 to-[#0A2540]/5 rounded-xl group-hover:scale-110 transition-transform">
                      <feature.icon className="h-7 w-7 text-[#00D2C3]" />
                    </div>
                    <div>
                      <h4 className="text-black mb-2 font-bold">{feature.title}</h4>
                      <p className="text-black text-sm leading-relaxed">{feature.description}</p>
                    </div>
                  </div>
                </Card>
              ))}
            </div>
          </div>
        </section>



        {/* CTA Section */}
        <section className="px-4">
          <div className="max-w-4xl mx-auto text-center">
            <h2 className="text-black mb-6 text-4xl font-bold">Ready to transform your payments?</h2>
            <p className="text-black text-xl mb-10 max-w-2xl mx-auto">
              Join thousands of businesses that trust FinxBridge for their payment infrastructure
            </p>
            <div className="flex items-center justify-center">
              <Button
                onClick={() => onNavigate('signup')}
                className="bg-gradient-to-r from-[#00D2C3] to-[#00b8ab] hover:from-[#00b8ab] hover:to-[#00D2C3] text-white rounded-lg px-10 py-7 text-lg shadow-2xl hover:shadow-[#00D2C3]/50 transition-all"
              >
                Start now - It's free
              </Button>
            </div>
          </div>
        </section>
      </div>
    </div>
  );
}