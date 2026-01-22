import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MessageService } from 'primeng/api';
import { AuthService } from '../../service/auth-service';
import { Toast } from "primeng/toast";
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-reset-password',
  templateUrl: './reset-password.html',
  styleUrls: ['./reset-password.scss'],
  providers: [MessageService],
  imports: [Toast, ReactiveFormsModule, CommonModule]
})
export class ResetPasswordComponent implements OnInit {


  visibleOldPassword = false;
  visibleNewPassword = false;
  isPasswordMismatched = false;

  token: string | null = null;
  isTokenFlow = false;

  constructor(
    private route: ActivatedRoute,
    private authService: AuthService,
    private router: Router,
    private messageService: MessageService
  ) { }

  resetForm = new FormGroup({
    oldPassword: new FormControl('', Validators.required),
    newPassword: new FormControl('', [
      Validators.required,
      Validators.minLength(12),
      Validators.pattern(/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&()[\]{}^#~+=_-]).{12,}$/)
    ]),
    reEnterNewPassword: new FormControl('', Validators.required)
  });

  ngOnInit(): void {
    this.token = this.route.snapshot.queryParamMap.get('token');
    this.isTokenFlow = !!this.token;

    this.resetForm.get('reEnterNewPassword')?.valueChanges.subscribe(() => {
      this.isPasswordMismatched = false;
    });
  }

  toggleOld() {
    this.visibleOldPassword = !this.visibleOldPassword;
  }

  toggleNew() {
    this.visibleNewPassword = !this.visibleNewPassword;
  }

  removeSpacesForNewPassword(e: Event) {
    const input = e.target as HTMLInputElement;
    input.value = input.value.replace(/\s/g, '');
    this.resetForm.get('newPassword')?.setValue(input.value);
  }

  resetPassword() {
    if (this.resetForm.invalid) return;

    const { oldPassword, newPassword, reEnterNewPassword } = this.resetForm.value;

    if (newPassword !== reEnterNewPassword) {
      this.isPasswordMismatched = true;
      this.resetForm.get('reEnterNewPassword')?.reset();
      return;
    }

    const payload = { oldPassword: oldPassword || '', newPassword: newPassword || '' };

    // 🔀 Decide API based on token
    const api$ = this.isTokenFlow
      ? this.authService.resetPasswordWithToken({ ...payload, token: this.token || '' })
      : this.authService.resetPassword(payload);

    api$?.subscribe({
      next: (res: any) => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: res.message || 'Password reset successful',
          life: 3000
        });

        this.resetForm.reset();

        setTimeout(() => {
          this.router.navigate(['/login']);
        }, 3000);
      },
      error: err => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: err.error?.message || 'Password reset failed',
          life: 3000
        });
      }
    });

  }
}
