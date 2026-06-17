import { Routes } from '@angular/router';
import { SupplierTableComponent } from './components/supplier-table/supplier-table'; // Ajusta la ruta a tu carpeta
import { ManualFormComponent } from './components/manual-form/manual-form'; // Ajusta la ruta a tu carpeta
import { UploadFileComponent } from './components/upload-file/upload-file'; // Ajusta la ruta a tu carpeta

export const routes: Routes = [
  { path: '', redirectTo: 'suppliers', pathMatch: 'full' },
  { path: 'suppliers', component: SupplierTableComponent },
  { path: 'manual', component: ManualFormComponent },
  { path: 'upload', component: UploadFileComponent }
];