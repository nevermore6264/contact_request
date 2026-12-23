param([string]$DocPath)
$ErrorActionPreference = "Stop"
Add-Type @"
using System;
using System.Text;
using System.Runtime.InteropServices;
using System.Collections.Generic;
public class WordRead2 {
  public delegate bool EnumProc(IntPtr hWnd, IntPtr lParam);
  [DllImport("user32.dll")] public static extern bool EnumWindows(EnumProc cb, IntPtr l);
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
      uint wp; GetWindowThreadProcessId(h, out wp);
      if (wp != pid || !IsWindowVisible(h)) return true;
      var cls = new StringBuilder(256); GetClassName(h, cls, 256);
      if (cls.ToString() != "#32770") return true;
      var title = new StringBuilder(400); GetWindowText(h, title, 400);
      list.Add(title.ToString());
      return true;
    }, IntPtr.Zero);
    return string.Join("|", list.ToArray());
  }
}
"@
$exe = "C:\Program Files (x86)\Microsoft Office\root\Office16\WINWORD.EXE"
$ascii = Join-Path $env:TEMP "read-footer.docx"
Copy-Item -LiteralPath $DocPath -Destination $ascii -Force
$proc = Start-Process -FilePath $exe -ArgumentList @("/a", $ascii) -WindowStyle Minimized -PassThru
$word = $null
try {
  $seen = ""
  $deadline = (Get-Date).AddSeconds(8)
  while ((Get-Date) -lt $deadline) {
    $hit = [WordRead2]::Dialogs([uint32]$proc.Id)
    if ($hit) { $seen = $hit; break }
    $proc.Refresh()
    if ($proc.MainWindowHandle -ne [IntPtr]::Zero) { break }
    Start-Sleep -Milliseconds 300
  }
  $deadline = (Get-Date).AddSeconds(15)
  $wwg = [IntPtr]::Zero
  while ((Get-Date) -lt $deadline) {
    $proc.Refresh()
    $wwg = [WordRead2]::Child([WordRead2]::Child([WordRead2]::Child($proc.MainWindowHandle, "_WwF"), "_WwB"), "_WwG")
    if ($wwg -ne [IntPtr]::Zero) { break }
    Start-Sleep -Milliseconds 300
  }
  if (-not $seen) {
    $extra = (Get-Date).AddSeconds(3)
    while ((Get-Date) -lt $extra) {
      $hit = [WordRead2]::Dialogs([uint32]$proc.Id)
      if ($hit) { $seen = $hit; break }
      Start-Sleep -Milliseconds 200
    }
  }
  $word = ([WordRead2]::Obj($wwg)).Application
  $word.DisplayAlerts = 0
  $word.Visible = $true
  $doc = $null
  foreach ($d in @($word.Documents)) { if ($d.FullName -eq $ascii) { $doc = $d } }
  if ($doc -eq $null) { throw "no doc" }
  $doc.Activate()
  $word.ActiveWindow.View.Type = 3
  $word.ActiveWindow.View.ShowFieldCodes = $false
  $lines = New-Object System.Collections.Generic.List[string]
  $lines.Add("DIALOG`t" + $(if ($seen) { $seen } else { "NONE" }))
  $lines.Add("PAGES`t$($doc.ComputeStatistics(2))")
  foreach ($p in 3, 4, 5, 6) {
    $word.Selection.GoTo(1, 1, $p) | Out-Null
    $adj = [int]$word.Selection.Information(1)
    $word.ActiveWindow.View.SeekView = 10
    $hf = $word.Selection.HeaderFooter
    $shown = ""
    if ($hf -ne $null) { $shown = ($hf.Range.Text -replace "[\r\n\a\t]+", " ").Trim() }
    $word.ActiveWindow.View.SeekView = 0
    $lines.Add(("P{0}`tadj={1}`tshown=[{2}]" -f $p, $adj, $shown))
  }
  [System.IO.File]::WriteAllLines("d:\HieuTT121\contact_request\target\video-check\footer-shown.txt", $lines, (New-Object System.Text.UTF8Encoding $false))
  $doc.Close($false)
  Write-Output "OK"
}
finally {
  if ($word -ne $null) { try { $word.Quit() } catch {} }
  Start-Sleep -Milliseconds 400
  if ($proc -ne $null -and -not $proc.HasExited) { Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue }
}
