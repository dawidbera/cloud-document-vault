import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { DocumentRecord, PresignedDownloadResponse } from '../models/document.model';
import { DocumentService } from './document.service';

describe('DocumentService', () => {
  let service: DocumentService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    delete window.__DOC_VAULT_CONFIG__;
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), DocumentService]
    });
    service = TestBed.inject(DocumentService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    delete window.__DOC_VAULT_CONFIG__;
  });

  it('lists documents via GET /api/documents', () => {
    const mockDocs: DocumentRecord[] = [
      {
        id: '11111111-1111-1111-1111-111111111111',
        name: 'report.pdf',
        s3Key: 'documents/111-report.pdf',
        contentType: 'application/pdf',
        sizeBytes: 2048,
        uploadDate: '2026-12-01T12:00:00Z'
      }
    ];

    service.listDocuments().subscribe((docs) => {
      expect(docs).toEqual(mockDocs);
    });

    const req = httpMock.expectOne(`${service.apiBaseUrl}/documents`);
    expect(req.request.method).toBe('GET');
    req.flush(mockDocs);
  });

  it('uploads a file via multipart POST /api/documents', () => {
    const file = new File(['hello vault'], 'notes.txt', { type: 'text/plain' });
    const created: DocumentRecord = {
      id: '22222222-2222-2222-2222-222222222222',
      name: 'notes.txt',
      s3Key: 'documents/222-notes.txt',
      contentType: 'text/plain',
      sizeBytes: 11,
      uploadDate: '2026-12-01T12:05:00Z'
    };

    service.uploadDocument(file).subscribe((res) => {
      expect(res).toEqual(created);
    });

    const req = httpMock.expectOne(`${service.apiBaseUrl}/documents`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body instanceof FormData).toBeTrue();
    req.flush(created);
  });

  it('fetches a presigned download URL via GET /api/documents/{id}/download', () => {
    const response: PresignedDownloadResponse = {
      documentId: '11111111-1111-1111-1111-111111111111',
      name: 'report.pdf',
      downloadUrl: 'http://localhost:4566/doc-vault-documents/documents/111-report.pdf?X-Amz-Signature=abc',
      expiresInSeconds: 900
    };

    service.getDownloadUrl(response.documentId).subscribe((res) => {
      expect(res).toEqual(response);
    });

    const req = httpMock.expectOne(`${service.apiBaseUrl}/documents/${response.documentId}/download`);
    expect(req.request.method).toBe('GET');
    req.flush(response);
  });

  it('respects runtime __DOC_VAULT_CONFIG__ apiBaseUrl override', () => {
    window.__DOC_VAULT_CONFIG__ = { apiBaseUrl: 'http://localhost:8081/api/' };
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), DocumentService]
    });
    const configuredService = TestBed.inject(DocumentService);
    httpMock = TestBed.inject(HttpTestingController);

    expect(configuredService.apiBaseUrl).toBe('http://localhost:8081/api');
  });
});
