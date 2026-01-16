import { ChangeDetectorRef, Component, OnInit, ViewChild } from '@angular/core';
import { NgImportsModule } from '../../../../ngimports';
import { ConfirmationService, MessageService } from 'primeng/api';
import { Table } from 'primeng/table';
import { ManagementService } from '../../service/management.service';
import { Router } from '@angular/router';

export interface ClientResoponse {
  id?: number;
  clientName?: string;
  email?: string;
  active?: boolean;
  createdAt?: string | Date;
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

  clientResponses: ClientResoponse[] = [];
  clientResponse: ClientResoponse = {};

  statuses!: any[];

  @ViewChild('dt') dt!: Table;

  cols!: Column[];

  exportColumns!: ExportColumn[];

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

    console.log(sortOrder);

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
    throw new Error('Method not implemented.');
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
