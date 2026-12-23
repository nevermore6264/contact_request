param([string]$DocPath)
$ErrorActionPreference = "Stop"
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WordLensAcc {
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
$ascii = Join-Path $env:TEMP "page-lens.docx"
Copy-Item -LiteralPath $DocPath -Destination $ascii -Force
$proc = Start-Process -FilePath $exe -ArgumentList @("/a", $ascii) -WindowStyle Minimized -PassThru
$out = "d:\HieuTT121\contact_request\target\video-check\page-lens.txt"
$lines = New-Object System.Collections.Generic.List[string]
try {
  $word = $null
  $deadline = (Get-Date).AddSeconds(20)
  while ((Get-Date) -lt $deadline -and $word -eq $null) {
    $proc.Refresh()
    $wwg = [WordLensAcc]::Child([WordLensAcc]::Child([WordLensAcc]::Child($proc.MainWindowHandle, "_WwF"), "_WwB"), "_WwG")
    $acc = [WordLensAcc]::TryObj($wwg)
    if ($acc -ne $null) { $word = $acc.Application }
    Start-Sleep -Milliseconds 300
  }
  $word.DisplayAlerts = 0
  $word.Visible = $false
  $doc = $word.Documents.Item(1)
  $total = [int]$doc.ComputeStatistics(2)
  $lines.Add("TOTAL $total")
  for ($p = 1; $p -le $total; $p++) {
    $start = $doc.GoTo(1, 1, $p)
    $next = $p + 1
    if ($next -le $total) {
      $end = $doc.GoTo(1, 1, $next)
      $to = [int]$end.Start
    } else {
      $to = [int]$doc.Content.End
    }
    $from = [int]$start.Start
    if ($to -lt $from) { $to = $from }
    $text = ($doc.Range($from, $to).Text -replace "[\r\n\t\a\f]+", " ").Trim()
    $len = $text.Length
    $head = $text
    if ($head.Length -gt 70) { $head = $head.Substring(0, 70) }
    $lines.Add(("{0}`t{1}`t{2}" -f $p, $len, $head))
  }
  $word.Quit()
}
finally {
  if (-not $proc.HasExited) { Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue }
}
[System.IO.File]::WriteAllLines($out, $lines, (New-Object System.Text.UTF8Encoding $false))
"DONE"
