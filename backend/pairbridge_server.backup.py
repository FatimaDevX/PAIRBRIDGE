import json
from http.server import BaseHTTPRequestHandler, HTTPServer

HOST = "127.0.0.1"
PORT = 8765

class PairBridgeHandler(BaseHTTPRequestHandler):
    def do_POST(self):
        if self.path != "/send":
            self.send_error(404)
            return

        try:
            length = int(self.headers.get("Content-Length", "0"))

            if length < 1 or length > 10000:
                self.send_error(413)
                return

            data = json.loads(self.rfile.read(length))
            message = str(data.get("message", "")).strip()

            if not message or len(message) > 4000:
                self.send_error(400)
                return

            print("\nPAIRBRIDGE RECEIVED A MESSAGE:")
            print(message)
            print("--------------------------------", flush=True)

            response = json.dumps({"success": True}).encode()
            self.send_response(200)
            self.send_header("Content-Type", "application/json")
            self.send_header("Content-Length", str(len(response)))
            self.end_headers()
            self.wfile.write(response)

        except Exception as error:
            print("Request error:", error, flush=True)
            self.send_error(400)

    def log_message(self, format, *args):
        return

print("PAIRBRIDGE PYTHON SERVER")
print("Listening on 127.0.0.1:8765")
print("Waiting for Android messages...\n", flush=True)

HTTPServer((HOST, PORT), PairBridgeHandler).serve_forever()
