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
  passwordHash?: string;
  roles?: string;
  userType?: string;
  clientId?: number | null;
  active?: boolean;
}

export interface UserResponse {
  id?: number;
  username?: string;
  email?: string;
  userType?: string;
  clientName?: string;
  active?: boolean;
  createdAt?: Date | string;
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
  rows: number = 7;
  totalRecords: number = 0;
  isPasswordMismatch: boolean = false;


  userDialog: boolean = false;

  userResponses: UserResponse[] = [];

  userResponse: UserResponse = {};

  newUser: NewUser = {};

  selectedUsers!: UserResponse[] | null;
  submitted: boolean = false;

  statuses!: any[];

  @ViewChild('dt') dt!: Table;

  cols!: Column[];

  exportColumns!: ExportColumn[];


  newUserForm: FormGroup = new FormGroup({

    username: new FormControl("", [Validators.required]),
    email: new FormControl("", [Validators.required, Validators.email]),
    firstName: new FormControl("", [Validators.required]),
    lastName: new FormControl(""),
    passwordHash: new FormControl("", [Validators.required]),
    againPasswordHash: new FormControl("", [Validators.required]),
    roles: new FormControl("USER"),
    userType: new FormControl('INTERNAL', Validators.required),
    clientId: new FormControl(""),
    clientName: new FormControl(""),
    active: new FormControl(true),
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
    this.newUserForm.get('userType')?.valueChanges.subscribe(value => {
      this.onUserTypeChange(value);
    });

    this.listenToPasswordChanges();

  }


  emailSearch(arg: string) {
    console.log('Searching for email:', arg);
  }


  onUserTypeChange(value: any) {
    if (value === 'CLIENT') {
      this.isClientUser = true;
    }
    else {
      this.isClientUser = false;
    }
  }



  /** convert expenseDate to Date objects for filteration purpose */
  loadUsersLazy(event: any) {
    const page = event.first / event.rows;
    const size = event.rows;

    this.managementService.getAllUsers(page, size).subscribe((res: any) => {
      const data = res?.data;

      this.userResponses = data?.content || [];
      this.totalRecords = data?.totalElements || 0;

      this.cd.markForCheck();
    });
  }




  openNew() {
    this.newUser = {};
    this.submitted = false;
    this.userDialog = true;
  }

  // editUser(user: User) {
  //   this.user = { ...user };
  //   this.userDialog = true;
  // }

  // deleteSelectedUsers() {
  //   this.confirmationService.confirm({
  //     message: 'Are you sure you want to delete the selected users?',
  //     header: 'Confirm',
  //     icon: 'pi pi-exclamation-triangle',
  //     rejectButtonProps: {
  //       label: 'No',`
  //       severity: 'secondary',
  //       variant: 'text'
  //     },
  //     acceptButtonProps: {
  //       severity: 'danger',
  //       label: 'Yes'
  //     },
  //     accept: () => {
  //       if (!this.users || !this.selectedUsers) return;

  //       this.users = this.users.filter(
  //         (val) => !this.selectedUsers!.includes(val)
  //       );
  //       this.selectedUsers = null;
  //       this.messageService.add({
  //         severity: 'success',
  //         summary: 'Successful',
  //         detail: 'Users Deleted',
  //         life: 3000
  //       });
  //     }
  //   });
  // }

  hideDialog() {
    this.userDialog = false;
    this.submitted = false;
  }

  editUser(userResponse: any) {
    this.userResponse = { ...userResponse };
    this.userDialog = true;
  }

  deleteUser(user: UserResponse) {
    this.confirmationService.confirm({
      message: 'Are you sure you want to delete ' + user.email + '?',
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
        this.userResponses = this.userResponses.filter((val) => val.id !== user.id);
        this.userResponse = {};
        this.messageService.add({
          severity: 'success',
          summary: 'Successful',
          detail: 'User Deleted',
          life: 3000
        });
      }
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

  saveUser() {
    this.submitted = true;
    if (this.newUserForm.get('passwordHash')?.value !== this.newUserForm.get('againPasswordHash')?.value) {
      this.isPasswordMismatch = true;
      return;
    }

    // if (this.newUser.username?.trim()) {
    //   this.userResponses.push(this.newUser);
    this.messageService.add({
      severity: 'success',
      summary: 'Successful',
      detail: 'User Created',
      life: 3000
    });


    // this.userResponses = [...this.userResponses];
    this.newUserForm.reset();
    this.userDialog = false;
    // this.newUser = {};
    // }
  }

  listenToPasswordChanges() {
    merge(
      this.newUserForm.get('passwordHash')!.valueChanges,
      this.newUserForm.get('againPasswordHash')!.valueChanges
    ).subscribe(() => {
      this.isPasswordMismatch = false;
    });
  }

  onClear() {
    this.newUserForm.reset();
    this.isPasswordMismatch = false;
    this.newUserForm.get('userType')?.setValue('INTERNAL');

  }

}
