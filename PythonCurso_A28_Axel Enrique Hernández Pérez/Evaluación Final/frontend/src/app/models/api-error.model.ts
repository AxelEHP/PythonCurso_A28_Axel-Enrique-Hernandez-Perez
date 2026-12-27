import { HttpErrorResponse } from '@angular/common/http';

export interface FieldValidationError {
  field: string;
  message: string;
}

export interface ApiErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  validationErrors: FieldValidationError[];
}

export interface ParsedApiError {
  message: string;
  validationErrors: FieldValidationError[];
  status?: number;
}

export function parseApiError(err: unknown, fallback = 'Ocurrio un error inesperado al comunicarse con el servidor.'): ParsedApiError {
  if (err instanceof HttpErrorResponse) {
    const body = err.error as Partial<ApiErrorResponse> | null | undefined;
    if (body && typeof body === 'object' && typeof body.message === 'string') {
      return {
        message: body.message,
        validationErrors: Array.isArray(body.validationErrors) ? body.validationErrors : [],
        status: body.status ?? err.status,
      };
    }
    if (err.status === 0) {
      return {
        message: 'No se pudo conectar con el servidor backend (http://localhost:8080). Verifica que este ejecutandose.',
        validationErrors: [],
        status: 0,
      };
    }
    return {
      message: err.message || fallback,
      validationErrors: [],
      status: err.status,
    };
  }
  return {
    message: fallback,
    validationErrors: [],
  };
}
