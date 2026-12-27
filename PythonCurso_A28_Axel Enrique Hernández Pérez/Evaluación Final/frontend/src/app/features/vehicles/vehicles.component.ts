import { DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize, forkJoin } from 'rxjs';
import { CategoryService } from '../../core/services/category.service';
import { VehicleService } from '../../core/services/vehicle.service';
import { ParsedApiError, parseApiError } from '../../models/api-error.model';
import { VehicleCategory } from '../../models/category.model';
import { Vehicle, VehicleStatus } from '../../models/vehicle.model';
import { ErrorAlertComponent } from '../../shared/components/error-alert/error-alert.component';
import { VehicleStatusBadgeComponent } from '../../shared/components/vehicle-status-badge/vehicle-status-badge.component';

@Component({
  selector: 'app-vehicles',
  standalone: true,
  imports: [
    DecimalPipe,
    FormsModule,
    ReactiveFormsModule,
    ErrorAlertComponent,
    VehicleStatusBadgeComponent,
  ],
  template: `
    <div class="page-container">
      <div class="page-header">
        <div>
          <h1>Gestión de Vehículos y Categorías</h1>
          <p class="page-subtitle">
            Administra la flota por categoría (Económico, Sedán, SUV), tarifas diarias y estado operativo.
          </p>
        </div>
      </div>

      <app-error-alert [error]="apiError()" (dismiss)="apiError.set(null)" />

      @if (successMessage(); as msg) {
        <div class="alert alert-success">{{ msg }}</div>
      }

      <div class="vehicles-layout">
        <div class="card">
          <h2 class="card-title">
            {{ editingVehicleId() ? 'Editar Vehículo #' + editingVehicleId() : 'Registrar Nuevo Vehículo' }}
          </h2>

          <form [formGroup]="form" (ngSubmit)="saveVehicle()" novalidate>
            <div class="form-group">
              <label for="categoryId">Categoría</label>
              <select
                id="categoryId"
                class="form-control"
                formControlName="categoryId"
                (change)="onCategoryChanged()"
              >
                @for (cat of categories(); track cat.id) {
                  <option [ngValue]="cat.id">
                    {{ cat.name }} (Base: $ {{ cat.baseDailyRate | number:'1.2-2' }}/día)
                  </option>
                }
              </select>
              @if (selectedCategory(); as cat) {
                <small class="category-hint">{{ cat.description }} &middot; {{ cat.features }}</small>
              }
            </div>

            <div class="grid-2">
              <div class="form-group">
                <label for="brand">Marca</label>
                <input id="brand" type="text" class="form-control" formControlName="brand" placeholder="Ej. Toyota" />
                @if (isInvalid('brand')) {
                  <span class="field-error">La marca es obligatoria.</span>
                }
              </div>

              <div class="form-group">
                <label for="model">Modelo</label>
                <input id="model" type="text" class="form-control" formControlName="model" placeholder="Ej. Corolla" />
                @if (isInvalid('model')) {
                  <span class="field-error">El modelo es obligatorio.</span>
                }
              </div>
            </div>

            <div class="grid-3">
              <div class="form-group">
                <label for="modelYear">Año</label>
                <input id="modelYear" type="number" class="form-control" formControlName="modelYear" />
                @if (isInvalid('modelYear')) {
                  <span class="field-error">Año entre 1990 y 2100.</span>
                }
              </div>

              <div class="form-group">
                <label for="licensePlate">Placa</label>
                <input id="licensePlate" type="text" class="form-control" formControlName="licensePlate" placeholder="ABC-123-D" />
                @if (isInvalid('licensePlate')) {
                  <span class="field-error">Placa requerida (3-20 chars).</span>
                }
              </div>

              <div class="form-group">
                <label for="color">Color</label>
                <input id="color" type="text" class="form-control" formControlName="color" placeholder="Blanco" />
                @if (isInvalid('color')) {
                  <span class="field-error">El color es obligatorio.</span>
                }
              </div>
            </div>

            <div class="form-group">
              <label for="characteristics">Características del vehículo</label>
              <textarea
                id="characteristics"
                rows="2"
                class="form-control"
                formControlName="characteristics"
                placeholder="Motor, transmisión, aire acondicionado, pasajeros, equipamiento..."
              ></textarea>
              @if (isInvalid('characteristics')) {
                <span class="field-error">Describe las características (mínimo 5 caracteres).</span>
              }
            </div>

            <div class="grid-2">
              <div class="form-group">
                <label for="dailyRate">Tarifa diaria ($)</label>
                <input id="dailyRate" type="number" step="0.01" class="form-control" formControlName="dailyRate" />
                @if (isInvalid('dailyRate')) {
                  <span class="field-error">La tarifa diaria debe ser mayor a 0.</span>
                }
              </div>

              <div class="form-group">
                <label for="status">Estado operativo</label>
                <select id="status" class="form-control" formControlName="status">
                  <option value="AVAILABLE">Disponible</option>
                  <option value="MECHANICAL_FAILURE">Falla Mecánica</option>
                  <option value="MAINTENANCE">Mantenimiento</option>
                  @if (editingVehicleStatus() === 'RENTED') {
                    <option value="RENTED" disabled>Rentado (vía Renta Activa)</option>
                  }
                </select>
              </div>
            </div>

            <div class="form-group">
              <label for="statusNotes">Observaciones de estado (obligatorio si falla o mantenimiento)</label>
              <input
                id="statusNotes"
                type="text"
                class="form-control"
                formControlName="statusNotes"
                placeholder="Detalle de falla o servicio si aplica"
              />
            </div>

            <div class="actions-row">
              <button type="submit" class="btn btn-primary" [disabled]="saving()">
                {{ saving() ? 'Guardando...' : (editingVehicleId() ? 'Actualizar Vehículo' : 'Registrar Vehículo') }}
              </button>
              @if (editingVehicleId()) {
                <button type="button" class="btn btn-secondary" (click)="cancelEdit()">
                  Cancelar
                </button>
              }
            </div>
          </form>
        </div>

        <div class="card">
          <div class="list-header">
            <h2 class="card-title">Flota de Vehículos ({{ vehicles().length }})</h2>
            <div class="actions-row">
              <select class="form-control filter-ctrl" [(ngModel)]="statusFilter" (ngModelChange)="loadVehicles()">
                <option value="">Todos los estados</option>
                <option value="AVAILABLE">Disponible</option>
                <option value="RENTED">Rentado</option>
                <option value="MECHANICAL_FAILURE">Falla Mecánica</option>
                <option value="MAINTENANCE">Mantenimiento</option>
              </select>

              <select class="form-control filter-ctrl" [(ngModel)]="categoryFilter" (ngModelChange)="loadVehicles()">
                <option value="">Todas las categorías</option>
                @for (cat of categories(); track cat.id) {
                  <option [ngValue]="cat.id">{{ cat.name }}</option>
                }
              </select>
            </div>
          </div>

          @if (statusPanelVehicle(); as target) {
            <div class="status-panel">
              <div class="status-panel-head">
                <strong>Actualizar estado: {{ target.brand }} {{ target.model }} ({{ target.licensePlate }})</strong>
                <button type="button" class="btn btn-secondary btn-sm" (click)="statusPanelVehicle.set(null)">Cerrar</button>
              </div>
              <div class="grid-2">
                <div class="form-group">
                  <label for="quickStatus">Nuevo estado</label>
                  <select id="quickStatus" class="form-control" [(ngModel)]="quickStatus">
                    <option value="AVAILABLE">Disponible (Liberar)</option>
                    <option value="MECHANICAL_FAILURE">Falla Mecánica</option>
                    <option value="MAINTENANCE">Mantenimiento</option>
                  </select>
                </div>
                <div class="form-group">
                  <label for="quickNotes">Observaciones</label>
                  <input
                    id="quickNotes"
                    type="text"
                    class="form-control"
                    [(ngModel)]="quickStatusNotes"
                    placeholder="Motivo de falla o mantenimiento"
                  />
                </div>
              </div>
              <button type="button" class="btn btn-primary btn-sm" (click)="saveQuickStatus()">
                Guardar Cambio de Estado
              </button>
            </div>
          }

          <div class="table-wrapper">
            <table class="data-table">
              <thead>
                <tr>
                  <th>Vehículo</th>
                  <th>Categoría</th>
                  <th>Tarifa / Día</th>
                  <th>Estado Actual</th>
                  <th>Observaciones</th>
                  <th>Acciones</th>
                </tr>
              </thead>
              <tbody>
                @for (v of vehicles(); track v.id) {
                  <tr>
                    <td>
                      <strong>{{ v.brand }} {{ v.model }}</strong> ({{ v.modelYear }})
                      <div class="sub-cell">
                        <code>{{ v.licensePlate }}</code> &middot; {{ v.color }}
                      </div>
                      <small class="chars-cell">{{ v.characteristics }}</small>
                    </td>
                    <td>{{ v.categoryName }}</td>
                    <td><strong>$ {{ v.dailyRate | number:'1.2-2' }}</strong></td>
                    <td><app-vehicle-status-badge [status]="v.status" /></td>
                    <td>{{ v.statusNotes || '—' }}</td>
                    <td>
                      <div class="actions-row">
                        <button type="button" class="btn btn-secondary btn-sm" (click)="startEdit(v)">
                          Editar
                        </button>
                        @if (v.status !== 'RENTED') {
                          <button type="button" class="btn btn-primary btn-sm" (click)="openStatusPanel(v)">
                            Estado
                          </button>
                          <button type="button" class="btn btn-danger btn-sm" (click)="deleteVehicle(v)">
                            Eliminar
                          </button>
                        }
                      </div>
                    </td>
                  </tr>
                } @empty {
                  <tr>
                    <td colspan="6" class="empty-state">
                      {{ loading() ? 'Cargando flota...' : 'No hay vehículos con los filtros seleccionados.' }}
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: `
    .vehicles-layout {
      display: grid;
      grid-template-columns: minmax(340px, 440px) 1fr;
      gap: 1.25rem;
      align-items: start;
    }
    @media (max-width: 1120px) {
      .vehicles-layout { grid-template-columns: 1fr; }
    }
    .list-header {
      display: flex;
      flex-wrap: wrap;
      justify-content: space-between;
      align-items: center;
      gap: 0.75rem;
      margin-bottom: 1rem;
    }
    .list-header .card-title { margin: 0; }
    .filter-ctrl {
      width: auto;
      min-width: 170px;
    }
    .category-hint {
      color: var(--text-secondary);
      font-size: 0.78rem;
      margin-top: 0.2rem;
    }
    .sub-cell {
      font-size: 0.8rem;
      color: var(--text-secondary);
      margin-top: 0.15rem;
    }
    .chars-cell {
      display: block;
      color: var(--text-muted);
      font-size: 0.76rem;
      max-width: 260px;
    }
    .status-panel {
      background: #f8fafc;
      border: 1px solid #cbd5e1;
      border-radius: 10px;
      padding: 1rem;
      margin-bottom: 1rem;
    }
    .status-panel-head {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 0.75rem;
    }
  `,
})
export class VehiclesComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly vehicleService = inject(VehicleService);
  private readonly categoryService = inject(CategoryService);

  protected readonly categories = signal<VehicleCategory[]>([]);
  protected readonly vehicles = signal<Vehicle[]>([]);
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly editingVehicleId = signal<number | null>(null);
  protected readonly editingVehicleStatus = signal<VehicleStatus | null>(null);
  protected readonly statusPanelVehicle = signal<Vehicle | null>(null);
  protected readonly apiError = signal<ParsedApiError | null>(null);
  protected readonly successMessage = signal<string | null>(null);

  protected statusFilter: VehicleStatus | '' = '';
  protected categoryFilter: number | '' = '';
  protected quickStatus: VehicleStatus = 'AVAILABLE';
  protected quickStatusNotes = '';

  protected readonly form = this.fb.nonNullable.group({
    categoryId: [1, [Validators.required]],
    brand: ['', [Validators.required, Validators.maxLength(60)]],
    model: ['', [Validators.required, Validators.maxLength(60)]],
    modelYear: [2024, [Validators.required, Validators.min(1990), Validators.max(2100)]],
    licensePlate: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(20)]],
    color: ['', [Validators.required, Validators.maxLength(40)]],
    characteristics: ['', [Validators.required, Validators.minLength(5), Validators.maxLength(1000)]],
    dailyRate: [650, [Validators.required, Validators.min(0.01)]],
    status: ['AVAILABLE' as VehicleStatus, [Validators.required]],
    statusNotes: [''],
  });

  protected readonly selectedCategory = computed(() => {
    const id = this.form.controls.categoryId.value;
    return this.categories().find((c) => c.id === Number(id)) ?? null;
  });

  ngOnInit(): void {
    this.loading.set(true);
    forkJoin({
      categories: this.categoryService.listAll(),
      vehicles: this.vehicleService.list(),
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: ({ categories, vehicles }) => {
          this.categories.set(categories);
          this.vehicles.set(vehicles);
          if (categories.length > 0 && !this.editingVehicleId()) {
            this.form.patchValue({
              categoryId: categories[0].id,
              dailyRate: categories[0].baseDailyRate,
            });
          }
        },
        error: (err: unknown) => this.apiError.set(parseApiError(err)),
      });
  }

  protected loadVehicles(): void {
    this.loading.set(true);
    this.vehicleService
      .list(this.statusFilter, this.categoryFilter)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (list) => this.vehicles.set(list),
        error: (err: unknown) => this.apiError.set(parseApiError(err)),
      });
  }

  protected onCategoryChanged(): void {
    if (!this.editingVehicleId()) {
      const cat = this.selectedCategory();
      if (cat) {
        this.form.patchValue({ dailyRate: cat.baseDailyRate });
      }
    }
  }

  protected isInvalid(
    name: 'brand' | 'model' | 'modelYear' | 'licensePlate' | 'color' | 'characteristics' | 'dailyRate'
  ): boolean {
    const ctrl = this.form.controls[name];
    return ctrl.invalid && (ctrl.dirty || ctrl.touched);
  }

  protected startEdit(vehicle: Vehicle): void {
    this.editingVehicleId.set(vehicle.id);
    this.editingVehicleStatus.set(vehicle.status);
    this.apiError.set(null);
    this.successMessage.set(null);
    this.form.patchValue({
      categoryId: vehicle.categoryId,
      brand: vehicle.brand,
      model: vehicle.model,
      modelYear: vehicle.modelYear,
      licensePlate: vehicle.licensePlate,
      color: vehicle.color,
      characteristics: vehicle.characteristics,
      dailyRate: vehicle.dailyRate,
      status: vehicle.status,
      statusNotes: vehicle.statusNotes ?? '',
    });
    if (vehicle.status === 'RENTED') {
      this.form.controls.status.disable();
    } else {
      this.form.controls.status.enable();
    }
  }

  protected cancelEdit(): void {
    this.editingVehicleId.set(null);
    this.editingVehicleStatus.set(null);
    this.form.controls.status.enable();
    const firstCat = this.categories()[0];
    this.form.reset({
      categoryId: firstCat ? firstCat.id : 1,
      brand: '',
      model: '',
      modelYear: 2024,
      licensePlate: '',
      color: '',
      characteristics: '',
      dailyRate: firstCat ? firstCat.baseDailyRate : 650,
      status: 'AVAILABLE',
      statusNotes: '',
    });
  }

  protected saveVehicle(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.saving.set(true);
    this.apiError.set(null);
    this.successMessage.set(null);

    const raw = this.form.getRawValue();
    const payload = {
      ...raw,
      categoryId: Number(raw.categoryId),
      modelYear: Number(raw.modelYear),
      dailyRate: Number(raw.dailyRate),
      statusNotes: raw.statusNotes.trim() ? raw.statusNotes.trim() : null,
    };

    const editId = this.editingVehicleId();
    const request$ = editId
      ? this.vehicleService.update(editId, payload)
      : this.vehicleService.create(payload);

    request$.pipe(finalize(() => this.saving.set(false))).subscribe({
      next: (saved) => {
        this.successMessage.set(
          editId
            ? `Vehículo ${saved.brand} ${saved.model} (${saved.licensePlate}) actualizado.`
            : `Vehículo ${saved.brand} ${saved.model} (${saved.licensePlate}) registrado.`
        );
        this.cancelEdit();
        this.loadVehicles();
      },
      error: (err: unknown) => this.apiError.set(parseApiError(err)),
    });
  }

  protected openStatusPanel(vehicle: Vehicle): void {
    this.statusPanelVehicle.set(vehicle);
    this.quickStatus = vehicle.status === 'RENTED' ? 'AVAILABLE' : vehicle.status;
    this.quickStatusNotes = vehicle.statusNotes ?? '';
    this.apiError.set(null);
    this.successMessage.set(null);
  }

  protected saveQuickStatus(): void {
    const target = this.statusPanelVehicle();
    if (!target) {
      return;
    }

    this.apiError.set(null);
    this.successMessage.set(null);
    this.vehicleService
      .updateStatus(target.id, {
        status: this.quickStatus,
        statusNotes: this.quickStatusNotes.trim() ? this.quickStatusNotes.trim() : null,
      })
      .subscribe({
        next: (updated) => {
          this.successMessage.set(
            `Estado de ${updated.licensePlate} actualizado a "${updated.statusLabel}".`
          );
          this.statusPanelVehicle.set(null);
          this.loadVehicles();
        },
        error: (err: unknown) => this.apiError.set(parseApiError(err)),
      });
  }

  protected deleteVehicle(vehicle: Vehicle): void {
    this.apiError.set(null);
    this.successMessage.set(null);
    this.vehicleService.delete(vehicle.id).subscribe({
      next: () => {
        this.successMessage.set(`Vehículo ${vehicle.licensePlate} eliminado.`);
        this.loadVehicles();
      },
      error: (err: unknown) => this.apiError.set(parseApiError(err)),
    });
  }
}
