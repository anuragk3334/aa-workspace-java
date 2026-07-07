import { AttendanceStatus } from '../api/attendance';

const STATUSES: AttendanceStatus[] = ['PRESENT', 'ABSENT', 'LATE', 'EXCUSED'];

interface AttendanceStatusSelectProps {
  studentName: string;
  value: AttendanceStatus | null;
  disabled?: boolean;
  onChange: (status: AttendanceStatus) => void;
}

export const AttendanceStatusSelect = ({
  studentName,
  value,
  disabled,
  onChange,
}: AttendanceStatusSelectProps) => (
  <select
    aria-label={`Status for ${studentName}`}
    value={value ?? ''}
    disabled={disabled}
    onChange={(e) => onChange(e.target.value as AttendanceStatus)}
  >
    <option value="" disabled>
      Select…
    </option>
    {STATUSES.map((s) => (
      <option key={s} value={s}>
        {s}
      </option>
    ))}
  </select>
);
