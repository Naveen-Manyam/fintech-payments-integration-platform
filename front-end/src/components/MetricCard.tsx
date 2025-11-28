import { Card } from './ui/card';
import { LucideIcon } from 'lucide-react';

interface MetricCardProps {
  label: string;
  value: string;
  successRate: string;
  icon: LucideIcon;
  color: string;
  onClick?: () => void;
}

export function MetricCard({ label, value, successRate, icon: Icon, color, onClick }: MetricCardProps) {
  return (
    <Card 
      className="p-6 hover:shadow-lg transition-shadow cursor-pointer"
      onClick={onClick}
    >
      <div className="flex items-start justify-between mb-4">
        <div className="flex-1">
          <p className="text-gray-600 text-sm mb-2">{label}</p>
          <p className="text-gray-900 mb-1">{value}</p>
        </div>
        <div className={`p-3 rounded-lg ${color}`}>
          <Icon className="h-6 w-6" />
        </div>
      </div>
    </Card>
  );
}
