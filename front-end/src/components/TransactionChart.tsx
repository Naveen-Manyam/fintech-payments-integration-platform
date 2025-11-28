import React from 'react';
import { Card } from './ui/card';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, ResponsiveContainer, Tooltip } from 'recharts';
import { fetchStatistics } from '../utils/api';
import { usePolling } from '../hooks/usePolling';
import { Skeleton } from './ui/skeleton'; // Import Skeleton

export function TransactionChart() {
  const fetchChartData = React.useCallback(async () => {
    const params = { interval: 'hourly', duration: '24h' }; // Default to hourly, last 24 hours
    return await fetchStatistics('api-calls-time-series', params);
  }, []);

  const { data: chartData, loading, error } = usePolling(fetchChartData, 3600000);

  if (loading && !chartData) {
    return (
      <Card className="p-6">
        <div className="mb-6">
          <Skeleton className="h-6 w-1/2 mb-2" />
          <Skeleton className="h-4 w-1/3" />
        </div>
        <Skeleton className="h-64 w-full" />
      </Card>
    );
  }

  if (error) {
    return (
      <Card className="p-6 text-center text-red-500">
        Error: {error}
      </Card>
    );
  }
  return (
    <Card className="p-6">
      <div className="mb-6">
        <h3 className="text-gray-900 mb-2">API Calls per Service</h3>
        <div className="flex items-center gap-4 mt-4">
          <p className="text-gray-700">Total Requests in Last 24 Hours</p>
        </div>
        <div className="flex items-center gap-2 mt-2">
          <div className="w-3 h-3 bg-sky-400 rounded"></div>
          <span className="text-sm text-gray-600">Total API Calls (Last 24h)</span>
        </div>
      </div>
      
      <ResponsiveContainer width="100%" height={300}>
        <BarChart data={chartData || []}>
          <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
          <XAxis 
            dataKey="time" 
            stroke="#9ca3af"
            tick={{ fontSize: 12 }}
          />
          <YAxis 
            stroke="#9ca3af"
            tick={{ fontSize: 12 }}
          />
          <Tooltip 
            contentStyle={{ 
              backgroundColor: 'white', 
              border: '1px solid #e5e7eb',
              borderRadius: '8px'
            }}
          />
          <Bar dataKey="calls" fill="#38bdf8" radius={[4, 4, 0, 0]} />
        </BarChart>
      </ResponsiveContainer>
    </Card>
  );
}
