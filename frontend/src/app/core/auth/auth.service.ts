import { Injectable, signal } from '@angular/core';
import { AuthConfig, OAuthService } from 'angular-oauth2-oidc';
import { environment } from '../../../environments/environment';

const authConfig: AuthConfig = {
  issuer: environment.keycloakIssuer, clientId: environment.keycloakClientId,
  redirectUri: window.location.origin, postLogoutRedirectUri: window.location.origin,
  responseType: 'code', scope: 'openid profile email roles', strictDiscoveryDocumentValidation: true,
  showDebugInformation: false
};

@Injectable({ providedIn: 'root' })
export class AuthService {
  readonly authenticated = signal(false);
  readonly displayName = signal('');
  private readonly roles = signal<string[]>([]);

  constructor(private readonly oauth: OAuthService) {
    this.oauth.configure(authConfig);
    this.oauth.events.subscribe(() => this.refreshState());
  }

  async initialize(): Promise<void> {
    try {
      await this.oauth.loadDiscoveryDocumentAndTryLogin();
      this.refreshState();
      if (this.oauth.hasValidAccessToken()) this.oauth.setupAutomaticSilentRefresh();
    } catch { this.authenticated.set(false); }
  }

  login(): false { this.oauth.initCodeFlow(); return false; }
  logout(): void { this.oauth.logOut(); }
  accessToken(): string { return this.oauth.getAccessToken(); }
  isAuthenticated(): boolean { return this.oauth.hasValidAccessToken(); }
  isAdmin(): boolean { return this.roles().includes('ADMIN'); }
  hasRole(role: string): boolean { return this.roles().includes(role); }

  private refreshState(): void {
    const claims = (this.oauth.getIdentityClaims() ?? {}) as Record<string, unknown>;
    const idRealm = claims['realm_access'] as { roles?: string[] } | undefined;
    const tokenRealm = this.decodeAccessToken()['realm_access'] as { roles?: string[] } | undefined;
    this.roles.set(idRealm?.roles ?? tokenRealm?.roles ?? []);
    this.displayName.set(String(claims['preferred_username'] ?? claims['name'] ?? 'Compte connecté'));
    this.authenticated.set(this.oauth.hasValidAccessToken());
  }

  private decodeAccessToken(): Record<string, unknown> {
    const part = this.oauth.getAccessToken().split('.')[1];
    if (!part) return {};
    try { return JSON.parse(atob(part.replace(/-/g, '+').replace(/_/g, '/'))) as Record<string, unknown>; }
    catch { return {}; }
  }
}
