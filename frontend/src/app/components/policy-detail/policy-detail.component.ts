import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { PolicyService } from '../../services/policy.service';
import { CustomerService } from '../../services/customer.service';
import { ProductService } from '../../services/product.service';
import { ClaimService } from '../../services/claim.service';
import { DocumentService } from '../../services/document.service';
import { Policy, Customer, InsuranceProduct, Claim, ClaimDocument } from '../../models';

@Component({
  selector: 'app-policy-detail',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './policy-detail.component.html',
  styleUrl: './policy-detail.component.css'
})
export class PolicyDetailComponent implements OnInit {
  policy: Policy | undefined;
  customer: Customer | undefined;
  product: InsuranceProduct | undefined;
  claims: Claim[] = [];
  documents: ClaimDocument[] = [];
  notFound = false;

  constructor(
    private route: ActivatedRoute,
    private policyService: PolicyService,
    private customerService: CustomerService,
    private productService: ProductService,
    private claimService: ClaimService,
    private documentService: DocumentService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id') ?? '';
    this.policyService.getById(id).subscribe(policy => {
      if (!policy) {
        this.notFound = true;
        return;
      }
      this.policy = policy;
      this.customerService.getById(policy.customerId).subscribe(c => { this.customer = c; });
      this.productService.getById(policy.productId).subscribe(p => { this.product = p; });
      this.claimService.getAll().subscribe(all => {
        this.claims = all.filter(c => c.policyId === policy.policyId);
        const claimIds = this.claims.map(c => c.claimId);
        this.documentService.getAll().subscribe(docs => {
          this.documents = docs.filter(d => claimIds.includes(d.claimId));
        });
      });
    });
  }

  documentsForClaim(claimId: string): ClaimDocument[] {
    return this.documents.filter(d => d.claimId === claimId);
  }
}
