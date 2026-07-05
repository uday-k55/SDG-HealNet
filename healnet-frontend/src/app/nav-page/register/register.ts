import { Component } from '@angular/core';
import { RouterModule, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { UserService } from '../../service/user';
import { ToastService } from '../../service/toast';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [RouterModule, FormsModule],
  templateUrl: './register.html',
  styleUrl: './register.css',
})
export class Register {
  user = {
    firstName: '',
    lastName: '',
    email: '',
    phone: '',
    role: '',
    password: ''
  };
  confirmPassword = '';
  isSubmitting = false;

  constructor(
    private userService: UserService,
    private router: Router,
    private toastService: ToastService
  ) {}

  register() {
    if (!this.user.firstName || !this.user.email || !this.user.role || !this.user.password) {
      this.toastService.error('Please fill in all required fields');
      return;
    }

    if (this.user.password !== this.confirmPassword) {
      this.toastService.error('Passwords do not match');
      return;
    }

    this.isSubmitting = true;

    // Map role to backend enum format (e.g., 'Patient' -> 'PATIENT')
    const payload = {
      ...this.user,
      role: this.user.role.toUpperCase()
    };

    this.userService.register(payload).subscribe({
      next: (res) => {
        this.toastService.success('Registration Successful! Please login.');
        this.isSubmitting = false;
        this.router.navigate(['/login']);
      },
      error: (err) => {
        this.toastService.error(err.error || 'Registration Failed. Email may already exist.');
        this.isSubmitting = false;
      }
    });
  }
}