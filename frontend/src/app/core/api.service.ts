import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  Assignment, AssignmentRequest, AssignmentStatus, Driver, Person, SendResult, Settings, SettingsForm, Vehicle,
} from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  // --- voitures, chauffeurs, personnel ---
  vehicles(): Observable<Vehicle[]> { return this.http.get<Vehicle[]>('/api/vehicles'); }
  saveVehicle(v: Vehicle): Observable<Vehicle> {
    return v.id ? this.http.put<Vehicle>(`/api/vehicles/${v.id}`, v) : this.http.post<Vehicle>('/api/vehicles', v);
  }
  deleteVehicle(id: number): Observable<void> { return this.http.delete<void>(`/api/vehicles/${id}`); }

  drivers(): Observable<Driver[]> { return this.http.get<Driver[]>('/api/drivers'); }
  saveDriver(d: Driver): Observable<Driver> {
    return d.id ? this.http.put<Driver>(`/api/drivers/${d.id}`, d) : this.http.post<Driver>('/api/drivers', d);
  }
  deleteDriver(id: number): Observable<void> { return this.http.delete<void>(`/api/drivers/${id}`); }

  persons(): Observable<Person[]> { return this.http.get<Person[]>('/api/persons'); }
  savePerson(p: Person): Observable<Person> {
    return p.id ? this.http.put<Person>(`/api/persons/${p.id}`, p) : this.http.post<Person>('/api/persons', p);
  }
  deletePerson(id: number): Observable<void> { return this.http.delete<void>(`/api/persons/${id}`); }

  // --- affectations ---
  assignments(from?: string, to?: string): Observable<Assignment[]> {
    let params = new HttpParams();
    if (from) params = params.set('from', from);
    if (to) params = params.set('to', to);
    return this.http.get<Assignment[]>('/api/assignments', { params });
  }
  saveAssignment(r: AssignmentRequest, id?: number): Observable<Assignment> {
    return id ? this.http.put<Assignment>(`/api/assignments/${id}`, r) : this.http.post<Assignment>('/api/assignments', r);
  }
  setStatus(id: number, status: AssignmentStatus): Observable<Assignment> {
    return this.http.patch<Assignment>(`/api/assignments/${id}/status`, { status });
  }
  notifyDriver(id: number): Observable<Assignment> {
    return this.http.post<Assignment>(`/api/assignments/${id}/notify-driver`, {});
  }
  deleteAssignment(id: number): Observable<void> { return this.http.delete<void>(`/api/assignments/${id}`); }

  // --- back-office ---
  settings(): Observable<Settings> { return this.http.get<Settings>('/api/settings'); }
  saveSettings(f: SettingsForm): Observable<Settings> { return this.http.put<Settings>('/api/settings', f); }
  testSend(phone: string, message: string): Observable<SendResult> {
    return this.http.post<SendResult>('/api/settings/test', { phone, message });
  }
}
