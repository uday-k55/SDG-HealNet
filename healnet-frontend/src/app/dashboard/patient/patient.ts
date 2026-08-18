import { Component, OnInit } from '@angular/core';
import { DoctorService } from '../../service/doctor';
import { AppointmentService } from '../../service/appointment';
import { PrescriptionService } from '../../service/prescription';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ToastService } from '../../service/toast';
import { PaymentService } from '../../service/payment';

declare var Razorpay: any;

@Component({
  selector: 'app-patient',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './patient.html',
  styleUrl: './patient.css',
})
export class Patient implements OnInit {
  activeTab = 'doctors'; // 'doctors', 'appointments', 'prescriptions'

  approvedDoctors: any[] = [];
  appointments: any[] = [];
  prescriptions: any[] = [];

  // Booking Modal fields
  showBookingModal = false;
  selectedDoctor: any = null;
  appointmentTime = '';
  reason = '';
  isBooking = false;

  // Detailed View Modal for Prescription
  showPrescriptionModal = false;
  selectedPrescription: any = null;

  constructor(
    private doctorService: DoctorService,
    private appointmentService: AppointmentService,
    private prescriptionService: PrescriptionService,
    private paymentService: PaymentService,
    private toastService: ToastService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadDoctors();
    this.loadAppointments();
    this.loadPrescriptions();
  }

  loadDoctors() {
    this.doctorService.getApprovedDoctors().subscribe({
      next: (data) => this.approvedDoctors = data,
      error: (err) => console.error('Failed to load approved doctors', err)
    });
  }

  loadAppointments() {
    this.appointmentService.getPatientAppointments().subscribe({
      next: (data) => this.appointments = data,
      error: (err) => console.error('Failed to load appointments', err)
    });
  }

  loadPrescriptions() {
    this.prescriptionService.getPatientPrescriptions().subscribe({
      next: (data) => this.prescriptions = data,
      error: (err) => console.error('Failed to load prescriptions', err)
    });
  }

  openBooking(doc: any) {
    this.selectedDoctor = doc;
    this.appointmentTime = '';
    this.reason = '';
    this.showBookingModal = true;
  }

  closeBooking() {
    this.showBookingModal = false;
    this.selectedDoctor = null;
  }

  submitBooking() {
    if (!this.appointmentTime || !this.reason) {
      this.toastService.error('Please fill out both date/time and consultation reason');
      return;
    }

    this.isBooking = true;

    const payload = {
      doctorId: this.selectedDoctor.user.id,
      appointmentTime: this.appointmentTime,
      reason: this.reason
    };

    this.appointmentService.bookAppointment(payload).subscribe({
      next: () => {
        this.toastService.success('Appointment requested successfully! Awaiting doctor confirmation.');
        this.closeBooking();
        this.loadAppointments();
        this.isBooking = false;
        this.activeTab = 'appointments';
      },
      error: (err) => {
        this.toastService.error(err.error || 'Failed to book appointment');
        this.isBooking = false;
      }
    });
  }

  payFee(appt: any) {
    this.router.navigate(['/payment', appt.id]);
  }

  verifyPayment(payload: any) {
    this.paymentService.verifyPayment(payload).subscribe({
      next: (res) => {
        this.toastService.success('Payment Successful! You can now join the video consultation.');
        this.loadAppointments();
      },
      error: (err) => {
        this.toastService.error(err.error || 'Payment verification failed');
      }
    });
  }

  joinCall(apptId: number) {
    this.router.navigate(['/video', apptId]);
  }

  openPrescriptionDetails(pres: any) {
    this.selectedPrescription = pres;
    this.showPrescriptionModal = true;
  }

  closePrescriptionDetails() {
    this.showPrescriptionModal = false;
    this.selectedPrescription = null;
  }

  downloadPrescription(pres: any) {
    if (!pres) return;
    const filename = `Prescription_Dr_${pres.doctor.lastName}_Rx#${pres.id}.txt`;
    const textContent = `
=========================================
          HEALNET TELEMEDICINE
        Digital Prescription Report
=========================================
Rx ID: #${pres.id}
Date: ${new Date(pres.createdDate).toLocaleDateString()}

Prescribing Doctor:
Dr. ${pres.doctor.firstName} ${pres.doctor.lastName}
HealNet Verified Practitioner

Patient Details:
Name: ${pres.patient.firstName} ${pres.patient.lastName}
Phone: ${pres.patient.phone}

-----------------------------------------
Symptoms Reported:
${pres.symptoms}

Medical Diagnosis:
${pres.diagnosis}

Rx (Medicines & Dosage):
${pres.medicines}

Special Instructions:
${pres.instructions || 'None'}
-----------------------------------------
Thank you for choosing HealNet!
=========================================
`;
    const blob = new Blob([textContent], { type: 'text/plain;charset=utf-8' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = filename;
    link.click();
    URL.revokeObjectURL(url);
    this.toastService.success('Prescription downloaded successfully!');
  }

  getDocPhoto(path: string | null): string {
    return path ? `http://localhost:8080${path}` : 'default-doctor.png';
  }

  openChat(prescriptionId: number) {
    this.router.navigate(['/chat', prescriptionId]);
  }

  openChatByAppointment(appointmentId: number) {
    this.router.navigate(['/chat', appointmentId]);
  }
}
