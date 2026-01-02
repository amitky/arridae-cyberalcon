import { Component } from '@angular/core';
import { Router, RouterModule } from '@angular/router';
import { FormControl, FormGroup, FormsModule, ReactiveFormsModule, Validators } from "@angular/forms";
import { AuthService } from '../../service/auth-service';
import { Message } from 'primeng/message';
import { MessageService } from 'primeng/api';
import { Toast } from "primeng/toast";



@Component({
  selector: 'app-reset-passord',
  imports: [RouterModule, FormsModule, ReactiveFormsModule, Toast],
  providers: [MessageService, AuthService],
  templateUrl: './reset-password.html',
  styleUrl: './reset-password.scss',
})
export class ResetPassord {

  visiblePassword: boolean = false;
  visibleOldPassword: boolean = false;
  passwordType: string = "password";

  isPasswordMismatched: boolean = false;

  constructor(private authService: AuthService, private messageService: MessageService, private router: Router) {
    this.resetForm.get('reEnterNewPassword')?.valueChanges.subscribe(() => {
      this.isPasswordMismatched = false;
    });
  }

  isVisible() {
    this.visiblePassword = !this.visiblePassword;
    this.passwordType = this.visiblePassword ? "text" : "password";
  }

  isVisibleOld() {
    this.visibleOldPassword = !this.visibleOldPassword;
    this.passwordType = this.visibleOldPassword ? "text" : "password";
  }



  resetForm: FormGroup = new FormGroup({
    oldPassword: new FormControl("", [Validators.required]),
    newPassword: new FormControl('', [
      Validators.required,
      Validators.minLength(12),
      Validators.pattern(
        /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&()[\]{}^#~+=_-]).{12,}$/
      )
    ]),
    reEnterNewPassword: new FormControl("", [Validators.required])
  });


  removeSpacesForNewPassword(e: Event) {
    const input = e.target as HTMLInputElement;
    if (input) {
      const value = input.value.replace(/\s/g, '');
      input.value = value;
      this.resetForm.get('newPassword')?.setValue(value);
    }
  }




  resetPassword() {
    if (this.resetForm.valid) {
      if (this.resetForm.value.newPassword !== this.resetForm.value.reEnterNewPassword) {
        this.isPasswordMismatched = true;
        this.resetForm.controls['reEnterNewPassword'].setValue('');

      } else {
        let payload = {
          oldPassword: this.resetForm.value.oldPassword,
          newPassword: this.resetForm.value.newPassword
        };
        let username = localStorage.getItem('username');
        if (username !== null) {
          this.authService.resetPassword(payload, username).subscribe({
            next: (res: any) => {
              this.messageService.add({
                severity: 'success',
                summary: 'Success',
                detail: res.message || 'Password reset successfully',
                life: 3000
              });


              this.resetForm.reset();
              setTimeout(() => {
                this.router.navigate(['/home']);
              }, 500);
            },
            error: (err: any) => {
              this.messageService.add({
                severity: 'error',
                summary: 'Error',
                detail: err.error.message || 'Error resetting password',
                life: 3000
              });
              this.resetForm.reset();
            }
          });
        } else {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Username not found in local storage',
            life: 3000
          });
        }

      }


    }
  }
}
