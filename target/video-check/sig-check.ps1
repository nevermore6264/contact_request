param([string]$DocPath)
$ErrorActionPreference = "Stop"
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WordSigAcc {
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
$ascii = Join-Path $env:TEMP "sig-check.docx"
Copy-Item -LiteralPath $DocPath -Destination $ascii -Force
$proc = Start-Process -FilePath $exe -ArgumentList @("/a", $ascii) -WindowStyle Minimized -PassThru
$out = "d:\HieuTT121\contact_request\target\video-check\sig-check.txt"
$lines = New-Object System.Collections.Generic.List[string]
try {
  $word = $null
  $deadline = (Get-Date).AddSeconds(20)
  while ((Get-Date) -lt $deadline -and $word -eq $null) {
    $proc.Refresh()
    $wwg = [WordSigAcc]::Child([WordSigAcc]::Child([WordSigAcc]::Child($proc.MainWindowHandle, "_WwF"), "_WwB"), "_WwG")
    $acc = [WordSigAcc]::TryObj($wwg)
    if ($acc -ne $null) { $word = $acc.Application }
    Start-Sleep -Milliseconds 300
  }
  $word.DisplayAlerts = 0
  $word.Visible = $false
  $doc = $word.Documents.Item(1)
  $doc.Repaginate()
  $total = [int]$doc.ComputeStatistics(2)
  $bad = 0
  for ($p = 1; $p -le $total; $p++) {
    $start = $doc.GoTo(1, 1, $p)
    if ($p -lt $total) { $end = $doc.GoTo(1, 1, $p + 1); $to = [int]$end.Start } else { $to = [int]$doc.Content.End }
    $from = [int]$start.Start
    if ($to -lt $from) { $to = $from }
    $text = [string]$doc.Range($from, $to).Text
    $title = $text.Contains("ĐẠI DIỆN BÊN") -or $text.Contains("XÁC NHẬN BÊN") -or $text.Contains("HÀNG HÓA, DỊCH VỤ")
    $name = $text.Contains("Bác sỹ:") -or $text.Contains("NGUYỄN ĐỨC MẠNH") -or $text.Contains("NGUYỄN THANH TÙNG")
    if ($title -or $name) {
      $flag = "OK"
      if ($title -xor $name) { $flag = "SPLIT"; $bad++ }
      $lines.Add(("P{0}`t{1}`ttitle={2}`tname={3}" -f $p, $flag, [int]$title, [int]$name))
    }
  }
  $lines.Insert(0, "TOTAL $total BAD $bad")
  $word.Quit()
}
finally {
  if (-not $proc.HasExited) { Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue }
}
[System.IO.File]::WriteAllLines($out, $lines, (New-Object System.Text.UTF8Encoding $false))
"DONE"
