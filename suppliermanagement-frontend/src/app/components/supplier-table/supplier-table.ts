import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { SupplierService } from '../../services/supplier.service';
import { ManualFormComponent } from '../manual-form/manual-form';
import { UploadFileComponent } from '../upload-file/upload-file';

@Component({
  selector: 'app-supplier-table',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule, ManualFormComponent, UploadFileComponent],
  templateUrl: './supplier-table.html'
})
export class SupplierTableComponent implements OnInit {
  suppliers: any[] = [];
  isLoading = false;
  
  // Gestión de Edición
  selectedSupplier: any = null;
  editForm: FormGroup;

  message: string = '';
  messageType: 'success' | 'error' = 'success';

  constructor(private supplierService: SupplierService, private fb: FormBuilder) {
    this.editForm = this.fb.group({
      nameCompany: ['', [Validators.required, Validators.pattern('^[a-zA-Z0-9 ]*$')]],
      registrationStatus: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.loadSuppliers();
  }

  loadSuppliers() {
    this.isLoading = true;
    this.supplierService.getSuppliers().subscribe({
      next: (data) => {
        this.suppliers = data;
        this.isLoading = false;
      },
      error: (err) => {
        console.error("Error al cargar:", err);
        this.isLoading = false;
      }
    });
  }

  selectForEdit(s: any) {
    this.selectedSupplier = s;
    this.editForm.patchValue({
      nameCompany: s.nameCompany,
      registrationStatus: s.registrationStatus
    });
  }

  updateSupplier() {
    if (this.editForm.valid && this.selectedSupplier) {
      this.supplierService.updateSupplier(this.selectedSupplier.id, this.editForm.value).subscribe({
        next: () => {
          this.showMessage('Proveedor actualizado exitosamente', 'success');
          this.selectedSupplier = null;
          this.loadSuppliers();
        },
        error: (err) => {
          this.showMessage('Error al actualizar proveedor', 'error');
          console.error(err);
        }
      });
    }
  }

  showMessage(text: string, type: 'success' | 'error') {
    this.message = text;
    this.messageType = type;
    setTimeout(() => this.message = '', 4000);
  }
}