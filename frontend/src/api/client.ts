import axios from 'axios';

export const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? '',
});

export function apiErrorMessage(error: unknown, fallback: string): string {
  if (axios.isAxiosError(error)) {
    const data = error.response?.data;
    if (typeof data === 'string' && data.trim()) {
      return data;
    }
    if (data && typeof data === 'object' && 'message' in data && typeof data.message === 'string') {
      return data.message;
    }
    if (error.response?.status) {
      return `Request failed with status ${error.response.status}.`;
    }
    return 'Could not reach the backend. Use http://127.0.0.1:5173 and make sure Spring Boot is running on port 8080.';
  }
  return error instanceof Error ? error.message : fallback;
}
