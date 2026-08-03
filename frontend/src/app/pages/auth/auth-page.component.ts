import { Component } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Router } from '@angular/router';
import { RouterLink } from '@angular/router';
import { Observable } from 'rxjs';

import { AuthService } from '../../core/api/auth.service';
@Component({
  selector: 'app-auth-page',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './auth-page.component.html'
})
export class AuthPageComponent {
  private readonly formBuilder = new FormBuilder().nonNullable;

  readonly form = this.formBuilder.group({
    identifier: [''],
    email: ['', [Validators.required, Validators.email]],
    username: ['', [Validators.required, Validators.minLength(3)]],
    fullName: ['', [Validators.required, Validators.minLength(2)]],
    password: ['', [Validators.required, Validators.minLength(8)]],
    confirmPassword: ['']
  });

  isSubmitting = false;
  errorMessage = '';
  successMessage = '';

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly authService: AuthService
  ) {}

  private get returnUrl(): string {
    const requestedUrl = this.route.snapshot.queryParamMap.get('returnUrl');
    return requestedUrl?.startsWith('/') && !requestedUrl.startsWith('//') ? requestedUrl : '/';
  }

  get mode(): 'login' | 'register' | 'forgot' | 'reset' {
    return (this.route.snapshot.data['mode'] as 'login' | 'register' | 'forgot' | 'reset' | undefined) ?? 'login';
  }

  submit(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (this.mode === 'forgot') {
      this.form.controls.email.markAsTouched();
    } else if (this.mode === 'login') {
      this.form.controls.identifier.markAsTouched();
    } else {
      this.form.markAllAsTouched();
    }

    if (this.mode === 'forgot' && this.form.controls.email.invalid) {
      return;
    }
    if (this.mode === 'login' && !this.form.controls.identifier.value.trim()) {
      this.errorMessage = 'Enter your username or email.';
      return;
    }
    if (this.mode === 'login' && this.form.controls.password.invalid) {
      this.errorMessage = 'Invalid username or password.';
      return;
    }
    if (this.mode === 'register' && this.form.invalid) {
      return;
    }
    if (this.mode === 'reset' && (this.form.controls.password.invalid
      || !this.form.controls.confirmPassword.value.trim()
      || this.form.controls.password.value !== this.form.controls.confirmPassword.value)) {
      if (!this.form.controls.confirmPassword.value.trim()
        || this.form.controls.password.value !== this.form.controls.confirmPassword.value) {
        this.errorMessage = 'Passwords do not match.';
      }
      return;
    }

    this.isSubmitting = true;
    const request$: Observable<unknown> = this.mode === 'login'
      ? this.authService.login({
          identifier: this.form.controls.identifier.value,
          password: this.form.controls.password.value
        })
      : this.mode === 'register'
        ? this.authService.register({
          username: this.form.controls.username.value,
          email: this.form.controls.email.value,
          password: this.form.controls.password.value,
          fullName: this.form.controls.fullName.value
        })
        : this.mode === 'forgot'
          ? this.authService.forgotPassword({ email: this.form.controls.email.value })
          : this.authService.resetPassword({
              token: this.route.snapshot.queryParamMap.get('token')?.trim() ?? '',
              password: this.form.controls.password.value
            });

    request$.subscribe({
      next: () => {
        this.isSubmitting = false;
        if (this.mode === 'login' || this.mode === 'register') {
          void this.router.navigateByUrl(this.returnUrl);
        } else if (this.mode === 'forgot') {
          this.successMessage = 'If the email exists, a reset link has been sent.';
          this.form.reset();
        } else {
          this.successMessage = 'Password changed successfully. You can sign in now.';
          this.form.reset();
        }
      },
      error: error => {
        this.isSubmitting = false;
        this.errorMessage = this.getErrorMessage(error);
      }
    });
  }

  private getErrorMessage(error: { status?: number; error?: { message?: string; error?: string } }): string {
    if (this.mode === 'login' && (error?.status === 400 || error?.status === 401)) {
      return 'Invalid username or password.';
    }
    return error?.error?.message ?? error?.error?.error ?? 'Unable to complete the request.';
  }

  get hasResetToken(): boolean {
    return Boolean(this.route.snapshot.queryParamMap.get('token')?.trim());
  }
}
