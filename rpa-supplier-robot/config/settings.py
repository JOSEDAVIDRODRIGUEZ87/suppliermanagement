# =====================================================================
# RPA ROBOT API CONFIGURATION - STEP 2 (ROBOT ORCHESTRATION)
# =====================================================================

# Base URL pointing directly to the dedicated Robot RPA Controller
BASE_URL = "http://localhost:8080/api/robot"

# Specific endpoints mapped for the automation workflow
ENDPOINT_PENDING_FILE = f"{BASE_URL}/pending-file"
ENDPOINT_BULK_INSERT  = f"{BASE_URL}/bulk-insert"
ENDPOINT_COMPLETE_FILE = f"{BASE_URL}/complete-file"  # Note: Append the /{id} dynamically in your request