param([string]$A, [string]$B)
$ErrorActionPreference = "Stop"
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WordCmp {
  [DllImport("oleacc.dll")]
  public static extern int AccessibleObjectFromWindow(IntPtr hwnd, uint dwId, ref Guid riid, [MarshalAs(UnmanagedType.IUnknown)] ref object ppvObject);
  [DllImport("user32.dll", CharSet=CharSet.Unicode)]
  public static extern IntPtr FindWindowEx(IntPtr parent, IntPtr child, string cls, string window);
  public static IntPtr Child(IntPtr parent, string cls) { return FindWindowEx(parent, IntPtr.Zero, cls, null); }
  public static object Obj(IntPtr hwnd) {
    Guid iid = new Guid("00020400-0000-0000-C000-000000000046");
    object obj = null;
    int hr = AccessibleObjectFromWindow(hwnd, 0xFFFFFFF0, ref iid, ref obj);
    if (hr != 0) throw new COMException("hr=" + hr.ToString("X"), hr);
    return obj;
  }
}
"@
function PageSnap($word, $path, $label, $lines) {
  $doc = $word.Documents.Open($path, $false, $true, $false)
  $n = [int]$doc.ComputeStatistics(2)
  $lines.Add("$label pages=$n")
  foreach ($p in 3,4,5,6,7) {
    $start = $doc.GoTo(1, 1, $p)
    $next = $doc.GoTo(1, 1, ($p + 1))
    $text = ($doc.Range([int]$start.Start, [int]$next.Start).Text -replace "[\r\n\a\t]+", " ").Trim()
    $head = $text
    $tail = $text
    if ($head.Length -gt 40) { $head = $head.Substring(0, 40) }
    if ($tail.Length -gt 40) { $tail = $tail.Substring($tail.Length - 40) }
    $lines.Add(("  p{0} len={1} head={2} || tail={3}" -f $p, $text.Length, $head, $tail))
  }
  $doc.Close($false)
}
$exe = "C:\Program Files (x86)\Microsoft Office\root\Office16\WINWORD.EXE"
$proc = Start-Process -FilePath $exe -ArgumentList "/a" -WindowStyle Minimized -PassThru
$word = $null
try {
  $deadline = (Get-Date).AddSeconds(20)
  while ((Get-Date) -lt $deadline) {
    $proc.Refresh()
    if ($proc.MainWindowHandle -ne [IntPtr]::Zero) { break }
    Start-Sleep -Milliseconds 300
  }
  $wwg = [WordCmp]::Child([WordCmp]::Child([WordCmp]::Child($proc.MainWindowHandle, "_WwF"), "_WwB"), "_WwG")
  $word = ([WordCmp]::Obj($wwg)).Application
  $word.DisplayAlerts = 0
  $word.Visible = $false
  $lines = New-Object System.Collections.Generic.List[string]
  PageSnap $word $A "ORIG" $lines
  PageSnap $word $B "SPLIT" $lines
  [System.IO.File]::WriteAllLines("d:\HieuTT121\contact_request\target\video-check\compare-pages.txt", $lines, (New-Object System.Text.UTF8Encoding $false))
  Write-Output "OK"
}
finally {
  if ($word -ne $null) { try { $word.Quit() } catch {} }
  Start-Sleep -Milliseconds 300
  if (-not $proc.HasExited) { Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue }
}
