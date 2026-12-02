import { DOCUMENT } from '@angular/common';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  ApiErrorResponse,
  DocumentRecord,
  PresignedDownloadResponse
} from '../models/document.model';

declare global {
  interface Window {
    __DOC_VAULT_CONFIG__?: {
      apiBaseUrl?: string;
    };
  }
}

/**
 * Client for communicating with the Document Vault Spring Boot REST API
 * and triggering browser downloads from S3 presigned URLs.
 */
@Injectable({
  providedIn: 'root'
})
export class DocumentService {
  readonly apiBaseUrl: string;

  constructor(
    private readonly http: HttpClient,
    @Inject(DOCUMENT) private readonly document: Document
  ) {
    const runtimeUrl = this.document.defaultView?.__DOC_VAULT_CONFIG__?.apiBaseUrl;
    const rawUrl = runtimeUrl && runtimeUrl.trim().length > 0 ? runtimeUrl : environment.apiBaseUrl;
    this.apiBaseUrl = rawUrl.replace(/\/+$/, '');
  }

  /**
   * Lists all stored documents ordered newest-first.
   */
  listDocuments(): Observable<DocumentRecord[]> {
    return this.http.get<DocumentRecord[]>(`${this.apiBaseUrl}/documents`);
  }

  /**
   * Uploads a multipart file to POST /api/documents.
   */
  uploadDocument(file: File): Observable<DocumentRecord> {
    const formData = new FormData();
    formData.append('file', file, file.name);
    return this.http.post<DocumentRecord>(`${this.apiBaseUrl}/documents`, formData);
  }

  /**
   * Requests a presigned S3 GET URL for the specified document ID.
   */
  getDownloadUrl(id: string): Observable<PresignedDownloadResponse> {
    return this.http.get<PresignedDownloadResponse>(
      `${this.apiBaseUrl}/documents/${encodeURIComponent(id)}/download`
    );
  }

  /**
   * Opens the presigned S3 URL in the browser to initiate download without navigating away.
   */
  triggerBrowserDownload(downloadUrl: string, filename: string): void {
    const anchor = this.document.createElement('a');
    anchor.href = downloadUrl;
    anchor.download = filename;
    anchor.rel = 'noopener noreferrer';
    anchor.style.display = 'none';
    this.document.body.appendChild(anchor);
    anchor.click();
    this.document.body.removeChild(anchor);
  }

  /**
   * Extracts a readable error message from an Angular HttpErrorResponse.
   */
  static extractErrorMessage(err: unknown, fallback: string): string {
    if (err instanceof HttpErrorResponse) {
      const apiBody = err.error as Partial<ApiErrorResponse> | null | undefined;
      if (apiBody && typeof apiBody.message === 'string' && apiBody.message.trim().length > 0) {
        return apiBody.message;
      }
      if (err.status === 0) {
        return 'Cannot reach the Document Vault API. Ensure the backend server is running and CORS allows this origin.';
      }
      if (err.message) {
        return err.message;
      }
    }
    return fallback;
  }
}
