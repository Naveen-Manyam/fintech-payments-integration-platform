import React, { useState, useEffect } from 'react';
import { MetricCard } from './MetricCard';
import { TransactionChart } from './TransactionChart';
import { TransactionDonutChart } from './TransactionDonutChart';
import { Smartphone, CreditCard, Link2, Phone, Wallet, QrCode } from 'lucide-react';
import { fetchStatistics } from '../utils/api';
import { Skeleton } from './ui/skeleton'; // Import Skeleton component

type Screen = 'dashboard' | 'dqr-service' | 'static-qr' | 'edc-service' | 'payment-link' | 'collect-call' | 'payment-gateway';

interface DashboardProps {
  onNavigate: (screen: Screen) => void;
}

interface MetricStats {
  label: string;
  value: string;
  successRate: string;
  icon: any; // LucideIcon type
  color: string;
  onClick: () => void;
}

export function Dashboard({ onNavigate }: DashboardProps) {
  const [metricsData, setMetricsData] = useState<MetricStats[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const baseMetrics = [
    { label: 'Static QR', icon: QrCode, color: 'bg-blue-100 text-blue-600', onClick: () => onNavigate('static-qr'), serviceType: 'STATIC_QR' },
    { label: 'EDC Service', icon: CreditCard, color: 'bg-cyan-100 text-cyan-600', onClick: () => onNavigate('edc-service'), serviceType: 'EDC' },
    { label: 'Payment Link', icon: Link2, color: 'bg-gray-100 text-gray-600', onClick: () => onNavigate('payment-link'), serviceType: 'PAYMENT_LINK' },
    { label: 'Collect Call', icon: Phone, color: 'bg-pink-100 text-pink-600', onClick: () => onNavigate('collect-call'), serviceType: 'COLLECT_CALL' },
    { label: 'Payment Gateway', icon: Wallet, color: 'bg-red-100 text-red-600', onClick: () => onNavigate('payment-gateway'), serviceType: 'PAYMENT_GATEWAY' }, // Assuming a serviceType for Payment Gateway
  ];

  useEffect(() => {
    const fetchAllMetrics = async () => {
      try {
        const fetchedStats: MetricStats[] = await Promise.all(
          baseMetrics.map(async (metric) => {
            const params = { duration: '24h', serviceType: metric.serviceType };
            const data = await fetchStatistics('transaction-status-distribution', params);

            let totalTransactions = 0;
            let successfulTransactions = 0;

            data.forEach((item: { name: string; value: number }) => {
              totalTransactions += item.value;
              if (item.name === 'Success') {
                successfulTransactions = item.value;
              }
            });

            const successRate = totalTransactions > 0 
                                ? ((successfulTransactions / totalTransactions) * 100).toFixed(0) + '%'
                                : '0%';
            const value = totalTransactions.toLocaleString(); // Format with commas

            return {
              ...metric,
              value,
              successRate,
            };
          })
        );
        setMetricsData(fetchedStats);
      } catch (err: any) {
        setError(err.message);
      } finally {
        setLoading(false);
      }
    };

    fetchAllMetrics();
  }, []);

  if (loading) {
    return (
      <div className="space-y-8 p-8">
        <h1 className="text-gray-900 mb-8">Dashboard</h1>
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {Array.from({ length: baseMetrics.length }).map((_, index) => (
            <div key={index} className="flex flex-col space-y-3 rounded-xl border p-4">
              <Skeleton className="h-4 w-1/3" />
              <div className="space-y-2">
                <Skeleton className="h-8 w-2/3" />
                <Skeleton className="h-4 w-1/2" />
              </div>
            </div>
          ))}
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="space-y-8 p-8 text-center text-red-500">
        Error: {error}
      </div>
    );
  }

  return (
    <div className="space-y-8">
      <div>
        <h1 className="text-gray-900 mb-8">Dashboard</h1>
      </div>

      {/* Metrics Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {metricsData.map((metric, index) => (
          <MetricCard key={index} {...metric} />
        ))}
      </div>

      {/* Charts Section */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <TransactionChart />
        <TransactionDonutChart />
      </div>
    </div>
  );
}
