import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

export const authGuard: CanActivateFn = (route, state) => {
  const router = inject(Router);

  const userRole = localStorage.getItem('user_role');

  const expectedRole = route.data?.['role'] as string;

  if (expectedRole === 'ADMIN' && userRole === 'ADMIN') {
    return true;
  }

  if (expectedRole === 'CLIENT_USER' && userRole === 'CLIENT_USER') {
    return true;
  }

  if (userRole != expectedRole) {
    router.navigate(['/layout/unauthorized']);
    return false;
  }

  if (userRole === 'USER') {
    router.navigate(['/home']);
    return false;
  }

  router.navigate(['/login']);
  return false;
};
