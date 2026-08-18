import { Component, OnInit } from '@angular/core';
import { DoctorService } from '../../service/doctor';
import { AppointmentService } from '../../service/appointment';
import { PrescriptionService } from '../../service/prescription';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ToastService } from '../../service/toast';

@Component({
  selector: 'app-doctor',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './doctor.html',
  styleUrl: './doctor.css',
})
export class Doctor implements OnInit {
  activeTab = 'appointments'; // 'profile', 'appointments', 'prescriptions'
  profile: any = null; // null means not created yet or loading

  // Profile Form fields
  qualification = '';
  specialization = '';
  experience: number | null = null;
  consultationFee: number | null = null;
  hospitalClinic = '';
  medicalLicenseNumber = '';
  profilePhotoPath = '';
  certificatePath = '';

  isSubmitting = false;
  isSubmittingPrescription = false;

  // Data lists
  appointments: any[] = [];
  prescriptions: any[] = [];

  // Prescription Form fields
  showPrescriptionModal = false;
  selectedApptId: number | null = null;
  selectedApptPatientName = '';
  symptoms = '';
  diagnosis = '';
  medicines = '';
  instructions = '';

  constructor(
    private doctorService: DoctorService,
    private appointmentService: AppointmentService,
    private prescriptionService: PrescriptionService,
    private toastService: ToastService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadProfile();
    this.loadAppointments();
    this.loadPrescriptions();
  }

  loadProfile() {
    this.doctorService.getMyProfile().subscribe({
      next: (data) => {
        this.profile = data;
        if (data) {
          this.qualification = data.qualification;
          this.specialization = data.specialization;
          this.experience = data.experience;
          this.consultationFee = data.consultationFee;
          this.hospitalClinic = data.hospitalClinic;
          this.medicalLicenseNumber = data.medicalLicenseNumber;
          this.profilePhotoPath = data.profilePhoto || '';
          this.certificatePath = data.certificate || '';
        }
      },
      error: (err) => {
        // Profile not created yet
        this.profile = null;
      }
    });
  }

  onPhotoSelected(event: any) {
    const file = event.target.files[0];
    if (file) {
      this.doctorService.uploadFile(file).subscribe({
        next: (res) => {
          this.profilePhotoPath = res.url;
          this.toastService.success('Profile photo uploaded!');
        },
        error: (err) => this.toastService.error('Failed to upload profile photo')
      });
    }
  }

  onCertificateSelected(event: any) {
    const file = event.target.files[0];
    if (file) {
      this.doctorService.uploadFile(file).subscribe({
        next: (res) => {
          this.certificatePath = res.url;
          this.toastService.success('Certificate uploaded!');
        },
        error: (err) => this.toastService.error('Failed to upload certificate')
      });
    }
  }

  saveProfile() {
    if (!this.qualification || !this.specialization || !this.experience || !this.hospitalClinic || !this.medicalLicenseNumber || this.consultationFee === null || this.consultationFee === undefined) {
      this.toastService.error('Please fill out all professional details, including consultation fee.');
      return;
    }

    this.isSubmitting = true;

    const data = {
      qualification: this.qualification,
      specialization: this.specialization,
      experience: this.experience,
      consultationFee: this.consultationFee,
      hospitalClinic: this.hospitalClinic,
      medicalLicenseNumber: this.medicalLicenseNumber,
      profilePhoto: this.profilePhotoPath,
      certificate: this.certificatePath
    };

    this.doctorService.saveProfile(data).subscribe({
      next: (res) => {
        this.toastService.success('Profile saved successfully! Status is now PENDING verification.');
        this.isSubmitting = false;
        this.loadProfile();
        this.activeTab = 'appointments';
      },
      error: (err) => {
        this.toastService.error(err.error || 'Failed to save profile');
        this.isSubmitting = false;
      }
    });
  }

  loadAppointments() {
    this.appointmentService.getDoctorAppointments().subscribe({
      next: (data) => this.appointments = data,
      error: (err) => console.error('Failed to load appointments', err)
    });
  }

  loadPrescriptions() {
    this.prescriptionService.getDoctorPrescriptions().subscribe({
      next: (data) => this.prescriptions = data,
      error: (err) => console.error('Failed to load prescriptions', err)
    });
  }

  acceptAppointment(id: number) {
    this.appointmentService.updateStatus(id, 'CONFIRMED').subscribe({
      next: () => {
        this.toastService.success('Appointment accepted!');
        this.loadAppointments();
      },
      error: (err) => this.toastService.error(err.error || 'Failed to accept appointment')
    });
  }

  rejectAppointment(id: number) {
    if (confirm('Are you sure you want to reject this appointment?')) {
      this.appointmentService.updateStatus(id, 'REJECTED').subscribe({
        next: () => {
          this.toastService.success('Appointment rejected.');
          this.loadAppointments();
        },
        error: (err) => this.toastService.error(err.error || 'Failed to reject appointment')
      });
    }
  }

  openPrescriptionForm(appt: any) {
    this.selectedApptId = appt.id;
    this.selectedApptPatientName = appt.patient.firstName + ' ' + appt.patient.lastName;
    this.symptoms = '';
    this.diagnosis = '';
    this.medicines = '';
    this.instructions = '';
    this.showPrescriptionModal = true;
  }

  closePrescriptionForm() {
    this.showPrescriptionModal = false;
    this.selectedApptId = null;
  }

  submitPrescription() {
    if (!this.symptoms || !this.diagnosis || !this.medicines) {
      this.toastService.error('Please fill out symptoms, diagnosis, and medicines');
      return;
    }

    this.isSubmittingPrescription = true;

    const data = {
      appointmentId: this.selectedApptId,
      symptoms: this.symptoms,
      diagnosis: this.diagnosis,
      medicines: this.medicines,
      instructions: this.instructions
    };

    this.prescriptionService.createPrescription(data).subscribe({
      next: () => {
        this.toastService.success('Prescription created! Consultation completed.');
        this.isSubmittingPrescription = false;
        this.closePrescriptionForm();
        this.loadAppointments();
        this.loadPrescriptions();
      },
      error: (err) => {
        this.toastService.error(err.error || 'Failed to create prescription');
        this.isSubmittingPrescription = false;
      }
    });
  }

  joinCall(apptId: number) {
    this.router.navigate(['/video', apptId]);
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

  downloadPrescription(pres: any) {
    if (!pres) return;
    const filename = `Prescription_${pres.patient.firstName}_Rx#${pres.id}.txt`;
    const textContent = `
=========================================
          HEALNET TELEMEDICINE
        Digital Prescription Report
=========================================
Rx ID: #${pres.id}
Date: ${new Date(pres.createdDate).toLocaleDateString()}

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
}
