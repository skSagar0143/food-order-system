import { getAccessToken } from './authService';

const BASE_URL = (import.meta.env.VITE_API_BASE_URL as string | undefined) ?? '';

export interface MenuImportResult {
  imported: number;
  errors: string[];
}

export async function importRestaurantMenuCsv(restaurantId: string, file: File): Promise<MenuImportResult> {
  const token = getAccessToken();
  if (!token) throw new Error('Sign in before importing menu items.');
  const form = new FormData();
  form.append('file', file);
  const response = await fetch(`${BASE_URL}/api/admin/restaurants/${encodeURIComponent(restaurantId)}/menu/import`, {
    method: 'POST',
    headers: { Authorization: `Bearer ${token}` },
    body: form,
  });
  const result = await response.json() as { success: boolean; message?: string; data: MenuImportResult };
  if (!response.ok || !result.success) throw new Error(result.message ?? 'Menu import failed');
  return result.data;
}

export async function downloadRestaurantMenuCsv(restaurantId: string): Promise<Blob> {
  const token = getAccessToken();
  if (!token) throw new Error('Sign in before exporting menu items.');
  const response = await fetch(`${BASE_URL}/api/admin/restaurants/${encodeURIComponent(restaurantId)}/menu/export`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!response.ok) throw new Error(`Menu export failed (${response.status})`);
  return response.blob();
}

export async function archiveMenuItem(restaurantId: string, itemId: string): Promise<void> {
  const token = getAccessToken();
  if (!token) throw new Error('Sign in before changing menu items.');
  const response = await fetch(`${BASE_URL}/api/admin/restaurants/${encodeURIComponent(restaurantId)}/menu/${encodeURIComponent(itemId)}`, {
    method: 'DELETE',
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!response.ok) throw new Error(`Could not archive menu item (${response.status})`);
}
