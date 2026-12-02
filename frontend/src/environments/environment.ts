/**
 * Build-time environment configuration for the Document Vault Angular client.
 */
export interface AppEnvironment {
  production: boolean;
  apiBaseUrl: string;
}

export const environment: AppEnvironment = {
  production: true,
  apiBaseUrl: 'http://localhost:8080/api'
};
