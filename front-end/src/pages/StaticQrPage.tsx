import { useState } from 'react';
import { Card } from '../components/ui/card';
import { Button } from '../components/ui/button';
import { Input } from '../components/ui/input';
import { Label } from '../components/ui/label';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '../components/ui/tabs';
import { JsonResponse } from '../components/JsonResponse';

type TabName = 'list' | 'metadata';

interface TabState {
  response: any | null;
}

export function StaticQrPage() {
  const [activeTab, setActiveTab] = useState<TabName>('list');
  const [tabStates, setTabStates] = useState<Record<TabName, TabState>>({
    list: { response: null },
    metadata: { response: null },
  });

  // Form states
  const [listForm, setListForm] = useState({
    provider: '',
    size: '',
    merchantId: '',
    storeId: '',
  });
  const [metadataForm, setMetadataForm] = useState({
    merchantId: '',
    provider: '',
    phonepeTransactionId: '',
    schemaVersionNumber: '',
    metadataKey: '',
    metadataValue: '',
  });

  const updateTabState = (tabName: TabName, newState: Partial<TabState>) => {
    setTabStates(prev => ({
      ...prev,
      [tabName]: { ...prev[tabName], ...newState },
    }));
  };

  const handleListSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const payload: any = {
        provider: listForm.provider,
        size: parseInt(listForm.size, 10),
        merchantId: listForm.merchantId,
        storeId: listForm.storeId,
      };

      const res = await fetch('/api/v1/static-qr/transaction/list', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });
      const data = await res.json();
      updateTabState('list', { response: data });
    } catch (error) {
      console.error('Error fetching transaction list:', error);
      updateTabState('list', { response: { success: false, message: 'An error occurred.' } });
    }
  };

  const handleMetadataSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const metadataPayload: Record<string, string> = {};
      if (metadataForm.metadataKey && metadataForm.metadataValue) {
        metadataPayload[metadataForm.metadataKey] = metadataForm.metadataValue;
      }

      const res = await fetch('/api/v1/static-qr/transaction/metadata', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          merchantId: metadataForm.merchantId,
          provider: metadataForm.provider,
          phonepeTransactionId: metadataForm.phonepeTransactionId,
          schemaVersionNumber: metadataForm.schemaVersionNumber,
          metadata: metadataPayload,
        }),
      });
      const data = await res.json();
      updateTabState('metadata', { response: data });
    } catch (error) {
      console.error('Error fetching transaction metadata:', error);
      updateTabState('metadata', { response: { success: false, message: 'An error occurred.' } });
    }
  };

  const currentResponse = tabStates[activeTab]?.response;

  return (
    <div className="max-w-7xl mx-auto">
      <h1 className="text-[#0A2540] mb-8">Static QR Service</h1>

      <Tabs value={activeTab} onValueChange={(value) => setActiveTab(value as TabName)} className="grid grid-cols-1 lg:grid-cols-4 gap-6">
        <Card className="lg:col-span-1 p-0 h-fit border border-gray-200" style={{ borderRadius: '12px' }}>
          <TabsList className="flex flex-col h-auto w-full bg-transparent p-2 gap-1">
            <TabsTrigger value="list" className="w-full justify-start rounded-full data-[state=active]:bg-[#0A2540] data-[state=active]:text-white px-6 py-3 text-left">
              Transaction List
            </TabsTrigger>
            <TabsTrigger value="metadata" className="w-full justify-start rounded-full data-[state=active]:bg-[#0A2540] data-[state=active]:text-white px-6 py-3 text-left">
              Transaction Metadata
            </TabsTrigger>
          </TabsList>
        </Card>

        <div className="lg:col-span-3 space-y-6">
          <TabsContent value="list">
            <Card className="p-6 border border-gray-200" style={{ borderRadius: '12px' }}>
              <h2 className="text-[#0A2540] mb-6">Get Transaction List</h2>
              <form onSubmit={handleListSubmit} className="space-y-6">
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                  <div className="space-y-2">
                    <Label htmlFor="provider">Provider</Label>
                    <Input id="provider" value={listForm.provider} onChange={(e) => setListForm({ ...listForm, provider: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: FINXBRIDGEPROVIDER</p>
                  </div>
                  <div className="space-y-2">
                    <Label htmlFor="size">Size</Label>
                    <Input id="size" type="number" value={listForm.size} onChange={(e) => setListForm({ ...listForm, size: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: 10</p>
                  </div>
                  <div className="space-y-2">
                    <Label htmlFor="merchantId">Merchant ID</Label>
                    <Input id="merchantId" value={listForm.merchantId} onChange={(e) => setListForm({ ...listForm, merchantId: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: FINXBRIDGEUAT</p>
                  </div>
                  <div className="space-y-2">
                    <Label htmlFor="storeId">Store ID</Label>
                    <Input id="storeId" value={listForm.storeId} onChange={(e) => setListForm({ ...listForm, storeId: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: teststore1</p>
                  </div>

                </div>
                <Button type="submit" className="bg-[#00D2C3] hover:bg-[#00b8ab] text-white rounded-lg">Get Transactions</Button>
              </form>
            </Card>
          </TabsContent>

          <TabsContent value="metadata">
            <Card className="p-6 border border-gray-200" style={{ borderRadius: '12px' }}>
              <h2 className="text-[#0A2540] mb-6">Get Transaction Metadata</h2>
              <form onSubmit={handleMetadataSubmit} className="space-y-6">
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                  <div className="space-y-2">
                    <Label htmlFor="metaMerchantId">Merchant ID</Label>
                    <Input id="metaMerchantId" value={metadataForm.merchantId} onChange={(e) => setMetadataForm({ ...metadataForm, merchantId: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: FINXBRIDGEUAT</p>
                  </div>
                  <div className="space-y-2">
                    <Label htmlFor="metaProvider">Provider</Label>
                    <Input id="metaProvider" value={metadataForm.provider} onChange={(e) => setMetadataForm({ ...metadataForm, provider: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: FINXBRIDGEPROVIDER</p>
                  </div>
                  <div className="space-y-2">
                    <Label htmlFor="phonepeTransactionId">PhonePe Transaction ID</Label>
                    <Input id="phonepeTransactionId" value={metadataForm.phonepeTransactionId} onChange={(e) => setMetadataForm({ ...metadataForm, phonepeTransactionId: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: TX66291042249864</p>
                  </div>
                  <div className="space-y-2">
                    <Label htmlFor="schemaVersionNumber">Schema Version Number</Label>
                    <Input id="schemaVersionNumber" type="text" value={metadataForm.schemaVersionNumber} onChange={(e) => setMetadataForm({ ...metadataForm, schemaVersionNumber: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: FINXBRIDGEUATV1</p>
                  </div>
                  <div className="space-y-2">
                    <Label htmlFor="metadataKey">Metadata Key</Label>
                    <Input id="metadataKey" value={metadataForm.metadataKey} onChange={(e) => setMetadataForm({ ...metadataForm, metadataKey: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: BILLNUMBER</p>
                  </div>
                  <div className="space-y-2">
                    <Label htmlFor="metadataValue">Metadata Value</Label>
                    <Input id="metadataValue" value={metadataForm.metadataValue} onChange={(e) => setMetadataForm({ ...metadataForm, metadataValue: e.target.value })} required />
                    <p className="text-sm text-gray-500 mt-1">Ex: 12381</p>
                  </div>
                </div>
                <Button type="submit" className="bg-[#00D2C3] hover:bg-[#00b8ab] text-white rounded-lg">Get Metadata</Button>
              </form>
            </Card>
          </TabsContent>

          {currentResponse && <JsonResponse data={currentResponse} title="API Response" />}
        </div>
      </Tabs>
    </div>
  );
}