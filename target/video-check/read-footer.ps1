param([string]$DocPath)
$ErrorActionPreference = "Stop"
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WordReadAcc {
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
$ascii = Join-Path $env:TEMP "read-footer.docx"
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
  $wwg = [WordReadAcc]::Child([WordReadAcc]::Child([WordReadAcc]::Child($proc.MainWindowHandle, "_WwF"), "_WwB"), "_WwG")
  $word = ([WordReadAcc]::Obj($wwg)).Application
  $word.DisplayAlerts = 0
  $doc = $word.Documents.Open($ascii, $false, $true, $false)
  $word.Visible = $true
  $word.Activate()
  $doc.Activate()
  $word.ActiveWindow.View.Type = 3
  $word.ActiveWindow.View.ShowFieldCodes = $false
  $pages = $doc.ComputeStatistics(2)
  $lines = New-Object System.Collections.Generic.List[string]
  $lines.Add("DOC`t$($doc.Name)`tPAGES`t$pages")
  foreach ($p in 1, 2, 3, 4, 5, 6) {
    $word.Selection.GoTo(1, 1, $p) | Out-Null
    $phys = [int]$word.Selection.Information(3)
    $adj = [int]$word.Selection.Information(1)
    $sec = [int]$word.Selection.Information(2)
    $word.ActiveWindow.View.SeekView = 10
    $inHf = [int]$word.Selection.Information(28)
    $hf = $word.Selection.HeaderFooter
    $shown = ""
    $result = ""
    $codes = 0
    if ($hf -ne $null) {
      $shown = ($hf.Range.Text -replace "[\r\n\a\t]+", " ").Trim()
      $codes = [int]$hf.Range.Fields.Count
      if ($codes -gt 0) { $result = [string]$hf.Range.Fields.Item(1).Result.Text }
    }
    $word.ActiveWindow.View.SeekView = 0
    $lines.Add(("P{0}`tphys={1}`tadj={2}`tsec={3}`tinhf={4}`tfields={5}`tshown=[{6}]`tresult=[{7}]" -f $p, $phys, $adj, $sec, $inHf, $codes, $shown, ($result -replace "[\r\n\a]", "")))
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
