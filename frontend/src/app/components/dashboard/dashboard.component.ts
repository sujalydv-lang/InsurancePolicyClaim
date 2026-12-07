import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { PolicyService } from '../../services/policy.service';
import { ClaimService } from '../../services/claim.service';
import { DocumentService } from '../../services/document.service';
import { Policy, Claim, ClaimDocument } from '../../models';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css'
})
export class DashboardComponent implements OnInit {
  activePolicies = 0;
  totalPolicies = 0;
  pendingDocuments = 0;
  claimsByStatus: { status: string; count: number }[] = [];
  recentClaims: Claim[] = [];
  policies: Policy[] = [];
  documents: ClaimDocument[] = [];

  constructor(
    private policyService: PolicyService,
    private claimService: ClaimService,
    private documentService: DocumentService
  ) {}

  ngOnInit(): void {
    this.policyService.getAll().subscribe(policies => {
      this.policies = policies;
      this.totalPolicies = policies.length;
      this.activePolicies = policies.filter(p => p.status === 'ACTIVE').length;
    });
    this.claimService.getAll().subscribe(claims => {
      const statuses = ['SUBMITTED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED', 'SETTLED'];
      this.claimsByStatus = statuses.map(s => ({
        status: s,
        count: claims.filter(c => c.status === s).length
      }));
      this.recentClaims = claims.slice(0, 5);
    });
    this.documentService.getAll().subscribe(documents => {
      this.documents = documents;
      this.pendingDocuments = documents.filter(d => d.status === 'PENDING').length;
    });
  }
}
