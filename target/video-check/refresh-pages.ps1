param([string]$DocPath, [string]$OutPath)
$ErrorActionPreference = "Stop"
Add-Type @"
using System;
using System.Text;
using System.Runtime.InteropServices;
using System.Collections.Generic;
public class WordFitAcc2 {
  public delegate bool EnumProc(IntPtr hWnd, IntPtr lParam);
  [DllImport("user32.dll")] public static extern bool EnumWindows(EnumProc lpEnumFunc, IntPtr lParam);
  [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr hWnd, out uint pid);
  [DllImport("user32.dll", CharSet=CharSet.Unicode)] public static extern int GetClassName(IntPtr hWnd, StringBuilder sb, int max);
  [DllImport("user32.dll", CharSet=CharSet.Unicode)] public static extern int GetWindowText(IntPtr hWnd, StringBuilder sb, int max);
  [DllImport("user32.dll")] public static extern bool IsWindowVisible(IntPtr hWnd);
  [DllImport("oleacc.dll")] public static extern int AccessibleObjectFromWindow(IntPtr hwnd, uint dwId, ref Guid riid, [MarshalAs(UnmanagedType.IUnknown)] ref object ppvObject);
  [DllImport("user32.dll", CharSet=CharSet.Unicode)] public static extern IntPtr FindWindowEx(IntPtr parent, IntPtr child, string cls, string window);
  public static IntPtr Child(IntPtr parent, string cls) { return FindWindowEx(parent, IntPtr.Zero, cls, null); }
  public static object Obj(IntPtr hwnd) {
    Guid iid = new Guid("00020400-0000-0000-C000-000000000046");
    object obj = null;
    int hr = AccessibleObjectFromWindow(hwnd, 0xFFFFFFF0, ref iid, ref obj);
    if (hr != 0) throw new COMException("hr=" + hr.ToString("X"), hr);
    return obj;
  }
  public static string Dialogs(uint pid) {
    var list = new List<string>();
    EnumWindows((h, l) => {
      uint p; GetWindowThreadProcessId(h, out p);
      if (p != pid || !IsWindowVisible(h)) return true;
      var cls = new StringBuilder(256); GetClassName(h, cls, 256);
      if (cls.ToString() != "#32770") return true;
      var title = new StringBuilder(512); GetWindowText(h, title, 512);
      list.Add(title.ToString());
      return true;
    }, IntPtr.Zero);
    return string.Join("|", list.ToArray());
  }
}
"@
function Attach($proc) {
  $deadline = (Get-Date).AddSeconds(20)
  while ((Get-Date) -lt $deadline) {
    $proc.Refresh()
    if ($proc.MainWindowHandle -ne [IntPtr]::Zero) { break }
    Start-Sleep -Milliseconds 300
  }
  $wwg = [WordFitAcc2]::Child([WordFitAcc2]::Child([WordFitAcc2]::Child($proc.MainWindowHandle, "_WwF"), "_WwB"), "_WwG")
  $word = ([WordFitAcc2]::Obj($wwg)).Application
  $word.DisplayAlerts = 0
  $word.Visible = $false
  return $word
}
$exe = "C:\Program Files (x86)\Microsoft Office\root\Office16\WINWORD.EXE"
$ascii = Join-Path $env:TEMP "page-refresh.docx"
Copy-Item -LiteralPath $DocPath -Destination $ascii -Force
$proc = Start-Process -FilePath $exe -ArgumentList "/a" -WindowStyle Minimized -PassThru
$word = $null
try {
  $word = Attach $proc
  $doc = $word.Documents.Open($ascii, $false, $false, $false)
  foreach ($sec in @($doc.Sections)) {
    foreach ($i in 1, 2, 3) {
      $footer = $sec.Footers.Item($i)
      if ($footer -eq $null) { continue }
      if ($footer.Range.Fields.Count -gt 0) { [void]$footer.Range.Fields.Update() }
    }
  }
  $doc.Save()
  $doc.Close($false)
  $word.Quit()
  $word = $null
  Start-Sleep -Milliseconds 600
  if (-not $proc.HasExited) { Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue }
  Start-Sleep -Milliseconds 400
  Copy-Item -LiteralPath $ascii -Destination $OutPath -Force
  $proc = Start-Process -FilePath $exe -ArgumentList @("/a", $ascii) -WindowStyle Minimized -PassThru
  $seen = ""
  $deadline = (Get-Date).AddSeconds(8)
  while ((Get-Date) -lt $deadline) {
    $hit = [WordFitAcc2]::Dialogs([uint32]$proc.Id)
    if ($hit) { $seen = $hit; break }
    Start-Sleep -Milliseconds 300
  }
  $word = Attach $proc
  $doc = $null
  foreach ($d in @($word.Documents)) { $doc = $d }
  if ($doc -eq $null) { $doc = $word.Documents.Open($ascii, $false, $true, $false) }
  $lines = New-Object System.Collections.Generic.List[string]
  $lines.Add("DIALOG`t" + $(if ($seen) { $seen } else { "NONE" }))
  foreach ($p in 2, 3, 4, 5, 6) {
    $doc.GoTo(1, 1, $p) | Out-Null
    $adj = [int]$word.Selection.Information(1)
    $word.ActiveWindow.View.SeekView = 10
    $foot = ($word.Selection.Range.Text -replace "[\r\n\a\t]+", " ").Trim()
    $word.ActiveWindow.View.SeekView = 0
    $lines.Add(("P{0}`tadj={1}`tfooter=[{2}]" -f $p, $adj, $foot))
  }
  [System.IO.File]::WriteAllLines("d:\HieuTT121\contact_request\target\video-check\page-refresh.txt", $lines, (New-Object System.Text.UTF8Encoding $false))
  $doc.Close($false)
  Write-Output "OK"
}
finally {
  if ($word -ne $null) { try { $word.Quit() } catch {} }
  Start-Sleep -Milliseconds 400
  if ($proc -ne $null -and -not $proc.HasExited) { Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue }
}
