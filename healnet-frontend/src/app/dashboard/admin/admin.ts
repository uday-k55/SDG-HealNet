import { Component, OnInit } from '@angular/core';
import { DoctorService } from '../../service/doctor';
import { AdminService } from '../../service/admin';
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
  activeTab = 'pending'; // 'pending', 'patients', 'doctors', 'stats'

  pendingDoctors: any[] = [];
  allDoctors: any[] = [];
  users: any[] = [];

  get patients(): any[] {
    return this.users.filter(u => u.role === 'PATIENT');
  }

  get doctorList(): any[] {
    const list: any[] = [];
    
    // 1. First, include all records from allDoctors (loaded directly from MySQL doctor_profiles table)
    for (const profile of this.allDoctors) {
      const matchingUser = this.users.find(u => 
        (profile.user && (+u.id === +profile.user.id || u.email?.toLowerCase() === profile.user.email?.toLowerCase())) ||
        (+u.id === +profile.id)
      );
      list.push({
        ...profile,
        user: matchingUser || profile.user || {}
      });
    }

    // 2. Also include any registered users with role 'DOCTOR' who haven't created a doctor_profiles row yet
    const docUsers = this.users.filter(u => u.role === 'DOCTOR' || (u.role && u.role.toString().toUpperCase().includes('DOCTOR')));
    for (const dUser of docUsers) {
      const alreadyIncluded = list.some(item => 
        (item.user && (+item.user.id === +dUser.id || item.user.email?.toLowerCase() === dUser.email?.toLowerCase())) ||
        (+item.id === +dUser.id)
      );
      if (!alreadyIncluded) {
        list.push({
          id: dUser.id,
          user: dUser,
          specialization: 'General Practice',
          qualification: 'MBBS',
          experience: 1,
          hospitalClinic: 'Pending Profile Submission',
          medicalLicenseNumber: 'PENDING',
          consultationFee: 500,
          status: 'PENDING',
          activeStatus: 'ACTIVE'
        });
      }
    }

    return list;
  }

  selectedUser: any = null;
  showUserModal = false;

  selectedDoctor: any = null;
  showDoctorModal = false;

  stats = {
    totalUsers: 0,
    totalDoctors: 0,
    totalAppointments: 0,
    totalPayments: 0,
    pendingApprovals: 0
  };

  constructor(
    private doctorService: DoctorService,
    private adminService: AdminService,
    private toastService: ToastService
  ) {}

  ngOnInit(): void {
    this.loadData();
  }

  loadData() {
    this.loadPendingDoctors();
    this.loadUsers();
    this.loadAllDoctors();
    this.loadStats();
  }

  loadStats() {
    this.adminService.getStats().subscribe({
      next: (data) => {
        this.stats = data;
      },
      error: (err) => console.error('Failed to load admin stats', err)
    });
  }

  loadPendingDoctors() {
    this.doctorService.getPendingDoctors().subscribe({
      next: (data) => {
        this.pendingDoctors = data;
      },
      error: (err) => console.error('Failed to load pending doctors', err)
    });
  }

  loadUsers() {
    this.adminService.getUsers().subscribe({
      next: (data) => {
        this.users = data;
      },
      error: (err) => console.error('Failed to load users', err)
    });
  }

  loadAllDoctors() {
    this.adminService.getDoctors().subscribe({
      next: (data) => {
        this.allDoctors = data;
      },
      error: (err) => console.error('Failed to load all doctors', err)
    });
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

  deleteUser(user: any) {
    if (confirm(`Are you sure you want to DELETE user "${user.firstName} ${user.lastName}" (${user.email}) permanently from the database?`)) {
      this.adminService.deleteUser(user.id).subscribe({
        next: () => {
          this.toastService.success('User deleted successfully!');
          this.loadData();
          if (this.showUserModal && this.selectedUser?.id === user.id) {
            this.closeUserModal();
          }
        },
        error: (err) => {
          this.toastService.error(err.error?.message || 'Failed to delete user');
        }
      });
    }
  }

  deleteDoctor(doc: any) {
    if (confirm(`Are you sure you want to DELETE doctor "Dr. ${doc.user?.firstName} ${doc.user?.lastName}" permanently from the database?`)) {
      this.adminService.deleteDoctor(doc.id).subscribe({
        next: () => {
          this.toastService.success('Doctor profile deleted successfully!');
          this.loadData();
          if (this.showDoctorModal && this.selectedDoctor?.id === doc.id) {
            this.closeDoctorModal();
          }
        },
        error: (err) => {
          this.toastService.error(err.error?.message || 'Failed to delete doctor');
        }
      });
    }
  }

  blacklistDoctor(doc: any) {
    if (confirm(`Are you sure you want to BLACKLIST doctor "Dr. ${doc.user?.firstName} ${doc.user?.lastName}"?`)) {
      this.adminService.blacklistDoctor(doc.id).subscribe({
        next: () => {
          this.toastService.warning(`Doctor Dr. ${doc.user?.lastName} is now BLACKLISTED.`);
          this.loadData();
        },
        error: (err) => {
          this.toastService.error(err.error || 'Failed to blacklist doctor');
        }
      });
    }
  }

  unblacklistDoctor(doc: any) {
    if (confirm(`Are you sure you want to REMOVE BLACKLIST for doctor "Dr. ${doc.user?.firstName} ${doc.user?.lastName}"?`)) {
      this.adminService.unblacklistDoctor(doc.id).subscribe({
        next: () => {
          this.toastService.success(`Doctor Dr. ${doc.user?.lastName} is now ACTIVE.`);
          this.loadData();
        },
        error: (err) => {
          this.toastService.error(err.error || 'Failed to unblacklist doctor');
        }
      });
    }
  }

  viewUser(user: any) {
    this.selectedUser = user;
    this.showUserModal = true;
  }

  closeUserModal() {
    this.showUserModal = false;
    this.selectedUser = null;
  }

  viewDoctor(doc: any) {
    this.selectedDoctor = doc;
    this.showDoctorModal = true;
  }

  closeDoctorModal() {
    this.showDoctorModal = false;
    this.selectedDoctor = null;
  }

  getDocPhoto(path: string | null): string {
    return path ? `http://localhost:8080${path}` : 'default-doctor.png';
  }

  getDocCert(path: string | null): string {
    return path ? `http://localhost:8080${path}` : '#';
  }
}
