"""Package only versioned source plus the exact CI-built binaries."""
from pathlib import Path
import subprocess, zipfile, hashlib
root=Path(__file__).resolve().parents[1]
out=root/'integration-dist';out.mkdir(exist_ok=True)
files={}
for name in subprocess.check_output(['git','ls-files'],cwd=root,text=True).splitlines():
    p=root/name
    if p.is_file():files['source/'+name]=p.read_bytes()
for name,path in {
    'binaries/apogee-plugin-release.aar':'apogee-plugin/build/outputs/aar/apogee-plugin-release.aar',
    'binaries/device-core-release.aar':'device-core/build/outputs/aar/device-core-release.aar',
    'binaries/fuzz-control-0.6.0-debug.apk':'app/build/outputs/apk/debug/app-debug.apk'
}.items():files[name]=(root/path).read_bytes()
for name in ['START-HERE.md','CLAUDE-PROMPT.md','INTEGRATION.md','ACCEPTANCE.md']:
    files[name]=(root/'docs/plugin'/name).read_bytes()
files['SOURCE-COMMIT.txt']=subprocess.check_output(['git','rev-parse','HEAD'],cwd=root)
files['SHA256SUMS.txt']=''.join(hashlib.sha256(data).hexdigest()+'  '+name+'\n' for name,data in sorted(files.items())).encode()
with zipfile.ZipFile(out/'Fuzz-Apogee-Plugin-0.6.0.zip','w',zipfile.ZIP_DEFLATED) as z:
    for name,data in files.items():z.writestr(name,data)
print(out/'Fuzz-Apogee-Plugin-0.6.0.zip')
