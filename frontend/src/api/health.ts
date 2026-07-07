import { apiClient } from './client';

export interface HealthStatus {
  status: string;
  timestamp: string;
}

export const fetchHealth = async (): Promise<HealthStatus> => {
  const { data } = await apiClient.get<HealthStatus>('/health');
  return data;
};
