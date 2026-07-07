import { apiClient } from './client';

export interface Student {
  id: number;
  firstName: string;
  lastName: string;
  rollNumber: string;
  active: boolean;
  classSectionId: number | null;
  classSectionName: string | null;
}

export interface StudentPayload {
  firstName: string;
  lastName: string;
  rollNumber: string;
}

export interface StudentSearchParams {
  search?: string;
  active?: boolean;
}

export const listStudents = async (params: StudentSearchParams = {}): Promise<Student[]> => {
  const { data } = await apiClient.get<Student[]>('/students', { params });
  return data;
};

export const createStudent = async (payload: StudentPayload): Promise<Student> => {
  const { data } = await apiClient.post<Student>('/students', payload);
  return data;
};

export const updateStudent = async (id: number, payload: StudentPayload): Promise<Student> => {
  const { data } = await apiClient.put<Student>(`/students/${id}`, payload);
  return data;
};

export const deactivateStudent = async (id: number): Promise<Student> => {
  const { data } = await apiClient.post<Student>(`/students/${id}/deactivate`);
  return data;
};

export const activateStudent = async (id: number): Promise<Student> => {
  const { data } = await apiClient.post<Student>(`/students/${id}/activate`);
  return data;
};
