import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ClaimService } from '../../services/claim.service';
import { PolicyService } from '../../services/policy.service';
import { Claim, ClaimStatus, Policy } from '../../models';

@Component({
  selector: 'app-claims',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './claims.component.html',
  styleUrl: './claims.component.css'
})
export class ClaimsComponent implements OnInit {
  claims: Claim[] = [];
  policies: Policy[] = [];
  statusFilter = '';
  error = '';
  message = '';
  form: Claim = this.emptyForm();
  statuses: ClaimStatus[] = ['SUBMITTED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED', 'SETTLED'];

  constructor(
    private claimService: ClaimService,
    private policyService: PolicyService
  ) {}

  ngOnInit(): void {
    this.claimService.getAll().subscribe(list => { this.claims = list; });
    this.policyService.getAll().subscribe(list => { this.policies = list; });
  }

  emptyForm(): Claim {
    return { claimId: '', policyId: '', incidentDate: '', claimedAmount: 0, approvedAmount: 0, status: 'SUBMITTED' };
  }

  get filtered(): Claim[] {
    if (!this.statusFilter) { return this.claims; }
    return this.claims.filter(c => c.status === this.statusFilter);
  }

  nextStatuses(claim: Claim): ClaimStatus[] {
    return this.claimService.nextStatuses[claim.status] ?? [];
  }

  selectedPolicy(): Policy | undefined {
    return this.policies.find(p => p.policyId === this.form.policyId);
  }

  save(): void {
    this.error = '';
    this.message = '';
    const validationError = this.claimService.validate(this.form, this.selectedPolicy());
    if (validationError) {
      this.error = validationError;
      return;
    }
    if (!this.form.claimId.trim()) {
      const next = 2001 + this.claims.length;
      this.form.claimId = 'CLM-' + next;
    }
    this.form.status = 'SUBMITTED';
    this.claimService.create(this.form).subscribe(() => {
      this.message = 'Claim registered with status SUBMITTED.';
      this.claimService.getAll().subscribe(list => { this.claims = list; });
      this.form = this.emptyForm();
    });
  }

  changeStatus(claim: Claim, status: ClaimStatus): void {
    this.claimService.updateStatus(claim.claimId, status).subscribe(updated => {
      const index = this.claims.findIndex(c => c.claimId === claim.claimId);
      if (index >= 0) { this.claims[index] = updated; }
      this.message = `Claim ${claim.claimId} moved to ${status}.`;
    });
  }

  remove(claim: Claim): void {
    if (!confirm(`Delete claim ${claim.claimId}?`)) { return; }
    this.claimService.delete(claim.claimId).subscribe(() => {
      this.claims = this.claims.filter(c => c.claimId !== claim.claimId);
      this.message = 'Claim deleted.';
    });
  }
}
