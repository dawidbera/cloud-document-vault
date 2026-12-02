import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { AppComponent } from './app.component';
import { DocumentRecord, PresignedDownloadResponse } from './models/document.model';
import { DocumentService } from './services/document.service';

describe('AppComponent', () => {
  let fixture: ComponentFixture<AppComponent>;
  let component: AppComponent;
  let mockService: jasmine.SpyObj<DocumentService>;

  const sampleDoc: DocumentRecord = {
    id: '44444444-4444-4444-4444-444444444444',
    name: 'readme.txt',
    s3Key: 'documents/444-readme.txt',
    contentType: 'text/plain',
    sizeBytes: 512,
    uploadDate: '2026-12-01T15:00:00Z'
  };

  beforeEach(async () => {
    mockService = jasmine.createSpyObj<DocumentService>(
      'DocumentService',
      ['listDocuments', 'uploadDocument', 'getDownloadUrl', 'triggerBrowserDownload'],
      { apiBaseUrl: 'http://localhost:8080/api' }
    );
    mockService.listDocuments.and.returnValue(of([sampleDoc]));

    await TestBed.configureTestingModule({
      imports: [AppComponent],
      providers: [{ provide: DocumentService, useValue: mockService }]
    }).compileComponents();

    fixture = TestBed.createComponent(AppComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('loads documents on init and renders the vault title', () => {
    expect(mockService.listDocuments).toHaveBeenCalled();
    expect(component.documents.length).toBe(1);
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('h1')?.textContent).toContain('Cloud-Native Document Vault');
    expect(compiled.textContent).toContain('readme.txt');
  });

  it('uploads a file and updates the document list with a success banner', () => {
    const file = new File(['data'], 'new-doc.txt', { type: 'text/plain' });
    const created: DocumentRecord = {
      ...sampleDoc,
      id: '55555555-5555-5555-5555-555555555555',
      name: 'new-doc.txt',
      s3Key: 'documents/555-new-doc.txt'
    };
    mockService.uploadDocument.and.returnValue(of(created));

    component.handleUpload(file);
    fixture.detectChanges();

    expect(mockService.uploadDocument).toHaveBeenCalledWith(file);
    expect(component.documents[0].name).toBe('new-doc.txt');
    expect(component.statusBanner?.type).toBe('success');
  });

  it('requests a presigned URL and triggers browser download', () => {
    const presigned: PresignedDownloadResponse = {
      documentId: sampleDoc.id,
      name: sampleDoc.name,
      downloadUrl: 'http://localhost:4566/doc-vault-documents/documents/444-readme.txt?sig=1',
      expiresInSeconds: 900
    };
    mockService.getDownloadUrl.and.returnValue(of(presigned));

    component.handleDownload(sampleDoc);
    fixture.detectChanges();

    expect(mockService.getDownloadUrl).toHaveBeenCalledWith(sampleDoc.id);
    expect(mockService.triggerBrowserDownload).toHaveBeenCalledWith(
      presigned.downloadUrl,
      presigned.name
    );
    expect(component.statusBanner?.type).toBe('success');
  });

  it('shows an error banner if upload fails', () => {
    mockService.uploadDocument.and.returnValue(throwError(() => new Error('boom')));
    const file = new File(['data'], 'fail.txt', { type: 'text/plain' });

    component.handleUpload(file);
    fixture.detectChanges();

    expect(component.statusBanner?.type).toBe('error');
  });
});
