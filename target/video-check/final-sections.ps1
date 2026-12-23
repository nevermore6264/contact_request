param([string]$DocPath)
$ErrorActionPreference = "Stop"
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WordFinalAcc {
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
$ascii = Join-Path $env:TEMP "final-sections.docx"
Copy-Item -LiteralPath $DocPath -Destination $ascii -Force
$proc = Start-Process -FilePath $exe -ArgumentList @("/a", $ascii) -WindowStyle Minimized -PassThru
$out = "d:\HieuTT121\contact_request\target\video-check\final-sections.txt"
$lines = New-Object System.Collections.Generic.List[string]
try {
  $word = $null
  $deadline = (Get-Date).AddSeconds(20)
  while ((Get-Date) -lt $deadline -and $word -eq $null) {
    $proc.Refresh()
    $wwg = [WordFinalAcc]::Child([WordFinalAcc]::Child([WordFinalAcc]::Child($proc.MainWindowHandle, "_WwF"), "_WwB"), "_WwG")
    $acc = [WordFinalAcc]::TryObj($wwg)
    if ($acc -ne $null) { $word = $acc.Application }
    Start-Sleep -Milliseconds 300
  }
  if ($word -eq $null) { $lines.Add("NOWORD"); [IO.File]::WriteAllLines($out, $lines); exit 1 }
  $word.DisplayAlerts = 0
  $word.Visible = $false
  $doc = $word.Documents.Item(1)
  $lines.Add(("PAGES`t{0}`tSECTIONS`t{1}" -f [int]$doc.ComputeStatistics(2), [int]$doc.Sections.Count))
  $n = [int]$doc.Sections.Count
  for ($i = 1; $i -le $n; $i++) {
    $sec = $doc.Sections.Item($i)
    $start = [int]$sec.Range.Start
    $end = [int]$sec.Range.End
    $word.Selection.SetRange($start, $start)
    $startPage = [int]$word.Selection.Information(3)
    if ($end -gt $start) { $word.Selection.SetRange($end - 1, $end - 1) } else { $word.Selection.SetRange($start, $start) }
    $endPage = [int]$word.Selection.Information(3)
    $pages = $endPage - $startPage + 1
    $goto = $doc.GoTo(1, 1, $endPage)
    $from = [Math]::Max([int]$goto.Start, $start)
    $text = ($doc.Range($from, $end).Text -replace "[\r\n\t\a\f]+", " ").Trim()
    if ($text.Length -gt 90) { $text = $text.Substring($text.Length - 90) }
    $lines.Add(("{0}`t{1}`t{2}`t{3}" -f $i, $pages, $text.Length, $text))
  }
  $word.Quit()
}
finally {
  if (-not $proc.HasExited) { Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue }
}
[System.IO.File]::WriteAllLines($out, $lines, (New-Object System.Text.UTF8Encoding $false))
"DONE"
