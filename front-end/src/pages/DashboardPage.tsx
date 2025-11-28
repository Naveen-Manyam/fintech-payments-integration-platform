import React, { useState, useEffect } from 'react';
import { SummaryCard } from '../components/SummaryCard';
import { Card } from '../components/ui/card';
import { QrCode, CreditCard, Link2, Phone } from 'lucide-react';
import { fetchStatistics } from '../utils/api';
import { usePolling } from '../hooks/usePolling';
import { TransactionChart } from '../components/TransactionChart';
import { TransactionDonutChart } from '../components/TransactionDonutChart';
import { Skeleton } from '../components/ui/skeleton';

type Page = 'home' | 'dashboard' | 'dqr' | 'static-qr' | 'edc' | 'payment-link' | 'collect-call' | 'signin' | 'signup';

interface DashboardPageProps {
  onNavigate: (page: Page) => void;
}

interface ServiceStats {
  title: string;
  value: string;
  subtitle: string;
  icon: any; // LucideIcon type
  iconColor: string;
  onClick: () => void;
}

// Helper to format large numbers
const formatNumber = (num: number): string => {
  if (num >= 1_000_000_000) return (num / 1_000_000_000).toFixed(1) + 'B';
  if (num >= 1_000_000) return (num / 1_000_000).toFixed(1) + 'M';
  if (num >= 1_000) return (num / 1_000).toFixed(1) + 'K';
  return num.toString();
};

const formatCurrency = (num: number): string => {
    const inCrores = num / 10_000_000; // a paisa to crore
    if (inCrores >= 1) {
        return `₹${inCrores.toFixed(0)}Cr+`;
    }
    return `₹${(num).toLocaleString()}`;
};

const baseServices = [
  { title: 'Dynamic QR Service', icon: QrCode, iconColor: 'bg-blue-100 text-blue-600', onClick: (navigate: Function) => navigate('dqr'), serviceType: 'DYNAMIC_QR' },
  { title: 'Static QR Service', icon: QrCode, iconColor: 'bg-purple-100 text-purple-600', onClick: (navigate: Function) => navigate('static-qr'), serviceType: 'STATIC_QR' },
  { title: 'EDC Service', icon: CreditCard, iconColor: 'bg-cyan-100 text-cyan-600', onClick: (navigate: Function) => navigate('edc'), serviceType: 'EDC' },
  { title: 'Payment Link', icon: Link2, iconColor: 'bg-green-100 text-green-600', onClick: (navigate: Function) => navigate('payment-link'), serviceType: 'PAYMENT_LINK' },
  { title: 'Collect Call Service', icon: Phone, iconColor: 'bg-pink-100 text-pink-600', onClick: (navigate: Function) => navigate('collect-call'), serviceType: 'COLLECT_CALL' },
];

export function DashboardPage({ onNavigate }: DashboardPageProps) {
  const [statsData, setStatsData] = useState([
    { value: '0', label: 'Transactions/Month' },
    { value: '0', label: 'Active Merchants' },
    { value: '₹0', label: 'Monthly Volume' },
]);
const [loadingStats, setLoadingStats] = useState(true);

useEffect(() => {
const fetchHomepageStats = async () => {
    try {
        setLoadingStats(true);
        const response = await fetch('/api/v1/statistics/homepage-summary');
        if (!response.ok) {
            throw new Error('Failed to fetch stats');
        }
        const data = await response.json();
        
        setStatsData([
            { value: `${formatNumber(data.monthlyTransactionCount)}+`, label: 'Transactions/Month' },
            { value: `${formatNumber(data.activeMerchants)}+`, label: 'Active Merchants' },
            { value: formatCurrency(data.monthlyVolume), label: 'Monthly Volume' },
        ]);
    } catch (error) {
        console.error("Error fetching homepage stats:", error);
        // Keep initial or error state for stats
    } finally {
        setLoadingStats(false);
    }
};
fetchHomepageStats();
}, []);
  const fetchAllServiceStats = React.useCallback(async () => {
    return Promise.all(
      baseServices.map(async (service) => {
        const params = { duration: '24h', serviceType: service.serviceType };
        const data = await fetchStatistics('transaction-status-distribution', params);

        let totalTransactions = 0;
        let successfulTransactions = 0;

        data.forEach((item: { name: string; value: number }) => {
          totalTransactions += item.value;
          if (item.name === 'Success') {
            successfulTransactions = item.value;
          }
        });

        const value = totalTransactions.toLocaleString(); // Format with commas

        return {
          ...service,
          value,
          onClick: () => service.onClick(onNavigate),
        };
      })
    );
  }, [onNavigate]);

  const { data: serviceData, loading, error } = usePolling(fetchAllServiceStats, 3600000);

  if (error) {
    return (
      <div className="relative p-8 text-center text-red-500">
        Error: {error}
      </div>
    );
  }

  return (
    <div className="relative">
      {/* Background */}
      <div className="fixed inset-0 -z-10">
        <div className="absolute inset-0 bg-gradient-to-br from-[#F6F9FC] via-white to-[#F6F9FC]"></div>
        <div className="absolute top-0 left-1/4 w-96 h-96 bg-[#00D2C3]/10 rounded-full blur-3xl animate-blob"></div>
        <div className="absolute top-1/3 right-1/4 w-96 h-96 bg-[#0A2540]/5 rounded-full blur-3xl animate-blob animation-delay-2000"></div>
      </div>

      <div className="space-y-8">
        <div>
          <h1 className="text-[#0A2540] mb-2">Payment Solutions Dashboard</h1>
          <p className="text-gray-600 text-lg">Manage all your payment services in one place</p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {loading && !serviceData ? (
            Array.from({ length: baseServices.length }).map((_, index) => (
              <Card key={index} className="p-6 border border-gray-200" style={{ borderRadius: '12px' }}>
                  <div className="flex items-start justify-between">
                      <div className="flex-1 space-y-2">
                          <Skeleton className="h-5 w-3/4" />
                          <Skeleton className="h-8 w-1/2" />
                      </div>
                      <div className="p-3 rounded-lg bg-gray-200">
                          <Skeleton className="h-6 w-6" />
                      </div>
                  </div>
              </Card>
            ))
          ) : (
            (serviceData || []).map((service, index) => (
              <SummaryCard key={index} {...service} />
            ))
          )}
        </div>

        {/* Charts Section */}
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mt-8">
          <TransactionChart />
          <TransactionDonutChart />
        </div>

        <h2 className="text-[#0A2540] mb-4">Platform Overview</h2>

        {/* Stats Section */}
        <div className="mt-8">
          <div className="flex justify-between gap-6">
            {loadingStats ? (
              Array.from({ length: 3 }).map((_, index) => (
                <Card key={index} className="p-6 border border-gray-200 flex-1" style={{ borderRadius: '12px' }}>
                  <div className="flex flex-col items-center justify-center space-y-2">
                    <Skeleton className="h-9 w-24 rounded-md" />
                    <Skeleton className="h-5 w-32 rounded-md" />
                  </div>
                </Card>
              ))
            ) : (
              statsData.map((stat, index) => (
                <Card key={index} className="p-6 border border-gray-200 flex-1" style={{ borderRadius: '12px' }}>
                  <div className="flex flex-col items-center justify-center">
                    <div className="bg-gradient-to-r from-[#00D2C3] to-[#0A2540] bg-clip-text text-transparent text-4xl mb-2">
                      {stat.value}
                    </div>
                    <p className="text-sm text-gray-600">{stat.label}</p>
                  </div>
                </Card>
              ))
            )}
          </div>
        </div>

      </div>
    </div>
  );
}