import { useCallback, useEffect, useState } from 'react';
import { Student, listStudents } from '../api/students';
import { assignStudent, listSectionStudents, removeStudent } from '../api/classSections';

interface ManageStudentsPanelProps {
  sectionId: number;
  sectionName: string;
  onChange: () => void;
}

/**
 * Assign/remove students for a single class section. Shows current members and a
 * picker of assignable students (any student not already in this section — picking
 * one that belongs elsewhere moves them).
 */
export const ManageStudentsPanel = ({
  sectionId,
  sectionName,
  onChange,
}: ManageStudentsPanelProps) => {
  const [members, setMembers] = useState<Student[]>([]);
  const [allStudents, setAllStudents] = useState<Student[]>([]);
  const [selected, setSelected] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const reload = useCallback(() => {
    setLoading(true);
    setError(null);
    Promise.all([listSectionStudents(sectionId), listStudents()])
      .then(([sectionStudents, students]) => {
        setMembers(sectionStudents);
        setAllStudents(students);
      })
      .catch(() => setError('Failed to load students'))
      .finally(() => setLoading(false));
  }, [sectionId]);

  useEffect(() => {
    reload();
  }, [reload]);

  const assignable = allStudents.filter((s) => s.classSectionId !== sectionId);

  const handleAssign = async () => {
    if (!selected) return;
    await assignStudent(sectionId, Number(selected));
    setSelected('');
    reload();
    onChange();
  };

  const handleRemove = async (studentId: number) => {
    await removeStudent(sectionId, studentId);
    reload();
    onChange();
  };

  return (
    <div className="manage-panel">
      <h3>Students in {sectionName}</h3>

      {loading && <p>Loading…</p>}
      {error && (
        <p className="form-error" role="alert">
          {error}
        </p>
      )}

      {!loading && !error && (
        <>
          <ul className="member-list">
            {members.length === 0 && <li>No students assigned yet.</li>}
            {members.map((s) => (
              <li key={s.id}>
                {s.firstName} {s.lastName} ({s.rollNumber})
                <button type="button" onClick={() => handleRemove(s.id)}>
                  Remove
                </button>
              </li>
            ))}
          </ul>

          <div className="assign-row">
            <select
              value={selected}
              onChange={(e) => setSelected(e.target.value)}
              aria-label="Select student to assign"
            >
              <option value="">Select a student…</option>
              {assignable.map((s) => (
                <option key={s.id} value={s.id}>
                  {s.firstName} {s.lastName} ({s.rollNumber})
                  {s.classSectionName ? ` — currently ${s.classSectionName}` : ''}
                </option>
              ))}
            </select>
            <button type="button" onClick={handleAssign} disabled={!selected}>
              Assign
            </button>
          </div>
        </>
      )}
    </div>
  );
};
