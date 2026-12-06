import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { environment } from '../../../environments/environment';
import { AuthService } from './auth.service';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  if (!request.url.startsWith(environment.apiBaseUrl)) return next(request);
  const token = inject(AuthService).accessToken();
  return token ? next(request.clone({ setHeaders: { Authorization: `Bearer ${token}` } })) : next(request);
};
