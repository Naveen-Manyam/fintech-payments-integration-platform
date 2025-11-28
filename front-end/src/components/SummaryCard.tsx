import { Card } from './ui/card';
import { LucideIcon } from 'lucide-react';

interface SummaryCardProps {
  title: string;
  value: string;
  subtitle?: string;
  icon: LucideIcon;
  iconColor: string;
  onClick?: () => void;
}

export function SummaryCard({ title, value, subtitle, icon: Icon, iconColor, onClick }: SummaryCardProps) {
  return (
    <Card 
      className="p-6 hover:shadow-lg transition-all cursor-pointer border border-gray-200"
      style={{ borderRadius: '12px' }}
      onClick={onClick}
    >
      <div className="flex items-start justify-between">
        <div className="flex-1">
          <p className="text-sm text-gray-600 mb-2">{title}</p>
          <p className="text-[#0A2540] mb-1">{value}</p>
          {subtitle && (
            <p className="text-sm text-gray-500">{subtitle}</p>
          )}
        </div>
        <div className={`p-3 rounded-lg ${iconColor}`}>
          <Icon className="h-6 w-6" />
        </div>
      </div>
    </Card>
  );
}
