import { CommonModule } from '@angular/common';
import { Component, NgZone, OnInit, ChangeDetectorRef } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../service/auth-service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-login',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './login.html',
  styleUrl: './login.scss',
})
export class Login implements OnInit {

  visiblePassword: boolean = false;
  passwordType: string = "password";

  successMsg: string = "";
  errorMsg: string = "";
  isError: boolean = false;
  isSuccess: boolean = false;

  private errorTimeout: any;
  private successTimeout: any;

  useForm: FormGroup = new FormGroup({
    username: new FormControl("", [Validators.required]),
    pwd: new FormControl("", [Validators.required])
  });

  constructor(private authService: AuthService, private ngZone: NgZone, private cdr: ChangeDetectorRef, private router: Router) { }

  ngOnInit(): void { }

  showError(errorMsg: string) {
    clearTimeout(this.errorTimeout);
    this.errorMsg = errorMsg;
    this.isError = true;
    this.cdr.markForCheck();

    this.ngZone.runOutsideAngular(() => {
      this.errorTimeout = setTimeout(() => {
        this.ngZone.run(() => {
          this.errorMsg = "";
          this.isError = false;
          this.cdr.markForCheck();
          this.useForm.reset();
        });
      }, 2000);
    });
  }

  showSuccess(successMsg: string, forcePasswordChange: boolean) {
    clearTimeout(this.successTimeout);
    this.successMsg = successMsg;
    this.isSuccess = true;
    this.cdr.markForCheck();

    this.ngZone.runOutsideAngular(() => {
      this.successTimeout = setTimeout(() => {
        this.ngZone.run(() => {
          this.successMsg = "";
          this.isSuccess = false;
          this.cdr.markForCheck();
          if (localStorage.getItem('user_role') === 'ADMIN') {
            this.router.navigate(['/layout/user-management']);
            return;
          }
          if (forcePasswordChange) {
            this.router.navigate(['/reset-password']);
            return;

          }

          if (localStorage.getItem('user_role') === 'CLIENT_USER')
            this.router.navigate(['/layout/dashboard']);
          else
            this.router.navigate(['/home']);
        });

      }, 500);
    });
  }

  removeSpacesForUsername(e: Event) {
    const input = e.target as HTMLInputElement;
    if (input) {
      const value = input.value.replace(/\s/g, '');
      input.value = value;
      this.useForm.get('username')?.setValue(value, { emitEvent: false });
    }
  }

  removeSpacesForPassword(e: Event) {
    const input = e.target as HTMLInputElement;
    if (input) {
      const value = input.value.replace(/\s/g, '');
      input.value = value;
      this.useForm.get('pwd')?.setValue(value, { emitEvent: false });
    }
  }

  isVisible() {
    this.visiblePassword = !this.visiblePassword;
    this.passwordType = this.visiblePassword ? "text" : "password";
  }

  loginOnSubmit() {
    const formValue = this.useForm.value;

    const params = {
      username: formValue.username,
      password: formValue.pwd
    };

    this.authService.login(params).subscribe({
      next: (response: any) => {
        if (response.data) {
          localStorage.setItem("jwtToken", response.data.token);
          localStorage.setItem("user_role", response.data.roles);
          localStorage.setItem("username", response.data.username);
          this.showSuccess(response.message, response.data.forcePasswordChange);

        }
      },
      error: (err) => {
        this.showError(err.error.message || 'something went wrong');
      }
    });
  }
}
