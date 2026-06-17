import requests
from config.settings import ENDPOINT_PENDING_FILE, ENDPOINT_COMPLETE_FILE

def get_next_file():
    """Queries the backend to check if there is a file with 'LOADED' status."""
    try:
        print("[RPA - API] Checking for pending files in the queue...")
        response = requests.get(ENDPOINT_PENDING_FILE)
        
        if response.status_code == 204:
            print("[RPA - API] No pending files to process.")
            return None
            
        if response.status_code == 200:
            file_data = response.json()
            print(f"[RPA - API] File assigned! ID: {file_data['id']} | Name: {file_data['fileName']}")
            return file_data
            
        print(f"[RPA - API] Unexpected server response: Status Code {response.status_code}")
        return None
    except requests.exceptions.RequestException as e:
        print(f"[RPA - API] CONNECTION ERROR: Make sure the backend server is running. Details: {e}")
        return None


def update_file_status_to_completed(file_id):
    """Notifies the backend that the robot has finished processing the file, setting status to COMPLETED."""
    # Build the rest path parameter matching /api/robot/complete-file/{id}
    completion_url = f"{ENDPOINT_COMPLETE_FILE}/{file_id}"
    
    try:
        response = requests.post(completion_url)
        if response.status_code == 200:
            print(f"[RPA - API] File ID {file_id} status successfully updated to: COMPLETED\n")
            return True
        else:
            print(f"[RPA - API] Alert: Could not update file status. Status Code {response.status_code}")
            return False
    # OPTIMIZACIÓN: Captura fallos de red específicos (timeouts, caídas de servidor) antes del bloque genérico
    except requests.exceptions.RequestException as e:
        print(f"[RPA - API] CONNECTION ERROR: Failed to reach backend for file completion. Details: {e}")
        return False
    except Exception as e:
        print(f"[RPA - API] Unexpected error while updating audit status to completed: {e}")
        return False