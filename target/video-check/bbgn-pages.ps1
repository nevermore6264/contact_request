param([string]$DocPath, [string]$Label)
$ErrorActionPreference = "Stop"
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WordBbgnAcc {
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
$exe = "C:\Program Files (x86)\Microsoft Office\root\Office16\WINWORD.EXE"
$ascii = Join-Path $env:TEMP "bbgn-pages.docx"
Copy-Item -LiteralPath $DocPath -Destination $ascii -Force
Get-Process WINWORD -ErrorAction SilentlyContinue | Stop-Process -Force -ErrorAction SilentlyContinue
Start-Sleep -Milliseconds 400
$proc = Start-Process -FilePath $exe -ArgumentList @("/a", $ascii) -WindowStyle Minimized -PassThru
$lines = New-Object System.Collections.Generic.List[string]
try {
  $word = $null
  $deadline = (Get-Date).AddSeconds(25)
  while ((Get-Date) -lt $deadline -and $word -eq $null) {
    $proc.Refresh()
    $wwg = [WordBbgnAcc]::Child([WordBbgnAcc]::Child([WordBbgnAcc]::Child($proc.MainWindowHandle, "_WwF"), "_WwB"), "_WwG")
    $acc = [WordBbgnAcc]::TryObj($wwg)
    if ($acc -ne $null) { $word = $acc.Application }
    Start-Sleep -Milliseconds 300
  }
  if ($word -eq $null) { throw "NOWORD" }
  $word.DisplayAlerts = 0
  $word.Visible = $false
  $word.ScreenUpdating = $false
  $doc = $word.Documents.Item(1)
  $doc.Repaginate()
  $word.ActiveWindow.View.Type = 3
  $word.Selection.EndKey(6) | Out-Null
  $total = [int]$word.Selection.Information(3)
  $lines.Add("FILE $Label TOTAL $total")
  for ($p = 1; $p -le $total; $p++) {
    $start = $doc.GoTo(1, 1, $p)
    if ($p -lt $total) {
      $end = $doc.GoTo(1, 1, ($p + 1))
      $to = [int]$end.Start
    } else {
      $to = [int]$doc.Content.End
    }
    $from = [int]$start.Start
    if ($to -lt $from) { $to = $from }
    $raw = [string]$doc.Range($from, $to).Text
    $text = ($raw -replace "[\r\n\t\a\f]+", " ").Trim()
    $head = $text
    if ($head.Length -gt 110) { $head = $head.Substring(0, 110) }
    $tail = $text
    if ($tail.Length -gt 110) { $tail = $tail.Substring($tail.Length - 110) }
    $lines.Add(("P{0} len={1}" -f $p, $text.Length))
    $lines.Add("  H $head")
    $lines.Add("  T $tail")
  }
  $word.Quit()
}
finally {
  if ($proc -ne $null -and -not $proc.HasExited) { Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue }
}
$out = "d:\HieuTT121\contact_request\target\video-check\bbgn-pages.txt"
[System.IO.File]::WriteAllLines($out, $lines, (New-Object System.Text.UTF8Encoding $true))
"DONE $Label $total"
