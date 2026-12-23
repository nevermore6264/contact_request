param([string]$DocPath)
$ErrorActionPreference = "Stop"
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WordSecAcc {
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
$ascii = Join-Path $env:TEMP "sec-probe.docx"
Copy-Item -LiteralPath $DocPath -Destination $ascii -Force
$proc = Start-Process -FilePath $exe -ArgumentList @("/a", $ascii) -WindowStyle Minimized -PassThru
$out = "d:\HieuTT121\contact_request\target\video-check\sec-probe.txt"
$lines = New-Object System.Collections.Generic.List[string]
try {
  $word = $null
  $deadline = (Get-Date).AddSeconds(20)
  while ((Get-Date) -lt $deadline -and $word -eq $null) {
    $proc.Refresh()
    $wwg = [WordSecAcc]::Child([WordSecAcc]::Child([WordSecAcc]::Child($proc.MainWindowHandle, "_WwF"), "_WwB"), "_WwG")
    $acc = [WordSecAcc]::TryObj($wwg)
    if ($acc -ne $null) { $word = $acc.Application }
    Start-Sleep -Milliseconds 300
  }
  $word.DisplayAlerts = 0
  $word.Visible = $false
  $doc = $word.Documents.Item(1)
  $doc.Repaginate()
  $total = [int]$doc.ComputeStatistics(2)
  $lines.Add("PAGES $total SECTIONS $($doc.Sections.Count)")
  foreach ($p in 3,4,5,6,7,8) {
    $word.Selection.GoTo(1, 1, $p) | Out-Null
    $phys = [int]$word.Selection.Information(3)
    $sec = $word.Selection.Sections.Item(1)
    $origin = [int]$sec.Range.Start
    $word.Selection.SetRange($origin, $origin) | Out-Null
    $secPage = [int]$word.Selection.Information(3)
    $word.Selection.GoTo(1, 1, $p) | Out-Null
    $word.ActiveWindow.View.SeekView = 10
    $hf = $word.Selection.HeaderFooter
    $fields = 0
    $ft = ""
    if ($hf -ne $null) {
      $fields = [int]$hf.Range.Fields.Count
      $ft = ($hf.Range.Text -replace "[\r\n\a\t]+", " ").Trim()
    }
    $word.ActiveWindow.View.SeekView = 0
    $lines.Add(("P{0} phys={1} sec={2} secPage={3} fields={4} foot=[{5}] start={6} end={7}" -f $p, $phys, $sec.Index, $secPage, $fields, $ft, $sec.Range.Start, $sec.Range.End))
  }
  $word.Quit()
}
finally {
  if (-not $proc.HasExited) { Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue }
}
[System.IO.File]::WriteAllLines($out, $lines, (New-Object System.Text.UTF8Encoding $false))
"DONE"
