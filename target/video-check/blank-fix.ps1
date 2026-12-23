$ErrorActionPreference = "Stop"
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WordFixAcc {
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
function Hf([object]$word, [int]$seek) {
  $word.ActiveWindow.View.SeekView = $seek
  $t = ""
  try { $t = ([string]$word.Selection.HeaderFooter.Range.Text) } catch {}
  $word.ActiveWindow.View.SeekView = 0
  return ($t -replace "[\r\n\a]", "")
}
$exe = "C:\Program Files (x86)\Microsoft Office\root\Office16\WINWORD.EXE"
Get-Process WINWORD -ErrorAction SilentlyContinue | Stop-Process -Force -ErrorAction SilentlyContinue
Start-Sleep -Milliseconds 400
Copy-Item "d:\HieuTT121\contact_request\target\video-check\case1.docx" (Join-Path $env:TEMP "blank-fix.docx") -Force
$proc = Start-Process $exe -ArgumentList @("/a", (Join-Path $env:TEMP "blank-fix.docx")) -WindowStyle Minimized -PassThru
$lines = New-Object System.Collections.Generic.List[string]
try {
  $word = $null
  $deadline = (Get-Date).AddSeconds(25)
  while ((Get-Date) -lt $deadline -and $word -eq $null) {
    $proc.Refresh()
    $wwg = [WordFixAcc]::Child([WordFixAcc]::Child([WordFixAcc]::Child($proc.MainWindowHandle, "_WwF"), "_WwB"), "_WwG")
    $acc = [WordFixAcc]::TryObj($wwg)
    if ($acc -ne $null) { $word = $acc.Application }
    Start-Sleep -Milliseconds 300
  }
  if ($word -eq $null) { throw "NOWORD" }
  $word.DisplayAlerts = 0
  $word.Visible = $false
  $doc = $word.Documents.Item(1)
  $doc.Repaginate()
  $word.Selection.GoTo(1, 1, 48) | Out-Null
  $word.Selection.InsertBreak(7)
  $doc.Repaginate()
  $word.Selection.GoTo(1, 1, 48) | Out-Null
  $sec = $word.Selection.Sections.Item(1)
  $word.Selection.SetRange([int]$sec.Range.Start, [int]$sec.Range.Start) | Out-Null
  $secPage = [int]$word.Selection.Information(3)
  $lines.Add("BLANK sec=$($sec.Index) secStartPage=$secPage")
  if ($secPage -lt 48) {
    $word.Selection.GoTo(1, 1, 48) | Out-Null
    $word.Selection.InsertBreak(2)
    $doc.Repaginate()
    $lines.Add("SPLIT START")
  }
  $word.Selection.GoTo(1, 1, 48) | Out-Null
  $sec = $word.Selection.Sections.Item(1)
  $end = [int]$sec.Range.End
  if ($end -gt [int]$sec.Range.Start) { $word.Selection.SetRange($end - 1, $end - 1) | Out-Null }
  $secEnd = [int]$word.Selection.Information(3)
  $lines.Add("BLANK secNow=$($sec.Index) secEndPage=$secEnd")
  if ($secEnd -gt 48) {
    $word.Selection.GoTo(1, 1, 49) | Out-Null
    $word.Selection.InsertBreak(2)
    $doc.Repaginate()
    $lines.Add("SPLIT END")
  }
  $word.Selection.GoTo(1, 1, 48) | Out-Null
  $sec = $word.Selection.Sections.Item(1)
  foreach ($k in 1, 2, 3) {
    try { $h = $sec.Headers.Item($k); $h.LinkToPrevious = $false; $h.Range.Text = "" } catch {}
    try { $f = $sec.Footers.Item($k); $f.LinkToPrevious = $false; $f.Range.Text = "" } catch {}
  }
  $doc.Repaginate()
  $word.Selection.EndKey(6) | Out-Null
  $total = [int]$word.Selection.Information(3)
  $lines.Add("TOTAL $total")
  for ($p = 46; $p -le [Math]::Min(51, $total); $p++) {
    $a = $doc.GoTo(1, 1, $p)
    $from = [int]$a.Start
    if ($p -lt $total) { $b = $doc.GoTo(1, 1, ($p + 1)); $to = [int]$b.Start } else { $to = [int]$doc.Content.End }
    $text = ([string]$doc.Range($from, $to).Text -replace "[\r\n\t\a\f]+"," ").Trim()
    $head = $text; if ($head.Length -gt 50) { $head = $head.Substring(0, 50) }
    $word.Selection.GoTo(1, 1, $p) | Out-Null
    $lines.Add(("P{0} len={1} Hdr[{2}] Ftr[{3}] {4}" -f $p, $text.Length, (Hf $word 9), (Hf $word 10), $head))
  }
  $doc.Close($false)
  $word.Quit()
}
finally { if (-not $proc.HasExited) { Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue } }
[System.IO.File]::WriteAllLines("d:\HieuTT121\contact_request\target\video-check\blank-fix.txt", $lines, (New-Object System.Text.UTF8Encoding $true))
"DONE"
