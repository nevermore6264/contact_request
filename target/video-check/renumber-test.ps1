param([string]$DocPath)
$ErrorActionPreference = "Stop"
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WordNumAcc2 {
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
function Clean([object]$p) {
  $t = [string]$p.Range.Text
  $t = $t.Replace([string][char]12, "").Replace([string][char]7, "").Replace([string][char]13, "").Replace([string][char]11, "").Replace([string][char]9, "").Replace([string][char]160, " ")
  return $t.Trim()
}
function PageBody([object]$doc, [int]$p, [int]$total) {
  $a = $doc.GoTo(1, 1, $p)
  $from = [int]$a.Start
  if ($p -lt $total) { $b = $doc.GoTo(1, 1, ($p + 1)); $to = [int]$b.Start } else { $to = [int]$doc.Content.End }
  if ($to -lt $from) { $to = $from }
  $raw = [string]$doc.Range($from, $to).Text
  $raw = $raw.Replace([string][char]12, " ").Replace([string][char]7, " ").Replace([string][char]13, " ").Replace([string][char]11, " ").Replace([string][char]9, " ").Replace([string][char]160, " ")
  return $raw.Trim()
}
function CopyStart([string]$text) {
  if ([string]::IsNullOrWhiteSpace($text)) { return $false }
  $head = $text
  if ($head.Length -gt 800) { $head = $head.Substring(0, 800) }
  if ($head.Contains("BIÊN BẢN GIAO NHẬN")) { return $true }
  if ($head.Contains("BIÊN BẢN NGHIỆM THU")) { return $true }
  if ($head.Contains("BIÊN BẢN THANH LÝ")) { return $true }
  if ($head.Contains("ĐỐI CHIẾU CÔNG NỢ")) { return $true }
  if ($head.Contains("BẢNG XÁC ĐỊNH GIÁ TRỊ")) { return $true }
  if ($head.Contains("BẢNG BÁO GIÁ")) { return $true }
  if ($head.Contains("BẢNG CHÀO GIÁ")) { return $true }
  if ($head.Contains("BẢN CHÀO GIÁ")) { return $true }
  if ($head.Contains("Mẫu số 08a") -or $head.Contains("Mẫu số 08A")) { return $true }
  if ($head.Contains("HỢP ĐỒNG") -and $head.Contains("CỘNG HÒA")) { return $true }
  return $false
}
function FootText([object]$word) {
  $word.ActiveWindow.View.SeekView = 10
  $hf = $word.Selection.HeaderFooter
  $t = ""
  $fields = 0
  if ($hf -ne $null) {
    $fields = [int]$hf.Range.Fields.Count
    $t = ($hf.Range.Text -replace "[\r\n\a\t]+", " ").Trim()
  }
  $word.ActiveWindow.View.SeekView = 0
  return @($t, $fields)
}
function WriteFoot([object]$sec, [string]$num) {
  $footer = $sec.Footers.Item(1)
  $footer.LinkToPrevious = $false
  $footer.Range.Text = $num + [char]13
  $line = $footer.Range.Paragraphs.Item(1)
  $line.Alignment = 2
  $line.Range.Font.Name = "Times New Roman"
  $line.Range.Font.Size = 12
  $line.SpaceBefore = 0
  $line.SpaceAfter = 0
}
function ClearFoot([object]$sec) {
  foreach ($k in 1, 2, 3) {
    try { $f = $sec.Footers.Item($k); $f.LinkToPrevious = $false; $f.Range.Text = "" } catch {}
  }
}
$exe = "C:\Program Files (x86)\Microsoft Office\root\Office16\WINWORD.EXE"
$ascii = Join-Path $env:TEMP "renumber-test.docx"
Copy-Item -LiteralPath $DocPath -Destination $ascii -Force
$proc = Start-Process -FilePath $exe -ArgumentList "/a" -WindowStyle Minimized -PassThru
try {
  $word = $null
  $deadline = (Get-Date).AddSeconds(20)
  while ((Get-Date) -lt $deadline -and $word -eq $null) {
    $proc.Refresh()
    $wwg = [WordNumAcc2]::Child([WordNumAcc2]::Child([WordNumAcc2]::Child($proc.MainWindowHandle, "_WwF"), "_WwB"), "_WwG")
    $acc = [WordNumAcc2]::TryObj($wwg)
    if ($acc -ne $null) { $word = $acc.Application }
    Start-Sleep -Milliseconds 300
  }
  $word.DisplayAlerts = 0
  $word.Visible = $false
  $word.ScreenUpdating = $false
  $doc = $word.Documents.Open($ascii, $false, $false, $false)
  $doc.Repaginate()
  $total = [int]$doc.ComputeStatistics(2)
  for ($p = $total; $p -ge 2; $p--) {
    $body = [string](PageBody $doc $p $total)
    if ($body.Length -eq 0) { continue }
    $word.Selection.GoTo(1, 1, $p) | Out-Null
    $phys = [int]$word.Selection.Information(3)
    $sec = $word.Selection.Sections.Item(1)
    $origin = [int]$sec.Range.Start
    $word.Selection.SetRange($origin, $origin) | Out-Null
    $secPage = [int]$word.Selection.Information(3)
    if ($phys -le $secPage) { continue }
    $word.Selection.GoTo(1, 1, $p) | Out-Null
    $info = FootText $word
    if ($info[0] -eq "" -and [int]$info[1] -eq 0) { continue }
    $word.Selection.GoTo(1, 1, $p) | Out-Null
    $word.Selection.InsertBreak(2)
    $word.Selection.GoTo(1, 1, $p) | Out-Null
    [void]$word.Selection.MoveLeft(1, 1)
    $held = Clean $word.Selection.Paragraphs.Item(1)
    if ($held.Length -eq 0) {
      $word.Selection.ParagraphFormat.SpaceBefore = 0
      $word.Selection.ParagraphFormat.SpaceAfter = 0
      $word.Selection.Font.Size = 1
    }
  }
  $doc.Repaginate()
  $total = [int]$doc.ComputeStatistics(2)
  $blank = New-Object bool[] ($total + 1)
  $mark = New-Object bool[] ($total + 1)
  $mark[1] = $true
  $numbered = New-Object bool[] ($total + 1)
  for ($p = 1; $p -le $total; $p++) {
    $body = [string](PageBody $doc $p $total)
    $blank[$p] = ($body.Length -eq 0)
    if (CopyStart $body) { $mark[$p] = $true }
    $word.Selection.GoTo(1, 1, $p) | Out-Null
    $info = FootText $word
    $numbered[$p] = ($info[0] -ne "" -or [int]$info[1] -gt 0)
  }
  $groupOn = @{}
  $gs = 1
  for ($p = 1; $p -le $total; $p++) {
    if ($mark[$p]) { $gs = $p }
    if ($numbered[$p]) { $groupOn[$gs] = $true }
  }
  $wantNum = New-Object bool[] ($total + 1)
  $gs = 1
  for ($p = 1; $p -le $total; $p++) {
    if ($mark[$p]) { $gs = $p }
    $wantNum[$p] = [bool]$groupOn.ContainsKey($gs)
  }
  $idx = New-Object int[] ($total + 1)
  $n = 0
  $on = $false
  for ($p = 1; $p -le $total; $p++) {
    if ($mark[$p]) { $n = 0; $on = $wantNum[$p] }
    if ($blank[$p]) { $idx[$p] = 0; continue }
    if (-not $wantNum[$p]) { $idx[$p] = 0; continue }
    $n++
    $idx[$p] = $n
  }
  for ($p = $total; $p -ge 1; $p--) {
    $word.Selection.GoTo(1, 1, $p) | Out-Null
    $phys = [int]$word.Selection.Information(3)
    $sec = $word.Selection.Sections.Item(1)
    $origin = [int]$sec.Range.Start
    $word.Selection.SetRange($origin, $origin) | Out-Null
    $secPage = [int]$word.Selection.Information(3)
    $endPos = [int]$sec.Range.End
    if ($endPos -gt $origin) { $word.Selection.SetRange($endPos - 1, $endPos - 1) | Out-Null } else { $word.Selection.SetRange($origin, $origin) | Out-Null }
    $secEnd = [int]$word.Selection.Information(3)
    if ($secPage -ne $phys) { continue }
    if ($blank[$p] -and $secEnd -eq $phys) { ClearFoot $sec; continue }
    if ($idx[$p] -gt 0 -and $secEnd -ge $phys) { WriteFoot $sec ([string]$idx[$p]) }
  }
  $doc.Save()
  $doc.Close($false)
  $word.Quit()
  Copy-Item -LiteralPath $ascii -Destination "d:\HieuTT121\contact_request\target\video-check\numbered.docx" -Force
  "DONE $total"
}
finally {
  if (-not $proc.HasExited) { Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue }
}
