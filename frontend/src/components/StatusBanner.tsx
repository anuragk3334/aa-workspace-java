import type { ConnectionState } from '../hooks/useHealth';

interface StatusBannerProps {
  state: ConnectionState;
  detail?: string;
}

const LABELS: Record<ConnectionState, string> = {
  loading: 'Checking backend connection…',
  connected: 'Backend connected',
  error: 'Backend unreachable',
};

export const StatusBanner = ({ state, detail }: StatusBannerProps) => (
  <div role="status" className={`status-banner status-banner--${state}`}>
    <strong>{LABELS[state]}</strong>
    {detail && <span> — {detail}</span>}
  </div>
);
