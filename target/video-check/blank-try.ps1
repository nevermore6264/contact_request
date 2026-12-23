$ErrorActionPreference = "Stop"
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WordTryAcc {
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
function Open-Word([string]$src) {
  $exe = "C:\Program Files (x86)\Microsoft Office\root\Office16\WINWORD.EXE"
  Get-Process WINWORD -ErrorAction SilentlyContinue | Stop-Process -Force -ErrorAction SilentlyContinue
  Start-Sleep -Milliseconds 400
  $ascii = Join-Path $env:TEMP "blank-try.docx"
  Copy-Item -LiteralPath $src -Destination $ascii -Force
  $proc = Start-Process -FilePath $exe -ArgumentList @("/a", $ascii) -WindowStyle Minimized -PassThru
  $word = $null
  $deadline = (Get-Date).AddSeconds(25)
  while ((Get-Date) -lt $deadline -and $word -eq $null) {
    $proc.Refresh()
    $wwg = [WordTryAcc]::Child([WordTryAcc]::Child([WordTryAcc]::Child($proc.MainWindowHandle, "_WwF"), "_WwB"), "_WwG")
    $acc = [WordTryAcc]::TryObj($wwg)
    if ($acc -ne $null) { $word = $acc.Application }
    Start-Sleep -Milliseconds 300
  }
  if ($word -eq $null) { throw "NOWORD" }
  $word.DisplayAlerts = 0
  $word.Visible = $false
  return @{ Word = $word; Proc = $proc }
}
function Pages([object]$word) {
  $word.Selection.EndKey(6) | Out-Null
  return [int]$word.Selection.Information(3)
}
function Head([object]$doc, [int]$p, [int]$total) {
  $a = $doc.GoTo(1, 1, $p)
  $from = [int]$a.Start
  if ($p -lt $total) { $b = $doc.GoTo(1, 1, ($p + 1)); $to = [int]$b.Start } else { $to = [int]$doc.Content.End }
  if ($to -lt $from) { $to = $from }
  $text = ([string]$doc.Range($from, $to).Text -replace "[\r\n\t\a\f]+", " ").Trim()
  if ($text.Length -gt 60) { $text = $text.Substring(0, 60) }
  return ("P{0} len={1} {2}" -f $p, ($(if ($text) { $text.Length } else { 0 })), $text)
}
$lines = New-Object System.Collections.Generic.List[string]
$h = Open-Word "d:\HieuTT121\contact_request\target\video-check\case2.docx"
try {
  $word = $h.Word
  $doc = $word.Documents.Item(1)
  $doc.Repaginate()
  $n = Pages $word
  $lines.Add("CASE2 BEFORE $n")
  $word.Selection.GoTo(1, 1, 37) | Out-Null
  $sec = $word.Selection.Sections.Item(1)
  $before = [int]$doc.Sections.Count
  try { [void]$sec.Range.Delete() } catch { $lines.Add("DELETE_FAIL $_") }
  $doc.Repaginate()
  $n2 = Pages $word
  $lines.Add("CASE2 AFTER delete secs $($doc.Sections.Count) was $before pages $n2")
  foreach ($p in 34..40) { if ($p -le $n2) { $lines.Add((Head $doc $p $n2)) } }
  $doc.Close($false)
  $word.Quit()
}
finally { if (-not $h.Proc.HasExited) { Stop-Process -Id $h.Proc.Id -Force -ErrorAction SilentlyContinue } }

$h = Open-Word "d:\HieuTT121\contact_request\target\video-check\case1.docx"
try {
  $word = $h.Word
  $doc = $word.Documents.Item(1)
  $doc.Repaginate()
  $n = Pages $word
  $lines.Add("CASE1 BEFORE $n")
  $word.Selection.GoTo(1, 1, 48) | Out-Null
  $word.Selection.InsertBreak(7)
  $doc.Repaginate()
  $n2 = Pages $word
  $lines.Add("CASE1 AFTER pagebreak $n2")
  foreach ($p in 46..52) { if ($p -le $n2) { $lines.Add((Head $doc $p $n2)) } }
  $doc.Close($false)
  $word.Quit()
}
finally { if (-not $h.Proc.HasExited) { Stop-Process -Id $h.Proc.Id -Force -ErrorAction SilentlyContinue } }
[System.IO.File]::WriteAllLines("d:\HieuTT121\contact_request\target\video-check\blank-try.txt", $lines, (New-Object System.Text.UTF8Encoding $true))
"DONE"
