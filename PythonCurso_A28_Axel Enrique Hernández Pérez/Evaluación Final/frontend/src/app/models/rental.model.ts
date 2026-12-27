import { VehicleStatus } from './vehicle.model';

export type RentalStatus = 'ACTIVE' | 'RETURNED';

export interface RentalCreateRequest {
  customerId: number;
  vehicleId: number;
  startDate: string;
  expectedEndDate: string;
  notes: string | null;
}

export interface RentalReturnRequest {
  actualReturnDate: string;
  resultingVehicleStatus: VehicleStatus;
  mechanicalFailureReported: boolean;
  notes: string | null;
}

export interface TariffBreakdown {
  billedDays: number;
  overdueDays: number;
  dailyRate: number;
  baseAmount: number;
  lateFeeAmount: number;
  totalAmount: number;
}

export interface Rental {
  id: number;
  rentalCode: string;
  customerId: number;
  customerName: string;
  customerPhone: string;
  vehicleId: number;
  vehicleBrand: string;
  vehicleModel: string;
  vehicleModelYear: number;
  vehicleLicensePlate: string;
  categoryName: string;
  employeeId: number;
  employeeNumber: string;
  employeeName: string;
  returnEmployeeId: number | null;
  returnEmployeeName: string | null;
  startDate: string;
  expectedEndDate: string;
  actualReturnDate: string | null;
  dailyRateApplied: number;
  plannedDays: number;
  estimatedTotal: number;
  lateFeeApplied: number;
  finalTotal: number | null;
  vehicleStatusAtStart: VehicleStatus;
  vehicleStatusAtStartLabel: string;
  vehicleStatusAtReturn: VehicleStatus | null;
  vehicleStatusAtReturnLabel: string | null;
  status: RentalStatus;
  statusLabel: string;
  overdue: boolean;
  overdueDays: number;
  notes: string | null;
  createdAt: string;
}
