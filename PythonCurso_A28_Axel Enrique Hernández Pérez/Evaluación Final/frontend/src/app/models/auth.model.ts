export type EmployeeRole = 'EMPLOYEE';

export interface LoginRequest {
  username: string;
  password: string;
}

export interface EmployeeProfile {
  id: number;
  employeeNumber: string;
  fullName: string;
  birthDate: string;
  phone: string;
  username: string;
  role: EmployeeRole;
  active: boolean;
}

export interface AuthResponse {
  token: string;
  tokenType: string;
  expiresInMs: number;
  employee: EmployeeProfile;
}
