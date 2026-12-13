import sys
import lief
import subprocess
import download_codesign
from pathlib import Path

output_path = sys.argv[1]
binary = lief.parse(sys.stdin.buffer.read())
if binary is None:
    sys.exit(1)

# The old signature of a Mac binary is invalid after the modification.
if isinstance(binary, lief.MachO.Binary):
    binary.remove_signature()

# LIEF has to rebuild the binary. The loader looks up symbols through a hash table,
# and does not find the renamed ones when the modified data is written as is.
binary.write(output_path)

if isinstance(binary, lief.MachO.Binary):
    print(f"Signing {output_path}...")
    if not Path("./apple-codesign/COPYING").exists():
        download_codesign.download_and_unpack()

    sign_process = subprocess.Popen(["./apple-codesign/rcodesign", "sign", output_path], shell=False,
                                    stdout=subprocess.PIPE, stderr=subprocess.PIPE)
    sign_process.wait()

    if sign_process.returncode != 0:
        sys.exit(sign_process.returncode)
