import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

export const authGuard: CanActivateFn = (route, state) => {
  const router = inject(Router);

  const userRole = localStorage.getItem('user_role');

  if (userRole === 'USER' || userRole === 'ADMIN') {
    return true;
  }

  router.navigate(['/login']);
  return false;
};
