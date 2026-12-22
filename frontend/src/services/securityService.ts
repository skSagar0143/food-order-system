import { getAccessToken } from './authService';

const BASE_URL = (import.meta.env.VITE_API_BASE_URL as string | undefined) ?? '';

interface ApiResponse<T> { success: boolean; message?: string; data: T; timestamp: string; }
export interface MfaSetup { secret: string; otpauthUri: string; }

async function request<T>(path: string, method = 'GET', body?: unknown): Promise<T> {
  const token = getAccessToken();
  if (!token) throw new Error('Please sign in again.');
  const response = await fetch(`${BASE_URL}${path}`, {
    method,
    headers: { Authorization: `Bearer ${token}`, ...(body ? { 'Content-Type': 'application/json' } : {}) },
    ...(body ? { body: JSON.stringify(body) } : {}),
  });
  const result = await response.json() as ApiResponse<T>;
  if (!response.ok || !result.success) throw new Error(result.message ?? `Request failed (${response.status})`);
  return result.data;
}
export const fetchMfaStatus = () => request<boolean>('/api/v1/auth/mfa/status');
export const setupMfa = () => request<MfaSetup>('/api/v1/auth/mfa/setup', 'POST');
export const enableMfa = (code: string) => request<void>('/api/v1/auth/mfa/enable', 'POST', { code });
export const disableMfa = (code: string) => request<void>('/api/v1/auth/mfa/disable', 'POST', { code });
