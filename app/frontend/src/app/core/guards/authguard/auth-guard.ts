import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

export const authGuard: CanActivateFn = (route, state) => {
  const router = inject(Router);

  const userRole = localStorage.getItem('user_role');

  return true;

  // if (userRole === 'ADMIN') {
  //   return true;
  // }
  // if (userRole === 'USER') {
  //   router.navigate(['/user-access-page']);
  //   return false;
  // }

  // router.navigate(['/login']);
  // return false;
};
