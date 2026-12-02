import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { formatBytes } from '../../utils/format';

/**
 * Interactive drag-and-drop and file-picker upload panel for adding documents to the vault.
 */
@Component({
  selector: 'app-document-upload',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './document-upload.component.html',
  styleUrl: './document-upload.component.css'
})
export class DocumentUploadComponent {
  @Input() uploading = false;
  @Output() uploadRequested = new EventEmitter<File>();

  selectedFile: File | null = null;
  dragActive = false;

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files && input.files.length > 0 ? input.files[0] : null;
    this.selectedFile = file;
  }

  onDragOver(event: DragEvent): void {
    event.preventDefault();
    event.stopPropagation();
    if (!this.uploading) {
      this.dragActive = true;
    }
  }

  onDragLeave(event: DragEvent): void {
    event.preventDefault();
    event.stopPropagation();
    this.dragActive = false;
  }

  onDrop(event: DragEvent): void {
    event.preventDefault();
    event.stopPropagation();
    this.dragActive = false;
    if (this.uploading) {
      return;
    }
    const file = event.dataTransfer?.files && event.dataTransfer.files.length > 0
      ? event.dataTransfer.files[0]
      : null;
    if (file) {
      this.selectedFile = file;
    }
  }

  submitUpload(fileInput: HTMLInputElement): void {
    if (!this.selectedFile || this.uploading) {
      return;
    }
    this.uploadRequested.emit(this.selectedFile);
    this.selectedFile = null;
    fileInput.value = '';
  }

  clearSelection(fileInput: HTMLInputElement): void {
    this.selectedFile = null;
    fileInput.value = '';
  }

  formatSize(bytes: number): string {
    return formatBytes(bytes);
  }
}
