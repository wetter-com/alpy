"""Static dev server for the prototype: python3 serve.py <root> [port]"""
import errno, functools, http.server, socketserver, sys

root = sys.argv[1] if len(sys.argv) > 1 else "."
port = int(sys.argv[2]) if len(sys.argv) > 2 else 8765


class Handler(http.server.SimpleHTTPRequestHandler):
    extensions_map = {**http.server.SimpleHTTPRequestHandler.extensions_map, ".geojson": "application/geo+json", ".js": "text/javascript"}

    def end_headers(self):
        self.send_header("Cache-Control", "no-store")
        super().end_headers()


socketserver.ThreadingTCPServer.allow_reuse_address = True
try:
    # ThreadingTCPServer skips http.server's socket.getfqdn(), which can hang on reverse DNS for localhost
    httpd = socketserver.ThreadingTCPServer(("127.0.0.1", port), functools.partial(Handler, directory=root))
except OSError as e:
    if e.errno == errno.EADDRINUSE:
        sys.exit(f"Port {port} is already in use (maybe the prototype is already running: http://localhost:{port}). "
                 f"Pick another port, e.g.: python3 {sys.argv[0]} {root} {port + 1}")
    raise
with httpd:
    print(f"Serving {root} on http://localhost:{port}  (Ctrl+C to stop)", flush=True)
    try:
        httpd.serve_forever()
    except KeyboardInterrupt:
        pass
