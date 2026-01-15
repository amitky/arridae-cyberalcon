import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { ManagementService } from '../../../service/management.service';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-sub-subscription',
  imports: [CommonModule],
  templateUrl: './sub-subscription.html',
  styleUrl: './sub-subscription.scss',
})
export class SubSubscription implements OnInit {

  constructor(private state: ManagementService,
    private cd: ChangeDetectorRef,
    private route: ActivatedRoute
  ) { }

  externalUrl!: string;

  ngOnInit() {

    this.route.queryParams.subscribe(params => {
      const subSubscriptionId = Number(params['id']);
      const subSubscriptionCode = params['item'];
      const subscriptionCode = params['module'];
      if (subSubscriptionId) {
        this.fetchSubSubcriptionUrl(subSubscriptionId, subscriptionCode, subSubscriptionCode);
      }
    });
  }

  fetchSubSubcriptionUrl(subSubscriptionId: number, subscriptionCode: string, subSubscriptionCode: string): void {

    this.state.fetchExternalUrl(subSubscriptionId, subscriptionCode, subSubscriptionCode).subscribe({
      next: (res) => {
        const url = res?.data?.externalUrl;
        this.externalUrl = url;
        this.cd.detectChanges();
      },
      error: (err) => {
        console.error('Failed to fetch external URL', err);
        if (true) {
          console.log("Redirect to a default (fallback) page if the URL is missing or invalid.")
        }
      }
    });
  }






}
