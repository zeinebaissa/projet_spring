import { Injectable } from '@angular/core';
import { Router } from '@angular/router';
import { User, UserRole } from '../../shared/models/user.model';
import { APP_CONFIG } from '../config/app-config';

/** Rôles renvoyés par Spring Boot (/api/auth/signin) -> rôles utilisés par le front. */
const ROLE_MAP: Record<string, UserRole> = {
  ROLE_ADMIN: 'ADMIN',
  ROLE_HOPITAL: 'HOSPITAL',
  ROLE_CENTRE_DON: 'CENTER',
  ROLE_DONNEUR: 'DONOR'
};

/** Réponse de POST /api/auth/signin (JwtResponse côté Spring). */
interface JwtResponse {
  token: string;
  refreshToken: string;
  id: number;
  nom: string;
  email: string;
  role: string;
}

const STORAGE_KEY = 'auth_session';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private session: JwtResponse | null = null;

  constructor(private router: Router) {}

  /** Appelé au démarrage de l'application (voir app.config.ts) : restaure la session. */
  async init(): Promise<void> {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      this.session = raw ? JSON.parse(raw) : null;
    } catch {
      this.session = null;
    }
  }

  isLoggedIn(): boolean { return !!this.session?.token; }

  /** Redirige vers la page de connexion, puis revient sur `path`. */
  login(path = '/dashboard'): Promise<void> {
    return this.router.navigate(['/login'], { queryParams: { returnUrl: path } }).then(() => undefined);
  }

  /** Connexion email / mot de passe auprès de Spring Boot. */
  async signin(email: string, motDePasse: string): Promise<void> {
    const res = await fetch(`${APP_CONFIG.apiUrl}/auth/signin`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, motDePasse })
    });
    if (!res.ok) throw new Error(res.status === 401 ? 'Email ou mot de passe incorrect' : `Erreur ${res.status}`);
    this.setSession(await res.json());
  }

  /** Inscription d'un donneur auprès de Spring Boot, puis connexion. */
  async signup(nom: string, email: string, motDePasse: string): Promise<void> {
    const res = await fetch(`${APP_CONFIG.apiUrl}/auth/signup`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ nom, email, motDePasse, role: 'donneur' })
    });
    if (!res.ok) throw new Error(res.status === 409 ? 'Email déjà utilisé' : `Erreur ${res.status}`);
    await this.signin(email, motDePasse);
  }

  logout(): Promise<void> {
    this.setSession(null);
    return this.router.navigateByUrl('/').then(() => undefined);
  }

  /** Token valide (rafraîchi s'il expire dans moins de 30 s). */
  async getToken(): Promise<string | undefined> {
    if (!this.session) return undefined;
    if (this.expiresIn(this.session.token) < 30) {
      try {
        const res = await fetch(`${APP_CONFIG.apiUrl}/auth/refreshtoken`, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ refreshToken: this.session.refreshToken })
        });
        if (!res.ok) throw new Error();
        const { token } = await res.json();
        this.setSession({ ...this.session, token });
      } catch {
        this.setSession(null);
        await this.login(window.location.pathname);
        return undefined;
      }
    }
    return this.session?.token;
  }

  /** Page d'inscription (compte Donneur). */
  register(path = '/dashboard'): Promise<void> {
    return this.router.navigate(['/signup'], { queryParams: { returnUrl: path } }).then(() => undefined);
  }

  /** Rôle applicatif. */
  role(): UserRole | null {
    if (!this.session) return null;
    return ROLE_MAP[this.session.role] ?? 'DONOR';
  }

  user(): User | null {
    const s = this.session;
    const role = this.role();
    if (!s || !role) return null;
    return { id: s.id, firstName: s.nom ?? '', lastName: '', email: s.email ?? '', role };
  }

  dashboardLink(): string {
    switch (this.role()) {
      case 'ADMIN': return '/dashboard/admin';
      case 'HOSPITAL': return '/dashboard/hospital';
      case 'CENTER': return '/dashboard/center';
      case 'DONOR': return '/dashboard/donor';
      default: return '/';
    }
  }

  private setSession(s: JwtResponse | null) {
    this.session = s;
    try {
      if (s) localStorage.setItem(STORAGE_KEY, JSON.stringify(s));
      else localStorage.removeItem(STORAGE_KEY);
    } catch { /* stockage indisponible : session en mémoire uniquement */ }
  }

  /** Secondes avant expiration du JWT (claim exp). */
  private expiresIn(token: string): number {
    try {
      const payload = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
      return payload.exp - Date.now() / 1000;
    } catch {
      return 0;
    }
  }
}
