import { apiClient } from './client';
import { Student } from './students';

export interface ClassSection {
  id: number;
  name: string;
  academicYear: string;
  studentCount: number;
}

export interface ClassSectionPayload {
  name: string;
  academicYear: string;
}

export const listClassSections = async (academicYear?: string): Promise<ClassSection[]> => {
  const { data } = await apiClient.get<ClassSection[]>('/class-sections', {
    params: academicYear ? { academicYear } : {},
  });
  return data;
};

export const createClassSection = async (
  payload: ClassSectionPayload,
): Promise<ClassSection> => {
  const { data } = await apiClient.post<ClassSection>('/class-sections', payload);
  return data;
};

export const updateClassSection = async (
  id: number,
  payload: ClassSectionPayload,
): Promise<ClassSection> => {
  const { data } = await apiClient.put<ClassSection>(`/class-sections/${id}`, payload);
  return data;
};

export const deleteClassSection = async (id: number): Promise<void> => {
  await apiClient.delete(`/class-sections/${id}`);
};

export const listSectionStudents = async (id: number): Promise<Student[]> => {
  const { data } = await apiClient.get<Student[]>(`/class-sections/${id}/students`);
  return data;
};

export const assignStudent = async (id: number, studentId: number): Promise<void> => {
  await apiClient.post(`/class-sections/${id}/students`, { studentId });
};

export const removeStudent = async (id: number, studentId: number): Promise<void> => {
  await apiClient.delete(`/class-sections/${id}/students/${studentId}`);
};
