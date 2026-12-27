import { Component, computed, input } from '@angular/core';
import { VEHICLE_STATUS_LABELS, VehicleStatus } from '../../../models/vehicle.model';

@Component({
  selector: 'app-vehicle-status-badge',
  standalone: true,
  template: `
    <span class="badge" [class]="badgeClass()">
      {{ label() }}
    </span>
  `,
})
export class VehicleStatusBadgeComponent {
  readonly status = input.required<VehicleStatus>();

  protected readonly label = computed(() => VEHICLE_STATUS_LABELS[this.status()]);

  protected readonly badgeClass = computed(() => {
    switch (this.status()) {
      case 'AVAILABLE':
        return 'badge-available';
      case 'RENTED':
        return 'badge-rented';
      case 'MECHANICAL_FAILURE':
        return 'badge-mechanical-failure';
      case 'MAINTENANCE':
        return 'badge-maintenance';
    }
  });
}
