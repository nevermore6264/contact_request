param([string]$DocPath)
$ErrorActionPreference = "Stop"
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WordAcc3 {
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
$exe = "C:\Program Files (x86)\Microsoft Office\root\Office16\WINWORD.EXE"
$proc = Start-Process -FilePath $exe -ArgumentList "/a" -WindowStyle Minimized -PassThru
$word = $null
try {
  $deadline = (Get-Date).AddSeconds(20)
  while ((Get-Date) -lt $deadline) {
    $proc.Refresh()
    if ($proc.MainWindowHandle -ne [IntPtr]::Zero) { break }
    Start-Sleep -Milliseconds 400
  }
  $wwg = [WordAcc3]::Child([WordAcc3]::Child([WordAcc3]::Child($proc.MainWindowHandle, "_WwF"), "_WwB"), "_WwG")
  $word = ([WordAcc3]::Obj($wwg)).Application
  $word.DisplayAlerts = 0
  $word.Visible = $false
  $doc = $word.Documents.Open($DocPath, $false, $true, $false)
  $n = $doc.Sections.Count
  $lines = New-Object System.Collections.Generic.List[string]
  $lines.Add("SECTIONS`t$n")
  for ($i = 1; $i -le $n; $i++) {
    $sec = $doc.Sections.Item($i)
    $end = [int]$sec.Range.End
    $start = [int]$sec.Range.Start
    $word.Selection.SetRange($start, $start)
    $startPage = [int]$word.Selection.Information(3)
    if ($end -gt $start) { $word.Selection.SetRange($end - 1, $end - 1) } else { $word.Selection.SetRange($start, $start) }
    $endPage = [int]$word.Selection.Information(3)
    $pages = $endPage - $startPage + 1
    if ($pages -lt 1) { $pages = 1 }
    $goto = $doc.GoTo(1, 1, $endPage)
    $from = [Math]::Max([int]$goto.Start, $start)
    $rng = $doc.Range($from, $end)
    $text = ($rng.Text -replace "[\r\n\t\a\f]+", " ").Trim()
    $len = $text.Length
    if ($text.Length -gt 70) { $text = $text.Substring($text.Length - 70, 70) }
    $lines.Add(("{0}`t{1}`t{2}`t{3}-{4}`t{5}" -f $i, $pages, $len, $startPage, $endPage, $text))
  }
  [System.IO.File]::WriteAllLines("d:\HieuTT121\contact_request\target\video-check\sections.txt", $lines, (New-Object System.Text.UTF8Encoding $false))
  $doc.Close($false)
  Write-Output "OK $n"
}
finally {
  if ($word -ne $null) { try { $word.Quit() } catch {} }
  Start-Sleep -Milliseconds 400
  if (-not $proc.HasExited) { Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue }
}
