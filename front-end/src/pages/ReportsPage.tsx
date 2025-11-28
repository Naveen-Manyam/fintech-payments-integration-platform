import React, { useState, useEffect } from 'react';
import { Card } from '../components/ui/card';
import { PieChart, Pie, Cell, ResponsiveContainer, Legend, Tooltip } from 'recharts';
import { Skeleton } from '../components/ui/skeleton';

// Simple hashing function to get a color for a string
const stringToColor = (str: string) => {
  let hash = 0;
  for (let i = 0; i < str.length; i++) {
    hash = str.charCodeAt(i) + ((hash << 5) - hash);
  }
  let color = '#';
  for (let i = 0; i < 3; i++) {
    const value = (hash >> (i * 8)) & 0xFF;
    color += ('00' + value.toString(16)).substr(-2);
  }
  return color;
};

export function ReportsPage() {
  const [chartData, setChartData] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const fetchServiceDistribution = async () => {
      try {
        const response = await fetch('/api/v1/statistics/service-distribution');
        if (!response.ok) {
          throw new Error('Failed to fetch service distribution data');
        }
        const data = await response.json();
        const dataWithColors = data.map((item: { serviceType: string; transactionCount: number }) => ({
          name: item.serviceType.replace(/_/g, ' '),
          value: item.transactionCount,
          color: stringToColor(item.serviceType),
        }));
        setChartData(dataWithColors);
      } catch (err: any) {
        setError(err.message);
      } finally {
        setLoading(false);
      }
    };

    fetchServiceDistribution();
  }, []);

  if (loading) {
    return (
      <div className="max-w-7xl mx-auto">
        <Skeleton className="h-10 w-1/3 mb-8" />
        <Card className="p-6">
          <div className="mb-6">
            <Skeleton className="h-7 w-2/3 mb-2" />
            <Skeleton className="h-5 w-1/2" />
          </div>
          <Skeleton className="h-96 w-full" />
        </Card>
      </div>
    );
  }

  if (error) {
    return (
      <div className="p-8 text-center text-red-500">
        Error: {error}
      </div>
    );
  }

  return (
    <div className="max-w-7xl mx-auto">
      <h1 className="text-[#0A2540] mb-8">Service Distribution Report</h1>
      <Card className="p-6">
        <div className="mb-6">
          <h3 className="text-gray-900 mb-2">Transaction Count by Service Type</h3>
          <p className="text-gray-700">A breakdown of all transactions processed by each service.</p>
        </div>
        
        <ResponsiveContainer width="100%" height={400}>
          <PieChart>
            <Pie
              data={chartData}
              cx="50%"
              cy="50%"
              outerRadius={150}
              dataKey="value"
              labelLine={false}
              label={({ cx, cy, midAngle, innerRadius, outerRadius, percent, index }) => {
                const RADIAN = Math.PI / 180;
                const radius = innerRadius + (outerRadius - innerRadius) * 0.5;
                const x = cx + radius * Math.cos(-midAngle * RADIAN);
                const y = cy + radius * Math.sin(-midAngle * RADIAN);
                return (
                  <text x={x} y={y} fill="white" textAnchor={x > cx ? 'start' : 'end'} dominantBaseline="central">
                    {`${(percent * 100).toFixed(0)}%`}
                  </text>
                );
              }}
            >
              {chartData.map((entry, index) => (
                <Cell key={`cell-${index}`} fill={entry.color} />
              ))}
            </Pie>
            <Tooltip formatter={(value, name) => [value, name.charAt(0).toUpperCase() + name.slice(1).toLowerCase()]} />
            <Legend 
              verticalAlign="bottom" 
              height={36}
              formatter={(value) => <span className="text-sm text-gray-600">{value.charAt(0).toUpperCase() + value.slice(1).toLowerCase()}</span>}
            />
          </PieChart>
        </ResponsiveContainer>
      </Card>
    </div>
  );
}
