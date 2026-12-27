export type VehicleStatus = 'AVAILABLE' | 'RENTED' | 'MECHANICAL_FAILURE' | 'MAINTENANCE';

export interface Vehicle {
  id: number;
  categoryId: number;
  categoryCode: string;
  categoryName: string;
  brand: string;
  model: string;
  modelYear: number;
  licensePlate: string;
  color: string;
  characteristics: string;
  dailyRate: number;
  status: VehicleStatus;
  statusLabel: string;
  statusNotes: string | null;
  rentable: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface VehicleRequest {
  categoryId: number;
  brand: string;
  model: string;
  modelYear: number;
  licensePlate: string;
  color: string;
  characteristics: string;
  dailyRate: number;
  status: VehicleStatus;
  statusNotes: string | null;
}

export interface VehicleStatusUpdateRequest {
  status: VehicleStatus;
  statusNotes: string | null;
}

export const VEHICLE_STATUS_LABELS: Record<VehicleStatus, string> = {
  AVAILABLE: 'Disponible',
  RENTED: 'Rentado',
  MECHANICAL_FAILURE: 'Falla Mecánica',
  MAINTENANCE: 'Mantenimiento',
};
