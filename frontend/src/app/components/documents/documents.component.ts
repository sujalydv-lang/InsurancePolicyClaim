import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DocumentService } from '../../services/document.service';
import { ClaimService } from '../../services/claim.service';
import { ClaimDocument, DocumentStatus, Claim } from '../../models';

@Component({
  selector: 'app-documents',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './documents.component.html',
  styleUrl: './documents.component.css'
})
export class DocumentsComponent implements OnInit {
  documents: ClaimDocument[] = [];
  claims: Claim[] = [];
  selectedClaimId = '';
  showPendingOnly = false;
  error = '';
  message = '';
  form: ClaimDocument = this.emptyForm();

  constructor(
    private documentService: DocumentService,
    private claimService: ClaimService
  ) {}

  ngOnInit(): void {
    this.documentService.getAll().subscribe(list => { this.documents = list; });
    this.claimService.getAll().subscribe(list => { this.claims = list; });
  }

  emptyForm(): ClaimDocument {
    return { documentId: '', claimId: '', documentName: '', documentNumber: '', status: 'PENDING' };
  }

  get filtered(): ClaimDocument[] {
    let list = this.documents;
    if (this.selectedClaimId) {
      list = list.filter(d => d.claimId === this.selectedClaimId);
    }
    if (this.showPendingOnly) {
      list = list.filter(d => d.status === 'PENDING');
    }
    return list;
  }

  get pendingCount(): number {
    return this.documents.filter(d => d.status === 'PENDING').length;
  }

  documentsForClaim(claimId: string): ClaimDocument[] {
    return this.documents.filter(d => d.claimId === claimId);
  }

  save(): void {
    this.error = '';
    this.message = '';
    if (!this.form.claimId) {
      this.error = 'Select a claim for this document.';
      return;
    }
    if (!this.form.documentName.trim() || !this.form.documentNumber.trim()) {
      this.error = 'Document name and document number are required.';
      return;
    }
    if (!this.form.documentId.trim()) {
      this.form.documentId = 'DOC-' + String(this.documents.length + 1).padStart(2, '0');
    }
    this.form.status = 'PENDING';
    this.documentService.create(this.form).subscribe(() => {
      this.message = 'Document added to the checklist as PENDING.';
      this.documentService.getAll().subscribe(list => { this.documents = list; });
      this.form = this.emptyForm();
    });
  }

  changeStatus(document: ClaimDocument, status: DocumentStatus): void {
    this.documentService.updateStatus(document.documentId, status).subscribe(updated => {
      const index = this.documents.findIndex(d => d.documentId === document.documentId);
      if (index >= 0) { this.documents[index] = updated; }
      this.message = `Document ${document.documentId} marked ${status}.`;
    });
  }

  remove(document: ClaimDocument): void {
    if (!confirm(`Delete document ${document.documentId}?`)) { return; }
    this.documentService.delete(document.documentId).subscribe(() => {
      this.documents = this.documents.filter(d => d.documentId !== document.documentId);
      this.message = 'Document deleted.';
    });
  }
}
