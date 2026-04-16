import { ChangeDetectorRef, Component } from '@angular/core';
import { ManagementService } from '../../../service/management.service';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';

export interface ClientSubscriptionResponse {
  subscriptionId: number;
  subscriptionCode: string;
  subscriptionName: string;
  subscriptionUrl: string;
  subSubscriptions: ClientSubSubscriptionResponse[];
}

export interface ClientSubSubscriptionResponse {
  id: number;
  code: string;
  name: string;
  icon: string;
  description: string;
  externalUrl: string;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}

@Component({
  selector: 'app-subscription',
  imports: [CommonModule, RouterModule],
  templateUrl: './subscription.html',
  styleUrl: './subscription.scss',
})
export class Subscription {

  subscriptions: ClientSubscriptionResponse[] = [];

  constructor(private managemenSewrvice: ManagementService, private cd: ChangeDetectorRef
  ) {
    this.fetchSubscriptions();
  }

  fetchSubscriptions() {
    this.managemenSewrvice.getClientSubscriptions().subscribe({
      next: (res) => {
        if (res.success) {
          this.subscriptions = res.data;
          this.cd.markForCheck();
        }
      },
      error: (err) => {
        console.error('Error fetching subscriptions', err);
      }
    });
  }

}
