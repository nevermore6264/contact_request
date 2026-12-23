import whisper

m = whisper.load_model("base")
r = m.transcribe(
    r"d:\HieuTT121\contact_request\target\video-check\audio.wav",
    language="vi",
    fp16=False,
    verbose=False,
)
lines = []
for s in r["segments"]:
    lines.append(f"[{s['start']:.1f}-{s['end']:.1f}] {s['text'].strip()}")
path = r"d:\HieuTT121\contact_request\target\video-check\transcript.txt"
with open(path, "w", encoding="utf-8") as f:
    f.write("\n".join(lines))
print("DONE", len(lines))
