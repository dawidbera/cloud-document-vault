/**
 * Document metadata record returned by the backend REST API.
 */
export interface DocumentRecord {
  id: string;
  name: string;
  s3Key: string;
  contentType: string;
  sizeBytes: number;
  uploadDate: string;
}

/**
 * Response payload containing a time-limited S3 presigned download URL.
 */
export interface PresignedDownloadResponse {
  documentId: string;
  name: string;
  downloadUrl: string;
  expiresInSeconds: number;
}

/**
 * Structured error payload returned by GlobalExceptionHandler.
 */
export interface ApiErrorResponse {
  status: number;
  error: string;
  message: string;
  timestamp: string;
}
