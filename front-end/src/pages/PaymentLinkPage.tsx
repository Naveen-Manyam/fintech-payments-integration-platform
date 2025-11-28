import { useState } from 'react';
import { Card } from '../components/ui/card';
import { Button } from '../components/ui/button';
import { Input } from '../components/ui/input';
import { Label } from '../components/ui/label';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '../components/ui/tabs';
import { JsonResponse } from '../components/JsonResponse';

type TabName = 'create' | 'status' | 'cancel' | 'refund';

interface TabState {
  response: any | null;
}

export function PaymentLinkPage() {
  const [activeTab, setActiveTab] = useState<TabName>('create');
  const [tabStates, setTabStates] = useState<Record<TabName, TabState>>({
    create: { response: null },
    status: { response: null },
    cancel: { response: null },
    refund: { response: null },
  });

  // Form states
  const [createForm, setCreateForm] = useState({
    merchantId: '',
    amount: '',
    mobileNumber: '',
    message: '',
    storeId: '',
    provider: '',
  });
  const [statusForm, setStatusForm] = useState({
    merchantId: '',
    transactionId: '',
    provider: '',
  });
  const [cancelForm, setCancelForm] = useState({
    merchantId: '',
    transactionId: '',
    provider: '',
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

  const handleCreateSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const res = await fetch('/api/v1/paymentLink/getPaymentLink', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          merchantId: createForm.merchantId,
          amount: parseInt(createForm.amount, 10),
          mobileNumber: createForm.mobileNumber,
          message: createForm.message,
          storeId: createForm.storeId,
          provider: createForm.provider,
        }),
      });
      const data = await res.json();
      updateTabState('create', { response: data });
    } catch (error) {
      console.error('Error creating payment link:', error);
      updateTabState('create', { response: { success: false, message: 'An error occurred.' } });
    }
  };

  const handleStatusSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const res = await fetch('/api/v1/service/status', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ ...statusForm, serviceType: 'PAYMENT_LINK' }),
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
        body: JSON.stringify({ ...cancelForm, serviceType: 'PAYMENT_LINK' }),
      });
      const data = await res.json();
      updateTabState('cancel', { response: data });
    } catch (error) {
      console.error('Error canceling payment link:', error);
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
          serviceType: 'PAYMENT_LINK',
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
      <h1 className="text-[#0A2540] mb-8">Payment Link Service</h1>

      <Tabs value={activeTab} onValueChange={(value) => setActiveTab(value as TabName)} className="grid grid-cols-1 lg:grid-cols-4 gap-6">
        <Card className="lg:col-span-1 p-0 h-fit border border-gray-200" style={{ borderRadius: '12px' }}>
          <TabsList className="flex flex-col h-auto w-full bg-transparent p-2 gap-1">
            <TabsTrigger value="create" className="w-full justify-start rounded-full data-[state=active]:bg-[#0A2540] data-[state=active]:text-white px-6 py-3 text-left">
              Create Payment Link
            </TabsTrigger>
            <TabsTrigger value="status" className="w-full justify-start rounded-full data-[state=active]:bg-[#0A2540] data-[state=active]:text-white px-6 py-3 text-left">
              Check Status
            </TabsTrigger>
            <TabsTrigger value="cancel" className="w-full justify-start rounded-full data-[state=active]:bg-[#0A2540] data-[state=active]:text-white px-6 py-3 text-left">
              Cancel Payment Link
            </TabsTrigger>
            <TabsTrigger value="refund" className="w-full justify-start rounded-full data-[state=active]:bg-[#0A2540] data-[state=active]:text-white px-6 py-3 text-left">
              Refund Transaction
            </TabsTrigger>
          </TabsList>
        </Card>

        <div className="lg:col-span-3 space-y-6">
          <TabsContent value="create">
            <Card className="p-6 border border-gray-200" style={{ borderRadius: '12px' }}>
              <h2 className="text-[#0A2540] mb-6">Create Payment Link</h2>
              <form onSubmit={handleCreateSubmit} className="space-y-6">
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                  {/* Inputs */}
                  <div className="space-y-2">
                    <Label htmlFor="merchantId">Merchant ID</Label>
                    <Input id="merchantId" value={createForm.merchantId} onChange={(e) => setCreateForm({ ...createForm, merchantId: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: YOUR_MERCHANT_ID</p>
                  </div>
                  <div className="space-y-2">
                    <Label htmlFor="amount">Amount (in paisa)</Label>
                    <Input id="amount" type="text" inputMode="numeric" pattern="[0-9]*" value={createForm.amount} onChange={(e) => setCreateForm({ ...createForm, amount: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: 10000 (in paisa)</p>
                  </div>
                  <div className="space-y-2">
                    <Label htmlFor="mobileNumber">Mobile Number</Label>
                    <Input id="mobileNumber" value={createForm.mobileNumber} onChange={(e) => setCreateForm({ ...createForm, mobileNumber: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: 9876543210</p>
                  </div>
                  <div className="space-y-2">
                    <Label htmlFor="message">Message</Label>
                    <Input id="message" value={createForm.message} onChange={(e) => setCreateForm({ ...createForm, message: e.target.value })} />
                    <p className="text-sm text-gray-500 mt-1">Ex: Payment for services rendered</p>
                  </div>

                  <div className="space-y-2">
                    <Label htmlFor="storeId">Store ID</Label>
                    <Input id="storeId" value={createForm.storeId} onChange={(e) => setCreateForm({ ...createForm, storeId: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: YOUR_STORE_ID</p>
                  </div>

                  <div className="space-y-2">
                    <Label htmlFor="provider">Provider</Label>
                    <Input id="provider" value={createForm.provider} onChange={(e) => setCreateForm({ ...createForm, provider: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: YOUR_PROVIDER</p>
                  </div>
                </div>
                <Button type="submit" className="bg-[#00D2C3] hover:bg-[#00b8ab] text-white rounded-lg">Create Payment Link</Button>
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

          <TabsContent value="cancel">
            <Card className="p-6 border border-gray-200" style={{ borderRadius: '12px' }}>
              <h2 className="text-[#0A2540] mb-6">Cancel Payment Link</h2>
              <form onSubmit={handleCancelSubmit} className="space-y-6">
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                  <div className="space-y-2">
                    <Label htmlFor="cancelMerchantId">Merchant ID</Label>
                    <Input id="cancelMerchantId" value={cancelForm.merchantId} onChange={(e) => setCancelForm({ ...cancelForm, merchantId: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: YOUR_MERCHANT_ID</p>
                  </div>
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
                    <Label htmlFor="reason">Reason</Label>
                    <Input id="reason" value={cancelForm.reason} onChange={(e) => setCancelForm({ ...cancelForm, reason: e.target.value })} />
                    <p className="text-sm text-gray-500 mt-1">Ex: User requested cancellation</p>
                  </div>
                </div>
                <Button type="submit" className="bg-[#00D2C3] hover:bg-[#00b8ab] text-white rounded-lg">Cancel Payment Link</Button>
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
                    <Label htmlFor="refundMessage">Message</Label>
                    <Input id="refundMessage" value={refundForm.message} onChange={(e) => setRefundForm({ ...refundForm, message: e.target.value })} />
                    <p className="text-sm text-gray-500 mt-1">Ex: Partial refund due to error</p>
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