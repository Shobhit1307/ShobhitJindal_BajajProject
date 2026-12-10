#!/usr/bin/env python3
"""Check tracked deliverables, relative Markdown links, PNG validity and local secret exclusion."""
import json
import re
import struct
import subprocess
import zlib
from pathlib import Path
from urllib.parse import unquote

root=Path(__file__).resolve().parents[1]
tracked=subprocess.check_output(["git","ls-files","-z"],cwd=root).decode().rstrip("\0").split("\0")
required={"AGENTS.md","README.md","docker-compose.yml",".env.example","mvnw","mvnw.cmd","frontend/angular-app/package-lock.json","database/schema.sql","database/sample-data.sql","postman/LoanFlow.postman_collection.json"}
groups={"requirements":"project-overview requirements-traceability-matrix","architecture":"high-level-design low-level-design architecture-diagram sequence-diagrams","database":"database-design er-diagram data-dictionary","api":"api-documentation","testing":"test-strategy test-cases test-execution-report","deployment":"execution-guide monitoring-guide troubleshooting-guide"}
for group,items in groups.items():required.update(f"documents/{group}/{i}.md" for i in items.split())
required.update(f"documents/{n}.md" for n in ["implementation-plan","implementation-progress","demo-guide","known-limitations"])
missing=required-set(tracked)
assert not missing, f"Missing from index: {missing}"
for name in tracked:
    p=Path(name)
    assert not (set(p.parts)&{".local",".idea","node_modules","target","dist",".angular","coverage"} or p.name==".env" or p.suffix in {".pem",".key",".p12",".log"}),name
    if p.suffix==".md":
        for target in re.findall(r'\]\(([^ )]+)\)',(root/p).read_text()):
            if "://" in target or target.startswith(("#","mailto:")):continue
            assert (root/p.parent/unquote(target.split("#")[0])).exists(),f"Broken link {p}: {target}"
    if p.suffix==".png":
        data=(root/p).read_bytes()
        assert data.startswith(b"\x89PNG\r\n\x1a\n") and data.endswith(b"IEND\xaeB\x60\x82"),name
        pos=8
        while pos<len(data):
            n=struct.unpack(">I",data[pos:pos+4])[0]
            assert zlib.crc32(data[pos+4:pos+8+n])==struct.unpack(">I",data[pos+8+n:pos+12+n])[0],name
            pos+=n+12
    if p.suffix==".json" and "tsconfig" not in name:json.loads((root/p).read_text())
# Compare generated local values without printing them or recording them in an artifact.
secrets=[]
if (root/".env").exists():secrets += [v.encode() for l in (root/".env").read_text().splitlines() if "=" in l for v in [l.split("=",1)[1]] if len(v)>=16]
if (root/".local/demo-password").exists():secrets.append((root/".local/demo-password").read_bytes().strip())
for name in tracked:
    b=(root/name).read_bytes()
    assert not any(v in b for v in secrets),f"Local credential present in {name}"
    assert b"-----BEGIN "+b"PRIVATE KEY-----" not in b,name
print(f"PASS {len(tracked)} tracked files; mandatory deliverables, links, PNG integrity and local credential exclusions checked.")
