import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../config/api.config';
import {
  Vehicle,
  VehicleRequest,
  VehicleStatus,
  VehicleStatusUpdateRequest,
} from '../../models/vehicle.model';

@Injectable({
  providedIn: 'root',
})
export class VehicleService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/vehicles`;

  list(status?: VehicleStatus | '', categoryId?: number | ''): Observable<Vehicle[]> {
    let params = new HttpParams();
    if (status) {
      params = params.set('status', status);
    }
    if (categoryId) {
      params = params.set('categoryId', String(categoryId));
    }
    return this.http.get<Vehicle[]>(this.baseUrl, { params });
  }

  listAvailable(): Observable<Vehicle[]> {
    return this.http.get<Vehicle[]>(`${this.baseUrl}/available`);
  }

  getById(id: number): Observable<Vehicle> {
    return this.http.get<Vehicle>(`${this.baseUrl}/${id}`);
  }

  create(payload: VehicleRequest): Observable<Vehicle> {
    return this.http.post<Vehicle>(this.baseUrl, payload);
  }

  update(id: number, payload: VehicleRequest): Observable<Vehicle> {
    return this.http.put<Vehicle>(`${this.baseUrl}/${id}`, payload);
  }

  updateStatus(id: number, payload: VehicleStatusUpdateRequest): Observable<Vehicle> {
    return this.http.patch<Vehicle>(`${this.baseUrl}/${id}/status`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
