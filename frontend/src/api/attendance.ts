import { apiClient } from './client';

export type AttendanceStatus = 'PRESENT' | 'ABSENT' | 'LATE' | 'EXCUSED';

export interface AttendanceSheetRow {
  studentId: number;
  firstName: string;
  lastName: string;
  rollNumber: string;
  status: AttendanceStatus | null;
}

export interface AttendanceSheet {
  classSectionId: number;
  date: string;
  rows: AttendanceSheetRow[];
}

export interface AttendanceEntry {
  studentId: number;
  status: AttendanceStatus;
}

export interface AttendanceMarkPayload {
  classSectionId: number;
  date: string;
  entries: AttendanceEntry[];
}

export const getSheet = async (
  classSectionId: number,
  date: string,
): Promise<AttendanceSheet> => {
  const { data } = await apiClient.get<AttendanceSheet>('/attendance', {
    params: { classSectionId, date },
  });
  return data;
};

export const markAttendance = async (payload: AttendanceMarkPayload): Promise<void> => {
  await apiClient.post('/attendance', payload);
};
