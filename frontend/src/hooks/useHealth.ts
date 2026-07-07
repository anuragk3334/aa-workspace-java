import { useCallback, useEffect, useState } from 'react';
import { fetchHealth, HealthStatus } from '../api/health';

export type ConnectionState = 'loading' | 'connected' | 'error';

interface UseHealthResult {
  state: ConnectionState;
  health: HealthStatus | null;
  refresh: () => void;
}

/**
 * Polls the backend health endpoint once on mount and exposes a manual refresh.
 * Proves frontend↔backend connectivity for the F1 skeleton.
 */
export const useHealth = (): UseHealthResult => {
  const [state, setState] = useState<ConnectionState>('loading');
  const [health, setHealth] = useState<HealthStatus | null>(null);

  const refresh = useCallback(() => {
    setState('loading');
    fetchHealth()
      .then((data) => {
        setHealth(data);
        setState('connected');
      })
      .catch(() => {
        setHealth(null);
        setState('error');
      });
  }, []);

  useEffect(() => {
    refresh();
  }, [refresh]);

  return { state, health, refresh };
};
