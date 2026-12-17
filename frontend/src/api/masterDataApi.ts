import axiosClient from './axiosClient';
import { ApiResponse, Category, Department, PagedResponse, User } from '../types';

export const masterDataApi = {
  // Departments
  getDepartments: () => axiosClient.get<any, ApiResponse<Department[]>>('/departments'),

  createDepartment: (data: { code: string; name: string; status?: string }) =>
    axiosClient.post<any, ApiResponse<Department>>('/departments', data),

  updateDepartment: (id: number, data: { code: string; name: string; status?: string }) =>
    axiosClient.put<any, ApiResponse<Department>>(`/departments/${id}`, data),

  changeDepartmentStatus: (id: number, status: string) =>
    axiosClient.patch<any, ApiResponse<void>>(`/departments/${id}/status`, null, { params: { status } }),

  // Categories
  getCategories: (all = false) =>
    axiosClient.get<any, ApiResponse<Category[]>>('/categories', { params: { all } }),

  createCategory: (data: { code: string; name: string; description?: string; status?: string }) =>
    axiosClient.post<any, ApiResponse<Category>>('/categories', data),

  updateCategory: (id: number, data: { code: string; name: string; description?: string; status?: string }) =>
    axiosClient.put<any, ApiResponse<Category>>(`/categories/${id}`, data),

  changeCategoryStatus: (id: number, status: string) =>
    axiosClient.patch<any, ApiResponse<void>>(`/categories/${id}/status`, null, { params: { status } }),

  // Users
  getUsers: (params?: { keyword?: string; roleCode?: string; status?: string; page?: number; size?: number }) =>
    axiosClient.get<any, ApiResponse<PagedResponse<User>>>('/users', { params }),

  getActiveStaffs: () => axiosClient.get<any, ApiResponse<User[]>>('/users/staffs'),

  createUser: (data: {
    username: string;
    email: string;
    password: string;
    fullName: string;
    phone?: string;
    departmentId?: number;
    roleCodes: string[];
  }) => axiosClient.post<any, ApiResponse<User>>('/users', data),

  updateUser: (
    id: number,
    data: {
      fullName: string;
      phone?: string;
      departmentId?: number;
      roleCodes: string[];
      status?: string;
    }
  ) => axiosClient.put<any, ApiResponse<User>>(`/users/${id}`, data),

  changeUserStatus: (id: number, status: string) =>
    axiosClient.patch<any, ApiResponse<void>>(`/users/${id}/status`, null, { params: { status } }),
};
