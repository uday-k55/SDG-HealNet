import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class PaymentService {
  private apiUrl = 'http://localhost:8080/api/payments';

  constructor(private http: HttpClient) {}

  createOrder(appointmentId: number): Observable<any> {
    return this.http.post(`${this.apiUrl}/create-order/${appointmentId}`, {});
  }

  verifyPayment(payload: {
    appointmentId: number;
    razorpayOrderId: string;
    razorpayPaymentId: string;
    razorpaySignature: string;
  }): Observable<any> {
    return this.http.post(`${this.apiUrl}/verify`, payload);
  }
}
