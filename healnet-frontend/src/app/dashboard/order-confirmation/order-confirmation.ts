import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { AppointmentService } from '../../service/appointment';
import { ToastService } from '../../service/toast';

@Component({
  selector: 'app-order-confirmation',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './order-confirmation.html',
  styleUrl: './order-confirmation.css'
})
export class OrderConfirmation implements OnInit {
  appointmentId!: number;
  appointment: any = null;
  isLoading = true;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private appointmentService: AppointmentService,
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
    this.isLoading = true;
    this.appointmentService.getPatientAppointments().subscribe({
      next: (appts) => {
        this.appointment = appts.find((a: any) => a.id === this.appointmentId);
        this.isLoading = false;
        if (!this.appointment) {
          this.toastService.error('Appointment details not found');
          this.router.navigate(['/dashboard/patient']);
        }
      },
      error: (err) => {
        this.isLoading = false;
        this.toastService.error('Failed to load appointment details');
        this.router.navigate(['/dashboard/patient']);
      }
    });
  }
}
