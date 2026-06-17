import { Component } from '@angular/core';
import { SupplierService } from '../../services/supplier.service';

@Component({
  selector: 'app-upload-file',
  standalone: true,
  templateUrl: './upload-file.html'
})
export class UploadFileComponent {
  selectedFile: File | null = null;
  uploadStatus: string = '';

  constructor(private supplierService: SupplierService) {}

  onFileSelected(event: any) {
    this.selectedFile = event.target.files[0];
  }

  onUpload() {
    if (!this.selectedFile) return;

    this.uploadStatus = 'Subiendo...';
    this.supplierService.uploadFile(this.selectedFile).subscribe({
      next: () => {
        this.uploadStatus = 'Archivo cargado. Esperando proceso del Robot...';
      },
      error: (err) => {
        this.uploadStatus = 'Error al cargar el archivo.';
        console.error(err);
      }
    });
  }
}