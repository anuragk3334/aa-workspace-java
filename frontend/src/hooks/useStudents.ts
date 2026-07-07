import { useCallback, useEffect, useState } from 'react';
import {
  Student,
  StudentPayload,
  activateStudent,
  createStudent,
  deactivateStudent,
  listStudents,
  updateStudent,
} from '../api/students';

interface UseStudentsResult {
  students: Student[];
  loading: boolean;
  error: string | null;
  search: string;
  setSearch: (value: string) => void;
  reload: () => void;
  create: (payload: StudentPayload) => Promise<void>;
  update: (id: number, payload: StudentPayload) => Promise<void>;
  toggleActive: (student: Student) => Promise<void>;
}

/**
 * Owns the student list state: debounced search, loading/error flags, and the
 * create/update/activate mutations (each refreshes the list on success).
 */
export const useStudents = (): UseStudentsResult => {
  const [students, setStudents] = useState<Student[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [search, setSearch] = useState('');

  const reload = useCallback(() => {
    setLoading(true);
    setError(null);
    listStudents({ search: search.trim() || undefined })
      .then(setStudents)
      .catch(() => setError('Failed to load students'))
      .finally(() => setLoading(false));
  }, [search]);

  useEffect(() => {
    const handle = setTimeout(reload, 300);
    return () => clearTimeout(handle);
  }, [reload]);

  const create = useCallback(
    async (payload: StudentPayload) => {
      await createStudent(payload);
      reload();
    },
    [reload],
  );

  const update = useCallback(
    async (id: number, payload: StudentPayload) => {
      await updateStudent(id, payload);
      reload();
    },
    [reload],
  );

  const toggleActive = useCallback(
    async (student: Student) => {
      await (student.active ? deactivateStudent(student.id) : activateStudent(student.id));
      reload();
    },
    [reload],
  );

  return { students, loading, error, search, setSearch, reload, create, update, toggleActive };
};
