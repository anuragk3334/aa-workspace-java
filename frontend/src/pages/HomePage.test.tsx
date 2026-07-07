import { render, screen, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { HomePage } from './HomePage';
import * as healthApi from '../api/health';

vi.mock('../api/health');

describe('HomePage', () => {
  beforeEach(() => {
    vi.resetAllMocks();
  });

  it('shows a connected banner when the health check succeeds', async () => {
    vi.mocked(healthApi.fetchHealth).mockResolvedValue({
      status: 'UP',
      timestamp: '2026-07-07T00:00:00Z',
    });

    render(<HomePage />);

    expect(
      screen.getByRole('heading', { name: /school attendance/i }),
    ).toBeInTheDocument();
    await waitFor(() =>
      expect(screen.getByText(/backend connected/i)).toBeInTheDocument(),
    );
  });

  it('shows an error banner when the health check fails', async () => {
    vi.mocked(healthApi.fetchHealth).mockRejectedValue(new Error('network'));

    render(<HomePage />);

    await waitFor(() =>
      expect(screen.getByText(/backend unreachable/i)).toBeInTheDocument(),
    );
  });
});
