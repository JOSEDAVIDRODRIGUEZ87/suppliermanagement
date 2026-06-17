export interface Supplier {
    id?: number; // Opcional, ya que se genera en la BD
    nitCompany: string;
    nameCompany: string;
    country: string;
    loadType: 'MANUAL' | 'AUTOMATIC'; // Define los valores permitidos
    registrationStatus: 'ACTIVO' | 'INACTIVO'; // Define los valores permitidos
    registrationDate?: Date; // Opcional, generado por el servidor
}