import { DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { finalize, forkJoin } from 'rxjs';
import { CustomerService } from '../../../core/services/customer.service';
import { RentalService } from '../../../core/services/rental.service';
import { VehicleService } from '../../../core/services/vehicle.service';
import { ParsedApiError, parseApiError } from '../../../models/api-error.model';
import { Customer } from '../../../models/customer.model';
import { Rental, TariffBreakdown } from '../../../models/rental.model';
import { Vehicle } from '../../../models/vehicle.model';
import { ErrorAlertComponent } from '../../../shared/components/error-alert/error-alert.component';
import { VehicleStatusBadgeComponent } from '../../../shared/components/vehicle-status-badge/vehicle-status-badge.component';

@Component({
  selector: 'app-new-rental',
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
          <h1>Registrar Nueva Renta</h1>
          <p class="page-subtitle">
            Flujo: Cliente &rarr; Selección de vehículo (estado actual visible) &rarr; Validación &rarr; Tarifa y registro.
          </p>
        </div>
        <a routerLink="/dashboard" class="btn btn-secondary">Volver al Dashboard</a>
      </div>

      <app-error-alert [error]="apiError()" (dismiss)="apiError.set(null)" />

      @if (createdRental(); as rental) {
        <div class="alert alert-success">
          <strong>¡Renta registrada exitosamente!</strong>
          Folio: <strong>{{ rental.rentalCode }}</strong> &middot;
          Vehículo: {{ rental.vehicleBrand }} {{ rental.vehicleModel }} ({{ rental.vehicleLicensePlate }}) &middot;
          Días pactados: {{ rental.plannedDays }} &middot;
          Total estimado: <strong>$ {{ rental.estimatedTotal | number:'1.2-2' }}</strong>
        </div>
      }

      <div class="rental-layout">
        <div class="card">
          <h2 class="card-title">Datos de la Renta</h2>

          <form [formGroup]="form" (ngSubmit)="submitRental()" novalidate>
            <div class="form-group">
              <label for="customerId">1. Cliente</label>
              <select id="customerId" class="form-control" formControlName="customerId">
                <option [ngValue]="0" disabled>Selecciona un cliente activo...</option>
                @for (c of customers(); track c.id) {
                  <option [ngValue]="c.id">{{ c.fullName }} ({{ c.phone }})</option>
                }
              </select>
              @if (isInvalid('customerId')) {
                <span class="field-error">Debes seleccionar un cliente activo.</span>
              }
            </div>

            <div class="form-group">
              <label for="vehicleId">2. Vehículo (muestra estado actual)</label>
              <select
                id="vehicleId"
                class="form-control"
                formControlName="vehicleId"
                (change)="onSelectionOrDateChanged()"
              >
                <option [ngValue]="0" disabled>Selecciona un vehículo de la flota...</option>
                @for (v of vehicles(); track v.id) {
                  <option [ngValue]="v.id">
                    {{ v.brand }} {{ v.model }} ({{ v.licensePlate }}) &mdash; {{ v.categoryName }} &mdash; [{{ v.statusLabel }}] ($ {{ v.dailyRate | number:'1.2-2' }}/día)
                  </option>
                }
              </select>
              @if (isInvalid('vehicleId')) {
                <span class="field-error">Debes seleccionar un vehículo.</span>
              }
            </div>

            <div class="grid-2">
              <div class="form-group">
                <label for="startDate">3. Fecha de inicio</label>
                <input
                  id="startDate"
                  type="date"
                  class="form-control"
                  formControlName="startDate"
                  (change)="onSelectionOrDateChanged()"
                />
              </div>

              <div class="form-group">
                <label for="expectedEndDate">4. Fecha esperada de devolución</label>
                <input
                  id="expectedEndDate"
                  type="date"
                  class="form-control"
                  formControlName="expectedEndDate"
                  (change)="onSelectionOrDateChanged()"
                />
              </div>
            </div>

            <div class="form-group">
              <label for="notes">Observaciones de entrega (opcional)</label>
              <textarea
                id="notes"
                rows="2"
                class="form-control"
                formControlName="notes"
                placeholder="Nivel de combustible, accesorios entregados, comentarios..."
              ></textarea>
            </div>

            <button
              type="submit"
              class="btn btn-primary submit-btn"
              [disabled]="submitting() || !canRentSelectedVehicle()"
            >
              {{ submitting() ? 'Registrando renta...' : 'Confirmar y Registrar Renta' }}
            </button>
          </form>
        </div>

        <div class="side-panels">
          <div class="card">
            <h2 class="card-title">Estado Actual del Vehículo Seleccionado</h2>
            @if (selectedVehicle(); as v) {
              <div class="vehicle-summary">
                <div class="vehicle-head">
                  <div>
                    <h3 class="vehicle-name">{{ v.brand }} {{ v.model }} ({{ v.modelYear }})</h3>
                    <div class="vehicle-meta">
                      Placa: <code>{{ v.licensePlate }}</code> &middot;
                      Categoría: <strong>{{ v.categoryName }}</strong> &middot;
                      Color: {{ v.color }}
                    </div>
                  </div>
                  <app-vehicle-status-badge [status]="v.status" />
                </div>

                <p class="vehicle-chars">{{ v.characteristics }}</p>

                <div class="rate-row">
                  <span>Tarifa diaria aplicada:</span>
                  <strong>$ {{ v.dailyRate | number:'1.2-2' }}</strong>
                </div>

                @if (v.status === 'AVAILABLE') {
                  <div class="alert alert-success status-msg">
                    Vehículo <strong>Disponible</strong> y validado para iniciar una renta.
                  </div>
                } @else {
                  <div class="alert alert-danger status-msg">
                    <strong>Bloqueado para renta:</strong> Este vehículo NO puede ser rentado porque su estado actual es
                    <strong>{{ v.statusLabel }}</strong>.
                    @if (v.statusNotes) {
                      <div class="notes-detail">Motivo registrado: {{ v.statusNotes }}</div>
                    }
                  </div>
                }
              </div>
            } @else {
              <div class="empty-state">
                Selecciona un vehículo para visualizar su estado actual, características y disponibilidad.
              </div>
            }
          </div>

          <div class="card">
            <h2 class="card-title">Cálculo Estimado de Tarifa</h2>
            @if (estimate(); as est) {
              <div class="estimate-box">
                <div class="est-line">
                  <span>Tarifa diaria:</span>
                  <strong>$ {{ est.dailyRate | number:'1.2-2' }}</strong>
                </div>
                <div class="est-line">
                  <span>Días contratados:</span>
                  <strong>{{ est.billedDays }} día(s)</strong>
                </div>
                <div class="est-total">
                  <span>Total estimado inicial:</span>
                  <strong>$ {{ est.totalAmount | number:'1.2-2' }}</strong>
                </div>
              </div>
            } @else {
              <div class="empty-state">
                {{ estimateError() || 'Selecciona vehículo y fechas válidas para calcular la tarifa.' }}
              </div>
            }
          </div>
        </div>
      </div>
    </div>
  `,
  styles: `
    .rental-layout {
      display: grid;
      grid-template-columns: 1.1fr 0.9fr;
      gap: 1.25rem;
      align-items: start;
    }
    @media (max-width: 980px) {
      .rental-layout { grid-template-columns: 1fr; }
    }
    .side-panels {
      display: flex;
      flex-direction: column;
      gap: 1.25rem;
    }
    .submit-btn {
      width: 100%;
      padding: 0.75rem;
    }
    .vehicle-head {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      gap: 0.75rem;
    }
    .vehicle-name {
      margin: 0;
      font-size: 1.1rem;
    }
    .vehicle-meta {
      font-size: 0.85rem;
      color: var(--text-secondary);
      margin-top: 0.25rem;
    }
    .vehicle-chars {
      margin: 0.75rem 0;
      font-size: 0.88rem;
      color: var(--text-secondary);
    }
    .rate-row {
      display: flex;
      justify-content: space-between;
      padding: 0.65rem 0.85rem;
      background: #f8fafc;
      border-radius: 8px;
      margin-bottom: 0.85rem;
    }
    .status-msg {
      margin-bottom: 0;
    }
    .notes-detail {
      margin-top: 0.35rem;
      font-size: 0.84rem;
    }
    .estimate-box {
      display: flex;
      flex-direction: column;
      gap: 0.6rem;
    }
    .est-line {
      display: flex;
      justify-content: space-between;
      font-size: 0.92rem;
    }
    .est-total {
      display: flex;
      justify-content: space-between;
      padding-top: 0.65rem;
      border-top: 1px solid var(--border-color);
      font-size: 1.15rem;
      color: var(--primary);
    }
  `,
})
export class NewRentalComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly customerService = inject(CustomerService);
  private readonly vehicleService = inject(VehicleService);
  private readonly rentalService = inject(RentalService);

  protected readonly customers = signal<Customer[]>([]);
  protected readonly vehicles = signal<Vehicle[]>([]);
  protected readonly estimate = signal<TariffBreakdown | null>(null);
  protected readonly estimateError = signal<string | null>(null);
  protected readonly submitting = signal(false);
  protected readonly apiError = signal<ParsedApiError | null>(null);
  protected readonly createdRental = signal<Rental | null>(null);

  private readonly todayStr = this.formatDate(new Date());
  private readonly defaultEndStr = this.formatDate(new Date(Date.now() + 3 * 86_400_000));

  protected readonly form = this.fb.nonNullable.group({
    customerId: [0, [Validators.required, Validators.min(1)]],
    vehicleId: [0, [Validators.required, Validators.min(1)]],
    startDate: [this.todayStr, [Validators.required]],
    expectedEndDate: [this.defaultEndStr, [Validators.required]],
    notes: [''],
  });

  protected readonly selectedVehicleId = signal<number>(0);

  protected readonly selectedVehicle = computed(() => {
    const id = this.selectedVehicleId();
    return this.vehicles().find((v) => v.id === id) ?? null;
  });

  protected readonly canRentSelectedVehicle = computed(() => {
    const v = this.selectedVehicle();
    return v !== null && v.status === 'AVAILABLE';
  });

  ngOnInit(): void {
    this.loadInitialData();
  }

  protected isInvalid(name: 'customerId' | 'vehicleId'): boolean {
    const ctrl = this.form.controls[name];
    return ctrl.invalid && (ctrl.dirty || ctrl.touched);
  }

  protected onSelectionOrDateChanged(): void {
    const raw = this.form.getRawValue();
    const vehicleId = Number(raw.vehicleId);
    this.selectedVehicleId.set(vehicleId);

    if (!vehicleId || !raw.startDate || !raw.expectedEndDate) {
      this.estimate.set(null);
      return;
    }

    if (raw.expectedEndDate < raw.startDate) {
      this.estimate.set(null);
      this.estimateError.set('La fecha esperada de devolución no puede ser anterior al inicio.');
      return;
    }

    this.estimateError.set(null);
    this.rentalService.estimate(vehicleId, raw.startDate, raw.expectedEndDate).subscribe({
      next: (breakdown) => this.estimate.set(breakdown),
      error: (err: unknown) => {
        this.estimate.set(null);
        this.estimateError.set(parseApiError(err).message);
      },
    });
  }

  protected submitRental(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    if (!this.canRentSelectedVehicle()) {
      return;
    }

    this.submitting.set(true);
    this.apiError.set(null);
    this.createdRental.set(null);

    const raw = this.form.getRawValue();
    this.rentalService
      .create({
        customerId: Number(raw.customerId),
        vehicleId: Number(raw.vehicleId),
        startDate: raw.startDate,
        expectedEndDate: raw.expectedEndDate,
        notes: raw.notes.trim() ? raw.notes.trim() : null,
      })
      .pipe(finalize(() => this.submitting.set(false)))
      .subscribe({
        next: (rental) => {
          this.createdRental.set(rental);
          this.form.patchValue({ vehicleId: 0, notes: '' });
          this.selectedVehicleId.set(0);
          this.estimate.set(null);
          this.refreshVehicles();
        },
        error: (err: unknown) => {
          this.apiError.set(parseApiError(err));
          this.refreshVehicles();
        },
      });
  }

  private loadInitialData(): void {
    forkJoin({
      customers: this.customerService.list(false),
      vehicles: this.vehicleService.list(),
    }).subscribe({
      next: ({ customers, vehicles }) => {
        this.customers.set(customers);
        this.vehicles.set(vehicles);
      },
      error: (err: unknown) => this.apiError.set(parseApiError(err)),
    });
  }

  private refreshVehicles(): void {
    this.vehicleService.list().subscribe({
      next: (list) => this.vehicles.set(list),
      error: (err: unknown) => this.apiError.set(parseApiError(err)),
    });
  }

  private formatDate(date: Date): string {
    return date.toISOString().slice(0, 10);
  }
}
