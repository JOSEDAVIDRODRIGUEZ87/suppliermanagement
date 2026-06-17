import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { SupplierService } from '../../services/supplier.service';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-manual-form',
  standalone: true,
  imports: [ReactiveFormsModule,CommonModule],
  templateUrl: './manual-form.html'
})
export class ManualFormComponent implements OnInit {
  supplierForm!: FormGroup;

  constructor(private fb: FormBuilder, private supplierService: SupplierService) {}

  ngOnInit(): void {
    this.supplierForm = this.fb.group({
      // NIT: Solo números y un guion (ej: 123-1)
      nitCompany: ['', [Validators.required, Validators.pattern('^[0-9]+-[0-9]+$')]],
      
      // Nombre: Texto obligatorio
      nameCompany: ['', Validators.required],
      
      // País: Solo letras y espacios
      country: ['', [Validators.required, Validators.pattern('^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]*$')]],
      
      registrationStatus: ['ACTIVO', Validators.required]
    });
  }

  onSubmit() {
    if (this.supplierForm.valid) {
      this.supplierService.postManual(this.supplierForm.value).subscribe({
        next: () => {
          alert('Proveedor registrado exitosamente');
          this.supplierForm.reset({ registrationStatus: 'ACTIVO' });
        },
        error: (err) => console.error('Error al guardar:', err)
      });
    } else {
      // Opcional: Marcar campos como tocados para mostrar errores visuales
      this.supplierForm.markAllAsTouched();
    }
  }
}