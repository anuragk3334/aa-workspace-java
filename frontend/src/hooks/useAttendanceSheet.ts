import { useCallback, useEffect, useState } from 'react';
import { AttendanceSheet, getSheet } from '../api/attendance';

interface UseAttendanceSheetResult {
  sheet: AttendanceSheet | null;
  loading: boolean;
  error: string | null;
  reload: () => void;
}

/**
 * Loads the attendance sheet for the selected section + date. No section
 * selected → no sheet (and no request).
 */
export const useAttendanceSheet = (
  classSectionId: number | null,
  date: string,
): UseAttendanceSheetResult => {
  const [sheet, setSheet] = useState<AttendanceSheet | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const reload = useCallback(() => {
    if (!classSectionId) {
      setSheet(null);
      return;
    }
    setLoading(true);
    setError(null);
    getSheet(classSectionId, date)
      .then(setSheet)
      .catch(() => setError('Failed to load attendance sheet'))
      .finally(() => setLoading(false));
  }, [classSectionId, date]);

  useEffect(() => {
    reload();
  }, [reload]);

  return { sheet, loading, error, reload };
};
