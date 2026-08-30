import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { AppointmentService } from '../../service/appointment';
import { PaymentService } from '../../service/payment';
import { ToastService } from '../../service/toast';

@Component({
  selector: 'app-payment',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './payment.html',
  styleUrl: './payment.css'
})
export class PaymentGateway implements OnInit {
  appointmentId!: number;
  appointment: any = null;
  activeMethod: 'card' | 'upi' = 'card';
  isLoadingAppointment = true;

  // Card details
  cardholderName = '';
  cardNumber = '';
  expiryDate = '';
  cvv = '';

  // UPI details
  upiId = '';

  isProcessing = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private appointmentService: AppointmentService,
    private paymentService: PaymentService,
    private toastService: ToastService
  ) {}

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('appointmentId');
    if (idParam) {
      this.appointmentId = Number(idParam);
      this.loadAppointment();
    } else {
      this.toastService.error('Invalid appointment ID');
      this.router.navigate(['/dashboard/patient']);
    }
  }

  loadAppointment(): void {
    this.isLoadingAppointment = true;
    this.appointmentService.getPatientAppointments().subscribe({
      next: (appts) => {
        this.appointment = appts.find((a: any) => a.id === this.appointmentId);
        this.isLoadingAppointment = false;
        if (!this.appointment) {
          this.toastService.error('Appointment details not found');
          this.router.navigate(['/dashboard/patient']);
        }
      },
      error: (err) => {
        this.isLoadingAppointment = false;
        this.toastService.error('Failed to load appointment details');
        this.router.navigate(['/dashboard/patient']);
      }
    });
  }

  selectMethod(method: 'card' | 'upi'): void {
    this.activeMethod = method;
  }

  submitPayment(): void {
    if (this.activeMethod === 'card') {
      if (!this.cardholderName || !this.cardNumber || !this.expiryDate || !this.cvv) {
        this.toastService.error('Please fill out all card fields.');
        return;
      }
    } else {
      if (!this.upiId) {
        this.toastService.error('Please enter your UPI ID.');
        return;
      }
      if (!this.upiId.includes('@')) {
        this.toastService.error('Please enter a valid UPI ID (e.g. user@bank).');
        return;
      }
    }

    this.isProcessing = true;

    // Call createOrder backend API to register the order in payments table
    this.paymentService.createOrder(this.appointmentId).subscribe({
      next: (orderData) => {
        // Wait 1.5 seconds to simulate bank processing gateway
        setTimeout(() => {
          const mockResponse = {
            appointmentId: this.appointmentId,
            razorpayOrderId: orderData.razorpayOrderId,
            razorpayPaymentId: 'pay_mock_' + Math.random().toString(36).substring(2, 10),
            razorpaySignature: 'sig_mock_' + Math.random().toString(36).substring(2, 10)
          };

          // Verify the payment on the backend to mark the status as PAID
          this.paymentService.verifyPayment(mockResponse).subscribe({
            next: () => {
              this.isProcessing = false;
              this.toastService.success('Payment Successful!');
              this.router.navigate(['/order-confirmation', this.appointmentId]);
            },
            error: (err) => {
              this.isProcessing = false;
              this.toastService.error(err.error || 'Payment verification failed');
            }
          });
        }, 1500);
      },
      error: (err) => {
        this.isProcessing = false;
        this.toastService.error(err.error || 'Failed to initialize payment transaction');
      }
    });
  }
}
