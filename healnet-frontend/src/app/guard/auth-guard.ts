import { inject } from '@angular/core';
import { Router } from '@angular/router';

export const authGuard = (allowedRoles?: string[]) => {
  return () => {
    const router = inject(Router);
    const token = localStorage.getItem('token');
    const role = localStorage.getItem('role');

    if (!token) {
      router.navigate(['/login']);
      return false;
    }

    if (allowedRoles && !allowedRoles.includes(role || '')) {
      // Redirect to home or another page if role is not authorized
      router.navigate(['/']);
      return false;
    }

    return true;
  };
};
