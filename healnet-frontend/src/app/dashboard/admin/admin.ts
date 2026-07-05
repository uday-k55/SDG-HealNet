import { Component, OnInit } from '@angular/core';
import { DoctorService } from '../../service/doctor';
import { ToastService } from '../../service/toast';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './admin.html',
  styleUrl: './admin.css',
})
export class Admin implements OnInit {
  activeTab = 'pending'; // 'pending', 'approved', 'stats'

  pendingDoctors: any[] = [];
  approvedDoctors: any[] = [];

  stats = {
    totalDoctors: 0,
    pendingApprovals: 0,
    totalPatients: 142, // Mocked stats to enrich visual dashboard feel
    totalAppointments: 328 // Mocked stats to enrich visual dashboard feel
  };

  constructor(
    private doctorService: DoctorService,
    private toastService: ToastService
  ) {}

  ngOnInit(): void {
    this.loadData();
  }


  loadData() {
    this.loadPendingDoctors();
    this.loadApprovedDoctors();
  }

  loadPendingDoctors() {
    this.doctorService.getPendingDoctors().subscribe({
      next: (data) => {
        this.pendingDoctors = data;
        this.stats.pendingApprovals = data.length;
        this.updateTotalDoctors();
      },
      error: (err) => console.error('Failed to load pending doctors', err)
    });
  }

  loadApprovedDoctors() {
    this.doctorService.getApprovedDoctors().subscribe({
      next: (data) => {
        this.approvedDoctors = data;
        this.updateTotalDoctors();
      },
      error: (err) => console.error('Failed to load approved doctors', err)
    });
  }

  updateTotalDoctors() {
    this.stats.totalDoctors = this.pendingDoctors.length + this.approvedDoctors.length;
  }

  approveDoctor(id: number) {
    if (confirm('Are you sure you want to APPROVE this doctor?')) {
      this.verifyDoctor(id, 'APPROVED');
    }
  }

  rejectDoctor(id: number) {
    if (confirm('Are you sure you want to REJECT this doctor?')) {
      this.verifyDoctor(id, 'REJECTED');
    }
  }

  private verifyDoctor(id: number, status: 'APPROVED' | 'REJECTED') {
    this.doctorService.verifyDoctor(id, status).subscribe({
      next: () => {
        this.toastService.success(`Doctor has been ${status.toLowerCase()}!`);
        this.loadData();
      },
      error: (err) => {
        this.toastService.error(err.error || 'Failed to update doctor verification status');
      }
    });
  }

  getDocPhoto(path: string | null): string {
    return path ? `http://localhost:8080${path}` : 'default-doctor.png';
  }

  getDocCert(path: string | null): string {
    return path ? `http://localhost:8080${path}` : '#';
  }
}
