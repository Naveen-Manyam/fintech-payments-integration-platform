import { useState } from 'react';
import { Card } from '../components/ui/card';
import { Button } from '../components/ui/button';
import { Input } from '../components/ui/input';
import { Label } from '../components/ui/label';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '../components/ui/tabs';
import { JsonResponse } from '../components/JsonResponse';

type TabName = 'init' | 'status';

interface TabState {
  response: any | null;
}

export function EdcPage() {
  const [activeTab, setActiveTab] = useState<TabName>('init');
  const [tabStates, setTabStates] = useState<Record<TabName, TabState>>({
    init: { response: null },
    status: { response: null },
  });

  // Form states
  const [initForm, setInitForm] = useState({
    merchantId: '',
    storeId: '',
    orderId: '',
    terminalId: '',
    amount: '',
    provider: '',
  });
  const [statusForm, setStatusForm] = useState({
    merchantId: '',
    transactionId: '',
    provider: '',
  });

  const updateTabState = (tabName: TabName, newState: Partial<TabState>) => {
    setTabStates(prev => ({
      ...prev,
      [tabName]: { ...prev[tabName], ...newState },
    }));
  };

  const handleInitSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const res = await fetch('/api/v1/edc/init', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          merchantId: initForm.merchantId,
          amount: parseInt(initForm.amount, 10),
          orderId: initForm.orderId,
          storeId: initForm.storeId,
          terminalId: initForm.terminalId,
          provider: initForm.provider,
        }),
      });
      const data = await res.json();
      updateTabState('init', { response: data });
    } catch (error) {
      console.error('Error initializing EDC transaction:', error);
      updateTabState('init', { response: { success: false, message: 'An error occurred.' } });
    }
  };

  const handleStatusSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const res = await fetch('/api/v1/edc/status', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(statusForm),
      });
      const data = await res.json();
      updateTabState('status', { response: data });
    } catch (error) {
      console.error('Error checking EDC status:', error);
      updateTabState('status', { response: { success: false, message: 'An error occurred.' } });
    }
  };

  const currentResponse = tabStates[activeTab]?.response;

  return (
    <div className="max-w-7xl mx-auto">
      <h1 className="text-[#0A2540] mb-8">EDC Service</h1>
      
      <Tabs value={activeTab} onValueChange={(value) => setActiveTab(value as TabName)} className="grid grid-cols-1 lg:grid-cols-4 gap-6">
        <Card className="lg:col-span-1 p-0 h-fit border border-gray-200" style={{ borderRadius: '12px' }}>
          <TabsList className="flex flex-col h-auto w-full bg-transparent p-2 gap-1">
            <TabsTrigger value="init" className="w-full justify-start rounded-full data-[state=active]:bg-[#0A2540] data-[state=active]:text-white px-6 py-3 text-left">
              Initialize Transaction
            </TabsTrigger>
            <TabsTrigger value="status" className="w-full justify-start rounded-full data-[state=active]:bg-[#0A2540] data-[state=active]:text-white px-6 py-3 text-left">
              Check Status
            </TabsTrigger>
          </TabsList>
        </Card>

        <div className="lg:col-span-3 space-y-6">
          <TabsContent value="init">
            <Card className="p-6 border border-gray-200" style={{ borderRadius: '12px' }}>
              <h2 className="text-[#0A2540] mb-6">Initialize EDC Transaction</h2>
              <form onSubmit={handleInitSubmit} className="space-y-6">
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                  {/* Inputs */}
                  <div className="space-y-2">
                    <Label htmlFor="merchantId">Merchant ID</Label>
                    <Input id="merchantId" value={initForm.merchantId} onChange={(e) => setInitForm({ ...initForm, merchantId: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: YOUR_MERCHANT_ID</p>
                  </div>
                  <div className="space-y-2">
                    <Label htmlFor="orderId">Order ID</Label>
                    <Input id="orderId" value={initForm.orderId} onChange={(e) => setInitForm({ ...initForm, orderId: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: ORDER_ID_123</p>
                  </div>
                  <div className="space-y-2">
                    <Label htmlFor="amount">Amount (in paisa)</Label>
                    <Input id="amount" type="text" inputMode="numeric" pattern="[0-9]*" value={initForm.amount} onChange={(e) => setInitForm({ ...initForm, amount: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: 10000 (in paisa)</p>
                  </div>
                  <div className="space-y-2">
                    <Label htmlFor="storeId">Store ID</Label>
                    <Input id="storeId" value={initForm.storeId} onChange={(e) => setInitForm({ ...initForm, storeId: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: YOUR_STORE_ID</p>
                  </div>
                  <div className="space-y-2">
                    <Label htmlFor="terminalId">Terminal ID</Label>
                    <Input id="terminalId" value={initForm.terminalId} onChange={(e) => setInitForm({ ...initForm, terminalId: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: YOUR_TERMINAL_ID</p>
                  </div>
                  <div className="space-y-2">
                    <Label htmlFor="provider">Provider</Label>
                    <Input id="provider" value={initForm.provider} onChange={(e) => setInitForm({ ...initForm, provider: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: YOUR_PROVIDER</p>
                  </div>
                </div>
                <Button type="submit" className="bg-[#00D2C3] hover:bg-[#00b8ab] text-white rounded-lg">Initialize Transaction</Button>
              </form>
            </Card>
          </TabsContent>

          <TabsContent value="status">
            <Card className="p-6 border border-gray-200" style={{ borderRadius: '12px' }}>
              <h2 className="text-[#0A2540] mb-6">Check Transaction Status</h2>
              <form onSubmit={handleStatusSubmit} className="space-y-6">
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                  <div className="space-y-2">
                    <Label htmlFor="statusMerchantId">Merchant ID</Label>
                    <Input id="statusMerchantId" value={statusForm.merchantId} onChange={(e) => setStatusForm({ ...statusForm, merchantId: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: YOUR_MERCHANT_ID</p>
                  </div>
                  <div className="space-y-2">
                    <Label htmlFor="transactionId">Transaction ID</Label>
                    <Input id="transactionId" value={statusForm.transactionId} onChange={(e) => setStatusForm({ ...statusForm, transactionId: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: TRANSACTION_ID_123</p>
                  </div>
                  <div className="space-y-2">
                    <Label htmlFor="statusProvider">Provider</Label>
                    <Input id="statusProvider" value={statusForm.provider} onChange={(e) => setStatusForm({ ...statusForm, provider: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: YOUR_PROVIDER</p>
                  </div>
                </div>
                <Button type="submit" className="bg-[#00D2C3] hover:bg-[#00b8ab] text-white rounded-lg">Check Status</Button>
              </form>
            </Card>
          </TabsContent>

          {currentResponse && <JsonResponse data={currentResponse} title="API Response" />}
        </div>
      </Tabs>
    </div>
  );
}