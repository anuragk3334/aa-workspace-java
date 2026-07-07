import { useEffect, useMemo, useState } from 'react';
import { ClassSection, listClassSections } from '../api/classSections';
import { AttendanceStatus, markAttendance } from '../api/attendance';
import { useAttendanceSheet } from '../hooks/useAttendanceSheet';
import { AttendanceStatusSelect } from '../components/AttendanceStatusSelect';

const pad = (n: number) => String(n).padStart(2, '0');
const todayIso = () => {
  const d = new Date();
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
};

const extractError = (err: unknown, fallback: string): string =>
  (err as { response?: { data?: { message?: string } } })?.response?.data?.message ?? fallback;

export const AttendancePage = () => {
  const today = todayIso();
  const [sections, setSections] = useState<ClassSection[]>([]);
  const [sectionId, setSectionId] = useState<number | null>(null);
  const [date, setDate] = useState(today);
  const [statuses, setStatuses] = useState<Record<number, AttendanceStatus>>({});
  const [submitting, setSubmitting] = useState(false);
  const [message, setMessage] = useState<{ type: 'success' | 'error'; text: string } | null>(null);

  const { sheet, loading, error, reload } = useAttendanceSheet(sectionId, date);

  useEffect(() => {
    listClassSections()
      .then(setSections)
      .catch(() => setSections([]));
  }, []);

  // Seed the local status map from whatever is already marked on the sheet.
  useEffect(() => {
    if (!sheet) {
      setStatuses({});
      return;
    }
    const seeded: Record<number, AttendanceStatus> = {};
    sheet.rows.forEach((row) => {
      if (row.status) seeded[row.studentId] = row.status;
    });
    setStatuses(seeded);
    setMessage(null);
  }, [sheet]);

  const isToday = date === today;

  const entries = useMemo(
    () =>
      Object.entries(statuses).map(([studentId, status]) => ({
        studentId: Number(studentId),
        status,
      })),
    [statuses],
  );

  const handleStatusChange = (studentId: number, status: AttendanceStatus) => {
    setStatuses((prev) => ({ ...prev, [studentId]: status }));
  };

  const handleSubmit = async () => {
    if (!sectionId || entries.length === 0) return;
    setSubmitting(true);
    setMessage(null);
    try {
      await markAttendance({ classSectionId: sectionId, date, entries });
      setMessage({ type: 'success', text: 'Attendance saved' });
      reload();
    } catch (err) {
      setMessage({ type: 'error', text: extractError(err, 'Failed to save attendance') });
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <section className="students-page">
      <header className="students-header">
        <h1>Attendance</h1>
      </header>

      <div className="attendance-controls">
        <label>
          Class section
          <select
            aria-label="Class section"
            value={sectionId ?? ''}
            onChange={(e) => setSectionId(e.target.value ? Number(e.target.value) : null)}
          >
            <option value="">Select a section…</option>
            {sections.map((s) => (
              <option key={s.id} value={s.id}>
                {s.name} ({s.academicYear})
              </option>
            ))}
          </select>
        </label>
        <label>
          Date
          <input
            type="date"
            aria-label="Date"
            value={date}
            max={today}
            onChange={(e) => setDate(e.target.value)}
          />
        </label>
      </div>

      {!isToday && (
        <p className="form-error" role="alert">
          Attendance can only be marked for today. Viewing {date} in read-only mode.
        </p>
      )}

      {sectionId && loading && <p>Loading attendance sheet…</p>}
      {error && (
        <p className="form-error" role="alert">
          {error}
        </p>
      )}
      {message && (
        <p className={message.type === 'success' ? 'form-success' : 'form-error'} role="status">
          {message.text}
        </p>
      )}

      {sheet && !loading && (
        <>
          <table className="students-table">
            <thead>
              <tr>
                <th>Roll #</th>
                <th>Name</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {sheet.rows.length === 0 && (
                <tr>
                  <td colSpan={3}>No students in this section.</td>
                </tr>
              )}
              {sheet.rows.map((row) => (
                <tr key={row.studentId}>
                  <td>{row.rollNumber}</td>
                  <td>
                    {row.firstName} {row.lastName}
                  </td>
                  <td>
                    <AttendanceStatusSelect
                      studentName={`${row.firstName} ${row.lastName}`}
                      value={statuses[row.studentId] ?? null}
                      disabled={!isToday}
                      onChange={(status) => handleStatusChange(row.studentId, status)}
                    />
                  </td>
                </tr>
              ))}
            </tbody>
          </table>

          <div className="form-actions">
            <button
              type="button"
              onClick={handleSubmit}
              disabled={!isToday || submitting || entries.length === 0}
            >
              {submitting ? 'Saving…' : 'Submit attendance'}
            </button>
          </div>
        </>
      )}
    </section>
  );
};
