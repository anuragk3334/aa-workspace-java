import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { ClassSectionsPage } from './ClassSectionsPage';
import * as api from '../api/classSections';

vi.mock('../api/classSections');

const sampleSections = [
  { id: 1, name: 'Grade 6 - A', academicYear: '2025-2026', studentCount: 2 },
  { id: 2, name: 'Grade 7 - B', academicYear: '2025-2026', studentCount: 0 },
];

describe('ClassSectionsPage', () => {
  beforeEach(() => {
    vi.resetAllMocks();
    vi.mocked(api.listClassSections).mockResolvedValue(sampleSections);
  });

  it('renders class sections from the API', async () => {
    render(<ClassSectionsPage />);

    expect(await screen.findByText('Grade 6 - A')).toBeInTheDocument();
    expect(screen.getByText('Grade 7 - B')).toBeInTheDocument();
  });

  it('validates the add form and blocks empty submission', async () => {
    const user = userEvent.setup();
    render(<ClassSectionsPage />);
    await screen.findByText('Grade 6 - A');

    await user.click(screen.getByRole('button', { name: /add class section/i }));
    await user.click(screen.getByRole('button', { name: /^save$/i }));

    expect(await screen.findByText(/name is required/i)).toBeInTheDocument();
    expect(api.createClassSection).not.toHaveBeenCalled();
  });

  it('creates a class section with the entered values', async () => {
    vi.mocked(api.createClassSection).mockResolvedValue({
      id: 3,
      name: 'Grade 8 - C',
      academicYear: '2025-2026',
      studentCount: 0,
    });
    const user = userEvent.setup();
    render(<ClassSectionsPage />);
    await screen.findByText('Grade 6 - A');

    await user.click(screen.getByRole('button', { name: /add class section/i }));
    await user.type(screen.getByLabelText(/name/i), 'Grade 8 - C');
    await user.type(screen.getByLabelText(/academic year/i), '2025-2026');
    await user.click(screen.getByRole('button', { name: /^save$/i }));

    await waitFor(() =>
      expect(api.createClassSection).toHaveBeenCalledWith({
        name: 'Grade 8 - C',
        academicYear: '2025-2026',
      }),
    );
  });
});
