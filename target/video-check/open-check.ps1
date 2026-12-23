param([string]$DocPath)
$ErrorActionPreference = "Stop"
Add-Type @"
using System;
using System.Text;
using System.Runtime.InteropServices;
using System.Collections.Generic;
public class WordAcc2 {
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
  public static List<string> Dialogs(uint pid) {
    var list = new List<string>();
    EnumWindows((h, l) => {
      uint p; GetWindowThreadProcessId(h, out p);
      if (p != pid || !IsWindowVisible(h)) return true;
      var cls = new StringBuilder(256); GetClassName(h, cls, 256);
      var title = new StringBuilder(512); GetWindowText(h, title, 512);
      string c = cls.ToString();
      if (c == "#32770" || title.ToString().IndexOf("Microsoft Word", StringComparison.OrdinalIgnoreCase) >= 0)
        list.Add(c + "|" + title.ToString());
      return true;
    }, IntPtr.Zero);
    return list;
  }
}
"@
$exe = "C:\Program Files (x86)\Microsoft Office\root\Office16\WINWORD.EXE"
if (-not (Test-Path -LiteralPath $exe)) { $exe = "C:\Program Files\Microsoft Office\root\Office16\WINWORD.EXE" }
$proc = Start-Process -FilePath $exe -ArgumentList @("/a", $DocPath) -WindowStyle Minimized -PassThru
$word = $null
$dialogSeen = $false
try {
  $deadline = (Get-Date).AddSeconds(12)
  while ((Get-Date) -lt $deadline) {
    $hits = [WordAcc2]::Dialogs([uint32]$proc.Id)
    foreach ($h in $hits) {
      if ($h -like "#32770|*") { $dialogSeen = $true; Write-Output ("DIALOG`t" + $h) }
    }
    if ($dialogSeen) { break }
    Start-Sleep -Milliseconds 400
  }
  if (-not $dialogSeen) { Write-Output "DIALOG`tNONE" }
  $proc.Refresh()
  $deadline2 = (Get-Date).AddSeconds(15)
  while ($proc.MainWindowHandle -eq [IntPtr]::Zero -and (Get-Date) -lt $deadline2) {
    Start-Sleep -Milliseconds 300
    $proc.Refresh()
  }
  $wwg = [WordAcc2]::Child([WordAcc2]::Child([WordAcc2]::Child($proc.MainWindowHandle, "_WwF"), "_WwB"), "_WwG")
  $word = ([WordAcc2]::Obj($wwg)).Application
  $word.DisplayAlerts = 0
  $word.Visible = $false
  $doc = $null
  foreach ($d in @($word.Documents)) {
    if ($d.FullName -eq $DocPath) { $doc = $d }
  }
  if ($doc -eq $null) { $doc = $word.Documents.Open($DocPath, $false, $true, $false) }
  $pages = $doc.ComputeStatistics(2)
  Write-Output ("PAGES`t" + $pages)
  $out = New-Object System.Collections.Generic.List[string]
  for ($i = 1; $i -le $pages; $i++) {
    $start = $doc.GoTo(1, 1, $i)
    if ($i -lt $pages) {
      $next = $doc.GoTo(1, 1, ($i + 1))
      $rng = $doc.Range($start.Start, $next.Start)
    } else {
      $rng = $doc.Range($start.Start, $doc.Content.End)
    }
    $text = ($rng.Text -replace "[\r\n\t\a\f]+", " ").Trim()
    if ($text.Length -gt 180) { $text = $text.Substring(0, 180) }
    $word.Selection.SetRange($start.Start, $start.Start)
    $adj = $word.Selection.Information(1)
    $sec = $word.Selection.Information(2)
    $foot = ""
    try { $foot = ($word.Selection.Sections.Item(1).Footers.Item(1).Range.Text -replace "[\r\n\t\a]+", " ").Trim() } catch {}
    $out.Add(("{0}`t{1}`t{2}`t[{3}]`t{4}" -f $i, $adj, $sec, $foot, $text))
  }
  [System.IO.File]::WriteAllLines("d:\HieuTT121\contact_request\target\video-check\pages.txt", $out, (New-Object System.Text.UTF8Encoding $false))
  Write-Output "WROTE pages.txt"
  $doc.Close($false)
}
finally {
  if ($word -ne $null) { try { $word.Quit() } catch {} }
  Start-Sleep -Milliseconds 500
  if (-not $proc.HasExited) { Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue }
}
