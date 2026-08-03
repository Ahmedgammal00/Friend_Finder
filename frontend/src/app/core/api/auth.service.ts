import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { BehaviorSubject, Observable, catchError, tap, throwError } from 'rxjs';

import { API_BASE_URL } from './api.config';
import {
  ApiUser,
  AuthResponse,
  ForgotPasswordRequest,
  LoginRequest,
  PasswordResetResponse,
  RegisterRequest,
  ResetPasswordRequest,
  UpdateProfileRequest
} from './api.models';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly tokenKey = 'friend-finder.token';
  private readonly userKey = 'friend-finder.user';
  private readonly userSubject = new BehaviorSubject<ApiUser | null>(this.readUser());

  readonly currentUser$ = this.userSubject.asObservable();

  get currentUser(): ApiUser | null {
    return this.userSubject.value;
  }

  get token(): string | null {
    return this.storage?.getItem(this.tokenKey) ?? null;
  }

  get isAuthenticated(): boolean {
    return Boolean(this.token);
  }

  login(request: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${API_BASE_URL}/auth/login`, request).pipe(
      tap(response => this.persistSession(response))
    );
  }

  register(request: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${API_BASE_URL}/auth/register`, request).pipe(
      tap(response => this.persistSession(response))
    );
  }

  forgotPassword(request: ForgotPasswordRequest): Observable<PasswordResetResponse> {
    return this.http.post<PasswordResetResponse>(`${API_BASE_URL}/auth/forgot-password`, request);
  }

  resetPassword(request: ResetPasswordRequest): Observable<void> {
    return this.http.post<void>(`${API_BASE_URL}/auth/reset-password`, request);
  }

  updateCurrentUser(request: UpdateProfileRequest): Observable<ApiUser> {
    return this.http.patch<ApiUser>(`${API_BASE_URL}/users/me`, request).pipe(
      tap(user => this.persistUser(user))
    );
  }

  logout(): Observable<void> {
    return this.http.post<void>(`${API_BASE_URL}/auth/logout`, {}).pipe(
      tap(() => this.logoutLocal()),
      catchError(error => {
        this.logoutLocal();
        return throwError(() => error);
      })
    );
  }

  logoutLocal(): void {
    this.storage?.removeItem(this.tokenKey);
    this.storage?.removeItem(this.userKey);
    this.userSubject.next(null);
  }

  private persistSession(response: AuthResponse): void {
    this.storage?.setItem(this.tokenKey, response.token);
    this.persistUser(response.user);
  }

  private persistUser(user: ApiUser): void {
    this.storage?.setItem(this.userKey, JSON.stringify(user));
    this.userSubject.next(user);
  }

  private readUser(): ApiUser | null {
    const value = this.storage?.getItem(this.userKey);
    if (!value) {
      return null;
    }

    try {
      return JSON.parse(value) as ApiUser;
    } catch {
      this.storage?.removeItem(this.userKey);
      return null;
    }
  }

  private get storage(): Storage | null {
    return typeof localStorage === 'undefined' ? null : localStorage;
  }
}
