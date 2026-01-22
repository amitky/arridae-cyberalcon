import { ChangeDetectorRef, Component, OnInit, ViewChild } from '@angular/core';
import { NgImportsModule } from '../../../../ngimports';
import { ConfirmationService, MessageService } from 'primeng/api';
import { Table } from 'primeng/table';
import { ManagementService } from '../../service/management.service';
import { Router } from '@angular/router';
import { FormControl, FormGroup, Validators } from '@angular/forms';

export interface ClientResoponse {
  id?: number;
  clientName?: string;
  email?: string;
  active?: boolean;
  createdAt?: string | Date;
}

export interface CreateClientRequest {
  client: {
    clientName?: string;
    email?: string;
  };
  subscriptions?: number[];
}

export interface SubscriptionResponse {
  id: number;
  code: string;
  name: string;
  subSubscriptions: SubSubscriptionResponse[];
}

export interface SubSubscriptionResponse {
  id: number;
  code: string;
  name: string;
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
  selector: 'app-client-management',
  imports: [NgImportsModule],
  providers: [MessageService, ConfirmationService],
  templateUrl: './client-management.html',
  styleUrl: './client-management.scss',
})
export class ClientManagement implements OnInit {




  rows: number = 10;
  totalRecords: number = 0;
  searchValue: string = '';
  clientDialog: boolean = false;

  clientResponses: ClientResoponse[] = [];
  clientResponse: ClientResoponse = {};
  isScroll: boolean = false;
  submitted: boolean = false;
  activeStep: number = 1;



  statuses!: any[];

  @ViewChild('dt') dt!: Table;

  cols!: Column[];

  exportColumns!: ExportColumn[];

  subscriptionResponse: SubscriptionResponse[] = [];


  clientForm = new FormGroup({
    client: new FormGroup({
      clientName: new FormControl('', Validators.required),
      email: new FormControl("", [Validators.required, Validators.pattern("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")]),
    }),
    subscriptions: new FormControl<number[]>([], Validators.required)
  });





  constructor(
    private managementService: ManagementService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService,
    private cd: ChangeDetectorRef,
    private router: Router
  ) { }

  ngOnInit() {

  }

  loadClientsLazy(event: any) {
    if (!event) return;

    const page = event.first / event.rows;
    const size = event.rows;

    let sortOrder: boolean | undefined = undefined;

    if (event.sortField) {
      sortOrder = event.sortOrder === 1 ? true : false;
    }
    this.managementService
      .getAllClients(
        page,
        size,
        this.searchValue || undefined,
        sortOrder
      )
      .subscribe((res: any) => {
        const data = res?.data;
        this.clientResponses = data?.content || [];
        this.totalRecords = data?.totalElements || 0;
        this.cd.markForCheck();
      });
  }

  onSearch(value: string) {
    this.searchValue = value;
    this.loadClientsLazy({ first: 0, rows: this.rows });
  }





  editClient(_t38: any) {
    throw new Error('Method not implemented.');
  }


  openNew() {
    this.clientDialog = true;
    this.getAllSubscription();
  }

  getAllSubscription() {
    this.managementService.getAllSubscription().subscribe({
      next: (res: any) => {
        this.subscriptionResponse = res?.data;
        this.cd.markForCheck();
      }

    });
  }


  onSubscriptionChange(id: number, event: Event) {
    const control = this.clientForm.get('subscriptions')!;
    const checked = (event.target as HTMLInputElement).checked;
    const value = control.value ?? [];

    control.setValue(
      checked ? [...value, id] : value.filter(v => v !== id)
    );
  }

  getSubscriptionNames(): string[] {
    const selectedIds = this.clientForm.value.subscriptions ?? [];

    return this.subscriptionResponse
      .filter(sub => selectedIds.includes(sub.id))
      .map(sub => sub.name);
  }

  onDialogClose() {
    this.clientForm.reset();
    this.submitted = false;
    this.activeStep = 1;

  }

  saveClient() {
    if (this.clientForm.invalid) {
      return;
    }

    const payload = {
      client: {
        clientName: this.clientForm.value.client?.clientName?.trim(),
        email: this.clientForm.value.client?.email?.trim()
      },
      subscriptions: this.clientForm.value.subscriptions ?? []
    };

    this.isScroll = true;

    this.managementService.createClient(payload).subscribe({
      next: (res) => {
        const createdClient = res?.data;
        createdClient.active = true;
        const now = new Date();
        const istTime = new Date(now.getTime() + 5.5 * 60 * 60 * 1000);
        createdClient.createdAt = istTime.toISOString().slice(0, 19);
        this.clientResponses = [createdClient, ...this.clientResponses];

        this.messageService.add({
          severity: 'success',
          summary: 'Successful',
          detail:
            'Client created successfully and email sent with subscription details.',
          life: 3000
        });
        this.isScroll = false;


        this.clientForm.reset();
        this.clientDialog = false;

      },
      error: (err) => {
        this.isScroll = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: err?.error?.message || 'Failed to create client',
          life: 3000
        });
      }
    });
  }


  ReactivateClient(client: ClientResoponse) {
    this.confirmationService.confirm({
      message: 'Are you sure you want to reactivate <strong>' + client.clientName + '</strong>&nbsp;?',
      header: 'Confirm',
      icon: 'pi pi-exclamation-triangle',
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

        if (client.id != null && client.id != undefined) {
          this.managementService.reactivateClient(client.id).subscribe({
            next: (res) => {
              client.active = true;
              this.clientResponses = [...this.clientResponses];
              this.messageService.add({
                severity: 'success',
                summary: 'Reactivated',
                detail: res?.message || 'Client Reactivated Successfully',
                icon: 'pi pi-check-circle'
              });
            },
            error: (err) => {
              this.messageService.add({
                severity: 'error',
                summary: 'Error',
                detail: err?.error?.message || 'Failed to reactivate Client',
                icon: 'pi pi-times-circle'
              });
            }
          });
        } else {
          this.messageService.add({
            severity: 'warn',
            summary: 'Unsuccessful',
            detail: 'Some error occurred while reactivating Client',
            life: 3000
          });
        }

      }
    });
  }


  deleteClient(client: ClientResoponse) {
    this.confirmationService.confirm({
      message: 'Are you sure you want to deactivate <strong>' + client.clientName + '</strong>&nbsp;?',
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


        if (client.id != null && client.id != undefined) {
          this.managementService.deleteClient(client.id).subscribe({
            next: (res) => {
              client.active = false;
              this.clientResponses = [...this.clientResponses];
              this.messageService.add({
                severity: 'success',
                summary: 'Deleted',
                detail: res?.message || 'Client Deactivated Successfully',
                icon: 'pi pi-check-circle'
              });
            },
            error: (err) => {
              this.messageService.add({
                severity: 'error',
                summary: 'Error',
                detail: err?.error?.message || 'Failed to delete Client',
                icon: 'pi pi-times-circle'
              });
            }
          });
        } else {
          this.messageService.add({
            severity: 'danger',
            summary: 'Unsuccessful',
            detail: 'Some error occurred while deleting Client',
            life: 3000
          });
        }

      }
    });
  }





}
