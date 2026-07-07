import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { StudentsPage } from './StudentsPage';
import * as studentsApi from '../api/students';

vi.mock('../api/students');

const sampleStudents = [
  {
    id: 1,
    firstName: 'Ada',
    lastName: 'Lovelace',
    rollNumber: 'R-1',
    active: true,
    classSectionId: null,
    classSectionName: null,
  },
  {
    id: 2,
    firstName: 'Grace',
    lastName: 'Hopper',
    rollNumber: 'R-2',
    active: false,
    classSectionId: null,
    classSectionName: null,
  },
];

describe('StudentsPage', () => {
  beforeEach(() => {
    vi.resetAllMocks();
    vi.mocked(studentsApi.listStudents).mockResolvedValue(sampleStudents);
  });

  it('renders students returned by the API', async () => {
    render(<StudentsPage />);

    expect(await screen.findByText('Ada Lovelace')).toBeInTheDocument();
    expect(screen.getByText('Grace Hopper')).toBeInTheDocument();
  });

  it('validates the add form and blocks empty submission', async () => {
    const user = userEvent.setup();
    render(<StudentsPage />);
    await screen.findByText('Ada Lovelace');

    await user.click(screen.getByRole('button', { name: /add student/i }));
    await user.click(screen.getByRole('button', { name: /^save$/i }));

    expect(await screen.findByText(/first name is required/i)).toBeInTheDocument();
    expect(studentsApi.createStudent).not.toHaveBeenCalled();
  });

  it('creates a student with the entered values', async () => {
    vi.mocked(studentsApi.createStudent).mockResolvedValue({
      id: 3,
      firstName: 'Alan',
      lastName: 'Turing',
      rollNumber: 'R-3',
      active: true,
      classSectionId: null,
      classSectionName: null,
    });
    const user = userEvent.setup();
    render(<StudentsPage />);
    await screen.findByText('Ada Lovelace');

    await user.click(screen.getByRole('button', { name: /add student/i }));
    await user.type(screen.getByLabelText(/first name/i), 'Alan');
    await user.type(screen.getByLabelText(/last name/i), 'Turing');
    await user.type(screen.getByLabelText(/roll number/i), 'R-3');
    await user.click(screen.getByRole('button', { name: /^save$/i }));

    await waitFor(() =>
      expect(studentsApi.createStudent).toHaveBeenCalledWith({
        firstName: 'Alan',
        lastName: 'Turing',
        rollNumber: 'R-3',
      }),
    );
  });
});
