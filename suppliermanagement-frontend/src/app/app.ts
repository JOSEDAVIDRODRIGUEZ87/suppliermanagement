import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { ManualFormComponent } from '.././app/components/manual-form/manual-form';
import { UploadFileComponent } from '.././app/components/upload-file/upload-file';
import { SupplierTableComponent } from '.././app/components/supplier-table/supplier-table';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    RouterOutlet
  ],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class AppComponent {
  title = 'suppliermanagement-frontend';
}