import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class DoctorService {

  private apiUrl = 'http://localhost:8080/api/doctors';
  private uploadUrl = 'http://localhost:8080/api/files/upload';

  constructor(private http: HttpClient) {}

  uploadFile(file: File): Observable<any> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post(this.uploadUrl, formData);
  }

  saveProfile(profileData: any): Observable<any> {
    return this.http.post(`${this.apiUrl}/profile`, profileData);
  }

  getMyProfile(): Observable<any> {
    return this.http.get(`${this.apiUrl}/profile/me`);
  }

  getApprovedDoctors(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/approved`);
  }

  getPendingDoctors(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/pending`);
  }

  verifyDoctor(id: number, status: string): Observable<any> {
    return this.http.put(`${this.apiUrl}/${id}/verify`, { status });
  }
}
