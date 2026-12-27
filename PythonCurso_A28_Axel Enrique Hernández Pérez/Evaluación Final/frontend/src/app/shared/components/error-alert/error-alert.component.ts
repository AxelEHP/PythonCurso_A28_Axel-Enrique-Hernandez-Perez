import { Component, input, output } from '@angular/core';
import { ParsedApiError } from '../../../models/api-error.model';

@Component({
  selector: 'app-error-alert',
  standalone: true,
  template: `
    @if (error(); as err) {
      <div class="alert alert-danger" role="alert">
        <div class="error-header">
          <div>
            <strong>Error{{ err.status ? ' (' + err.status + ')' : '' }}:</strong>
            <span> {{ err.message }}</span>
          </div>
          @if (dismissible()) {
            <button type="button" class="close-btn" (click)="dismiss.emit()" aria-label="Cerrar error">
              &times;
            </button>
          }
        </div>
        @if (err.validationErrors.length > 0) {
          <ul class="validation-list">
            @for (item of err.validationErrors; track item.field + item.message) {
              <li><strong>{{ item.field }}:</strong> {{ item.message }}</li>
            }
          </ul>
        }
      </div>
    }
  `,
  styles: `
    .error-header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      gap: 0.75rem;
    }
    .close-btn {
      background: transparent;
      border: none;
      color: inherit;
      font-size: 1.25rem;
      line-height: 1;
      cursor: pointer;
      padding: 0;
    }
    .validation-list {
      margin: 0.5rem 0 0 1.25rem;
      padding: 0;
      font-size: 0.85rem;
    }
  `,
})
export class ErrorAlertComponent {
  readonly error = input<ParsedApiError | null>(null);
  readonly dismissible = input(true);
  readonly dismiss = output<void>();
}
