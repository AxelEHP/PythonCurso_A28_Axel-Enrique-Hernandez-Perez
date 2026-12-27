import { Vehicle } from './vehicle.model';

export interface CategoryAvailability {
  categoryId: number;
  categoryCode: string;
  categoryName: string;
  baseDailyRate: number;
  totalVehicles: number;
  availableCount: number;
  rentedCount: number;
  mechanicalFailureCount: number;
  maintenanceCount: number;
}

export interface AvailabilityReport {
  totalVehicles: number;
  availableCount: number;
  rentedCount: number;
  mechanicalFailureCount: number;
  maintenanceCount: number;
  byCategory: CategoryAvailability[];
  vehicles: Vehicle[];
}
