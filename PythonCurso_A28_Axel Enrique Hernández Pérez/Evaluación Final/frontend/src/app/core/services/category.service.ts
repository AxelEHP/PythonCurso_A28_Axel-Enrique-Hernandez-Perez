import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../config/api.config';
import { VehicleCategory } from '../../models/category.model';

@Injectable({
  providedIn: 'root',
})
export class CategoryService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/categories`;

  listAll(): Observable<VehicleCategory[]> {
    return this.http.get<VehicleCategory[]>(this.baseUrl);
  }

  getById(id: number): Observable<VehicleCategory> {
    return this.http.get<VehicleCategory>(`${this.baseUrl}/${id}`);
  }
}
