import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

export const authGuard: CanActivateFn = (route, state) => {
  const router = inject(Router);

  const userRole = localStorage.getItem('user_role');

  if (userRole === 'ADMIN') {
    return true;
  }
  if (userRole === 'USER') {
    router.navigate(['/unauthorized']);
    return false;
  }

  router.navigate(['/unauthorized']);
  return false;
};
