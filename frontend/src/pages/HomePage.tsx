import { useHealth } from '../hooks/useHealth';
import { StatusBanner } from '../components/StatusBanner';

export const HomePage = () => {
  const { state, health, refresh } = useHealth();

  return (
    <main className="home">
      <h1>School Attendance Management</h1>
      <p>Platform skeleton (F1). Feature pages arrive with F2 onward.</p>

      <StatusBanner
        state={state}
        detail={health ? `status ${health.status} at ${health.timestamp}` : undefined}
      />

      <button type="button" onClick={refresh} disabled={state === 'loading'}>
        Re-check connection
      </button>
    </main>
  );
};
