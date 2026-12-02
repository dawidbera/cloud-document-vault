import { CommonModule, DatePipe } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { DocumentRecord } from '../../models/document.model';
import { formatBytes } from '../../utils/format';

/**
 * Displays stored document metadata in a table with presigned download actions.
 */
@Component({
  selector: 'app-document-list',
  standalone: true,
  imports: [CommonModule, DatePipe],
  templateUrl: './document-list.component.html',
  styleUrl: './document-list.component.css'
})
export class DocumentListComponent {
  @Input() documents: DocumentRecord[] = [];
  @Input() loading = false;
  @Input() downloadingId: string | null = null;

  @Output() refreshRequested = new EventEmitter<void>();
  @Output() downloadRequested = new EventEmitter<DocumentRecord>();

  onRefresh(): void {
    this.refreshRequested.emit();
  }

  onDownload(doc: DocumentRecord): void {
    this.downloadRequested.emit(doc);
  }

  formatSize(bytes: number): string {
    return formatBytes(bytes);
  }
}
