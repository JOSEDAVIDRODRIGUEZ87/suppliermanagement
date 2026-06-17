import csv
import requests
from openpyxl import load_workbook
from config.settings import ENDPOINT_BULK_INSERT, ENDPOINT_COMPLETE_FILE

def process_csv(file_path, file_id):
    """Processes a flat CSV file, accumulates all suppliers, and triggers a bulk insert."""
    print(f"[RPA - Processor] Reading CSV file at: {file_path}")
    suppliers_batch = []
    
    try:
        with open(file_path, mode='r', encoding='utf-8') as csv_file:
            sample = csv_file.read(2048)
            csv_file.seek(0)
            delimiter = ';' if ';' in sample else ','
            
            reader = csv.DictReader(csv_file, delimiter=delimiter)
            
            for row_num, row in enumerate(reader, start=1):
                nit = row.get('nit_company') or row.get('NIT') or row.get('nit')
                name = row.get('name_company') or row.get('NAME') or row.get('name')
                country = row.get('country') or row.get('COUNTRY') or row.get('pais')
                
                if not nit or not name or not country:
                    print(f"  [!] Line {row_num} skipped due to missing mandatory data.")
                    continue
                
                # Append formatted object to the batch list matching Java Entity camelCase attributes
                suppliers_batch.append({
                    "nitCompany": str(nit).strip(),
                    "nameCompany": str(name).strip(),
                    "country": str(country).strip()
                })
        
        # Dispatch accumulated data to the batch insert endpoint
        return send_bulk_to_backend(suppliers_batch, file_id)

    except Exception as e:
        print(f"[RPA - Processor] Critical error while reading CSV: {e}")
        return False


def process_excel(file_path, file_id):
    """Processes an Excel spreadsheet (.xlsx), accumulates suppliers, and triggers a bulk insert."""
    print(f"[RPA - Processor] Reading Excel file at: {file_path}")
    suppliers_batch = []
    
    try:
        wb = load_workbook(filename=file_path, data_only=True)
        sheet = wb.active
        
        headers = [str(cell.value).strip().lower() for cell in sheet[1]]
        
        col_nit = headers.index('nit_company') if 'nit_company' in headers else (headers.index('nit') if 'nit' in headers else 0)
        col_name = headers.index('name_company') if 'name_company' in headers else (headers.index('name') if 'name' in headers else 1)
        col_country = headers.index('country') if 'country' in headers else (headers.index('pais') if 'pais' in headers else 2)
        
        for row in sheet.iter_rows(min_row=2, values_only=True):
            if row[col_nit] is None and row[col_name] is None:
                continue
                
            nit = row[col_nit]
            name = row[col_name]
            country = row[col_country]
            
            if not nit or not name or not country:
                continue
            
            # Append formatted object to the batch list matching Java Entity camelCase attributes
            suppliers_batch.append({
                "nitCompany": str(nit).strip(),
                "nameCompany": str(name).strip(),
                "country": str(country).strip()
            })
            
        # Dispatch accumulated data to the batch insert endpoint
        return send_bulk_to_backend(suppliers_batch, file_id)

    except Exception as e:
        print(f"[RPA - Processor] Critical error while reading Excel: {e}")
        return False


def send_bulk_to_backend(suppliers_list, file_id):
        # ANTES DEL REQUEST.POST:
    print(f"[DEBUG] Cantidad de registros a enviar: {len(suppliers_list)}")
    print(f"[DEBUG] Primer registro: {suppliers_list[0]}")
    """Sends the accumulated supplier batch to the API and updates the execution status."""
    if not suppliers_list:
        print("[RPA - Processor] No valid data found in the file to process. Closing file as COMPLETED empty.")
        # MODIFICACIÓN: Si el archivo viene vacío, notificamos cierre para no bloquear la cola
        return notify_file_completion(file_id)

    try:
        print(f"[RPA - Processor] Sending {len(suppliers_list)} suppliers to the backend in a single bulk request...")
        
        # 1. Perform the Bulk Insert
        response = requests.post(ENDPOINT_BULK_INSERT, json=suppliers_list)
        
        # MODIFICACIÓN: Tolera tanto 200 OK como 201 Created según responda tu controlador en Java
        if response.status_code in [200, 201]:
            print("[✓] Bulk insertion completed successfully in database.")
            return notify_file_completion(file_id)
        else:
            print(f"[X] Bulk insert failed. HTTP Code: {response.status_code}")
            print(f"Details: {response.text}")
            return False
            
    except requests.exceptions.RequestException as e:
        print(f"[RPA - Processor] Network error while communicating with backend: {e}")
        return False

# NUEVO SUB-MÉTODO: Extraído para reutilizar la lógica de cierre limpiamente
def notify_file_completion(file_id):
    """Internal helper to hit the completion endpoint and update audit status."""
    try:
        completion_url = f"{ENDPOINT_COMPLETE_FILE}/{file_id}"
        completion_response = requests.post(completion_url)
        
        if completion_response.status_code == 200:
            print(f"[✓] File ID {file_id} status updated successfully to COMPLETED.")
            return True
        else:
            print(f"[X] Failed to complete file status. HTTP Code: {completion_response.status_code}")
            return False
    except Exception as e:
        print(f"[RPA - Processor] Error updating audit status: {e}")
        return False