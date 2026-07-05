import { Component } from '@angular/core';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../service/auth';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { UserService } from '../../service/user';
import { ToastService } from '../../service/toast';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [RouterModule, FormsModule],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {
  email = '';
  password = '';
  isSubmitting = false;

  constructor(
    private userService: UserService,
    private router: Router,
    private toastService: ToastService
  ) {}

  login() {
    if (!this.email || !this.password) {
      this.toastService.error('Please fill in all fields');
      return;
    }

    this.isSubmitting = true;
    const credentials = {
      email: this.email,
      password: this.password
    };

    this.userService.login(credentials)
      .subscribe({
        next: (response: any) => {
          localStorage.setItem('token', response.token);
          localStorage.setItem('role', response.role);
          localStorage.setItem('firstName', response.firstName);

          this.toastService.success(`Welcome back, ${response.firstName}!`);
          this.isSubmitting = false;

          // Redirect to appropriate dashboard based on role
          if (response.role === 'ADMIN') {
            this.router.navigate(['/dashboard/admin']);
          } else if (response.role === 'DOCTOR') {
            this.router.navigate(['/dashboard/doctor']);
          } else if (response.role === 'PATIENT') {
            this.router.navigate(['/dashboard/patient']);
          } else {
            this.router.navigate(['/']);
          }
        },
        error: (err) => {
          this.toastService.error(err.error || 'Login failed. Please check your credentials.');
          this.isSubmitting = false;
        }
      });
  }
}
