import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class PrescriptionService {

  private apiUrl = 'http://localhost:8080/api/prescriptions';

  constructor(private http: HttpClient) {}

  createPrescription(data: any): Observable<any> {
    return this.http.post(this.apiUrl, data);
  }

  getPatientPrescriptions(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/patient`);
  }

  getDoctorPrescriptions(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/doctor`);
  }
}
