import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ChatService {

  private apiUrl = 'http://localhost:8080/api/chat';

  constructor(private http: HttpClient) {}

  sendMessage(prescriptionId: number, content: string): Observable<any> {
    return this.http.post(`${this.apiUrl}/${prescriptionId}`, { content });
  }

  getMessages(prescriptionId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/${prescriptionId}`);
  }

  getNewMessages(prescriptionId: number, after: string): Observable<any[]> {
    const params = new HttpParams().set('after', after);
    return this.http.get<any[]>(`${this.apiUrl}/${prescriptionId}/new`, { params });
  }
}
