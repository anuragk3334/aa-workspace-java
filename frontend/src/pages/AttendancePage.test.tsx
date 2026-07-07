import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { AttendancePage } from './AttendancePage';
import * as attendanceApi from '../api/attendance';
import * as sectionsApi from '../api/classSections';

vi.mock('../api/attendance');
vi.mock('../api/classSections');

const sections = [{ id: 1, name: 'Grade 6 - A', academicYear: '2025-2026', studentCount: 2 }];

const sheet = {
  classSectionId: 1,
  date: '2026-07-07',
  rows: [
    { studentId: 10, firstName: 'Ada', lastName: 'Lovelace', rollNumber: 'R-1', status: null },
    { studentId: 11, firstName: 'Grace', lastName: 'Hopper', rollNumber: 'R-2', status: null },
  ],
};

describe('AttendancePage', () => {
  beforeEach(() => {
    vi.resetAllMocks();
    vi.mocked(sectionsApi.listClassSections).mockResolvedValue(sections);
    vi.mocked(attendanceApi.getSheet).mockResolvedValue(sheet);
    vi.mocked(attendanceApi.markAttendance).mockResolvedValue(undefined);
  });

  it('loads the roster after a section is selected', async () => {
    const user = userEvent.setup();
    render(<AttendancePage />);

    await user.selectOptions(await screen.findByLabelText('Class section'), '1');

    expect(await screen.findByText('Ada Lovelace')).toBeInTheDocument();
    expect(screen.getByText('Grace Hopper')).toBeInTheDocument();
  });

  it('submits the marked statuses in one bulk call', async () => {
    const user = userEvent.setup();
    render(<AttendancePage />);

    await user.selectOptions(await screen.findByLabelText('Class section'), '1');
    await screen.findByText('Ada Lovelace');

    await user.selectOptions(screen.getByLabelText('Status for Ada Lovelace'), 'PRESENT');
    await user.selectOptions(screen.getByLabelText('Status for Grace Hopper'), 'ABSENT');
    await user.click(screen.getByRole('button', { name: /submit attendance/i }));

    await waitFor(() =>
      expect(attendanceApi.markAttendance).toHaveBeenCalledWith(
        expect.objectContaining({
          classSectionId: 1,
          entries: expect.arrayContaining([
            { studentId: 10, status: 'PRESENT' },
            { studentId: 11, status: 'ABSENT' },
          ]),
        }),
      ),
    );
  });
});
