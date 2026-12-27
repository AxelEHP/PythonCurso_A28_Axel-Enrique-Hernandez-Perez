import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { API_BASE_URL } from '../config/api.config';
import { AuthResponse, EmployeeProfile, LoginRequest } from '../../models/auth.model';

const TOKEN_STORAGE_KEY = 'vr_jwt_token';
const EMPLOYEE_STORAGE_KEY = 'vr_employee_profile';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  private readonly tokenSignal = signal<string | null>(this.loadInitialToken());
  private readonly employeeSignal = signal<EmployeeProfile | null>(this.loadInitialEmployee());

  readonly token = this.tokenSignal.asReadonly();
  readonly currentEmployee = this.employeeSignal.asReadonly();
  readonly isAuthenticated = computed(() => {
    const token = this.tokenSignal();
    const employee = this.employeeSignal();
    return Boolean(token && employee && employee.role === 'EMPLOYEE' && !this.isJwtExpired(token));
  });

  login(credentials: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${API_BASE_URL}/auth/login`, credentials).pipe(
      tap((response) => {
        this.persistSession(response.token, response.employee);
      })
    );
  }

  refreshProfile(): Observable<EmployeeProfile> {
    return this.http.get<EmployeeProfile>(`${API_BASE_URL}/auth/me`).pipe(
      tap((employee) => {
        this.employeeSignal.set(employee);
        if (typeof localStorage !== 'undefined') {
          localStorage.setItem(EMPLOYEE_STORAGE_KEY, JSON.stringify(employee));
        }
      })
    );
  }

  logout(): void {
    this.clearSession();
    void this.router.navigate(['/login']);
  }

  clearSession(): void {
    this.tokenSignal.set(null);
    this.employeeSignal.set(null);
    if (typeof localStorage !== 'undefined') {
      localStorage.removeItem(TOKEN_STORAGE_KEY);
      localStorage.removeItem(EMPLOYEE_STORAGE_KEY);
    }
  }

  private persistSession(token: string, employee: EmployeeProfile): void {
    this.tokenSignal.set(token);
    this.employeeSignal.set(employee);
    if (typeof localStorage !== 'undefined') {
      localStorage.setItem(TOKEN_STORAGE_KEY, token);
      localStorage.setItem(EMPLOYEE_STORAGE_KEY, JSON.stringify(employee));
    }
  }

  private loadInitialToken(): string | null {
    if (typeof localStorage === 'undefined') {
      return null;
    }
    const stored = localStorage.getItem(TOKEN_STORAGE_KEY);
    if (!stored || this.isJwtExpired(stored)) {
      localStorage.removeItem(TOKEN_STORAGE_KEY);
      localStorage.removeItem(EMPLOYEE_STORAGE_KEY);
      return null;
    }
    return stored;
  }

  private loadInitialEmployee(): EmployeeProfile | null {
    if (typeof localStorage === 'undefined') {
      return null;
    }
    const raw = localStorage.getItem(EMPLOYEE_STORAGE_KEY);
    if (!raw) {
      return null;
    }
    try {
      return JSON.parse(raw) as EmployeeProfile;
    } catch {
      localStorage.removeItem(EMPLOYEE_STORAGE_KEY);
      return null;
    }
  }

  private isJwtExpired(token: string): boolean {
    try {
      const parts = token.split('.');
      if (parts.length !== 3) {
        return true;
      }
      const base64 = parts[1].replace(/-/g, '+').replace(/_/g, '/');
      const payloadJson = atob(base64);
      const payload = JSON.parse(payloadJson) as { exp?: number };
      if (typeof payload.exp !== 'number') {
        return true;
      }
      return payload.exp * 1000 <= Date.now();
    } catch {
      return true;
    }
  }
}
