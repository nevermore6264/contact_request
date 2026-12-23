param([string]$DocPath)
$ErrorActionPreference = "Stop"
Add-Type @"
using System;
using System.Text;
using System.Runtime.InteropServices;
public class WordOpenAcc {
  [DllImport("oleacc.dll")]
  public static extern int AccessibleObjectFromWindow(IntPtr hwnd, uint dwId, ref Guid riid, [MarshalAs(UnmanagedType.IUnknown)] ref object ppvObject);
  [DllImport("user32.dll", CharSet=CharSet.Unicode)]
  public static extern IntPtr FindWindowEx(IntPtr parent, IntPtr child, string cls, string window);
  [DllImport("user32.dll", CharSet=CharSet.Unicode)] public static extern int GetWindowText(IntPtr hWnd, StringBuilder sb, int max);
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
$ascii = Join-Path $env:TEMP "read-open.docx"
Copy-Item -LiteralPath $DocPath -Destination $ascii -Force
$proc = Start-Process -FilePath $exe -ArgumentList @("/a", $ascii) -WindowStyle Minimized -PassThru
$word = $null
$lines = New-Object System.Collections.Generic.List[string]
try {
  $deadline = (Get-Date).AddSeconds(20)
  while ((Get-Date) -lt $deadline) {
    $proc.Refresh()
    $title = ""
    if ($proc.MainWindowHandle -ne [IntPtr]::Zero) {
      $sb = New-Object System.Text.StringBuilder 300
      [void][WordOpenAcc]::GetWindowText($proc.MainWindowHandle, $sb, 300)
      $title = $sb.ToString()
    }
    $wwg = [WordOpenAcc]::Child([WordOpenAcc]::Child([WordOpenAcc]::Child($proc.MainWindowHandle, "_WwF"), "_WwB"), "_WwG")
    $obj = [WordOpenAcc]::TryObj($wwg)
    if ($obj -ne $null) { $word = $obj.Application; $lines.Add("TITLE`t$title"); break }
    Start-Sleep -Milliseconds 400
  }
  if ($word -eq $null) { $lines.Add("NOWORD"); throw "no word" }
  $word.DisplayAlerts = 0
  $word.Visible = $false
  $doc = $null
  foreach ($d in @($word.Documents)) { $doc = $d }
  $lines.Add("DOC`t$($doc.Name)`tPAGES`t$($doc.ComputeStatistics(2))")
  foreach ($p in 3, 4, 5, 6, 35, 36, 41, 42) {
    $word.Selection.GoTo(1, 1, $p) | Out-Null
    $adj = [int]$word.Selection.Information(1)
    $word.ActiveWindow.View.Type = 3
    $word.ActiveWindow.View.SeekView = 10
    $hf = $word.Selection.HeaderFooter
    $shown = ""
    $paras = 0
    if ($hf -ne $null) {
      $shown = ($hf.Range.Text -replace "[\r\n\a\t]+"," ").Trim()
      $paras = [int]$hf.Range.Paragraphs.Count
    }
    $word.ActiveWindow.View.SeekView = 0
    $lines.Add(("P{0}`tadj={1}`tparas={2}`tshown=[{3}]" -f $p, $adj, $paras, $shown))
  }
  $doc.Close($false)
}
catch {
  $lines.Add("ERR`t$($_.Exception.Message)")
}
finally {
  [System.IO.File]::WriteAllLines("d:\HieuTT121\contact_request\target\video-check\read-open.txt", $lines, (New-Object System.Text.UTF8Encoding $false))
  if ($word -ne $null) { try { $word.Quit() } catch {} }
  Start-Sleep -Milliseconds 300
  if ($proc -ne $null -and -not $proc.HasExited) { Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue }
  Write-Output "DONE"
}
