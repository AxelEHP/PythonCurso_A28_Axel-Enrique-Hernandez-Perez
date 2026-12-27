import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  template: `
    <header class="navbar">
      <div class="navbar-inner">
        <a routerLink="/dashboard" class="brand">
          <span class="brand-mark">RV</span>
          <div>
            <div class="brand-title">Renta de Vehículos</div>
            <div class="brand-sub">Panel Operativo</div>
          </div>
        </a>

        <nav class="nav-links" aria-label="Navegación principal">
          <a routerLink="/dashboard" routerLinkActive="active">Dashboard y Reportes</a>
          <a routerLink="/customers" routerLinkActive="active">Clientes</a>
          <a routerLink="/vehicles" routerLinkActive="active">Vehículos</a>
          <a routerLink="/rentals/new" routerLinkActive="active">Nueva Renta</a>
          <a routerLink="/rentals/return" routerLinkActive="active">Devoluciones</a>
        </nav>

        @if (employee(); as emp) {
          <div class="user-box">
            <div class="user-meta">
              <span class="user-name">{{ emp.fullName }}</span>
              <span class="user-role">{{ emp.employeeNumber }} &middot; {{ emp.role }}</span>
            </div>
            <button type="button" class="btn btn-secondary btn-sm" (click)="logout()">
              Cerrar sesión
            </button>
          </div>
        }
      </div>
    </header>
  `,
  styles: `
    .navbar {
      background: #0f172a;
      color: #f8fafc;
      border-bottom: 1px solid #1e293b;
      position: sticky;
      top: 0;
      z-index: 30;
    }
    .navbar-inner {
      max-width: 1320px;
      margin: 0 auto;
      padding: 0.75rem 1.5rem;
      display: flex;
      flex-wrap: wrap;
      align-items: center;
      justify-content: space-between;
      gap: 1rem;
    }
    .brand {
      display: flex;
      align-items: center;
      gap: 0.65rem;
      color: inherit;
      text-decoration: none;
    }
    .brand-mark {
      width: 36px;
      height: 36px;
      border-radius: 9px;
      background: #2563eb;
      display: grid;
      place-items: center;
      font-weight: 800;
      font-size: 0.9rem;
    }
    .brand-title {
      font-weight: 700;
      font-size: 0.98rem;
      line-height: 1.2;
    }
    .brand-sub {
      font-size: 0.72rem;
      color: #94a3b8;
    }
    .nav-links {
      display: flex;
      flex-wrap: wrap;
      gap: 0.35rem;
    }
    .nav-links a {
      color: #cbd5e1;
      text-decoration: none;
      padding: 0.45rem 0.78rem;
      border-radius: 8px;
      font-size: 0.87rem;
      font-weight: 500;
      transition: background-color 0.15s ease, color 0.15s ease;
    }
    .nav-links a:hover {
      background: #1e293b;
      color: #ffffff;
    }
    .nav-links a.active {
      background: #2563eb;
      color: #ffffff;
      font-weight: 600;
    }
    .user-box {
      display: flex;
      align-items: center;
      gap: 0.85rem;
    }
    .user-meta {
      display: flex;
      flex-direction: column;
      text-align: right;
    }
    .user-name {
      font-size: 0.84rem;
      font-weight: 600;
    }
    .user-role {
      font-size: 0.72rem;
      color: #94a3b8;
    }
  `,
})
export class NavbarComponent {
  private readonly authService = inject(AuthService);
  protected readonly employee = this.authService.currentEmployee;

  protected logout(): void {
    this.authService.logout();
  }
}
