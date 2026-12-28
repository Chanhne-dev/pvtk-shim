#!/usr/bin/env python3
"""Tao userdata/sdk.properties (khoa SDK dang nhap) tu APK goc cua game.

Cach dung:  python scripts\\extract-sdk-keys.py data\\PVTK2v1.2.0.apk [thu_muc_userdata]   (mac dinh: <du an>\\userdata)
Doc APP_KEY / SECRET_KEY / BASE_URL tu resources.arsc va versionCode / versionName tu AndroidManifest.xml.
File sdk.properties chua khoa bi mat: da nam trong userdata/ (.gitignore), KHONG dua len GitHub.
"""
import os
import struct
import sys
import zipfile


def pool(d, off):
    _t, _hs, sz, n, _sc, fl, ss, _ps = struct.unpack_from('<HHIIIIII', d, off)
    offs = struct.unpack_from('<%dI' % n, d, off + 28)
    out = []
    for o in offs:
        p = off + ss + o
        if fl & 0x100:
            l = d[p]; p += 1
            if l & 0x80:
                p += 1
            l2 = d[p]; p += 1
            if l2 & 0x80:
                l2 = ((l2 & 0x7f) << 8) | d[p]; p += 1
            out.append(d[p:p + l2].decode('utf8', 'replace'))
        else:
            l = struct.unpack_from('<H', d, p)[0]; p += 2
            if l & 0x8000:
                l = ((l & 0x7fff) << 16) | struct.unpack_from('<H', d, p)[0]; p += 2
            out.append(d[p:p + l * 2].decode('utf-16le', 'replace'))
    return out, sz


def arsc_strings(d, want):
    gp, gsz = pool(d, 12)
    pk = 12 + gsz
    _t, hs, sz = struct.unpack_from('<HHI', d, pk)
    type_off, key_off = struct.unpack_from('<I', d, pk + 268)[0], struct.unpack_from('<I', d, pk + 276)[0]
    tp, _ = pool(d, pk + type_off)
    kp, _ = pool(d, pk + key_off)
    res = {}
    p, end = pk + hs, pk + sz
    while p < end:
        t, h, s = struct.unpack_from('<HHI', d, p)
        if t == 0x201 and tp[d[p + 8] - 1] == 'string':
            n = struct.unpack_from('<I', d, p + 12)[0]
            hso = struct.unpack_from('<I', d, p + 16)[0]
            for o in struct.unpack_from('<%dI' % n, d, p + h):
                if o == 0xffffffff:
                    continue
                e = p + hso + o
                k = kp[struct.unpack_from('<I', d, e + 4)[0]]
                if k in want and d[e + 11] == 3:
                    res.setdefault(k, gp[struct.unpack_from('<I', d, e + 12)[0]])
        p += s
    return res


def manifest_version(d):
    sp, _ = pool(d, 8)
    p = 8
    total = struct.unpack_from('<I', d, 4)[0]
    code = name = None
    while p < total:
        t, h, s = struct.unpack_from('<HHI', d, p)
        if t == 0x102:
            nm = struct.unpack_from('<I', d, p + 20)[0]
            if sp[nm] == 'manifest':
                astart, asize, acount = struct.unpack_from('<HHH', d, p + 24)
                for i in range(acount):
                    a = p + 16 + astart + i * asize
                    an, raw, _sz, _r0, dt, dv = struct.unpack_from('<IiHBBI', d, a + 4)
                    an = sp[an]
                    if an == 'versionCode':
                        code = str(dv)
                    elif an == 'versionName':
                        name = sp[raw] if raw != -1 else sp[dv]
                break
        p += s
    return code, name


def main():
    if len(sys.argv) < 2:
        print(__doc__)
        return 1
    apk = sys.argv[1]
    out_dir = sys.argv[2] if len(sys.argv) > 2 else os.path.join(
        os.path.dirname(os.path.dirname(os.path.abspath(__file__))), 'userdata')
    z = zipfile.ZipFile(apk)
    r = arsc_strings(z.read('resources.arsc'), ('APP_KEY', 'SECRET_KEY', 'BASE_URL'))
    code, name = manifest_version(z.read('AndroidManifest.xml'))
    missing = [k for k in ('APP_KEY', 'SECRET_KEY') if k not in r]
    if missing or not code or not name:
        print('Khong doc duoc:', missing, code, name)
        return 2
    os.makedirs(out_dir, exist_ok=True)
    path = os.path.join(out_dir, 'sdk.properties')
    with open(path, 'w', encoding='utf-8') as f:
        f.write('# Khoa SDK - bi mat, khong dua len GitHub\n')
        f.write('app_key=%s\nsecret_key=%s\n' % (r['APP_KEY'], r['SECRET_KEY']))
        if 'BASE_URL' in r:
            f.write('base_url=%s\n' % r['BASE_URL'])
        f.write('version_code=%s\nversion_name=%s\npackage=vn.cmn.bokinhvan\ncp_code=\n' % (code, name))
    print('Da ghi', path, '(versionCode=%s, versionName=%s)' % (code, name))
    return 0


if __name__ == '__main__':
    sys.exit(main())
