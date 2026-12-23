$ErrorActionPreference = "Stop"
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WordBlankAcc {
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
Get-Process WINWORD -ErrorAction SilentlyContinue | Stop-Process -Force -ErrorAction SilentlyContinue
Start-Sleep -Milliseconds 400
Copy-Item -LiteralPath "C:\Users\admin\Desktop\TEST 1 SP\100. Tổng.docx" -Destination (Join-Path $env:TEMP "blank-probe.docx") -Force
$proc = Start-Process -FilePath $exe -ArgumentList "/a" -WindowStyle Minimized -PassThru
$lines = New-Object System.Collections.Generic.List[string]
try {
  $word = $null
  $deadline = (Get-Date).AddSeconds(25)
  while ((Get-Date) -lt $deadline -and $word -eq $null) {
    $proc.Refresh()
    $wwg = [WordBlankAcc]::Child([WordBlankAcc]::Child([WordBlankAcc]::Child($proc.MainWindowHandle, "_WwF"), "_WwB"), "_WwG")
    $acc = [WordBlankAcc]::TryObj($wwg)
    if ($acc -ne $null) { $word = $acc.Application }
    Start-Sleep -Milliseconds 300
  }
  if ($word -eq $null) { throw "NOWORD" }
  $word.DisplayAlerts = 0
  $word.Visible = $false
  $word.ScreenUpdating = $false
  $doc = $word.Documents.Open((Join-Path $env:TEMP "blank-probe.docx"), $false, $false, $false)
  $doc.Repaginate()
  $word.Selection.EndKey(6) | Out-Null
  $total = [int]$word.Selection.Information(3)
  $lines.Add("TOTAL $total stats $([int]$doc.ComputeStatistics(2)) sections $([int]$doc.Sections.Count)")
  foreach ($p in 45..49) {
    $word.Selection.GoTo(1, 1, $p) | Out-Null
    $sec = $word.Selection.Sections.Item(1)
    $lines.Add(("P{0} sec={1} secStart={2} sel={3} secEnd={4}" -f $p, $sec.Index, $sec.Range.Start, $word.Selection.Start, $sec.Range.End))
  }
  $word.Selection.GoTo(1, 1, 48) | Out-Null
  $word.Selection.InsertBreak(2)
  $doc.Repaginate()
  $word.Selection.EndKey(6) | Out-Null
  $total2 = [int]$word.Selection.Information(3)
  $lines.Add("AFTER $total2")
  for ($p = 46; $p -le [Math]::Min($total2, 53); $p++) {
    $a = $doc.GoTo(1, 1, $p)
    $from = [int]$a.Start
    if ($p -lt $total2) { $b = $doc.GoTo(1, 1, ($p + 1)); $to = [int]$b.Start } else { $to = [int]$doc.Content.End }
    if ($to -lt $from) { $to = $from }
    $text = ([string]$doc.Range($from, $to).Text -replace "[\r\n\t\a\f]+", " ").Trim()
    $head = $text
    if ($head.Length -gt 70) { $head = $head.Substring(0, 70) }
    $lines.Add(("P{0} len={1} {2}" -f $p, $text.Length, $head))
  }
  $doc.Close($false)
  $word.Quit()
}
finally {
  if ($proc -ne $null -and -not $proc.HasExited) { Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue }
}
[System.IO.File]::WriteAllLines("d:\HieuTT121\contact_request\target\video-check\blank-probe.txt", $lines, (New-Object System.Text.UTF8Encoding $true))
"DONE"
