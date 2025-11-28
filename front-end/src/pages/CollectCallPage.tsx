import { useState } from 'react';
import { Card } from '../components/ui/card';
import { Button } from '../components/ui/button';
import { Input } from '../components/ui/input';
import { Label } from '../components/ui/label';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '../components/ui/tabs';
import { JsonResponse } from '../components/JsonResponse';

type TabName = 'initiate' | 'status' | 'cancel' | 'refund';

interface TabState {
  response: any | null;
}

export function CollectCallPage() {
  const [activeTab, setActiveTab] = useState<TabName>('initiate');
  const [tabStates, setTabStates] = useState<Record<TabName, TabState>>({
    initiate: { response: null },
    status: { response: null },
    cancel: { response: null },
    refund: { response: null },
  });

  // Form states
  const [initiateForm, setInitiateForm] = useState({
    merchantId: '',
    provider: '',
    amount: '',
    instrumentReference: '',
    storeId: '',
    instrumentType: 'MOBILE',
  });
  const [statusForm, setStatusForm] = useState({
    transactionId: '',
    merchantId: '',
    provider: '',
  });
  const [cancelForm, setCancelForm] = useState({
    transactionId: '',
    provider: '',
    merchantId: '',
    reason: '',
  });
  const [refundForm, setRefundForm] = useState({
    merchantId: '',
    originalTransactionId: '',
    merchantOrderId: '',
    amount: '',
    message: '',
    provider: '',
  });

  const updateTabState = (tabName: TabName, newState: Partial<TabState>) => {
    setTabStates(prev => ({
      ...prev,
      [tabName]: { ...prev[tabName], ...newState },
    }));
  };

  const handleInitiateSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const res = await fetch('/api/v1/collect/collect-call', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          merchantId: initiateForm.merchantId,
          provider: initiateForm.provider,
          amount: parseInt(initiateForm.amount, 10),
          instrumentType: initiateForm.instrumentType,
          instrumentReference: initiateForm.instrumentReference,
          storeId: initiateForm.storeId,
        }),
      });
      const data = await res.json();
      updateTabState('initiate', { response: data });
    } catch (error) {
      console.error('Error initiating collect call:', error);
      updateTabState('initiate', { response: { success: false, message: 'An error occurred.' } });
    }
  };

  const handleStatusSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const res = await fetch('/api/v1/service/status', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ ...statusForm, serviceType: 'COLLECT_CALL' }),
      });
      const data = await res.json();
      updateTabState('status', { response: data });
    } catch (error) {
      console.error('Error checking status:', error);
      updateTabState('status', { response: { success: false, message: 'An error occurred.' } });
    }
  };

  const handleCancelSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const res = await fetch('/api/v1/service/cancel', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ ...cancelForm, serviceType: 'COLLECT_CALL' }),
      });
      const data = await res.json();
      updateTabState('cancel', { response: data });
    } catch (error) {
      console.error('Error canceling transaction:', error);
      updateTabState('cancel', { response: { success: false, message: 'An error occurred.' } });
    }
  };

  const handleRefundSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const res = await fetch('/api/v1/service/refund', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          ...refundForm,
          amount: parseInt(refundForm.amount, 10),
          serviceType: 'COLLECT_CALL',
        }),
      });
      const data = await res.json();
      updateTabState('refund', { response: data });
    } catch (error) {
      console.error('Error processing refund:', error);
      updateTabState('refund', { response: { success: false, message: 'An error occurred.' } });
    }
  };

  const currentResponse = tabStates[activeTab]?.response;

  return (
    <div className="max-w-7xl mx-auto">
      <h1 className="text-[#0A2540] mb-8">Collect Call Service</h1>
      
      <Tabs value={activeTab} onValueChange={(value) => setActiveTab(value as TabName)} className="grid grid-cols-1 lg:grid-cols-4 gap-6">
        <Card className="lg:col-span-1 p-0 h-fit border border-gray-200" style={{ borderRadius: '12px' }}>
          <TabsList className="flex flex-col h-auto w-full bg-transparent p-2 gap-1">
            <TabsTrigger value="initiate" className="w-full justify-start rounded-full data-[state=active]:bg-[#0A2540] data-[state=active]:text-white px-6 py-3 text-left">
              Initiate Collect Call
            </TabsTrigger>
            <TabsTrigger value="status" className="w-full justify-start rounded-full data-[state=active]:bg-[#0A2540] data-[state=active]:text-white px-6 py-3 text-left">
              Check Status
            </TabsTrigger>
            <TabsTrigger value="cancel" className="w-full justify-start rounded-full data-[state=active]:bg-[#0A2540] data-[state=active]:text-white px-6 py-3 text-left">
              Cancel Transaction
            </TabsTrigger>
            <TabsTrigger value="refund" className="w-full justify-start rounded-full data-[state=active]:bg-[#0A2540] data-[state=active]:text-white px-6 py-3 text-left">
              Refund Transaction
            </TabsTrigger>
          </TabsList>
        </Card>

        <div className="lg:col-span-3 space-y-6">
          <TabsContent value="initiate">
            <Card className="p-6 border border-gray-200" style={{ borderRadius: '12px' }}>
              <h2 className="text-[#0A2540] mb-6">Initiate Collect Call</h2>
              <form onSubmit={handleInitiateSubmit} className="space-y-6">
                 <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                    <div className="space-y-2">
                        <Label htmlFor="merchantId">Merchant ID</Label>
                        <Input id="merchantId" value={initiateForm.merchantId} onChange={(e) => setInitiateForm({ ...initiateForm, merchantId: e.target.value })} required />
                        <p className="text-sm text-gray-500 mt-1">Ex: YOUR_MERCHANT_ID</p>
                    </div>
                    <div className="space-y-2">
                        <Label htmlFor="provider">Provider</Label>
                        <Input id="provider" value={initiateForm.provider} onChange={(e) => setInitiateForm({ ...initiateForm, provider: e.target.value })} required />
                        <p className="text-sm text-gray-500 mt-1">Ex: YOUR_PROVIDER</p>
                    </div>
                    <div className="space-y-2">
                        <Label htmlFor="amount">Amount (in paisa)</Label>
                        <Input id="amount" type="text" inputMode="numeric" pattern="[0-9]*" value={initiateForm.amount} onChange={(e) => setInitiateForm({ ...initiateForm, amount: e.target.value })} required />
                        <p className="text-sm text-gray-500 mt-1">Ex: 10000 (in paisa)</p>
                    </div>
                    <div className="space-y-2">
                        <Label htmlFor="instrumentType">Instrument Type</Label>
                        <select id="instrumentType" value={initiateForm.instrumentType} onChange={(e) => setInitiateForm({ ...initiateForm, instrumentType: e.target.value })} className="flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background file:border-0 file:bg-transparent file:text-sm file:font-medium placeholder:text-muted-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-50" required>
                          <option value="MOBILE">MOBILE</option>
                        </select>
                        <p className="text-sm text-gray-500 mt-1">Ex: MOBILE_TYPE</p>
                    </div>
                    <div className="space-y-2">
                        <Label htmlFor="instrumentReference">Instrument Reference (VPA/Mobile)</Label>
                        <Input id="instrumentReference" value={initiateForm.instrumentReference} onChange={(e) => setInitiateForm({ ...initiateForm, instrumentReference: e.target.value })} required />
                        <p className="text-sm text-gray-500 mt-1">Ex: 9876543210</p>
                    </div>
                    <div className="space-y-2">
                        <Label htmlFor="storeId">Store ID</Label>
                        <Input id="storeId" value={initiateForm.storeId} onChange={(e) => setInitiateForm({ ...initiateForm, storeId: e.target.value })} required />
                        <p className="text-sm text-gray-500 mt-1">Ex: YOUR_STORE_ID</p>
                    </div>
                </div>
                <Button type="submit" className="bg-[#00D2C3] hover:bg-[#00b8ab] text-white rounded-lg">Initiate Collect Call</Button>
              </form>
            </Card>
          </TabsContent>

          <TabsContent value="status">
            <Card className="p-6 border border-gray-200" style={{ borderRadius: '12px' }}>
                <h2 className="text-[#0A2540] mb-6">Check Transaction Status</h2>
                <form onSubmit={handleStatusSubmit} className="space-y-6">
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                        <div className="space-y-2">
                            <Label htmlFor="transactionId">Transaction ID</Label>
                            <Input id="transactionId" value={statusForm.transactionId} onChange={(e) => setStatusForm({ ...statusForm, transactionId: e.target.value })} required />
                            <p className="text-sm text-gray-500 mt-1">Ex: TRANSACTION_ID_123</p>
                        </div>
                        <div className="space-y-2">
                            <Label htmlFor="statusMerchantId">Merchant ID</Label>
                            <Input id="statusMerchantId" value={statusForm.merchantId} onChange={(e) => setStatusForm({ ...statusForm, merchantId: e.target.value })} required />
                            <p className="text-sm text-gray-500 mt-1">Ex: YOUR_MERCHANT_ID</p>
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

          <TabsContent value="cancel">
            <Card className="p-6 border border-gray-200" style={{ borderRadius: '12px' }}>
                <h2 className="text-[#0A2540] mb-6">Cancel Transaction</h2>
                <form onSubmit={handleCancelSubmit} className="space-y-6">
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                        <div className="space-y-2">
                            <Label htmlFor="cancelTransactionId">Transaction ID</Label>
                            <Input id="cancelTransactionId" value={cancelForm.transactionId} onChange={(e) => setCancelForm({ ...cancelForm, transactionId: e.target.value })} required />
                            <p className="text-sm text-gray-500 mt-1">Ex: TRANSACTION_ID_123</p>
                        </div>
                        <div className="space-y-2">
                            <Label htmlFor="cancelProvider">Provider</Label>
                            <Input id="cancelProvider" value={cancelForm.provider} onChange={(e) => setCancelForm({ ...cancelForm, provider: e.target.value })} required />
                            <p className="text-sm text-gray-500 mt-1">Ex: YOUR_PROVIDER</p>
                        </div>
                        <div className="space-y-2">
                            <Label htmlFor="cancelMerchantId">Merchant ID</Label>
                            <Input id="cancelMerchantId" value={cancelForm.merchantId} onChange={(e) => setCancelForm({ ...cancelForm, merchantId: e.target.value })} required />
                            <p className="text-sm text-gray-500 mt-1">Ex: YOUR_MERCHANT_ID</p>
                        </div>
                        <div className="space-y-2">
                            <Label htmlFor="reason">Reason</Label>
                            <Input id="reason" value={cancelForm.reason} onChange={(e) => setCancelForm({ ...cancelForm, reason: e.target.value })} />
                            <p className="text-sm text-gray-500 mt-1">Ex: User requested cancellation</p>
                        </div>
                    </div>
                    <Button type="submit" className="bg-[#00D2C3] hover:bg-[#00b8ab] text-white rounded-lg">Cancel Transaction</Button>
                </form>
            </Card>
          </TabsContent>

          <TabsContent value="refund">
            <Card className="p-6 border border-gray-200" style={{ borderRadius: '12px' }}>
                <h2 className="text-[#0A2540] mb-6">Refund Transaction</h2>
                <form onSubmit={handleRefundSubmit} className="space-y-6">
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                        <div className="space-y-2">
                            <Label htmlFor="refundMerchantId">Merchant ID</Label>
                            <Input id="refundMerchantId" value={refundForm.merchantId} onChange={(e) => setRefundForm({ ...refundForm, merchantId: e.target.value })} required />
                            <p className="text-sm text-gray-500 mt-1">Ex: YOUR_MERCHANT_ID</p>
                        </div>
                        <div className="space-y-2">
                            <Label htmlFor="originalTransactionId">Original Transaction ID</Label>
                            <Input id="originalTransactionId" value={refundForm.originalTransactionId} onChange={(e) => setRefundForm({ ...refundForm, originalTransactionId: e.target.value })} required />
                            <p className="text-sm text-gray-500 mt-1">Ex: ORIGINAL_TXN_ID_456</p>
                        </div>
                        <div className="space-y-2">
                            <Label htmlFor="merchantOrderId">Merchant Order ID</Label>
                            <Input id="merchantOrderId" value={refundForm.merchantOrderId} onChange={(e) => setRefundForm({ ...refundForm, merchantOrderId: e.target.value })} required />
                            <p className="text-sm text-gray-500 mt-1">Ex: ORDER_ID_789</p>
                        </div>
                        <div className="space-y-2">
                            <Label htmlFor="refundAmount">Amount (in paisa)</Label>
                            <Input id="refundAmount" type="text" inputMode="numeric" pattern="[0-9]*" value={refundForm.amount} onChange={(e) => setRefundForm({ ...refundForm, amount: e.target.value })} required />
                            <p className="text-sm text-gray-500 mt-1">Ex: 50 (in paisa)</p>
                        </div>
                        <div className="space-y-2">
                            <Label htmlFor="message">Message</Label>
                            <Input id="message" value={refundForm.message} onChange={(e) => setRefundForm({ ...refundForm, message: e.target.value })} />
                            <p className="text-sm text-gray-500 mt-1">Ex: Partial refund for return</p>
                        </div>
                        <div className="space-y-2">
                            <Label htmlFor="refundProvider">Provider</Label>
                            <Input id="refundProvider" value={refundForm.provider} onChange={(e) => setRefundForm({ ...refundForm, provider: e.target.value })} required />
                            <p className="text-sm text-gray-500 mt-1">Ex: YOUR_PROVIDER</p>
                        </div>
                    </div>
                    <Button type="submit" className="bg-[#00D2C3] hover:bg-[#00b8ab] text-white rounded-lg">Process Refund</Button>
                </form>
            </Card>
          </TabsContent>

          {currentResponse && <JsonResponse data={currentResponse} title="API Response" />}
        </div>
      </Tabs>
    </div>
  );
}