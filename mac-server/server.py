import http.server, ssl, json, urllib.request, secrets, pathlib, os, subprocess, hmac, ipaddress
BASE=pathlib.Path.home()/".red-cerebro-server"
MODEL="llama3.2:3b"
def prepare():
    BASE.mkdir(mode=0o700,exist_ok=True)
    os.chmod(BASE,0o700)
    token=BASE/"token"
    if not token.exists(): token.write_text(secrets.token_hex(32))
    os.chmod(token,0o600)
    cert,key=BASE/"cert.pem",BASE/"key.pem"
    if not cert.exists() or not key.exists():
        subprocess.run(["openssl","req","-x509","-newkey","rsa:2048","-nodes","-days","365","-subj","/CN=Jarvis LAN","-keyout",str(key),"-out",str(cert)],check=True)
    os.chmod(key,0o600)
    import hashlib
    pin=hashlib.sha256(ssl.PEM_cert_to_DER_cert(cert.read_text())).hexdigest()
    return token.read_text().strip(),pin,cert,key
def validate(p,chat=False):
    if not isinstance(p,dict) or p.get("model")!=MODEL: raise ValueError()
    messages=p.get("messages")
    if not isinstance(messages,list) or len(messages)!=2: raise ValueError()
    for m,role in zip(messages,("system","user")):
        if not isinstance(m,dict) or m.get("role")!=role or not isinstance(m.get("content"),str) or len(m["content"])>50000: raise ValueError()
    result={"model":MODEL,"messages":messages,"temperature":0.3 if chat else 0,"max_tokens":1024 if chat else 300,"stream":False}
    if not chat: result["response_format"]={"type":"json_object"}
    return result
class Handler(http.server.BaseHTTPRequestHandler):
    def log_message(self,*args): pass
    def setup(self):
        super().setup(); self.connection.settimeout(15)
    def do_POST(self):
        if self.path not in ("/v1/chat/completions","/v1/jarvis/chat"): self.send_error(404);return
        if not hmac.compare_digest(self.headers.get("Authorization",""),"Bearer "+self.server.token): self.send_error(401);return
        try:
            n=int(self.headers.get("Content-Length","0"))
            if not 0<n<=65536: raise ValueError()
            payload=validate(json.loads(self.rfile.read(n)),self.path=="/v1/jarvis/chat")
        except Exception: self.send_error(400);return
        try:
            req=urllib.request.Request("http://127.0.0.1:11434/v1/chat/completions",data=json.dumps(payload).encode(),headers={"Content-Type":"application/json"})
            with urllib.request.build_opener(urllib.request.ProxyHandler({})).open(req,timeout=100) as res: data=res.read(65537)
            if len(data)>65536: raise ValueError()
            self.send_response(200);self.send_header("Content-Type","application/json");self.send_header("Content-Length",str(len(data)));self.end_headers();self.wfile.write(data)
        except Exception: self.send_error(502,"Ollama no disponible")
def main():
    import argparse
    p=argparse.ArgumentParser();p.add_argument("ip");a=p.parse_args()
    ip=ipaddress.IPv4Address(a.ip)
    if not any(ip in ipaddress.IPv4Network(n) for n in ("10.0.0.0/8","172.16.0.0/12","192.168.0.0/16")): p.error("IP LAN privada requerida")
    token,pin,cert,key=prepare()
    server=http.server.HTTPServer((str(ip),8765),Handler);server.token=token
    ctx=ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER);ctx.minimum_version=ssl.TLSVersion.TLSv1_2;ctx.load_cert_chain(cert,key);server.socket=ctx.wrap_socket(server.socket,server_side=True)
    print(f"URL: https://{ip}:8765/v1/chat/completions\nToken:huella: {token}:{pin}",flush=True)
    server.serve_forever()
if __name__=="__main__":main()
