param([string]$DocPath, [int]$From, [int]$To)
$ErrorActionPreference = "Stop"
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WordSecDumpAcc {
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
$ascii = Join-Path $env:TEMP "sec-dump.docx"
Copy-Item -LiteralPath $DocPath -Destination $ascii -Force
$proc = Start-Process -FilePath $exe -ArgumentList @("/a", $ascii) -WindowStyle Minimized -PassThru
$lines = New-Object System.Collections.Generic.List[string]
try {
  $word = $null
  $deadline = (Get-Date).AddSeconds(25)
  while ((Get-Date) -lt $deadline -and $word -eq $null) {
    $proc.Refresh()
    $wwg = [WordSecDumpAcc]::Child([WordSecDumpAcc]::Child([WordSecDumpAcc]::Child($proc.MainWindowHandle, "_WwF"), "_WwB"), "_WwG")
    $acc = [WordSecDumpAcc]::TryObj($wwg)
    if ($acc -ne $null) { $word = $acc.Application }
    Start-Sleep -Milliseconds 300
  }
  if ($word -eq $null) { throw "NOWORD" }
  $word.DisplayAlerts = 0
  $word.Visible = $false
  $doc = $word.Documents.Item(1)
  $doc.Repaginate()
  $word.Selection.EndKey(6) | Out-Null
  $phys = [int]$word.Selection.Information(3)
  $lines.Add("PHYS $phys STATS $([int]$doc.ComputeStatistics(2)) SECS $([int]$doc.Sections.Count)")
  for ($p = $From; $p -le $To; $p++) {
    $word.Selection.GoTo(1, 1, $p) | Out-Null
    $sec = $word.Selection.Sections.Item(1)
    $word.Selection.SetRange([int]$sec.Range.Start, [int]$sec.Range.Start) | Out-Null
    $ss = [int]$word.Selection.Information(3)
    $end = [int]$sec.Range.End
    if ($end -gt [int]$sec.Range.Start) { $word.Selection.SetRange($end - 1, $end - 1) | Out-Null }
    $se = [int]$word.Selection.Information(3)
    $paras = @($sec.Range.Paragraphs)
    $nonempty = 0
    foreach ($para in $paras) {
      $t = ([string]$para.Range.Text).Replace([string][char]12,"").Replace([string][char]7,"").Replace([string][char]13,"").Trim()
      if ($t.Length -gt 0) { $nonempty++ }
    }
    $lines.Add(("P{0} sec={1} secPages={2}-{3} paras={4} nonempty={5}" -f $p, $sec.Index, $ss, $se, $paras.Count, $nonempty))
  }
  $doc.Close($false)
  $word.Quit()
}
finally {
  if ($proc -ne $null -and -not $proc.HasExited) { Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue }
}
[System.IO.File]::WriteAllLines("d:\HieuTT121\contact_request\target\video-check\sec-dump.txt", $lines, (New-Object System.Text.UTF8Encoding $true))
"DONE"
