import React from 'react';
import { Card } from './ui/card';
import { PieChart, Pie, Cell, ResponsiveContainer, Legend, Tooltip } from 'recharts';
import { fetchStatistics } from '../utils/api';
import { usePolling } from '../hooks/usePolling';
import { Skeleton } from './ui/skeleton'; // Import Skeleton

const COLORS = {
  Success: '#4ade80', // Green
  Failed: '#f87171', // Red
  Pending: '#fbbf24', // Yellow
  // Add other statuses as needed
};

const CustomTooltip = ({ active, payload }: any) => {
  if (active && payload && payload.length) {
    const data = payload[0];
    const total = payload[0].payload.total || 0;
    const percentage = total > 0 ? ((data.value / total) * 100).toFixed(1) : '0.0';

    return (
      <div className="bg-white border border-gray-200 rounded-lg shadow-lg p-3">
        <p className="text-sm font-semibold text-gray-900">{data.name}</p>
        <p className="text-sm text-gray-600">
          Count: <span className="font-medium">{data.value.toLocaleString()}</span>
        </p>
        <p className="text-sm text-gray-600">
          Percentage: <span className="font-medium" style={{ color: data.payload.color }}>{percentage}%</span>
        </p>
      </div>
    );
  }
  return null;
};

export function TransactionDonutChart() {
  const fetchChartData = React.useCallback(async () => {
    const params = { duration: '24h' }; // Default to last 24 hours
    const data = await fetchStatistics('transaction-status-distribution', params);

    // Calculate total transactions
    const total = data.reduce((sum: number, item: { value: number }) => sum + item.value, 0);

    // Map fetched data with colors and total
    return data.map((item: { name: string; value: number }) => ({
      ...item,
      color: COLORS[item.name as keyof typeof COLORS] || '#cccccc', // Default color if not found
      total, // Add total to each item for percentage calculation
    }));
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
        <h3 className="text-gray-900 mb-2">Overall Transaction Status</h3>
        <p className="text-gray-700">Live Transaction Distribution</p>
      </div>
      
      <ResponsiveContainer width="100%" height={300}>
        <PieChart>
          <Pie
            data={chartData || []}
            cx="50%"
            cy="50%"
            innerRadius={80}
            outerRadius={120}
            paddingAngle={2}
            dataKey="value"
          >
            {(chartData || []).map((entry: any, index: number) => (
              <Cell key={`cell-${index}`} fill={entry.color} />
            ))}
          </Pie>
          <Tooltip content={<CustomTooltip />} />
          <Legend
            verticalAlign="bottom"
            height={36}
            formatter={(value, entry: any) => (
              <span className="text-sm font-medium" style={{ color: entry.color }}>
                {value}
              </span>
            )}
          />
        </PieChart>
      </ResponsiveContainer>
    </Card>
  );
}
