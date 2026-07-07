import { FormEvent, useEffect, useState } from 'react';
import { Student, StudentPayload } from '../api/students';

interface StudentFormProps {
  initial?: Student | null;
  onSubmit: (payload: StudentPayload) => Promise<void>;
  onCancel: () => void;
}

type FieldErrors = Partial<Record<keyof StudentPayload, string>>;

const validate = (payload: StudentPayload): FieldErrors => {
  const errors: FieldErrors = {};
  if (!payload.firstName.trim()) errors.firstName = 'First name is required';
  if (!payload.lastName.trim()) errors.lastName = 'Last name is required';
  if (!payload.rollNumber.trim()) errors.rollNumber = 'Roll number is required';
  return errors;
};

const extractError = (err: unknown): string =>
  (err as { response?: { data?: { message?: string } } })?.response?.data?.message ??
  'Failed to save student';

export const StudentForm = ({ initial, onSubmit, onCancel }: StudentFormProps) => {
  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [rollNumber, setRollNumber] = useState('');
  const [errors, setErrors] = useState<FieldErrors>({});
  const [submitting, setSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState<string | null>(null);

  useEffect(() => {
    setFirstName(initial?.firstName ?? '');
    setLastName(initial?.lastName ?? '');
    setRollNumber(initial?.rollNumber ?? '');
    setErrors({});
    setSubmitError(null);
  }, [initial]);

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    const payload: StudentPayload = { firstName, lastName, rollNumber };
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
      <h2>{initial ? 'Edit student' : 'Add student'}</h2>

      <label>
        First name
        <input value={firstName} onChange={(e) => setFirstName(e.target.value)} />
        {errors.firstName && <span className="field-error">{errors.firstName}</span>}
      </label>

      <label>
        Last name
        <input value={lastName} onChange={(e) => setLastName(e.target.value)} />
        {errors.lastName && <span className="field-error">{errors.lastName}</span>}
      </label>

      <label>
        Roll number
        <input value={rollNumber} onChange={(e) => setRollNumber(e.target.value)} />
        {errors.rollNumber && <span className="field-error">{errors.rollNumber}</span>}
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
