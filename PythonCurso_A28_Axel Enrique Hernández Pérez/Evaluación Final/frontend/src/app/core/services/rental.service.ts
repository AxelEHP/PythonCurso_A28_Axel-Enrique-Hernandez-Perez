import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../config/api.config';
import {
  Rental,
  RentalCreateRequest,
  RentalReturnRequest,
  RentalStatus,
  TariffBreakdown,
} from '../../models/rental.model';

@Injectable({
  providedIn: 'root',
})
export class RentalService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/rentals`;

  list(status?: RentalStatus | ''): Observable<Rental[]> {
    let params = new HttpParams();
    if (status) {
      params = params.set('status', status);
    }
    return this.http.get<Rental[]>(this.baseUrl, { params });
  }

  getById(id: number): Observable<Rental> {
    return this.http.get<Rental>(`${this.baseUrl}/${id}`);
  }

  estimate(vehicleId: number, startDate: string, expectedEndDate: string): Observable<TariffBreakdown> {
    const params = new HttpParams()
      .set('vehicleId', String(vehicleId))
      .set('startDate', startDate)
      .set('expectedEndDate', expectedEndDate);
    return this.http.get<TariffBreakdown>(`${this.baseUrl}/estimate`, { params });
  }

  create(payload: RentalCreateRequest): Observable<Rental> {
    return this.http.post<Rental>(this.baseUrl, payload);
  }

  returnRental(rentalId: number, payload: RentalReturnRequest): Observable<Rental> {
    return this.http.post<Rental>(`${this.baseUrl}/${rentalId}/return`, payload);
  }
}
