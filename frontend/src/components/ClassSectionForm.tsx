import { FormEvent, useEffect, useState } from 'react';
import { ClassSection, ClassSectionPayload } from '../api/classSections';

interface ClassSectionFormProps {
  initial?: ClassSection | null;
  onSubmit: (payload: ClassSectionPayload) => Promise<void>;
  onCancel: () => void;
}

type FieldErrors = Partial<Record<keyof ClassSectionPayload, string>>;

const validate = (payload: ClassSectionPayload): FieldErrors => {
  const errors: FieldErrors = {};
  if (!payload.name.trim()) errors.name = 'Name is required';
  if (!payload.academicYear.trim()) errors.academicYear = 'Academic year is required';
  return errors;
};

const extractError = (err: unknown): string =>
  (err as { response?: { data?: { message?: string } } })?.response?.data?.message ??
  'Failed to save class section';

export const ClassSectionForm = ({ initial, onSubmit, onCancel }: ClassSectionFormProps) => {
  const [name, setName] = useState('');
  const [academicYear, setAcademicYear] = useState('');
  const [errors, setErrors] = useState<FieldErrors>({});
  const [submitting, setSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState<string | null>(null);

  useEffect(() => {
    setName(initial?.name ?? '');
    setAcademicYear(initial?.academicYear ?? '');
    setErrors({});
    setSubmitError(null);
  }, [initial]);

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    const payload: ClassSectionPayload = { name, academicYear };
    const validation = validate(payload);
    setErrors(validation);
    if (Object.keys(validation).length > 0) return;

    setSubmitting(true);
    setSubmitError(null);
    try {
      await onSubmit(payload);
    } catch (err) {
      setSubmitError(extractError(err));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <form className="student-form" onSubmit={handleSubmit} noValidate>
      <h2>{initial ? 'Edit class section' : 'Add class section'}</h2>

      <label>
        Name
        <input value={name} onChange={(e) => setName(e.target.value)} />
        {errors.name && <span className="field-error">{errors.name}</span>}
      </label>

      <label>
        Academic year
        <input
          value={academicYear}
          onChange={(e) => setAcademicYear(e.target.value)}
          placeholder="2025-2026"
        />
        {errors.academicYear && <span className="field-error">{errors.academicYear}</span>}
      </label>

      {submitError && (
        <div className="form-error" role="alert">
          {submitError}
        </div>
      )}

      <div className="form-actions">
        <button type="submit" disabled={submitting}>
          {submitting ? 'Saving…' : 'Save'}
        </button>
        <button type="button" onClick={onCancel} disabled={submitting}>
          Cancel
        </button>
      </div>
    </form>
  );
};
