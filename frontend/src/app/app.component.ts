import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { DocumentListComponent } from './components/document-list/document-list.component';
import { DocumentUploadComponent } from './components/document-upload/document-upload.component';
import { DocumentRecord } from './models/document.model';
import { DocumentService } from './services/document.service';

export interface StatusBanner {
  type: 'success' | 'error';
  message: string;
}

/**
 * Root dashboard component for the Cloud-Native Document Vault.
 */
@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, DocumentUploadComponent, DocumentListComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent implements OnInit {
  documents: DocumentRecord[] = [];
  loading = false;
  uploading = false;
  downloadingId: string | null = null;
  statusBanner: StatusBanner | null = null;

  constructor(private readonly documentService: DocumentService) {}

  get apiBaseUrl(): string {
    return this.documentService.apiBaseUrl;
  }

  ngOnInit(): void {
    this.loadDocuments();
  }

  loadDocuments(): void {
    this.loading = true;
    this.documentService.listDocuments().subscribe({
      next: (items) => {
        this.documents = items;
        this.loading = false;
      },
      error: (err) => {
        this.loading = false;
        this.statusBanner = {
          type: 'error',
          message: DocumentService.extractErrorMessage(err, 'Failed to load documents from the API.')
        };
      }
    });
  }

  handleUpload(file: File): void {
    this.uploading = true;
    this.statusBanner = null;
    this.documentService.uploadDocument(file).subscribe({
      next: (created) => {
        this.uploading = false;
        this.documents = [created, ...this.documents.filter((item) => item.id !== created.id)];
        this.statusBanner = {
          type: 'success',
          message: `Uploaded "${created.name}" to S3 and saved metadata.`
        };
      },
      error: (err) => {
        this.uploading = false;
        this.statusBanner = {
          type: 'error',
          message: DocumentService.extractErrorMessage(err, 'Document upload failed.')
        };
      }
    });
  }

  handleDownload(doc: DocumentRecord): void {
    this.downloadingId = doc.id;
    this.statusBanner = null;
    this.documentService.getDownloadUrl(doc.id).subscribe({
      next: (payload) => {
        this.downloadingId = null;
        this.documentService.triggerBrowserDownload(payload.downloadUrl, payload.name);
        this.statusBanner = {
          type: 'success',
          message: `Presigned download URL generated for "${payload.name}" (expires in ${payload.expiresInSeconds}s).`
        };
      },
      error: (err) => {
        this.downloadingId = null;
        this.statusBanner = {
          type: 'error',
          message: DocumentService.extractErrorMessage(err, 'Failed to generate presigned download URL.')
        };
      }
    });
  }

  dismissBanner(): void {
    this.statusBanner = null;
  }
}
