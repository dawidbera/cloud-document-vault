import { ComponentFixture, TestBed } from '@angular/core/testing';
import { DocumentRecord } from '../../models/document.model';
import { DocumentListComponent } from './document-list.component';

describe('DocumentListComponent', () => {
  let fixture: ComponentFixture<DocumentListComponent>;
  let component: DocumentListComponent;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DocumentListComponent]
    }).compileComponents();

    fixture = TestBed.createComponent(DocumentListComponent);
    component = fixture.componentInstance;
  });

  it('shows empty state when no documents exist', () => {
    component.documents = [];
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('No documents stored yet');
  });

  it('renders rows and emits downloadRequested when Download is clicked', () => {
    const doc: DocumentRecord = {
      id: '33333333-3333-3333-3333-333333333333',
      name: 'architecture.png',
      s3Key: 'documents/333-architecture.png',
      contentType: 'image/png',
      sizeBytes: 4096,
      uploadDate: '2026-12-01T14:00:00Z'
    };
    const downloadSpy = spyOn(component.downloadRequested, 'emit');

    component.documents = [doc];
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('architecture.png');
    expect(compiled.textContent).toContain('4.00 KB');

    const downloadBtn = compiled.querySelector('tbody button') as HTMLButtonElement;
    downloadBtn.click();
    expect(downloadSpy).toHaveBeenCalledWith(doc);
  });
});
