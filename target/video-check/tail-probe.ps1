param([string]$DocPath)
$ErrorActionPreference = "Stop"
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WordTailAcc {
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
$ascii = Join-Path $env:TEMP "tail-probe.docx"
Copy-Item -LiteralPath $DocPath -Destination $ascii -Force
$proc = Start-Process -FilePath $exe -ArgumentList @("/a", $ascii) -WindowStyle Minimized -PassThru
$out = "d:\HieuTT121\contact_request\target\video-check\tail-probe.txt"
$lines = New-Object System.Collections.Generic.List[string]
try {
  $word = $null
  $deadline = (Get-Date).AddSeconds(20)
  while ((Get-Date) -lt $deadline -and $word -eq $null) {
    $proc.Refresh()
    $wwg = [WordTailAcc]::Child([WordTailAcc]::Child([WordTailAcc]::Child($proc.MainWindowHandle, "_WwF"), "_WwB"), "_WwG")
    $acc = [WordTailAcc]::TryObj($wwg)
    if ($acc -ne $null) { $word = $acc.Application }
    Start-Sleep -Milliseconds 300
  }
  $word.DisplayAlerts = 0
  $word.Visible = $false
  $doc = $word.Documents.Item(1)
  $doc.Repaginate()
  $total = [int]$doc.ComputeStatistics(2)
  $lines.Add("PAGES $total SECTIONS $($doc.Sections.Count)")
  $startP = [Math]::Max(1, $total - 4)
  for ($p = $startP; $p -le $total; $p++) {
    $word.Selection.GoTo(1, 1, $p) | Out-Null
    $sec = $word.Selection.Sections.Item(1)
    $idx = [int]$sec.Index
    $paras = @($sec.Range.Paragraphs)
    $textParas = 0
    $breakParas = 0
    foreach ($para in $paras) {
      $raw = [string]$para.Range.Text
      $clean = $raw.Replace([string][char]12, "").Replace([string][char]7, "").Replace([string][char]13, "").Replace([string][char]11, "").Trim()
      if ($clean.Length -gt 0) { $textParas++ }
      if ($raw.Contains([string][char]12)) { $breakParas++ }
    }
    $before = ""
    $secStart = [int]$sec.Range.Start
    if ($secStart -gt 0) {
      $word.Selection.SetRange($secStart - 1, $secStart) | Out-Null
      $ch = [int][char]([string]$word.Selection.Text)[0]
      $before = [string]$ch
    }
    $lines.Add(("P{0} sec={1}/{2} paras={3} text={4} breaks={5} charBefore={6} secStart={7} secEnd={8}" -f $p, $idx, $doc.Sections.Count, $paras.Count, $textParas, $breakParas, $before, $sec.Range.Start, $sec.Range.End))
  }
  $word.Quit()
}
finally {
  if (-not $proc.HasExited) { Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue }
}
[System.IO.File]::WriteAllLines($out, $lines, (New-Object System.Text.UTF8Encoding $false))
"DONE"
