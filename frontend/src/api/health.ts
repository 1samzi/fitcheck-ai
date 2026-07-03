import { apiClient } from './client';

export type HealthResponse = {
  status: string;
  timestamp: string;
};

export async function getHealth(): Promise<HealthResponse> {
  const response = await apiClient.get<HealthResponse>('/api/health');
  return response.data;
}

