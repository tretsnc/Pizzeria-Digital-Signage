import os,json,re,hashlib,hmac,threading
from pathlib import Path
from http.server import BaseHTTPRequestHandler,ThreadingHTTPServer
ROOT=Path(os.environ.get('DATA_DIR','data')); ROOT.mkdir(parents=True,exist_ok=True)
TOKEN=os.environ['PIZZERIA_TOKEN']; assert len(TOKEN)>=24
LOCK=threading.Lock()
class Handler(BaseHTTPRequestHandler):
 def send(self,status,data):
  self.send_response(status);self.send_header('Content-Length',str(len(data)));self.end_headers();self.wfile.write(data)
 def handle_request(self):
  if not hmac.compare_digest(self.headers.get('Authorization',''),'Bearer '+TOKEN):return self.send(401,b'Unauthorized')
  screen=re.fullmatch(r'/screens/([A-Za-z0-9_-]{1,64})',self.path);media=re.fullmatch(r'/media/([a-f0-9]{64})',self.path)
  try:
   if self.command=='GET':
    if screen:
     f=ROOT/('screen-'+screen[1]+'.json');return self.send(200,f.read_bytes() if f.exists() else b'{"slides":[],"paused":false}')
    if media:
     f=ROOT/media[1];return self.send(200,f.read_bytes()) if f.exists() else self.send(404,b'Not found')
   if self.command in ('PUT','POST'):
    n=int(self.headers.get('Content-Length','0'))
    if not 0<n<=100*1024*1024:return self.send(413,b'Invalid size')
    data=self.rfile.read(n)
    if screen and self.command=='PUT':
     obj=json.loads(data);assert isinstance(obj['slides'],list) and len(obj['slides'])<=500 and isinstance(obj['paused'],bool)
     for s in obj['slides']:
      assert isinstance(s,dict) and isinstance(s['seconds'],int) and 2<=s['seconds']<=3600
      assert all(isinstance(s.get(k,''),str) for k in ('title','text','price','media','type'))
      assert s.get('type') in ('image','video')
      m=s.get('media','');assert not m or (re.fullmatch('[a-f0-9]{64}',m) and (ROOT/m).is_file())
     f=ROOT/('screen-'+screen[1]+'.json')
    elif self.path=='/media' and self.command=='POST':
     digest=hashlib.sha256(data).hexdigest();f=ROOT/digest
    else:return self.send(404,b'Not found')
    with LOCK:
     tmp=f.with_suffix('.tmp');tmp.write_bytes(data);tmp.replace(f)
    return self.send(200,json.dumps({'id':digest} if self.command=='POST' else {'ok':True}).encode())
   return self.send(404,b'Not found')
  except (ValueError,KeyError,TypeError,AssertionError):return self.send(400,b'Invalid data')
 do_GET=do_POST=do_PUT=handle_request
if __name__=='__main__':ThreadingHTTPServer(('0.0.0.0',8080),Handler).serve_forever()
