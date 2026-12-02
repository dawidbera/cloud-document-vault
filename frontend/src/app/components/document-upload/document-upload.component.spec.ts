import { ComponentFixture, TestBed } from '@angular/core/testing';
import { DocumentUploadComponent } from './document-upload.component';

describe('DocumentUploadComponent', () => {
  let fixture: ComponentFixture<DocumentUploadComponent>;
  let component: DocumentUploadComponent;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DocumentUploadComponent]
    }).compileComponents();

    fixture = TestBed.createComponent(DocumentUploadComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('stages a dropped file and emits uploadRequested on submit', () => {
    const emitSpy = spyOn(component.uploadRequested, 'emit');
    const file = new File(['abc'], 'contract.pdf', { type: 'application/pdf' });

    const dataTransfer = new DataTransfer();
    dataTransfer.items.add(file);

    const dropEvent = new DragEvent('drop', { dataTransfer });
    component.onDrop(dropEvent);
    fixture.detectChanges();

    expect(component.selectedFile?.name).toBe('contract.pdf');
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('contract.pdf');

    const inputEl = compiled.querySelector('#document-file-input') as HTMLInputElement;
    component.submitUpload(inputEl);

    expect(emitSpy).toHaveBeenCalledWith(file);
    expect(component.selectedFile).toBeNull();
  });
});
