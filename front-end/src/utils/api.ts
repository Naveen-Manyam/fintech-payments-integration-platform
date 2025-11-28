const BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api/v1';

export async function fetchStatistics(endpoint: string, params: Record<string, string>) {
  const url = new URL(`${BASE_URL}/statistics/${endpoint}`, window.location.origin);
  Object.keys(params).forEach(key => {
    if (params[key]) {
      url.searchParams.append(key, params[key]);
    }
  });

  const response = await fetch(url.toString());

  if (!response.ok) {
    const errorData = await response.json().catch(() => ({ message: 'An unknown API error occurred.' }));
    throw new Error(errorData.message || 'Failed to fetch statistics');
  }

  return response.json();
}

export async function postData(endpoint: string, data: any) {
    const url = new URL(`${BASE_URL}/${endpoint}`, window.location.origin);
    const response = await fetch(url.toString(), {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(data),
    });

    const responseData = await response.json().catch(() => ({}));

    if (!response.ok) {
        throw new Error(responseData.message || `Failed to post to ${endpoint}`);
    }

    return responseData;
}
