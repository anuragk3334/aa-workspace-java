import { useState } from 'react';
import { ClassSection, ClassSectionPayload } from '../api/classSections';
import { useClassSections } from '../hooks/useClassSections';
import { ClassSectionForm } from '../components/ClassSectionForm';
import { ManageStudentsPanel } from '../components/ManageStudentsPanel';

const extractError = (err: unknown, fallback: string): string =>
  (err as { response?: { data?: { message?: string } } })?.response?.data?.message ?? fallback;

export const ClassSectionsPage = () => {
  const { sections, loading, error, reload, create, update, remove } = useClassSections();
  const [editing, setEditing] = useState<ClassSection | null>(null);
  const [showForm, setShowForm] = useState(false);
  const [managing, setManaging] = useState<ClassSection | null>(null);
  const [actionError, setActionError] = useState<string | null>(null);

  const openAdd = () => {
    setEditing(null);
    setShowForm(true);
  };

  const openEdit = (section: ClassSection) => {
    setEditing(section);
    setShowForm(true);
  };

  const handleSubmit = async (payload: ClassSectionPayload) => {
    if (editing) {
      await update(editing.id, payload);
    } else {
      await create(payload);
    }
    setShowForm(false);
  };

  const handleDelete = async (section: ClassSection) => {
    setActionError(null);
    try {
      await remove(section.id);
      if (managing?.id === section.id) setManaging(null);
    } catch (err) {
      setActionError(extractError(err, 'Failed to delete class section'));
    }
  };

  return (
    <section className="students-page">
      <header className="students-header">
        <h1>Class Sections</h1>
        <button type="button" onClick={openAdd}>
          Add class section
        </button>
      </header>

      {loading && <p>Loading class sections…</p>}
      {error && (
        <p className="form-error" role="alert">
          {error}
        </p>
      )}
      {actionError && (
        <p className="form-error" role="alert">
          {actionError}
        </p>
      )}

      {!loading && !error && (
        <table className="students-table">
          <thead>
            <tr>
              <th>Name</th>
              <th>Academic year</th>
              <th>Students</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {sections.length === 0 && (
              <tr>
                <td colSpan={4}>No class sections yet.</td>
              </tr>
            )}
            {sections.map((section) => (
              <tr key={section.id}>
                <td>{section.name}</td>
                <td>{section.academicYear}</td>
                <td>{section.studentCount}</td>
                <td className="row-actions">
                  <button type="button" onClick={() => openEdit(section)}>
                    Edit
                  </button>
                  <button type="button" onClick={() => setManaging(section)}>
                    Manage students
                  </button>
                  <button type="button" onClick={() => handleDelete(section)}>
                    Delete
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      {showForm && (
        <ClassSectionForm
          initial={editing}
          onSubmit={handleSubmit}
          onCancel={() => setShowForm(false)}
        />
      )}

      {managing && (
        <ManageStudentsPanel
          sectionId={managing.id}
          sectionName={managing.name}
          onChange={reload}
        />
      )}
    </section>
  );
};
