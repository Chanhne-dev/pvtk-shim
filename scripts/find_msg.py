# -*- coding: utf-8 -*-
"""
Tim trong classes.jar cac ham cua game dung ma goi 14001..14009 (hoac so khac), roi in MA NGUON da dich nguoc de gui cho Claude.
Can: JDK (javap trong PATH), Python 3.
  python find_msg.py bytecode\\classes.jar            -> ghi find_msg_out.txt
  python find_msg.py bytecode\\classes.jar 14001 14004 14007
"""
import re, subprocess, sys, zipfile

jar = sys.argv[1] if len(sys.argv) > 1 else "bytecode/classes.jar"
ids = [int(x) for x in sys.argv[2:]] or list(range(14001, 14010))
classes = [n[:-6].replace("/", ".") for n in zipfile.ZipFile(jar).namelist() if n.endswith(".class")]
alt = "|".join(map(str, ids))
pat = re.compile(r"(?:(?:sipush|ldc|bipush)\s+(?:%s)\b|^\s+(?:%s):\s+\d+)" % (alt, alt))   # hang so hoac nhan case cua switch
hits, report = {}, []
CHUNK = 60
for i in range(0, len(classes), CHUNK):
    out = subprocess.run(["javap", "-c", "-p", "-constants", "-cp", jar] + classes[i:i + CHUNK],
                         capture_output=True, text=True, encoding="utf-8", errors="replace").stdout
    cls = method = None
    body = []
    def flush():
        if cls and method and any(pat.search(l) for l in body):
            hits.setdefault(cls, []).append(method)
            report.append(f"\n==== {cls} :: {method}\n" + "\n".join(body))
    for line in out.splitlines():
        m = re.match(r"^(?:public |final |abstract )*(?:class|interface) (\S+)", line)
        if m:
            flush(); cls, method, body = m.group(1), None, []
        elif re.match(r"^  \S.*\);\s*$", line) and not line.startswith("   "):
            flush(); method, body = line.strip(), []
        elif method:
            body.append(line)
    flush()
with open("find_msg_out.txt", "w", encoding="utf-8") as f:
    f.write("\n".join(report))
for c, ms in hits.items():
    print(c)
    for m in ms: print("   ", m)
print(f"\nGhi {len(report)} ham vao find_msg_out.txt")
