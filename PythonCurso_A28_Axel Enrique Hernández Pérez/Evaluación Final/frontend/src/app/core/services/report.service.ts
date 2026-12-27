import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../config/api.config';
import { Rental, RentalStatus } from '../../models/rental.model';
import { AvailabilityReport } from '../../models/report.model';

@Injectable({
  providedIn: 'root',
})
export class ReportService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/reports`;

  getRentalHistory(
    status?: RentalStatus | '',
    fromDate?: string,
    toDate?: string
  ): Observable<Rental[]> {
    let params = new HttpParams();
    if (status) {
      params = params.set('status', status);
    }
    if (fromDate) {
      params = params.set('fromDate', fromDate);
    }
    if (toDate) {
      params = params.set('toDate', toDate);
    }
    return this.http.get<Rental[]>(`${this.baseUrl}/rentals/history`, { params });
  }

  getActiveRentals(): Observable<Rental[]> {
    return this.http.get<Rental[]>(`${this.baseUrl}/rentals/active`);
  }

  getVehicleAvailability(): Observable<AvailabilityReport> {
    return this.http.get<AvailabilityReport>(`${this.baseUrl}/vehicles/availability`);
  }
}
