import os
import time
from src.api_client import get_next_file, update_file_status_to_completed
from src.file_processor import process_csv, process_excel

def run_robot():
    print("====================================================")
    print("=== INICIANDO CONSOLA DE AUTOMATIZACIÓN RPA ROBOT ===")
    print("====================================================")
    
    # 1. Consultar si hay trabajo disponible en el backend
    file_record = get_next_file()
    
    if not file_record:
        print("[Robot] Ciclo completado sin tareas pendientes.")
        return

    file_id = file_record['id']
    
    # CORREGIDO: Mapeo exacto del atributo camelCase que viene del backend de Java
    local_path = file_record['filePath']
    
    # 2. Control de seguridad: Verificar si el archivo existe localmente en el disco
    if not os.path.exists(local_path):
        print(f"[Robot] ERROR: El archivo no existe en la ruta física: {local_path}")
        # Mantenemos tu flujo de control físico. Al no completarse, el sistema lo audita.
        return

    # 3. Identificar extensión y ejecutar procesamiento dedicado
    file_extension = os.path.splitext(local_path)[1].lower()
    processing_success = False
    start_time = time.time()
    
    # CORREGIDO: Se inyecta 'file_id' como segundo argumento obligatorio para la inserción masiva
    if file_extension == '.csv':
        processing_success = process_csv(local_path, file_id)
    elif file_extension in ['.xlsx', '.xls']:
        processing_success = process_excel(local_path, file_id)
    else:
        print(f"[Robot] El formato '{file_extension}' no está soportado.")
    
    # 4. Reportar cierre de lote según los resultados de las conexiones
    if processing_success:
        duration = round(time.time() - start_time, 2)
        print(f"[Robot] Lote completado con éxito absoluto en {duration} seg.")
        # NOTA: Tu archivo file_processor ya ejecuta el cierre automático a COMPLETED en el paso masivo.
        # Conservamos este bloque intacto para certificar el éxito absoluto en consola.
    else:
        print("[Robot] ATENCIÓN: Se presentaron desconexiones técnicas durante el envío.")

if __name__ == "__main__":
    run_robot()