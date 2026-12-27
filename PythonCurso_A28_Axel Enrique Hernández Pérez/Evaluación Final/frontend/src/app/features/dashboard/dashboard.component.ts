import { DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { finalize, forkJoin } from 'rxjs';
import { ReportService } from '../../core/services/report.service';
import { ParsedApiError, parseApiError } from '../../models/api-error.model';
import { Rental, RentalStatus } from '../../models/rental.model';
import { AvailabilityReport } from '../../models/report.model';
import { ErrorAlertComponent } from '../../shared/components/error-alert/error-alert.component';
import { VehicleStatusBadgeComponent } from '../../shared/components/vehicle-status-badge/vehicle-status-badge.component';

type ReportTab = 'availability' | 'active' | 'history';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    DecimalPipe,
    FormsModule,
    RouterLink,
    ErrorAlertComponent,
    VehicleStatusBadgeComponent,
  ],
  template: `
    <div class="page-container">
      <div class="page-header">
        <div>
          <h1>Dashboard Operativo y Reportes</h1>
          <p class="page-subtitle">
            Supervisión en tiempo real de disponibilidad de flota, rentas activas e histórico de operaciones.
          </p>
        </div>
        <div class="actions-row">
          <a routerLink="/rentals/new" class="btn btn-primary">+ Nueva Renta</a>
          <a routerLink="/rentals/return" class="btn btn-secondary">Registrar Devolución</a>
          <button type="button" class="btn btn-secondary" (click)="loadAllReports()" [disabled]="loading()">
            {{ loading() ? 'Actualizando...' : 'Actualizar' }}
          </button>
        </div>
      </div>

      <app-error-alert [error]="apiError()" (dismiss)="apiError.set(null)" />

      @if (availability(); as rep) {
        <div class="grid-kpi">
          <div class="card kpi-card">
            <span class="kpi-label">Flota Total</span>
            <strong class="kpi-value">{{ rep.totalVehicles }}</strong>
          </div>
          <div class="card kpi-card kpi-success">
            <span class="kpi-label">Disponibles</span>
            <strong class="kpi-value">{{ rep.availableCount }}</strong>
          </div>
          <div class="card kpi-card kpi-info">
            <span class="kpi-label">Rentados (Activas)</span>
            <strong class="kpi-value">{{ rep.rentedCount }}</strong>
          </div>
          <div class="card kpi-card kpi-danger">
            <span class="kpi-label">Falla Mecánica</span>
            <strong class="kpi-value">{{ rep.mechanicalFailureCount }}</strong>
          </div>
          <div class="card kpi-card kpi-maintenance">
            <span class="kpi-label">Mantenimiento</span>
            <strong class="kpi-value">{{ rep.maintenanceCount }}</strong>
          </div>
        </div>
      }

      <div class="tabs-bar">
        <button
          type="button"
          class="tab-btn"
          [class.active]="activeTab() === 'availability'"
          (click)="activeTab.set('availability')"
        >
          1. Disponibilidad de Vehículos
        </button>
        <button
          type="button"
          class="tab-btn"
          [class.active]="activeTab() === 'active'"
          (click)="activeTab.set('active')"
        >
          2. Rentas Activas ({{ activeRentals().length }})
        </button>
        <button
          type="button"
          class="tab-btn"
          [class.active]="activeTab() === 'history'"
          (click)="activeTab.set('history')"
        >
          3. Rentas Realizadas (Histórico)
        </button>
      </div>

      @if (activeTab() === 'availability') {
        @if (availability(); as rep) {
          <div class="card">
            <h2 class="card-title">Disponibilidad por Categoría</h2>
            <div class="table-wrapper">
              <table class="data-table">
                <thead>
                  <tr>
                    <th>Categoría</th>
                    <th>Tarifa Base / Día</th>
                    <th>Total</th>
                    <th>Disponibles</th>
                    <th>Rentados</th>
                    <th>Falla Mecánica</th>
                    <th>Mantenimiento</th>
                  </tr>
                </thead>
                <tbody>
                  @for (cat of rep.byCategory; track cat.categoryId) {
                    <tr>
                      <td><strong>{{ cat.categoryName }}</strong></td>
                      <td>$ {{ cat.baseDailyRate | number:'1.2-2' }}</td>
                      <td>{{ cat.totalVehicles }}</td>
                      <td><span class="badge badge-available">{{ cat.availableCount }}</span></td>
                      <td><span class="badge badge-rented">{{ cat.rentedCount }}</span></td>
                      <td><span class="badge badge-mechanical-failure">{{ cat.mechanicalFailureCount }}</span></td>
                      <td><span class="badge badge-maintenance">{{ cat.maintenanceCount }}</span></td>
                    </tr>
                  }
                </tbody>
              </table>
            </div>
          </div>

          <div class="card">
            <h2 class="card-title">Detalle de Flota Actual</h2>
            <div class="table-wrapper">
              <table class="data-table">
                <thead>
                  <tr>
                    <th>Vehículo</th>
                    <th>Placa</th>
                    <th>Categoría</th>
                    <th>Tarifa Diaria</th>
                    <th>Estado Actual</th>
                    <th>Observaciones</th>
                  </tr>
                </thead>
                <tbody>
                  @for (v of rep.vehicles; track v.id) {
                    <tr>
                      <td><strong>{{ v.brand }} {{ v.model }}</strong> ({{ v.modelYear }})</td>
                      <td><code>{{ v.licensePlate }}</code></td>
                      <td>{{ v.categoryName }}</td>
                      <td>$ {{ v.dailyRate | number:'1.2-2' }}</td>
                      <td><app-vehicle-status-badge [status]="v.status" /></td>
                      <td>{{ v.statusNotes || '—' }}</td>
                    </tr>
                  } @empty {
                    <tr>
                      <td colspan="6" class="empty-state">No hay vehículos registrados.</td>
                    </tr>
                  }
                </tbody>
              </table>
            </div>
          </div>
        }
      }

      @if (activeTab() === 'active') {
        <div class="card">
          <h2 class="card-title">Reporte de Rentas Activas</h2>
          <div class="table-wrapper">
            <table class="data-table">
              <thead>
                <tr>
                  <th>Folio</th>
                  <th>Cliente</th>
                  <th>Vehículo</th>
                  <th>Inicio</th>
                  <th>Devolución Esperada</th>
                  <th>Total Estimado</th>
                  <th>Estado / Retraso</th>
                  <th>Acción</th>
                </tr>
              </thead>
              <tbody>
                @for (r of activeRentals(); track r.id) {
                  <tr>
                    <td><strong>{{ r.rentalCode }}</strong></td>
                    <td>
                      <div>{{ r.customerName }}</div>
                      <small>{{ r.customerPhone }}</small>
                    </td>
                    <td>
                      <div>{{ r.vehicleBrand }} {{ r.vehicleModel }}</div>
                      <small>{{ r.vehicleLicensePlate }} &middot; {{ r.categoryName }}</small>
                    </td>
                    <td>{{ r.startDate }}</td>
                    <td>{{ r.expectedEndDate }}</td>
                    <td>$ {{ r.estimatedTotal | number:'1.2-2' }}</td>
                    <td>
                      @if (r.overdue) {
                        <span class="badge badge-mechanical-failure">
                          Retraso: {{ r.overdueDays }} día(s)
                        </span>
                      } @else {
                        <span class="badge badge-active">En curso</span>
                      }
                    </td>
                    <td>
                      <a
                        class="btn btn-primary btn-sm"
                        [routerLink]="['/rentals/return']"
                        [queryParams]="{ rentalId: r.id }"
                      >
                        Devolver
                      </a>
                    </td>
                  </tr>
                } @empty {
                  <tr>
                    <td colspan="8" class="empty-state">No existen rentas activas en este momento.</td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        </div>
      }

      @if (activeTab() === 'history') {
        <div class="card">
          <div class="history-header">
            <h2 class="card-title">Histórico de Rentas Realizadas</h2>
            <div class="filters-row">
              <select class="form-control filter-input" [(ngModel)]="historyStatusFilter" (ngModelChange)="applyHistoryFilter()">
                <option value="">Todos los estados</option>
                <option value="ACTIVE">Activas</option>
                <option value="RETURNED">Devueltas</option>
              </select>
              <input
                type="date"
                class="form-control filter-input"
                [(ngModel)]="historyFromDate"
                aria-label="Fecha desde"
              />
              <input
                type="date"
                class="form-control filter-input"
                [(ngModel)]="historyToDate"
                aria-label="Fecha hasta"
              />
              <button type="button" class="btn btn-primary btn-sm" (click)="applyHistoryFilter()">
                Filtrar
              </button>
              <button type="button" class="btn btn-secondary btn-sm" (click)="clearHistoryFilter()">
                Limpiar
              </button>
            </div>
          </div>

          <div class="table-wrapper">
            <table class="data-table">
              <thead>
                <tr>
                  <th>Folio</th>
                  <th>Cliente</th>
                  <th>Vehículo</th>
                  <th>Periodo</th>
                  <th>Devolución Real</th>
                  <th>Mora</th>
                  <th>Total</th>
                  <th>Estado Renta</th>
                  <th>Estado Retorno</th>
                </tr>
              </thead>
              <tbody>
                @for (r of historyRentals(); track r.id) {
                  <tr>
                    <td><strong>{{ r.rentalCode }}</strong></td>
                    <td>{{ r.customerName }}</td>
                    <td>{{ r.vehicleBrand }} {{ r.vehicleModel }} ({{ r.vehicleLicensePlate }})</td>
                    <td>{{ r.startDate }} a {{ r.expectedEndDate }}</td>
                    <td>{{ r.actualReturnDate || 'Pendiente' }}</td>
                    <td>$ {{ r.lateFeeApplied | number:'1.2-2' }}</td>
                    <td>
                      <strong>$ {{ (r.finalTotal ?? r.estimatedTotal) | number:'1.2-2' }}</strong>
                    </td>
                    <td>
                      <span class="badge" [class]="r.status === 'ACTIVE' ? 'badge-active' : 'badge-returned'">
                        {{ r.statusLabel }}
                      </span>
                    </td>
                    <td>
                      @if (r.vehicleStatusAtReturn) {
                        <app-vehicle-status-badge [status]="r.vehicleStatusAtReturn" />
                      } @else {
                        <span>En renta</span>
                      }
                    </td>
                  </tr>
                } @empty {
                  <tr>
                    <td colspan="9" class="empty-state">No hay registros para los filtros seleccionados.</td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        </div>
      }
    </div>
  `,
  styles: `
    .kpi-card {
      display: flex;
      flex-direction: column;
      gap: 0.35rem;
      border-top: 4px solid #cbd5e1;
    }
    .kpi-success { border-top-color: #16a34a; }
    .kpi-info { border-top-color: #0284c7; }
    .kpi-danger { border-top-color: #dc2626; }
    .kpi-maintenance { border-top-color: #7c3aed; }
    .kpi-label {
      font-size: 0.8rem;
      color: var(--text-secondary);
      font-weight: 600;
      text-transform: uppercase;
    }
    .kpi-value {
      font-size: 1.8rem;
      font-weight: 800;
    }
    .tabs-bar {
      display: flex;
      flex-wrap: wrap;
      gap: 0.5rem;
      margin-bottom: 1rem;
    }
    .tab-btn {
      background: #ffffff;
      border: 1px solid var(--border-color);
      color: var(--text-secondary);
      padding: 0.6rem 1rem;
      border-radius: 10px;
      font-weight: 600;
      cursor: pointer;
    }
    .tab-btn.active {
      background: var(--primary);
      border-color: var(--primary);
      color: #ffffff;
    }
    .history-header {
      display: flex;
      flex-wrap: wrap;
      justify-content: space-between;
      align-items: center;
      gap: 0.75rem;
      margin-bottom: 1rem;
    }
    .history-header .card-title { margin: 0; }
    .filters-row {
      display: flex;
      flex-wrap: wrap;
      gap: 0.5rem;
      align-items: center;
    }
    .filter-input {
      width: auto;
      min-width: 150px;
    }
  `,
})
export class DashboardComponent implements OnInit {
  private readonly reportService = inject(ReportService);

  protected readonly loading = signal(false);
  protected readonly apiError = signal<ParsedApiError | null>(null);
  protected readonly activeTab = signal<ReportTab>('availability');
  protected readonly availability = signal<AvailabilityReport | null>(null);
  protected readonly activeRentals = signal<Rental[]>([]);
  protected readonly historyRentals = signal<Rental[]>([]);

  protected historyStatusFilter: RentalStatus | '' = '';
  protected historyFromDate = '';
  protected historyToDate = '';

  ngOnInit(): void {
    this.loadAllReports();
  }

  protected loadAllReports(): void {
    this.loading.set(true);
    this.apiError.set(null);

    forkJoin({
      availability: this.reportService.getVehicleAvailability(),
      active: this.reportService.getActiveRentals(),
      history: this.reportService.getRentalHistory(
        this.historyStatusFilter,
        this.historyFromDate || undefined,
        this.historyToDate || undefined
      ),
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (result) => {
          this.availability.set(result.availability);
          this.activeRentals.set(result.active);
          this.historyRentals.set(result.history);
        },
        error: (err: unknown) => {
          this.apiError.set(parseApiError(err, 'No se pudieron cargar los reportes.'));
        },
      });
  }

  protected applyHistoryFilter(): void {
    this.loading.set(true);
    this.apiError.set(null);

    this.reportService
      .getRentalHistory(
        this.historyStatusFilter,
        this.historyFromDate || undefined,
        this.historyToDate || undefined
      )
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (list) => this.historyRentals.set(list),
        error: (err: unknown) => this.apiError.set(parseApiError(err)),
      });
  }

  protected clearHistoryFilter(): void {
    this.historyStatusFilter = '';
    this.historyFromDate = '';
    this.historyToDate = '';
    this.applyHistoryFilter();
  }
}
