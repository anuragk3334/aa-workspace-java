import { useState } from 'react';
import { Student, StudentPayload } from '../api/students';
import { useStudents } from '../hooks/useStudents';
import { StudentForm } from '../components/StudentForm';

export const StudentsPage = () => {
  const { students, loading, error, search, setSearch, create, update, toggleActive } =
    useStudents();
  const [editing, setEditing] = useState<Student | null>(null);
  const [showForm, setShowForm] = useState(false);

  const openAdd = () => {
    setEditing(null);
    setShowForm(true);
  };

  const openEdit = (student: Student) => {
    setEditing(student);
    setShowForm(true);
  };

  const handleSubmit = async (payload: StudentPayload) => {
    if (editing) {
      await update(editing.id, payload);
    } else {
      await create(payload);
    }
    setShowForm(false);
  };

  return (
    <section className="students-page">
      <header className="students-header">
        <h1>Students</h1>
        <button type="button" onClick={openAdd}>
          Add student
        </button>
      </header>

      <input
        className="search-box"
        type="search"
        placeholder="Search by name or roll number"
        value={search}
        onChange={(e) => setSearch(e.target.value)}
        aria-label="Search students"
      />

      {loading && <p>Loading students…</p>}
      {error && (
        <p className="form-error" role="alert">
          {error}
        </p>
      )}

      {!loading && !error && (
        <table className="students-table">
          <thead>
            <tr>
              <th>Roll #</th>
              <th>Name</th>
              <th>Section</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {students.length === 0 && (
              <tr>
                <td colSpan={5}>No students found.</td>
              </tr>
            )}
            {students.map((student) => (
              <tr key={student.id} className={student.active ? '' : 'inactive-row'}>
                <td>{student.rollNumber}</td>
                <td>
                  {student.firstName} {student.lastName}
                </td>
                <td>{student.classSectionName ?? '—'}</td>
                <td>{student.active ? 'Active' : 'Inactive'}</td>
                <td className="row-actions">
                  <button type="button" onClick={() => openEdit(student)}>
                    Edit
                  </button>
                  <button type="button" onClick={() => toggleActive(student)}>
                    {student.active ? 'Deactivate' : 'Activate'}
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      {showForm && (
        <StudentForm initial={editing} onSubmit={handleSubmit} onCancel={() => setShowForm(false)} />
      )}
    </section>
  );
};
