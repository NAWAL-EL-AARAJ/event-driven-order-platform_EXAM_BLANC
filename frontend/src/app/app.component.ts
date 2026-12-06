import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth/auth.service';

@Component({ selector: 'app-root', standalone: true, imports: [RouterOutlet, RouterLink, RouterLinkActive], template: `
  <header class="topbar"><a class="brand" routerLink="/">Order<span>Flow</span></a>
    @if (auth.isAuthenticated()) { <nav><a routerLink="/" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }">Vue d'ensemble</a><a routerLink="/customers" routerLinkActive="active">Clients</a><a routerLink="/inventory" routerLinkActive="active">Stock</a><a routerLink="/orders" routerLinkActive="active">Commandes</a></nav>
      <div class="user"><span>{{ auth.displayName() }}</span><button class="button ghost" (click)="auth.logout()">Déconnexion</button></div>
    } @else { <button class="button primary" (click)="auth.login()">Se connecter</button> }
  </header><main><router-outlet /></main>
` })
export class AppComponent { readonly auth = inject(AuthService); }
