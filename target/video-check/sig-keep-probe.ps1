$ErrorActionPreference = "Stop"
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WordSigKeepAcc {
  [DllImport("oleacc.dll")]
  public static extern int AccessibleObjectFromWindow(IntPtr hwnd, uint dwId, ref Guid riid, [MarshalAs(UnmanagedType.IUnknown)] ref object ppvObject);
  [DllImport("user32.dll", CharSet=CharSet.Unicode)]
  public static extern IntPtr FindWindowEx(IntPtr parent, IntPtr child, string cls, string window);
  public static IntPtr Child(IntPtr parent, string cls) { return FindWindowEx(parent, IntPtr.Zero, cls, null); }
  public static object TryObj(IntPtr hwnd) {
    if (hwnd == IntPtr.Zero) return null;
    Guid iid = new Guid("00020400-0000-0000-C000-000000000046");
    object obj = null;
    int hr = AccessibleObjectFromWindow(hwnd, 0xFFFFFFF0, ref iid, ref obj);
    if (hr != 0) return null;
    return obj;
  }
}
"@
function Clean([object]$p) {
  $t = [string]$p.Range.Text
  $t = $t.Replace([string][char]12, "").Replace([string][char]7, "").Replace([string][char]13, "").Replace([string][char]11, "").Replace([string][char]9, "").Trim()
  return $t
}
$exe = "C:\Program Files (x86)\Microsoft Office\root\Office16\WINWORD.EXE"
Get-Process WINWORD -ErrorAction SilentlyContinue | Stop-Process -Force -ErrorAction SilentlyContinue
Start-Sleep -Milliseconds 400
$src = "C:\Users\admin\Desktop\TEST 2 SẢN PHẨM\4 . BBGN - có hợp đồng.docx"
$ascii = Join-Path $env:TEMP "sig-keep.docx"
Copy-Item -LiteralPath $src -Destination $ascii -Force
$proc = Start-Process -FilePath $exe -ArgumentList "/a" -WindowStyle Minimized -PassThru
$lines = New-Object System.Collections.Generic.List[string]
try {
  $word = $null
  $deadline = (Get-Date).AddSeconds(25)
  while ((Get-Date) -lt $deadline -and $word -eq $null) {
    $proc.Refresh()
    $wwg = [WordSigKeepAcc]::Child([WordSigKeepAcc]::Child([WordSigKeepAcc]::Child($proc.MainWindowHandle, "_WwF"), "_WwB"), "_WwG")
    $acc = [WordSigKeepAcc]::TryObj($wwg)
    if ($acc -ne $null) { $word = $acc.Application }
    Start-Sleep -Milliseconds 300
  }
  if ($word -eq $null) { throw "NOWORD" }
  $word.DisplayAlerts = 0
  $word.Visible = $false
  $word.ScreenUpdating = $false
  $doc = $word.Documents.Open($ascii, $false, $false, $false)
  $paras = @($doc.Paragraphs)
  $lines.Add("PARAS $($paras.Count)")
  for ($i = 0; $i -lt $paras.Count; $i++) {
    $t = Clean $paras[$i]
    if ($t -notlike "*PHẠM QUANG HƯNG*" -and $t -notlike "*ĐẠI DIỆN*") { continue }
    $pg = 0
    try { $word.Selection.SetRange($paras[$i].Range.Start, $paras[$i].Range.Start) | Out-Null; $pg = [int]$word.Selection.Information(3) } catch {}
    $lines.Add(("P{0} page={1} keep={2} text={3}" -f $i, $pg, $paras[$i].KeepWithNext, $t))
  }
  for ($i = 0; $i -lt $paras.Count; $i++) {
    $t = Clean $paras[$i]
    if ($t -notlike "*PHẠM QUANG HƯNG*") { continue }
    $start = $i
    $j = $i - 1
    $blanks = 0
    while ($j -ge 0 -and $blanks -lt 14) {
      $u = Clean $paras[$j]
      if ($u.Length -eq 0) { $blanks++; $j--; continue }
      $start = $j
      break
    }
    $lines.Add("CHAIN start=$start end=$i blanks=$blanks")
    for ($k = $start; $k -le $i; $k++) {
      $paras[$k].KeepTogether = $true
      if ($k -lt $i) { $paras[$k].KeepWithNext = $true }
    }
  }
  $doc.Repaginate()
  $word.Selection.EndKey(6) | Out-Null
  $total = [int]$word.Selection.Information(3)
  $lines.Add("AFTER $total")
  for ($p = 1; $p -le $total; $p++) {
    $a = $doc.GoTo(1, 1, $p)
    $from = [int]$a.Start
    if ($p -lt $total) { $b = $doc.GoTo(1, 1, ($p + 1)); $to = [int]$b.Start } else { $to = [int]$doc.Content.End }
    if ($to -lt $from) { $to = $from }
    $text = ([string]$doc.Range($from, $to).Text -replace "[\r\n\t\a\f]+", " ").Trim()
    $tail = $text
    if ($tail.Length -gt 90) { $tail = $tail.Substring($tail.Length - 90) }
    $lines.Add(("P{0} len={1} {2}" -f $p, $text.Length, $tail))
  }
  $doc.Save()
  $doc.Close()
  $word.Quit()
}
finally {
  if ($proc -ne $null -and -not $proc.HasExited) { Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue }
}
[System.IO.File]::WriteAllLines("d:\HieuTT121\contact_request\target\video-check\sig-keep.txt", $lines, (New-Object System.Text.UTF8Encoding $true))
"DONE"
