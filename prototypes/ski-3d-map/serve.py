import functools, http.server, socketserver, sys
root = sys.argv[1]; port = int(sys.argv[2])
class Handler(http.server.SimpleHTTPRequestHandler):
    extensions_map = {**http.server.SimpleHTTPRequestHandler.extensions_map, ".geojson": "application/geo+json", ".js": "text/javascript"}
    def end_headers(self): self.send_header("Cache-Control", "no-store"); super().end_headers()
socketserver.ThreadingTCPServer.allow_reuse_address = True
# ThreadingTCPServer does not call socket.getfqdn(), which hangs here (reverse DNS for localhost)
with socketserver.ThreadingTCPServer(("127.0.0.1", port), functools.partial(Handler, directory=root)) as httpd:
    print(f"serving {root} on http://127.0.0.1:{port}", flush=True)
    httpd.serve_forever()
