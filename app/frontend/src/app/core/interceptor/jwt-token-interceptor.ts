import { HttpInterceptorFn } from '@angular/common/http';

export const jwtTokenInterceptor: HttpInterceptorFn = (req, next) => {

  const skipEndpoints = ['/auth/login', '/auth/reset-password', '/auth/forgot-password'];
  const shouldSkip = skipEndpoints.some(endpoint => req.url.includes(endpoint));


  if (shouldSkip) {
    return next(req);
  }

  const token = localStorage.getItem('jwtToken');

  if (token) {
    const cloned = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });
    return next(cloned);
  }

  return next(req);
};
