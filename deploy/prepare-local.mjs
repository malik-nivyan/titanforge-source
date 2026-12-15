// Independent demonstration secrets/certificates, never copied from the working installation.
import fs from 'node:fs';import path from 'node:path';import{randomBytes}from'node:crypto';import{spawnSync}from'node:child_process';import{fileURLToPath}from'node:url';
const root=fileURLToPath(new URL('../',import.meta.url));const local=process.argv.slice(2);
if(local.length!==1||local[0]!=='--local-tls')throw Error('Explicit --local-tls required; this does not issue a production certificate.');
const secretDir=path.join(root,'deploy/secrets'),tlsDir=path.join(root,'deploy/tls');
if(fs.existsSync(secretDir)||fs.existsSync(tlsDir))throw Error('Refusing to overwrite existing secrets or TLS material.');
for(const dir of[secretDir,tlsDir,path.join(tlsDir,'mysql'),path.join(tlsDir,'frontend')])fs.mkdirSync(dir,{recursive:true,mode:0o700});
if(process.platform==='win32'){
 const quote=s=>"'"+s.replaceAll("'","''")+"'";
 const command="$ErrorActionPreference='Stop'; $sid=[Security.Principal.WindowsIdentity]::GetCurrent().User; foreach($dir in @("+[secretDir,tlsDir].map(quote).join(',')+")){ $acl=New-Object Security.AccessControl.DirectorySecurity; $acl.SetAccessRuleProtection($true,$false); $acl.SetOwner($sid); foreach($who in @($sid,(New-Object Security.Principal.SecurityIdentifier('S-1-5-18')),(New-Object Security.Principal.SecurityIdentifier('S-1-5-32-544')))){ $acl.AddAccessRule((New-Object Security.AccessControl.FileSystemAccessRule($who,'FullControl','ContainerInherit,ObjectInherit','None','Allow')))}; Set-Acl -LiteralPath $dir -AclObject $acl }";
 const result=spawnSync('powershell.exe',['-NoProfile','-NonInteractive','-Command',command],{windowsHide:true,encoding:'utf8'});
 if(result.status!==0)throw Error('Cannot protect Windows secret directories; no secrets generated. Set owner-only ACLs before retrying.');
}
// Directory traversal is owner-only. Individual Compose bind-mounted secrets must
// be readable by their non-root container users (Compose file uid/mode is not portable).
for(const [name,value]of Object.entries({'mysql-root-password':randomBytes(32).toString('hex'),'runtime-password':randomBytes(32).toString('hex'),'jwt-secret':randomBytes(48).toString('hex'),'payment-key':randomBytes(32).toString('base64'),'demo-password':randomBytes(24).toString('base64url')}))fs.writeFileSync(path.join(secretDir,name),value,{flag:'wx',mode:0o444});
const openssl=process.env.OPENSSL_BIN||'openssl',keytool=process.env.JAVA_HOME?path.join(process.env.JAVA_HOME,'bin/keytool'):'keytool';
const run=(cmd,args)=>{let r=spawnSync(cmd,args,{cwd:root,windowsHide:true,encoding:'utf8'});if(r.status!==0)throw Error('Certificate preparation failed; inspect tool availability privately. Existing generated files were preserved, not overwritten.');};
const f=name=>path.join(tlsDir,'mysql',name),web=name=>path.join(tlsDir,'frontend',name);
run(openssl,['req','-x509','-newkey','rsa:3072','-nodes','-days','365','-subj','/CN=TitanForge isolated local CA','-keyout',f('ca-key.pem'),'-out',f('ca.pem')]);
run(openssl,['req','-newkey','rsa:3072','-nodes','-subj','/CN=mysql','-keyout',f('server-key.pem'),'-out',f('server.csr')]);
fs.writeFileSync(f('server.ext'),'subjectAltName=DNS:mysql\nextendedKeyUsage=serverAuth\n');
run(openssl,['x509','-req','-days','365','-in',f('server.csr'),'-CA',f('ca.pem'),'-CAkey',f('ca-key.pem'),'-CAcreateserial','-extfile',f('server.ext'),'-out',f('server-cert.pem')]);
// This store contains a PUBLIC CA only, no private key. Its integrity password is not a credential.
run(keytool,['-importcert','-noprompt','-alias','mysql','-file',f('ca.pem'),'-keystore',f('truststore.p12'),'-storetype','PKCS12','-storepass','public-ca-only']);
run(openssl,['req','-x509','-newkey','rsa:3072','-nodes','-days','30','-subj','/CN=localhost','-addext','subjectAltName=DNS:localhost,IP:127.0.0.1','-keyout',web('privkey.pem'),'-out',web('fullchain.pem')]);
for(const name of['ca-key.pem','server-key.pem'])fs.chmodSync(f(name),0o600);
fs.chmodSync(f('truststore.p12'),0o644);fs.chmodSync(web('privkey.pem'),0o600);
console.log('Independent local secrets and certificates prepared under ignored deploy directories. No values printed. No trust store, database or working application was changed.');
