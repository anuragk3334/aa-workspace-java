import { useCallback, useEffect, useState } from 'react';
import {
  ClassSection,
  ClassSectionPayload,
  createClassSection,
  deleteClassSection,
  listClassSections,
  updateClassSection,
} from '../api/classSections';

interface UseClassSectionsResult {
  sections: ClassSection[];
  loading: boolean;
  error: string | null;
  reload: () => void;
  create: (payload: ClassSectionPayload) => Promise<void>;
  update: (id: number, payload: ClassSectionPayload) => Promise<void>;
  remove: (id: number) => Promise<void>;
}

/**
 * Owns the class-section list state and create/update/delete mutations.
 * Delete rejects (surfaced by the caller) when the section still has students.
 */
export const useClassSections = (): UseClassSectionsResult => {
  const [sections, setSections] = useState<ClassSection[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const reload = useCallback(() => {
    setLoading(true);
    setError(null);
    listClassSections()
      .then(setSections)
      .catch(() => setError('Failed to load class sections'))
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    reload();
  }, [reload]);

  const create = useCallback(
    async (payload: ClassSectionPayload) => {
      await createClassSection(payload);
      reload();
    },
    [reload],
  );

  const update = useCallback(
    async (id: number, payload: ClassSectionPayload) => {
      await updateClassSection(id, payload);
      reload();
    },
    [reload],
  );

  const remove = useCallback(
    async (id: number) => {
      await deleteClassSection(id);
      reload();
    },
    [reload],
  );

  return { sections, loading, error, reload, create, update, remove };
};
