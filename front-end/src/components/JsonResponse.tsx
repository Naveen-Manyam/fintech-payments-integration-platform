import { Card } from './ui/card';

interface JsonResponseProps {
  data: any;
  title?: string;
}

export function JsonResponse({ data, title = 'Response' }: JsonResponseProps) {
  return (
    <Card className="p-6 border border-gray-200" style={{ borderRadius: '12px' }}>
      <h4 className="text-[#0A2540] mb-4">{title}</h4>
      <pre className="bg-gray-50 p-4 rounded-lg overflow-auto max-h-96 text-sm">
        <code className="text-gray-800">
          {JSON.stringify(data, null, 2)}
        </code>
      </pre>
    </Card>
  );
}
