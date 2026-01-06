import { ChangeDetectorRef, Component, OnInit, ViewChild } from '@angular/core';
import { NgImportsModule } from '../../../ngimports';
import { ConfirmationService, MessageService } from 'primeng/api';
import { Table } from 'primeng/table';
import { UserService } from '../../../DummyJsons/user-service';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { ManagementService } from '../service/management.service';
import { merge } from 'rxjs';

export interface NewUser {
  username?: string;
  email?: string;
  firstName?: string;
  lastName?: string;
  password?: string;
  roles?: string;
  userType?: string;
  clientId?: number | null;
  active?: boolean;
  forceReset?: boolean;
}

export interface UserResponse {
  id?: number;
  username?: string;
  email?: string;
  firstName?: string;
  lastName?: string;
  userType?: string;
  clientName?: string;
  active?: boolean;
  createdAt?: Date | string;
}

export interface GetClientsResponse {
  id: number;
  clientName: string;
  clientType: string;
  active: boolean;
  createdAt: Date | string;
}


interface Column {
  field: string;
  header: string;
  customExportHeader?: string;
}

interface ExportColumn {
  title: string;
  dataKey: string;
}

@Component({
  selector: 'app-user-management',
  imports: [NgImportsModule],
  providers: [MessageService, ConfirmationService, UserService],
  templateUrl: './user-management.html',
  styleUrl: './user-management.scss',
})
export class UserManagement implements OnInit {
  isUpdateMode: boolean = false;
  isClientUser: boolean = false;
  rows: number = 10;
  totalRecords: number = 0;
  isPasswordMismatch: boolean = false;
  searchValue: string = '';


  userDialog: boolean = false;
  filterDialog: boolean = false;

  userResponses: UserResponse[] = [];

  userResponse: UserResponse = {};

  newUser: NewUser = {};

  clients: GetClientsResponse[] = [];

  selectedUsers!: UserResponse[] | null;
  submitted: boolean = false;

  statuses!: any[];

  @ViewChild('dt') dt!: Table;

  cols!: Column[];

  exportColumns!: ExportColumn[];


  newUserForm: FormGroup = new FormGroup({

    username: new FormControl("", [Validators.required]),
    email: new FormControl("", [Validators.required, Validators.pattern("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")]),
    firstName: new FormControl("", [Validators.required]),
    lastName: new FormControl(""),
    password: new FormControl("", [Validators.required]),
    againpassword: new FormControl("", [Validators.required]),
    roles: new FormControl("USER"),
    userType: new FormControl('INTERNAL', Validators.required),
    clientId: new FormControl(null),
    clientName: new FormControl(''),
    active: new FormControl(true),
  });

  filterForm = new FormGroup({
    userType: new FormControl(),
    clientId: new FormControl({ value: null, disabled: true }),
    status: new FormControl()
  });




  constructor(
    private managementService: ManagementService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService,
    private cd: ChangeDetectorRef
  ) { }

  exportCSV(): void {
    if (!this.dt) return;

    this.dt.exportFilename = 'user-list-' + new Date().toString().slice(0, 24);
    this.dt.exportCSV();
  }


  ngOnInit() {
    this.loadUsersLazy({ first: 0, rows: this.rows });
    this.getClientList();
    this.newUserForm.get('userType')?.valueChanges.subscribe(value => {
      this.onUserTypeChange(value);
    });

    this.filterForm.get('userType')?.valueChanges.subscribe(value => {
      const clientIdCtrl = this.filterForm.get('clientId');

      if (value === 'CLIENT') {
        clientIdCtrl?.enable();
      } else {
        clientIdCtrl?.disable();
        clientIdCtrl?.reset();
      }
    });

    this.listenToPasswordChanges();

  }

  onSearch(value: string) {
    this.searchValue = value;
    this.loadUsersLazy({ first: 0, rows: this.rows });
  }


  onUserTypeChange(value: any) {
    if (value === 'CLIENT') {
      this.isClientUser = true;
    }
    else {
      this.isClientUser = false;
    }
  }



  loadUsersLazy(event: any) {
    const page = event.first / event.rows;
    const size = event.rows;

    const userType = this.filterForm.get('userType')?.value || undefined;
    const clientIdValue = this.filterForm.get('clientId')?.value;

    const clientId = Number(clientIdValue);

    const statusValue = this.filterForm.get('status')?.value;
    const status =
      statusValue !== null && statusValue !== undefined
        ? statusValue === 'true'
        : undefined;




    this.managementService
      .getAllUsers(
        page,
        size,
        this.searchValue || undefined,
        userType,
        status,
        clientId
      )
      .subscribe((res: any) => {
        const data = res?.data;
        this.userResponses = data?.content || [];
        this.totalRecords = data?.totalElements || 0;
        this.cd.markForCheck();
        this.filterDialog = false;
      });
  }






  openNew() {
    this.newUser = {};
    this.submitted = false;
    this.userDialog = true;
  }

  applyFilter() {
    this.filterDialog = true;
  }

  getClientList() {
    this.managementService.getClients().subscribe({
      next: (res: any) => {
        this.clients = res?.data?.content || [];
        console.log('Clients fetched:', this.clients);
      }
    });




  }



  hideDialog() {
    this.userDialog = false;
    this.submitted = false;
  }

  editUser(userResponse: any) {
    // this.userResponse = { ...userResponse };
    // this.userDialog = true;
  }

  deleteUser(user: UserResponse) {
    this.confirmationService.confirm({
      message: 'Are you sure you want to deactivate <strong>' + user.email + '</strong>&nbsp;?',
      header: 'Confirm',
      icon: 'pi pi-exclamation-triangle',
      rejectButtonProps: {
        label: 'No',
        severity: 'secondary',
        variant: 'text'
      },
      acceptButtonProps: {
        severity: 'danger',
        label: 'Yes'
      },
      accept: () => {


        if (user.id != null && user.id != undefined) {
          this.managementService.deleteUser(user.id).subscribe({
            next: (res) => {
              user.active = false;
              this.userResponses = [...this.userResponses];
              this.messageService.add({
                severity: 'success',
                summary: 'Deleted',
                detail: res?.message || 'User Deactivated Successfully',
                icon: 'pi pi-check-circle'
              });
            },
            error: (err) => {
              this.messageService.add({
                severity: 'error',
                summary: 'Error',
                detail: err?.error?.message || 'Failed to delete user',
                icon: 'pi pi-times-circle'
              });
            }
          });
        } else {
          this.messageService.add({
            severity: 'danger',
            summary: 'Unsuccessful',
            detail: 'Some error occurred while deleting user',
            life: 3000
          });
        }

      }
    });
  }


  activateUser(user: UserResponse) {
    this.confirmationService.confirm({
      message: 'Are you sure you want to activate <strong>' + user.email + '</strong>&nbsp;?',
      header: 'Confirm',
      icon: 'pi pi-thumbs-up',
      rejectButtonProps: {
        label: 'No',
        severity: 'secondary',
        variant: 'text'
      },
      acceptButtonProps: {
        severity: 'success',
        label: 'Yes'
      },
      accept: () => {

        if (user.id != null && user.id != undefined) {
          this.managementService.reactivateUser(user.id).subscribe({
            next: (res) => {
              user.active = true;
              this.userResponses = [...this.userResponses];

              this.messageService.add({
                severity: 'success',
                summary: 'Activated',
                detail: res?.message || 'User Activated Successfully',
                icon: 'pi pi-check-circle'
              });
            },
            error: (err) => {
              this.messageService.add({
                severity: 'error',
                summary: 'Error',
                detail: err?.error?.message || 'Failed to activate user',
                icon: 'pi pi-times-circle'
              });
            }
          });
        } else {
          this.messageService.add({
            severity: 'danger',
            summary: 'Unsuccessful',
            detail: 'Some error occurred while activating user',
            life: 3000
          });
        }

      }
    });
  }


  resetPassword(user: UserResponse) {
    this.confirmationService.confirm({
      message:
        'Are you sure you want to send the password reset link to <strong>' +
        user.email +
        '</strong>?',
      header: 'Confirm Password Reset',
      icon: 'pi pi-send',
      rejectButtonProps: {
        label: 'No',
        severity: 'secondary',
        variant: 'text',
      },
      acceptButtonProps: {
        severity: 'success',
        label: 'Yes',
      },
      accept: () => {
        if (user.id != undefined) {
          this.managementService.resetPassword(user.id).subscribe({
            next: (res: any) => {
              this.messageService.add({
                severity: 'success',
                summary: 'Success',
                detail: res.message || 'Reset link sent successfully',
                life: 3000,
              });
            },
            error: (err: any) => {
              this.messageService.add({
                severity: 'error',
                summary: 'Failed',
                detail:
                  err?.error?.message ||
                  'Failed to send password reset link',
                life: 3000,
              });
            },
          });
        } else {
          this.messageService.add({
            severity: 'danger',
            summary: 'Unsuccessful',
            detail: 'Some error occurred while resetting password',
            life: 3000
          });
        }
      },
    });
  }


  findIndexById(id: number): number {
    return this.userResponses.findIndex(u => u.id === id);
  }

  createId(): string {
    const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789';
    return Array.from({ length: 5 }, () => chars.charAt(Math.floor(Math.random() * chars.length))).join('');
  }

  getSeverity(status: string) {
    switch (status) {
      case 'true':
        return 'success';
      case 'false':
        return 'danger';
      default:
        return null;
    }
  }

  createUser() {
    this.submitted = true;
    if (this.newUserForm.invalid) {
      return;
    }
    const password = this.newUserForm.get('password')?.value;
    const confirmPassword = this.newUserForm.get('againpassword')?.value;

    if (password !== confirmPassword) {
      this.isPasswordMismatch = true;
      return;
    }
    const userData = {
      ...this.newUserForm.value
    };
    userData.active = true;
    userData.roles = 'USER';
    userData.clientId = this.isClientUser ? this.clients.find(c => c.clientName === userData.clientName)?.id || null : null;
    delete userData.againpassword;

    this.managementService.createUser(userData).subscribe({
      next: (res: any) => {
        const createdUser = res?.data ?? userData;
        this.userResponses = [createdUser, ...this.userResponses];

        this.messageService.add({
          severity: 'success',
          summary: 'Successful',
          detail: 'User Created Successfully',
          life: 3000
        });

        this.newUserForm.reset();
        this.submitted = false;
        this.isPasswordMismatch = false;
        this.userDialog = false;
        this.newUser = {};
      },

      error: (err) => {
        console.error(err);

        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: err?.error?.message || 'Failed to create user',
          life: 3000
        });
      }
    });
  }


  listenToPasswordChanges() {
    merge(
      this.newUserForm.get('password')!.valueChanges,
      this.newUserForm.get('againpassword')!.valueChanges
    ).subscribe(() => {
      this.isPasswordMismatch = false;
    });
  }

  onClear() {
    this.newUserForm.reset();
    this.isPasswordMismatch = false;
    this.newUserForm.get('userType')?.setValue('INTERNAL');

  }

  generatePassword(): void {
    const totalLength = 12;
    const minAlphabets = 8;

    const upper = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ';
    const lower = 'abcdefghijklmnopqrstuvwxyz';
    const numbers = '0123456789';
    const special = '!@#$%^&*()_+-=[]{}|;:,.<>?';

    const alphabets = upper + lower;
    const nonAlphabets = numbers + special;
    const allChars = alphabets + nonAlphabets;

    let passwordChars: string[] = [];
    for (let i = 0; i < minAlphabets; i++) {
      passwordChars.push(
        alphabets[Math.floor(Math.random() * alphabets.length)]
      );
    }
    for (let i = passwordChars.length; i < totalLength; i++) {
      passwordChars.push(
        allChars[Math.floor(Math.random() * allChars.length)]
      );
    }

    passwordChars = passwordChars.sort(() => Math.random() - 0.5);

    this.newUserForm.get('password')?.setValue(passwordChars.join(''));
  }


  copyPassword() {
    const password = this.newUserForm.get('password')?.value;

    if (!password) {
      return;
    }

    navigator.clipboard.writeText(password).then(() => {
      this.messageService.add({
        severity: 'success',
        summary: 'Copied',
        detail: 'Password copied to clipboard',
        life: 2000
      });
    });
  }

  // disablePaste(event: Event): void {
  //   event.preventDefault();
  // }

  // filterUsers() {
  //   console.log('Filter values:', this.filterForm.value);
  //   this.filterDialog = false;
  // }
  resetPage() {
    this.filterForm.reset();
    this.filterDialog = false;
    this.loadUsersLazy({ first: 0, rows: this.rows });
  }

}
