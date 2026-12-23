param([string]$DocPath)
$ErrorActionPreference = "Stop"
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WordSplitAcc {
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
function Snap($doc, $word, $label) {
  $n = [int]$doc.ComputeStatistics(2)
  $bits = New-Object System.Collections.Generic.List[string]
  $bits.Add("$label pages=$n")
  foreach ($p in 3, 4, 5, 6) {
    if ($p -gt $n) { break }
    $start = $doc.GoTo(1, 1, $p)
    $next = if ($p -lt $n) { $doc.GoTo(1, 1, ($p + 1)) } else { $null }
    $end = if ($next -ne $null) { [int]$next.Start } else { [int]$doc.Content.End }
    $text = ($doc.Range([int]$start.Start, $end).Text -replace "[\r\n\a\t]+", " ").Trim()
    if ($text.Length -gt 50) { $text = $text.Substring(0, 50) }
    $bits.Add(("  p{0} {1}" -f $p, $text))
  }
  return $bits
}
$exe = "C:\Program Files (x86)\Microsoft Office\root\Office16\WINWORD.EXE"
$ascii = Join-Path $env:TEMP "split-pages.docx"
Copy-Item -LiteralPath $DocPath -Destination $ascii -Force
$proc = Start-Process -FilePath $exe -ArgumentList "/a" -WindowStyle Minimized -PassThru
$word = $null
try {
  $deadline = (Get-Date).AddSeconds(20)
  while ((Get-Date) -lt $deadline) {
    $proc.Refresh()
    if ($proc.MainWindowHandle -ne [IntPtr]::Zero) { break }
    Start-Sleep -Milliseconds 300
  }
  $wwg = [WordSplitAcc]::Child([WordSplitAcc]::Child([WordSplitAcc]::Child($proc.MainWindowHandle, "_WwF"), "_WwB"), "_WwG")
  $word = ([WordSplitAcc]::Obj($wwg)).Application
  $word.DisplayAlerts = 0
  $word.Visible = $false
  $doc = $word.Documents.Open($ascii, $false, $false, $false)
  $lines = New-Object System.Collections.Generic.List[string]
  foreach ($b in (Snap $doc $word "BEFORE")) { $lines.Add($b) }
  $total = [int]$doc.ComputeStatistics(2)
  for ($p = $total; $p -ge 2; $p--) {
    $word.Selection.GoTo(1, 1, $p) | Out-Null
    $adj = [int]$word.Selection.Information(1)
    if ($adj -le 1) { continue }
    $word.ActiveWindow.View.SeekView = 10
    $hf = $word.Selection.HeaderFooter
    $hasField = $false
    if ($hf -ne $null -and $hf.Range.Fields.Count -gt 0) { $hasField = $true }
    $word.ActiveWindow.View.SeekView = 0
    if (-not $hasField) { continue }
    $word.Selection.GoTo(1, 1, $p) | Out-Null
    [void]$word.Selection.MoveUp(5, 1)
    $word.Selection.InsertBreak(2)
    [void]$word.Selection.MoveLeft(1, 1)
    $word.Selection.ParagraphFormat.SpaceBefore = 0
    $word.Selection.ParagraphFormat.SpaceAfter = 0
    $word.Selection.Font.Size = 1
    $word.Selection.GoTo(1, 1, $p) | Out-Null
    $sec = $word.Selection.Sections.Item(1)
    $footer = $sec.Footers.Item(1)
    $footer.LinkToPrevious = $false
    $footer.Range.Text = [string]$adj
    $footer.Range.ParagraphFormat.Alignment = 2
    $footer.Range.Font.Name = "Times New Roman"
    $footer.Range.Font.Size = 12
  }
  foreach ($b in (Snap $doc $word "AFTER")) { $lines.Add($b) }
  foreach ($p in 3, 4, 5) {
    $word.Selection.GoTo(1, 1, $p) | Out-Null
    $adj = [int]$word.Selection.Information(1)
    $word.ActiveWindow.View.SeekView = 10
    $hf = $word.Selection.HeaderFooter
    $shown = if ($hf -ne $null) { ($hf.Range.Text -replace "[\r\n\a\t]+"," ").Trim() } else { "" }
    $word.ActiveWindow.View.SeekView = 0
    $lines.Add(("FOOT p{0} adj={1} shown=[{2}]" -f $p, $adj, $shown))
  }
  $doc.Save()
  $doc.Close($false)
  [System.IO.File]::WriteAllLines("d:\HieuTT121\contact_request\target\video-check\split-pages.txt", $lines, (New-Object System.Text.UTF8Encoding $false))
  Copy-Item -LiteralPath $ascii -Destination "d:\HieuTT121\contact_request\target\video-check\split.docx" -Force
  Write-Output "OK"
}
finally {
  if ($word -ne $null) { try { $word.Quit() } catch {} }
  Start-Sleep -Milliseconds 400
  if ($proc -ne $null -and -not $proc.HasExited) { Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue }
}
