import requests
import json

OLLAMA_URL = "http://localhost:11434/api/chat"
MCP_URL = "http://localhost:8081/api/modal"

# Static session injection for now
SESSION_ID = "test-session-id"

# Inject session token if needed
def inject_session():
    requests.post(f"{MCP_URL}/debug/session", params={
        "sessionId": SESSION_ID,
        "token": "mockToken"
    })

# Call the LLM via Ollama
def ask_llm(messages, functions):
    response = requests.post(OLLAMA_URL, json={
        "model": "deepseek-r1",
        "messages": messages,
        "functions": functions,
        "stream": False
    })
    print(response.json())
    return response.json()

# Step 1: Get available MCP functions
# functions_resp = requests.get(f"{MCP_URL}/functions").json()
functions_resp_json = requests.get(f"{MCP_URL}/functions")
print("functions_resp_json")
print(functions_resp_json.text)
functions_resp = functions_resp_json.json()
mcp_functions = []
for f in functions_resp["functions"]:
    mcp_functions.append({
        "name": f["name"],
        "description": f["description"],
        "parameters": {
            "type": "object",
            "properties": {p["name"]: {"type": "string"} for p in f["parameters"]},
            "required": [p["name"] for p in f["parameters"]],
        }
    })

# Step 2: Ask LLM to decide which MCP function to call
conversation = [
    {"role": "system", "content": "You are connected to a Zabbix MCP backend. Use available functions to get monitoring data."},
    {"role": "user", "content": "Get me the list of monitored hosts."}
]

inject_session()  # optional debug hook

llm_output = ask_llm(conversation, mcp_functions)

# Step
