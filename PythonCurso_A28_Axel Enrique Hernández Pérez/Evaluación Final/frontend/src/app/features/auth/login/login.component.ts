import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { finalize } from 'rxjs';
import { AuthService } from '../../../core/services/auth.service';
import { ParsedApiError, parseApiError } from '../../../models/api-error.model';
import { ErrorAlertComponent } from '../../../shared/components/error-alert/error-alert.component';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule, ErrorAlertComponent],
  template: `
    <div class="login-wrapper">
      <div class="login-card card">
        <div class="login-brand">
          <div class="brand-badge">RV</div>
          <h1>Sistema de Renta de Vehículos</h1>
          <p class="page-subtitle">Acceso exclusivo para personal autorizado (Rol: EMPLOYEE)</p>
        </div>

        @if (sessionExpired()) {
          <div class="alert alert-warning">
            Tu sesión expiró o dejó de ser válida. Inicia sesión nuevamente.
          </div>
        }

        <app-error-alert [error]="apiError()" (dismiss)="apiError.set(null)" />

        <form [formGroup]="form" (ngSubmit)="submit()" novalidate>
          <div class="form-group">
            <label for="username">Usuario o Número de Empleado</label>
            <input
              id="username"
              type="text"
              class="form-control"
              formControlName="username"
              placeholder="Ej. carlos.mendoza o EMP-001"
              autocomplete="username"
            />
            @if (isInvalid('username')) {
              <span class="field-error">Ingresa tu usuario o número de empleado.</span>
            }
          </div>

          <div class="form-group">
            <label for="password">Contraseña</label>
            <input
              id="password"
              type="password"
              class="form-control"
              formControlName="password"
              placeholder="Ingresa tu contraseña"
              autocomplete="current-password"
            />
            @if (isInvalid('password')) {
              <span class="field-error">La contraseña debe tener al menos 4 caracteres.</span>
            }
          </div>

          <button type="submit" class="btn btn-primary submit-btn" [disabled]="loading()">
            {{ loading() ? 'Validando acceso...' : 'Iniciar Sesión' }}
          </button>
        </form>

        <div class="demo-hint">
          <strong>Empleados de prueba precargados (BD):</strong>
          <div><code>carlos.mendoza</code> / <code>Emp2026!</code></div>
          <div><code>ana.torres</code> / <code>Renta2026!</code></div>
        </div>
      </div>
    </div>
  `,
  styles: `
    .login-wrapper {
      min-height: 100vh;
      display: grid;
      place-items: center;
      padding: 1.5rem;
      background: linear-gradient(135deg, #0f172a 0%, #1e3a8a 100%);
    }
    .login-card {
      width: 100%;
      max-width: 440px;
      padding: 2rem;
    }
    .login-brand {
      text-align: center;
      margin-bottom: 1.5rem;
    }
    .brand-badge {
      width: 48px;
      height: 48px;
      border-radius: 12px;
      background: #1d4ed8;
      color: #ffffff;
      display: inline-grid;
      place-items: center;
      font-weight: 800;
      font-size: 1.15rem;
      margin-bottom: 0.75rem;
    }
    .login-brand h1 {
      margin: 0;
      font-size: 1.35rem;
    }
    .submit-btn {
      width: 100%;
      padding: 0.72rem;
      margin-top: 0.5rem;
    }
    .demo-hint {
      margin-top: 1.35rem;
      padding: 0.85rem;
      border-radius: 10px;
      background: #f8fafc;
      border: 1px solid #e2e8f0;
      font-size: 0.82rem;
      color: #475569;
      display: flex;
      flex-direction: column;
      gap: 0.25rem;
    }
  `,
})
export class LoginComponent {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  protected readonly loading = signal(false);
  protected readonly apiError = signal<ParsedApiError | null>(null);
  protected readonly sessionExpired = signal(
    this.route.snapshot.queryParamMap.get('expired') === '1'
  );

  protected readonly form = this.fb.nonNullable.group({
    username: ['', [Validators.required, Validators.maxLength(50)]],
    password: ['', [Validators.required, Validators.minLength(4)]],
  });

  protected isInvalid(controlName: 'username' | 'password'): boolean {
    const ctrl = this.form.controls[controlName];
    return ctrl.invalid && (ctrl.dirty || ctrl.touched);
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    this.apiError.set(null);

    this.authService
      .login(this.form.getRawValue())
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: () => {
          const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl') || '/dashboard';
          void this.router.navigateByUrl(returnUrl);
        },
        error: (err: unknown) => {
          this.apiError.set(parseApiError(err, 'Credenciales inválidas.'));
        },
      });
  }
}
