import { ChangeDetectorRef, Component, OnInit, ViewChild } from '@angular/core';
import { NgImportsModule } from '../../../ngimports';
import { ConfirmationService, MessageService } from 'primeng/api';
import { Table } from 'primeng/table';
import { UserService } from '../../../DummyJsons/user-service';
import { FormControl, FormGroup, Validators } from '@angular/forms';

export interface User {
  id?: number;
  username?: string;
  email?: string;
  firstName?: string;
  lastName?: string;
  passwordHash?: string;
  roles?: string;
  userType?: string;
  clientId?: number | null;
  createdBy?: number;
  isActive?: boolean;
  isLocked?: boolean;
  lastLoginAt?: string | null;
  createdAt?: Date | string;
  updatedAt?: Date | string;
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


  userDialog: boolean = false;

  users!: User[];

  user!: User;

  selectedUsers!: User[] | null;
  submitted: boolean = false;

  statuses!: any[];

  @ViewChild('dt') dt!: Table;

  cols!: Column[];

  exportColumns!: ExportColumn[];


  userForm: FormGroup = new FormGroup({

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
    createdBy: new FormControl(localStorage.getItem('userId')),
    isActive: new FormControl(true),
    isLocked: new FormControl(false),
    lastLoginAt: new FormControl(null),
    createdAt: new FormControl(null),
    updatedAt: new FormControl(null),
  });


  constructor(
    private userService: UserService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService,
    private cd: ChangeDetectorRef
  ) { }

  exportCSV() {
    this.dt.exportCSV();
  }

  ngOnInit() {
    this.loadDemoData();
    this.userForm.get('userType')?.valueChanges.subscribe(value => {
      this.onUserTypeChange(value);
    });
  }
  onUserTypeChange(value: any) {
    if (value === 'CLIENT') {
      this.isClientUser = true;
    }
    else {
      this.isClientUser = false;
    }
  }

  loadDemoData() {
    this.userService.getUsers().then((data) => {
      this.users = data;
      this.cd.markForCheck();
    });


    this.cols = [
      { field: 'username', header: 'Username', customExportHeader: 'User List' },
      { field: 'email', header: 'Email' },
      { field: 'firstName', header: 'First Name' },
      { field: 'lastName', header: 'Last Name' },
      { field: 'createdAt', header: 'CreatedOn' },
      { field: 'userType', header: 'User Type' },
      { field: 'isActive', header: 'Status' }
    ];

    this.exportColumns = this.cols.map((col) => ({ title: col.header, dataKey: col.field }));
  }



  openNew() {
    this.user = {};
    this.submitted = false;
    this.userDialog = true;
  }

  editUser(user: User) {
    this.user = { ...user };
    this.userDialog = true;
  }

  deleteSelectedUsers() {
    this.confirmationService.confirm({
      message: 'Are you sure you want to delete the selected users?',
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
        this.users = this.users.filter((val) => !this.selectedUsers?.includes(val));
        this.selectedUsers = null;
        this.messageService.add({
          severity: 'success',
          summary: 'Successful',
          detail: 'Users Deleted',
          life: 3000
        });
      }
    });
  }

  hideDialog() {
    this.userDialog = false;
    this.submitted = false;
  }

  deleteUser(user: User) {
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
        this.users = this.users.filter((val) => val.id !== user.id);
        this.user = {};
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
    return this.users.findIndex(u => u.id === id);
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

    if (this.user.username?.trim()) {
      if (this.user.id) {
        this.users[this.findIndexById(this.user.id)] = this.user;
        this.messageService.add({
          severity: 'success',
          summary: 'Successful',
          detail: 'User Updated',
          life: 3000
        });
      } else {
        this.user.id = Number(this.createId());
        this.users.push(this.user);
        this.messageService.add({
          severity: 'success',
          summary: 'Successful',
          detail: 'User Created',
          life: 3000
        });
      }

      this.users = [...this.users];
      this.userDialog = false;
      this.user = {};
    }
  }

  onClear() {
    throw new Error('Method not implemented.');
  }

}
