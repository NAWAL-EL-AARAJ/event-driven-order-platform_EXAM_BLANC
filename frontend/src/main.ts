import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { inject, provideAppInitializer } from '@angular/core';
import { bootstrapApplication } from '@angular/platform-browser';
import { provideRouter } from '@angular/router';
import { provideOAuthClient } from 'angular-oauth2-oidc';
import { AppComponent } from './app/app.component';
import { appRoutes } from './app/app.routes';
import { authInterceptor } from './app/core/auth/auth.interceptor';
import { AuthService } from './app/core/auth/auth.service';

bootstrapApplication(AppComponent, { providers: [
  provideRouter(appRoutes), provideHttpClient(withInterceptors([authInterceptor])), provideOAuthClient(),
  provideAppInitializer(() => inject(AuthService).initialize())
] }).catch(error => console.error(error));
