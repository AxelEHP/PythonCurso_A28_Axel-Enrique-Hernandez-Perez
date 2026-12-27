import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { CustomerService } from '../../core/services/customer.service';
import { ParsedApiError, parseApiError } from '../../models/api-error.model';
import { Customer } from '../../models/customer.model';
import { ErrorAlertComponent } from '../../shared/components/error-alert/error-alert.component';

@Component({
  selector: 'app-customers',
  standalone: true,
  imports: [ReactiveFormsModule, FormsModule, ErrorAlertComponent],
  template: `
    <div class="page-container">
      <div class="page-header">
        <div>
          <h1>Gestión de Clientes</h1>
          <p class="page-subtitle">Alta, edición, búsqueda y control de clientes activos para renta.</p>
        </div>
      </div>

      <app-error-alert [error]="apiError()" (dismiss)="apiError.set(null)" />

      @if (successMessage(); as msg) {
        <div class="alert alert-success">{{ msg }}</div>
      }

      <div class="customers-layout">
        <div class="card">
          <h2 class="card-title">
            {{ editingCustomerId() ? 'Editar Cliente #' + editingCustomerId() : 'Registrar Nuevo Cliente' }}
          </h2>

          <form [formGroup]="form" (ngSubmit)="saveCustomer()" novalidate>
            <div class="form-group">
              <label for="fullName">Nombre completo</label>
              <input id="fullName" type="text" class="form-control" formControlName="fullName" placeholder="Ej. Mariana Lopez Ortiz" />
              @if (isInvalid('fullName')) {
                <span class="field-error">Ingresa un nombre válido (3 a 150 caracteres).</span>
              }
            </div>

            <div class="form-group">
              <label for="address">Dirección</label>
              <input id="address" type="text" class="form-control" formControlName="address" placeholder="Calle, número, colonia y ciudad" />
              @if (isInvalid('address')) {
                <span class="field-error">La dirección debe tener entre 5 y 255 caracteres.</span>
              }
            </div>

            <div class="grid-2">
              <div class="form-group">
                <label for="birthDate">Fecha de nacimiento</label>
                <input id="birthDate" type="date" class="form-control" formControlName="birthDate" />
                @if (isInvalid('birthDate')) {
                  <span class="field-error">La fecha de nacimiento es obligatoria.</span>
                }
              </div>

              <div class="form-group">
                <label for="phone">Teléfono</label>
                <input id="phone" type="text" class="form-control" formControlName="phone" placeholder="Ej. 5541122334" />
                @if (isInvalid('phone')) {
                  <span class="field-error">Ingresa un teléfono válido (7 a 20 caracteres).</span>
                }
              </div>
            </div>

            @if (editingCustomerId()) {
              <div class="form-group checkbox-inline">
                <label>
                  <input type="checkbox" formControlName="active" />
                  Cliente activo para rentar vehículos
                </label>
              </div>
            }

            <div class="actions-row">
              <button type="submit" class="btn btn-primary" [disabled]="saving()">
                {{ saving() ? 'Guardando...' : (editingCustomerId() ? 'Actualizar Cliente' : 'Registrar Cliente') }}
              </button>
              @if (editingCustomerId()) {
                <button type="button" class="btn btn-secondary" (click)="cancelEdit()">
                  Cancelar Edición
                </button>
              }
            </div>
          </form>
        </div>

        <div class="card">
          <div class="list-header">
            <h2 class="card-title">Listado de Clientes ({{ customers().length }})</h2>
            <div class="actions-row">
              <input
                type="text"
                class="form-control search-box"
                [(ngModel)]="searchTerm"
                placeholder="Buscar por nombre o teléfono..."
                (keyup.enter)="loadCustomers()"
              />
              <label class="toggle-inactive">
                <input type="checkbox" [(ngModel)]="includeInactive" (ngModelChange)="loadCustomers()" />
                Ver inactivos
              </label>
              <button type="button" class="btn btn-secondary btn-sm" (click)="loadCustomers()">
                Buscar
              </button>
            </div>
          </div>

          <div class="table-wrapper">
            <table class="data-table">
              <thead>
                <tr>
                  <th>Nombre Completo</th>
                  <th>Teléfono</th>
                  <th>Fecha Nac.</th>
                  <th>Dirección</th>
                  <th>Estado</th>
                  <th>Acciones</th>
                </tr>
              </thead>
              <tbody>
                @for (customer of customers(); track customer.id) {
                  <tr>
                    <td><strong>{{ customer.fullName }}</strong></td>
                    <td>{{ customer.phone }}</td>
                    <td>{{ customer.birthDate }}</td>
                    <td>{{ customer.address }}</td>
                    <td>
                      <span class="badge" [class]="customer.active ? 'badge-available' : 'badge-mechanical-failure'">
                        {{ customer.active ? 'Activo' : 'Inactivo' }}
                      </span>
                    </td>
                    <td>
                      <div class="actions-row">
                        <button type="button" class="btn btn-secondary btn-sm" (click)="startEdit(customer)">
                          Editar
                        </button>
                        @if (customer.active) {
                          <button type="button" class="btn btn-danger btn-sm" (click)="deactivateCustomer(customer)">
                            Desactivar
                          </button>
                        }
                      </div>
                    </td>
                  </tr>
                } @empty {
                  <tr>
                    <td colspan="6" class="empty-state">
                      {{ loading() ? 'Cargando clientes...' : 'No se encontraron clientes.' }}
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
    .customers-layout {
      display: grid;
      grid-template-columns: minmax(320px, 420px) 1fr;
      gap: 1.25rem;
      align-items: start;
    }
    @media (max-width: 1024px) {
      .customers-layout { grid-template-columns: 1fr; }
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
    .search-box {
      width: 220px;
    }
    .toggle-inactive, .checkbox-inline label {
      display: inline-flex;
      align-items: center;
      gap: 0.4rem;
      font-size: 0.85rem;
      cursor: pointer;
    }
  `,
})
export class CustomersComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly customerService = inject(CustomerService);

  protected readonly customers = signal<Customer[]>([]);
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly editingCustomerId = signal<number | null>(null);
  protected readonly apiError = signal<ParsedApiError | null>(null);
  protected readonly successMessage = signal<string | null>(null);

  protected searchTerm = '';
  protected includeInactive = false;

  protected readonly form = this.fb.nonNullable.group({
    fullName: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(150)]],
    address: ['', [Validators.required, Validators.minLength(5), Validators.maxLength(255)]],
    birthDate: ['', [Validators.required]],
    phone: ['', [Validators.required, Validators.pattern(/^[0-9+\-\s()]{7,20}$/)]],
    active: [true],
  });

  ngOnInit(): void {
    this.loadCustomers();
  }

  protected loadCustomers(): void {
    this.loading.set(true);
    this.customerService
      .list(this.includeInactive, this.searchTerm)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (list) => this.customers.set(list),
        error: (err: unknown) => this.apiError.set(parseApiError(err)),
      });
  }

  protected isInvalid(name: 'fullName' | 'address' | 'birthDate' | 'phone'): boolean {
    const ctrl = this.form.controls[name];
    return ctrl.invalid && (ctrl.dirty || ctrl.touched);
  }

  protected startEdit(customer: Customer): void {
    this.editingCustomerId.set(customer.id);
    this.apiError.set(null);
    this.successMessage.set(null);
    this.form.patchValue({
      fullName: customer.fullName,
      address: customer.address,
      birthDate: customer.birthDate,
      phone: customer.phone,
      active: customer.active,
    });
  }

  protected cancelEdit(): void {
    this.editingCustomerId.set(null);
    this.form.reset({
      fullName: '',
      address: '',
      birthDate: '',
      phone: '',
      active: true,
    });
  }

  protected saveCustomer(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.saving.set(true);
    this.apiError.set(null);
    this.successMessage.set(null);

    const payload = this.form.getRawValue();
    const editId = this.editingCustomerId();
    const request$ = editId
      ? this.customerService.update(editId, payload)
      : this.customerService.create(payload);

    request$.pipe(finalize(() => this.saving.set(false))).subscribe({
      next: (saved) => {
        this.successMessage.set(
          editId
            ? `Cliente "${saved.fullName}" actualizado correctamente.`
            : `Cliente "${saved.fullName}" registrado correctamente.`
        );
        this.cancelEdit();
        this.loadCustomers();
      },
      error: (err: unknown) => {
        this.apiError.set(parseApiError(err));
      },
    });
  }

  protected deactivateCustomer(customer: Customer): void {
    this.apiError.set(null);
    this.successMessage.set(null);
    this.customerService.deactivate(customer.id).subscribe({
      next: () => {
        this.successMessage.set(`Cliente "${customer.fullName}" desactivado correctamente.`);
        this.loadCustomers();
      },
      error: (err: unknown) => {
        this.apiError.set(parseApiError(err));
      },
    });
  }
}
