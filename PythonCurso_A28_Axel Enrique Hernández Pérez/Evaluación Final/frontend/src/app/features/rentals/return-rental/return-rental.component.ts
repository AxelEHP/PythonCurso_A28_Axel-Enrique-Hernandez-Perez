import { DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { RentalService } from '../../../core/services/rental.service';
import { ParsedApiError, parseApiError } from '../../../models/api-error.model';
import { Rental } from '../../../models/rental.model';
import { VehicleStatus } from '../../../models/vehicle.model';
import { ErrorAlertComponent } from '../../../shared/components/error-alert/error-alert.component';
import { VehicleStatusBadgeComponent } from '../../../shared/components/vehicle-status-badge/vehicle-status-badge.component';

@Component({
  selector: 'app-return-rental',
  standalone: true,
  imports: [
    DecimalPipe,
    ReactiveFormsModule,
    RouterLink,
    ErrorAlertComponent,
    VehicleStatusBadgeComponent,
  ],
  template: `
    <div class="page-container">
      <div class="page-header">
        <div>
          <h1>Registro de Devoluciones</h1>
          <p class="page-subtitle">
            Procesa el retorno de vehículos rentados, calcula recargos por retraso y actualiza la disponibilidad.
          </p>
        </div>
        <a routerLink="/dashboard" class="btn btn-secondary">Volver al Dashboard</a>
      </div>

      <app-error-alert [error]="apiError()" (dismiss)="apiError.set(null)" />

      @if (completedRental(); as closed) {
        <div class="alert alert-success">
          <div class="receipt-title">
            <strong>Devolución procesada: {{ closed.rentalCode }}</strong>
          </div>
          <div class="receipt-grid">
            <span>Cliente: <strong>{{ closed.customerName }}</strong></span>
            <span>Vehículo: <strong>{{ closed.vehicleBrand }} {{ closed.vehicleModel }} ({{ closed.vehicleLicensePlate }})</strong></span>
            <span>Fecha real devolución: <strong>{{ closed.actualReturnDate }}</strong></span>
            <span>Recargo por mora: <strong>$ {{ closed.lateFeeApplied | number:'1.2-2' }}</strong></span>
            <span>Total final cobrado: <strong>$ {{ closed.finalTotal | number:'1.2-2' }}</strong></span>
            <span>Estado final del vehículo: <app-vehicle-status-badge [status]="closed.vehicleStatusAtReturn!" /></span>
          </div>
        </div>
      }

      <div class="return-layout">
        <div class="card">
          <div class="list-head">
            <h2 class="card-title">Rentas Activas Pendientes ({{ activeRentals().length }})</h2>
            <button type="button" class="btn btn-secondary btn-sm" (click)="loadActiveRentals()" [disabled]="loading()">
              Actualizar
            </button>
          </div>

          <div class="table-wrapper">
            <table class="data-table">
              <thead>
                <tr>
                  <th>Folio</th>
                  <th>Cliente</th>
                  <th>Vehículo</th>
                  <th>Periodo</th>
                  <th>Tarifa / Día</th>
                  <th>Acción</th>
                </tr>
              </thead>
              <tbody>
                @for (r of activeRentals(); track r.id) {
                  <tr [class.selected-row]="selectedRental()?.id === r.id">
                    <td>
                      <strong>{{ r.rentalCode }}</strong>
                      @if (r.overdue) {
                        <div><span class="badge badge-mechanical-failure">Retraso {{ r.overdueDays }}d</span></div>
                      }
                    </td>
                    <td>{{ r.customerName }}</td>
                    <td>
                      {{ r.vehicleBrand }} {{ r.vehicleModel }}
                      <div><code>{{ r.vehicleLicensePlate }}</code></div>
                    </td>
                    <td>{{ r.startDate }} &rarr; {{ r.expectedEndDate }}</td>
                    <td>$ {{ r.dailyRateApplied | number:'1.2-2' }}</td>
                    <td>
                      <button type="button" class="btn btn-primary btn-sm" (click)="selectRental(r)">
                        Seleccionar
                      </button>
                    </td>
                  </tr>
                } @empty {
                  <tr>
                    <td colspan="6" class="empty-state">
                      {{ loading() ? 'Cargando rentas activas...' : 'No hay rentas activas pendientes de devolución.' }}
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        </div>

        <div class="card">
          <h2 class="card-title">Procesar Devolución</h2>

          @if (selectedRental(); as rental) {
            <div class="selected-summary">
              <div><strong>Folio:</strong> {{ rental.rentalCode }}</div>
              <div><strong>Cliente:</strong> {{ rental.customerName }}</div>
              <div><strong>Vehículo:</strong> {{ rental.vehicleBrand }} {{ rental.vehicleModel }} ({{ rental.vehicleLicensePlate }})</div>
              <div><strong>Inicio / Esperada:</strong> {{ rental.startDate }} / {{ rental.expectedEndDate }}</div>
              <div><strong>Total estimado pactado:</strong> $ {{ rental.estimatedTotal | number:'1.2-2' }}</div>
              <div>
                <strong>Estado al iniciar renta:</strong>
                <app-vehicle-status-badge [status]="rental.vehicleStatusAtStart" />
              </div>
            </div>

            <form [formGroup]="form" (ngSubmit)="submitReturn()" novalidate>
              <div class="form-group">
                <label for="actualReturnDate">Fecha real de devolución</label>
                <input id="actualReturnDate" type="date" class="form-control" formControlName="actualReturnDate" />
              </div>

              @if (isLateReturn()) {
                <div class="alert alert-warning">
                  La fecha real supera la fecha esperada ({{ rental.expectedEndDate }}). Se aplicará recargo por mora automático (1.5x tarifa diaria por día extra).
                </div>
              }

              <div class="form-group failure-check">
                <label>
                  <input
                    type="checkbox"
                    formControlName="mechanicalFailureReported"
                    (change)="onFailureToggle()"
                  />
                  El vehículo presenta falla mecánica al devolverse
                </label>
              </div>

              <div class="form-group">
                <label for="resultingVehicleStatus">Estado resultante del vehículo</label>
                <select id="resultingVehicleStatus" class="form-control" formControlName="resultingVehicleStatus">
                  <option value="AVAILABLE" [disabled]="form.controls.mechanicalFailureReported.value">
                    Disponible (Liberar vehículo para próximas rentas)
                  </option>
                  <option value="MECHANICAL_FAILURE">Falla Mecánica (Bloquear disponibilidad)</option>
                  <option value="MAINTENANCE">Mantenimiento (Enviar a servicio técnico)</option>
                </select>
              </div>

              <div class="form-group">
                <label for="returnNotes">
                  Observaciones de devolución
                  @if (requiresNotes()) {
                    <span class="required-mark">(Obligatorio por falla / mantenimiento)</span>
                  }
                </label>
                <textarea
                  id="returnNotes"
                  rows="3"
                  class="form-control"
                  formControlName="notes"
                  placeholder="Describe estado general, nivel de gasolina o detalle de falla mecánica..."
                ></textarea>
              </div>

              <button type="submit" class="btn btn-success submit-btn" [disabled]="submitting()">
                {{ submitting() ? 'Procesando devolución...' : 'Confirmar Devolución y Actualizar Estado' }}
              </button>
            </form>
          } @else {
            <div class="empty-state">
              Selecciona una renta activa de la tabla para procesar su devolución y liberar o bloquear el vehículo.
            </div>
          }
        </div>
      </div>
    </div>
  `,
  styles: `
    .return-layout {
      display: grid;
      grid-template-columns: 1.15fr 0.85fr;
      gap: 1.25rem;
      align-items: start;
    }
    @media (max-width: 1024px) {
      .return-layout { grid-template-columns: 1fr; }
    }
    .list-head {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 1rem;
    }
    .list-head .card-title { margin: 0; }
    .selected-row {
      background: #eff6ff;
    }
    .selected-summary {
      background: #f8fafc;
      border: 1px solid var(--border-color);
      border-radius: 10px;
      padding: 0.9rem;
      margin-bottom: 1rem;
      display: flex;
      flex-direction: column;
      gap: 0.35rem;
      font-size: 0.88rem;
    }
    .failure-check label {
      display: flex;
      align-items: center;
      gap: 0.5rem;
      cursor: pointer;
    }
    .required-mark {
      color: var(--danger);
      font-weight: 600;
    }
    .submit-btn {
      width: 100%;
      padding: 0.75rem;
    }
    .receipt-title {
      margin-bottom: 0.5rem;
    }
    .receipt-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
      gap: 0.45rem;
      font-size: 0.88rem;
    }
  `,
})
export class ReturnRentalComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly rentalService = inject(RentalService);
  private readonly route = inject(ActivatedRoute);

  protected readonly activeRentals = signal<Rental[]>([]);
  protected readonly selectedRental = signal<Rental | null>(null);
  protected readonly completedRental = signal<Rental | null>(null);
  protected readonly loading = signal(false);
  protected readonly submitting = signal(false);
  protected readonly apiError = signal<ParsedApiError | null>(null);

  protected readonly form = this.fb.nonNullable.group({
    actualReturnDate: [new Date().toISOString().slice(0, 10), [Validators.required]],
    mechanicalFailureReported: [false],
    resultingVehicleStatus: ['AVAILABLE' as VehicleStatus, [Validators.required]],
    notes: [''],
  });

  protected readonly requiresNotes = computed(() => {
    const status = this.form.controls.resultingVehicleStatus.value;
    return this.form.controls.mechanicalFailureReported.value || status !== 'AVAILABLE';
  });

  ngOnInit(): void {
    this.loadActiveRentals();
  }

  protected loadActiveRentals(): void {
    this.loading.set(true);
    const requestedId = Number(this.route.snapshot.queryParamMap.get('rentalId') || '0');

    this.rentalService
      .list('ACTIVE')
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (list) => {
          this.activeRentals.set(list);
          if (requestedId > 0) {
            const found = list.find((r) => r.id === requestedId);
            if (found) {
              this.selectRental(found);
            }
          }
        },
        error: (err: unknown) => this.apiError.set(parseApiError(err)),
      });
  }

  protected selectRental(rental: Rental): void {
    this.selectedRental.set(rental);
    this.apiError.set(null);
    this.form.reset({
      actualReturnDate: new Date().toISOString().slice(0, 10),
      mechanicalFailureReported: false,
      resultingVehicleStatus: 'AVAILABLE',
      notes: '',
    });
  }

  protected onFailureToggle(): void {
    if (this.form.controls.mechanicalFailureReported.value) {
      this.form.patchValue({ resultingVehicleStatus: 'MECHANICAL_FAILURE' });
    }
  }

  protected isLateReturn(): boolean {
    const rental = this.selectedRental();
    const actual = this.form.controls.actualReturnDate.value;
    return Boolean(rental && actual && actual > rental.expectedEndDate);
  }

  protected submitReturn(): void {
    const rental = this.selectedRental();
    if (!rental || this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting.set(true);
    this.apiError.set(null);
    this.completedRental.set(null);

    const raw = this.form.getRawValue();
    this.rentalService
      .returnRental(rental.id, {
        actualReturnDate: raw.actualReturnDate,
        resultingVehicleStatus: raw.resultingVehicleStatus,
        mechanicalFailureReported: raw.mechanicalFailureReported,
        notes: raw.notes.trim() ? raw.notes.trim() : null,
      })
      .pipe(finalize(() => this.submitting.set(false)))
      .subscribe({
        next: (closed) => {
          this.completedRental.set(closed);
          this.selectedRental.set(null);
          this.loadActiveRentals();
        },
        error: (err: unknown) => {
          this.apiError.set(parseApiError(err));
        },
      });
  }
}
