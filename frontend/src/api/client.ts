import axios from 'axios';

/**
 * Single Axios instance for the whole app. Every API module imports this so the
 * base URL, headers, and (later) auth/interceptors live in one place.
 */
const baseURL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080/api/v1';

export const apiClient = axios.create({
  baseURL,
  headers: { 'Content-Type': 'application/json' },
});
