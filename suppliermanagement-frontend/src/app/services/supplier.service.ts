import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of } from 'rxjs'; // 1. Añadimos 'of'
import { catchError } from 'rxjs/operators'; // 2. Añadimos 'catchError'
import { Supplier } from '../models/supplier.model';

@Injectable({
  providedIn: 'root'
})
export class SupplierService {
  private apiUrl = 'http://localhost:8080/api/suppliers';

  constructor(private http: HttpClient) { }

  // GET: Listar con manejo de errores para evitar que el SSR se cuelgue
  getSuppliers(): Observable<Supplier[]> {
    return this.http.get<Supplier[]>(this.apiUrl).pipe(
      catchError(error => {
        console.error('Error al obtener proveedores:', error);
        return of([]); // Devuelve un array vacío si falla, permitiendo que la app cargue
      })
    );
  }

  // POST: Carga Manual
  postManual(supplier: Supplier): Observable<Supplier | null> {
    console.log('Enviando proveedor:', supplier);
    return this.http.post<Supplier>(`${this.apiUrl}/manual`, supplier).pipe(
      catchError(error => {
        console.error('Error al guardar manualmente:', error);
        return of(null); // Retorna null en caso de error
      })
    );
  }

  // POST: Subir archivo
  uploadFile(file: File): Observable<any> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post(`${this.apiUrl}/upload-archivo`, formData).pipe(
      catchError(error => {
        console.error('Error al subir archivo:', error);
        return of({ error: true, message: 'Fallo al subir el archivo' });
      })
    );
  }

  // PUT: Editar
  updateSupplier(id: number, supplierData: Partial<Supplier>): Observable<Supplier | null> {
    return this.http.put<Supplier>(`${this.apiUrl}/${id}`, supplierData).pipe(
      catchError(error => {
        console.error('Error al actualizar proveedor:', error);
        return of(null);
      })
    );
  }
}