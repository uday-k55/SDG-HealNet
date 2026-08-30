import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, Router } from '@angular/router';
import { UserService } from '../../service/user';

@Component({
  selector: 'app-navbar',
  imports: [RouterLinkActive, RouterLink],
  templateUrl: './navbar.html',
  styleUrl: './navbar.css',
})
export class Navbar {
  constructor(public userService: UserService, private router: Router) {}

  isLoggedIn(): boolean {
    return this.userService.isLoggedIn();
  }

  getUserName(): string {
    return this.userService.getFirstName() || 'User';
  }

  getDashboardLink(): string {
    const role = this.userService.getRole();
    if (role === 'ADMIN') {
      return '/dashboard/admin';
    } else if (role === 'DOCTOR') {
      return '/dashboard/doctor';
    } else if (role === 'PATIENT') {
      return '/dashboard/patient';
    }
    return '/';
  }

  logout(): void {
    this.userService.logout();
    alert('Logged out successfully');
    this.router.navigate(['/login']);
  }
}
