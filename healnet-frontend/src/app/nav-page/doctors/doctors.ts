import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule, Router } from '@angular/router';
import { DoctorService } from '../../service/doctor';
import { UserService } from '../../service/user';
import { ToastService } from '../../service/toast';

@Component({
  selector: 'app-doctors',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './doctors.html',
  styleUrl: './doctors.css'
})
export class Doctors implements OnInit {
  doctors: any[] = [];
  filteredDoctors: any[] = [];
  specializations: string[] = [];
  
  // Search and Filter variables
  searchTerm = '';
  selectedSpecialization = '';

  // Modal details
  selectedDoctor: any = null;
  showProfileModal = false;

  constructor(
    private doctorService: DoctorService,
    private userService: UserService,
    private toastService: ToastService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadDoctors();
  }

  loadDoctors(): void {
    this.doctorService.getApprovedDoctors().subscribe({
      next: (data) => {
        this.doctors = data;
        this.filteredDoctors = data;
        
        // Extract unique specializations
        const specs = data.map((d: any) => d.specialization).filter((s: any) => !!s);
        this.specializations = Array.from(new Set(specs));
      },
      error: (err) => {
        console.error('Failed to load approved doctors', err);
        this.toastService.error('Failed to load doctors list.');
      }
    });
  }

  applyFilters(): void {
    this.filteredDoctors = this.doctors.filter(doc => {
      const nameMatch = (doc.user.firstName + ' ' + doc.user.lastName)
        .toLowerCase()
        .includes(this.searchTerm.toLowerCase()) ||
        doc.specialization.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
        doc.qualification.toLowerCase().includes(this.searchTerm.toLowerCase());

      const specMatch = !this.selectedSpecialization || doc.specialization === this.selectedSpecialization;

      return nameMatch && specMatch;
    });
  }

  viewProfile(doc: any): void {
    this.selectedDoctor = doc;
    this.showProfileModal = true;
  }

  closeProfileModal(): void {
    this.showProfileModal = false;
    this.selectedDoctor = null;
  }

  bookConsultation(doc: any): void {
    if (!this.userService.isLoggedIn()) {
      this.toastService.info('Please log in as a patient to book a consultation.');
      this.router.navigate(['/login']);
      return;
    }

    if (this.userService.getRole() !== 'PATIENT') {
      this.toastService.warning('Only registered patients can book consultations.');
      return;
    }

    // Redirect to patient dashboard and open booking modal or alert them
    this.toastService.success(`Opening consultation booking page for Dr. ${doc.user.lastName}`);
    this.router.navigate(['/dashboard/patient']);
  }

  getDocPhoto(path: string | null): string {
    return path ? `http://localhost:8080${path}` : 'default-doctor.png';
  }
}
