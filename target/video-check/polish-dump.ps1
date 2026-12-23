param([string]$DocPath)
$ErrorActionPreference = "Stop"
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WordOnceAcc {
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
function Clean([object]$para) {
  $t = [string]$para.Range.Text
  $t = $t.Replace([string][char]12, "").Replace([string][char]7, "").Replace([string][char]13, "").Replace([string][char]11, "").Replace([string][char]9, "").Replace([string][char]160, " ")
  return $t.Trim()
}
function HasBreak([object]$para) {
  return ([string]$para.Range.Text).Contains([string][char]12)
}
function PageCount([object]$word, [object]$sec) {
  $start = [int]$sec.Range.Start
  $end = [int]$sec.Range.End
  $word.Selection.SetRange($start, $start) | Out-Null
  $sp = [int]$word.Selection.Information(3)
  if ($end -gt $start) { $word.Selection.SetRange($end - 1, $end - 1) | Out-Null } else { $word.Selection.SetRange($start, $start) | Out-Null }
  $ep = [int]$word.Selection.Information(3)
  $n = $ep - $sp + 1
  if ($n -lt 1) { $n = 1 }
  return $n
}
function IsBlank([object]$sec) {
  if ([int]$sec.Range.Tables.Count -gt 0) { return $false }
  foreach ($p in @($sec.Range.Paragraphs)) {
    if ((Clean $p).Length -gt 0) { return $false }
  }
  return $true
}
function ClearHf([object]$sec) {
  foreach ($k in 1, 2, 3) {
    try {
      $h = $sec.Headers.Item($k)
      $h.LinkToPrevious = $false
      $h.Range.Text = ""
    } catch {}
    try {
      $f = $sec.Footers.Item($k)
      $f.LinkToPrevious = $false
      $f.Range.Text = ""
    } catch {}
  }
}
function PullSpacers([object]$doc, [object]$word) {
  for ($i = [int]$doc.Sections.Count; $i -ge 1; $i--) {
    $sec = $doc.Sections.Item($i)
    if ((PageCount $word $sec) -lt 2) { continue }
    if (IsBlank $sec) { continue }
    $paras = @($sec.Range.Paragraphs)
    $last = -1
    for ($j = $paras.Count - 1; $j -ge 0; $j--) {
      if ((Clean $paras[$j]).Length -gt 0) { $last = $j; break }
    }
    if ($last -lt 0) { continue }
    for ($j = $paras.Count - 1; $j -gt $last; $j--) {
      if (HasBreak $paras[$j]) { continue }
      if ((Clean $paras[$j]).Length -gt 0) { break }
      try { [void]$paras[$j].Range.Delete() } catch {}
    }
    if ((Clean $paras[$last]).Length -gt 60) { continue }
    for ($j = $last - 1; $j -ge 0; $j--) {
      if (HasBreak $paras[$j]) { break }
      if ((Clean $paras[$j]).Length -gt 0) { break }
      try { [void]$paras[$j].Range.Delete() } catch {}
    }
  }
}
function KeepRows([object]$doc) {
  foreach ($t in @($doc.Tables)) {
    $rows = @($t.Rows)
    if ($rows.Count -lt 1) { continue }
    $head = ""
    try { $head = [string]$rows[0].Range.Text } catch {}
    if (-not ($head.Contains("STT") -or $head.Contains("Đơn giá") -or $head.Contains("Nội dung") -or $head.Contains("Mô tả") -or $head.Contains("Thương"))) { continue }
    for ($r = 0; $r -lt $rows.Count; $r++) {
      try { $rows[$r].AllowBreakAcrossPages = $false } catch {}
    }
    try { $rows[0].HeadingFormat = $true } catch {}
  }
}
function KeepLastRow([object]$doc, [object]$para) {
  $pos = [int]$para.Range.Start
  $best = $null
  $bestEnd = -1
  foreach ($tb in @($doc.Tables)) {
    $end = [int]$tb.Range.End
    if ($end -le $pos -and $end -gt $bestEnd -and ($pos - $end) -lt 4000) {
      $best = $tb
      $bestEnd = $end
    }
  }
  if ($best -eq $null) { return }
  $rows = @($best.Rows)
  if ($rows.Count -lt 2) { return }
  $last = $rows[$rows.Count - 1]
  foreach ($cell in @($last.Cells)) {
    foreach ($p in @($cell.Range.Paragraphs)) {
      try {
        $p.KeepTogether = $true
        $p.KeepWithNext = $true
      } catch {}
    }
  }
}
function PullQuoteRow([object]$doc, [object]$word) {
  $doc.Repaginate()
  $total = [int]$doc.ComputeStatistics(2)
  for ($p = $total; $p -ge 2; $p--) {
    $body = [string](PageBody $doc $p $total)
    $sig = $body.Contains("NGUYỄN THANH TÙNG") -or $body.Contains("NGUYỄN ĐỨC MẠNH")
    if (-not $sig) { continue }
    if ($body.Contains("Xuất xứ") -or $body.Contains("STT")) { continue }
    $word.Selection.GoTo(1, 1, $p) | Out-Null
    $pos = [int]$word.Selection.Start
    $best = $null
    $bestEnd = -1
    foreach ($tb in @($doc.Tables)) {
      $end = [int]$tb.Range.End
      if ($end -le $pos -and $end -gt $bestEnd -and ($pos - $end) -lt 4000) {
        $best = $tb
        $bestEnd = $end
      }
    }
    if ($best -eq $null) { continue }
    $rows = @($best.Rows)
    if ($rows.Count -lt 2) { continue }
    $rs = [int]$rows[$rows.Count - 1].Range.Start
    $word.Selection.SetRange($rs, $rs) | Out-Null
    $word.Selection.InsertBreak(7)
    $doc.Repaginate()
    $total = [int]$doc.ComputeStatistics(2)
  }
}
function KeepSignature([object]$doc) {
  $paras = @($doc.Paragraphs)
  for ($i = 0; $i -lt $paras.Count; $i++) {
    $t = Clean $paras[$i]
    $name = $t.Contains("Bác sỹ:") -or $t.Contains("NGUYỄN ĐỨC MẠNH") -or $t.Contains("NGUYỄN THANH TÙNG")
    if (-not $name) { continue }
    $start = $i
    $j = $i - 1
    $blanks = 0
    while ($j -ge 0 -and $blanks -lt 14) {
      if (HasBreak $paras[$j]) { break }
      $u = Clean $paras[$j]
      if ($u.Length -eq 0) { $blanks++; $j--; continue }
      $start = $j
      break
    }
    if ($start -ge $i) { continue }
    $pulled = 0
    $gap = 0
    $j = $start - 1
    while ($j -ge 0 -and $pulled -lt 8 -and $gap -lt 3) {
      if (HasBreak $paras[$j]) { break }
      $u = Clean $paras[$j]
      if ($u.Length -eq 0) { $gap++; $j--; continue }
      if ($u.Length -gt 900) { break }
      if ($u.Contains("Bác sỹ:") -or $u.Contains("NGUYỄN ĐỨC MẠNH") -or $u.Contains("NGUYỄN THANH TÙNG")) { break }
      if ($u.Contains("CỘNG HÒA") -or $u.Contains("BIÊN BẢN") -or $u.Contains("BẢN CHÀO") -or $u.Contains("BẢNG BÁO") -or $u.Contains("BẢNG CHÀO") -or $u.Contains("Mẫu số")) { break }
      try { if ([int]$paras[$j].Range.Tables.Count -gt 0) { break } } catch { break }
      $start = $j
      $pulled++
      $gap = 0
      if ($u.StartsWith("ĐIỀU ")) { break }
      $j--
    }
    for ($k = $start; $k -le $i; $k++) {
      try {
        $paras[$k].KeepTogether = $true
        if ($k -lt $i) { $paras[$k].KeepWithNext = $true }
      } catch {}
    }
    if ($t.Contains("NGUYỄN THANH TÙNG") -or $t.Contains("NGUYỄN ĐỨC MẠNH")) {
      KeepLastRow $doc $paras[$i]
    }
  }
}
function ShrinkEmptyLastPages([object]$doc, [object]$word) {
  $n0 = [int]$doc.Sections.Count
  for ($i = $n0; $i -ge 1; $i--) {
    for ($try = 0; $try -lt 6; $try++) {
      if ($i -gt [int]$doc.Sections.Count) { break }
      $sec = $doc.Sections.Item($i)
      if (IsBlank $sec) { break }
      if ((PageCount $word $sec) -lt 2) { break }
      $end = [int]$sec.Range.End
      $word.Selection.SetRange($end - 1, $end - 1) | Out-Null
      $lastPage = [int]$word.Selection.Information(3)
      $word.Selection.GoTo(1, 1, $lastPage) | Out-Null
      $from = [int]$word.Selection.Start
      $to = $end - 1
      if ($to -le $from) { break }
      $raw = [string]$doc.Range($from, $to).Text
      $clean = $raw.Replace([string][char]12, "").Replace([string][char]7, "").Replace([string][char]13, "").Replace([string][char]11, "").Replace([string][char]9, "").Replace([string][char]160, " ").Trim()
      if ($clean.Length -gt 0) { break }
      $paras = @($sec.Range.Paragraphs)
      $deleted = $false
      for ($j = $paras.Count - 1; $j -ge 0; $j--) {
        if (HasBreak $paras[$j]) { continue }
        if ((Clean $paras[$j]).Length -gt 0) { break }
        try { [void]$paras[$j].Range.Delete(); $deleted = $true } catch {}
      }
      if (-not $deleted) { break }
      $doc.Repaginate()
    }
  }
}
function DropEvenBlanks([object]$doc, [object]$word) {
  $n = [int]$doc.Sections.Count
  $blank = New-Object bool[] ($n + 1)
  $pages = New-Object int[] ($n + 1)
  for ($i = 1; $i -le $n; $i++) {
    $sec = $doc.Sections.Item($i)
    $blank[$i] = [bool](IsBlank $sec)
    if (-not $blank[$i]) { $pages[$i] = [int](PageCount $word $sec) }
  }
  for ($i = $n; $i -ge 2; $i--) {
    if (-not $blank[$i] -or $blank[$i - 1]) { continue }
    if (($pages[$i - 1] % 2) -ne 0) { continue }
    try { [void]$doc.Sections.Item($i).Range.Delete() } catch {}
  }
}
function TrimBlankRuns([object]$doc, [object]$word) {
  for ($pass = 0; $pass -lt 40; $pass++) {
    $doc.Repaginate()
    $n = [int]$doc.Sections.Count
    if ($n -lt 2) { return }
    $blank = New-Object bool[] ($n + 1)
    $pages = New-Object int[] ($n + 1)
    for ($i = 1; $i -le $n; $i++) {
      $sec = $doc.Sections.Item($i)
      $blank[$i] = [bool](IsBlank $sec)
      if (-not $blank[$i]) { $pages[$i] = [int](PageCount $word $sec) }
    }
    $removed = $false
    for ($i = $n; $i -ge 2; $i--) {
      if (-not $blank[$i]) { continue }
      if ($blank[$i - 1]) {
        try { [void]$doc.Sections.Item($i).Range.Delete() } catch { return }
        $removed = $true
        break
      }
      $sum = 0
      $j = $i - 1
      while ($j -ge 1 -and -not $blank[$j]) { $sum += $pages[$j]; $j-- }
      if ($sum -gt 0 -and ($sum % 2) -eq 0) {
        try { [void]$doc.Sections.Item($i).Range.Delete() } catch { return }
        $removed = $true
        break
      }
    }
    if (-not $removed) { return }
  }
}
function PageBody([object]$doc, [int]$p, [int]$total) {
  $a = $doc.GoTo(1, 1, $p)
  $from = [int]$a.Start
  if ($p -lt $total) {
    $b = $doc.GoTo(1, 1, ($p + 1))
    $to = [int]$b.Start
  } else {
    $to = [int]$doc.Content.End
  }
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
function DropEmptyPage([object]$doc, [object]$word, [int]$page) {
  $word.Selection.GoTo(1, 1, $page) | Out-Null
  $sec = $word.Selection.Sections.Item(1)
  if (IsBlank $sec) {
    $isLast = ([int]$sec.Index -eq [int]$doc.Sections.Count)
    if ($isLast) {
      $secStart = [int]$sec.Range.Start
      if ($secStart -le 0) { return $false }
      $word.Selection.SetRange($secStart - 1, $secStart) | Out-Null
      $txt = [string]$word.Selection.Text
      if ($txt.Length -lt 1 -or [int][char]$txt[0] -ne 12) { return $false }
      try { [void]$word.Selection.Delete() } catch { return $false }
      return $true
    }
    $before = [int]$doc.Sections.Count
    try { [void]$sec.Range.Delete() } catch { return $false }
    return ([int]$doc.Sections.Count -lt $before)
  }
  $paras = @($sec.Range.Paragraphs)
  for ($j = $paras.Count - 1; $j -ge 0; $j--) {
    if (HasBreak $paras[$j]) { continue }
    if ((Clean $paras[$j]).Length -gt 0) { break }
    try { [void]$paras[$j].Range.Delete() } catch {}
  }
  $paras = @($sec.Range.Paragraphs)
  if ($paras.Count -gt 0) {
    $tail = $paras[$paras.Count - 1]
    if ((Clean $tail).Length -eq 0) {
      try {
        $tail.SpaceBefore = 0
        $tail.SpaceAfter = 0
        $tail.Range.Font.Size = 1
      } catch {}
    }
  }
  return $true
}
function SplitShared([object]$doc, [object]$word) {
  $doc.Repaginate()
  $total = [int]$doc.ComputeStatistics(2)
  for ($p = $total; $p -ge 2; $p--) {
    try {
      if (([string](PageBody $doc $p $total)).Length -eq 0) { continue }
      $word.Selection.GoTo(1, 1, $p) | Out-Null
      $phys = [int]$word.Selection.Information(3)
      $sec = $word.Selection.Sections.Item(1)
      $origin = [int]$sec.Range.Start
      $word.Selection.SetRange($origin, $origin) | Out-Null
      $secPage = [int]$word.Selection.Information(3)
      if ($phys -le $secPage) { continue }
      $word.Selection.GoTo(1, 1, $p) | Out-Null
      $word.ActiveWindow.View.SeekView = 10
      $hf = $word.Selection.HeaderFooter
      $has = $false
      if ($hf -ne $null) {
        $shown = ([string]$hf.Range.Text).Replace([string][char]13, "").Replace([string][char]7, "").Trim()
        if ($shown.Length -gt 0 -or [int]$hf.Range.Fields.Count -gt 0) { $has = $true }
      }
      $word.ActiveWindow.View.SeekView = 0
      if (-not $has) { continue }
      $word.Selection.GoTo(1, 1, $p) | Out-Null
      try { if ([int]$word.Selection.Information(12) -ne 0) { continue } } catch {}
      $word.Selection.InsertBreak(2)
      $word.Selection.GoTo(1, 1, $p) | Out-Null
      [void]$word.Selection.MoveLeft(1, 1)
      $held = Clean $word.Selection.Paragraphs.Item(1)
      if ($held.Length -eq 0) {
        $word.Selection.ParagraphFormat.SpaceBefore = 0
        $word.Selection.ParagraphFormat.SpaceAfter = 0
        $word.Selection.Font.Size = 1
      }
    } catch {}
  }
}
function DropInterior([object]$doc, [object]$word) {
  for ($pass = 0; $pass -lt 6; $pass++) {
    $doc.Repaginate()
    $total = [int]$doc.ComputeStatistics(2)
    if ($total -lt 2) { return }
    $blank = New-Object bool[] ($total + 1)
    $mark = New-Object bool[] ($total + 1)
    $mark[1] = $true
    for ($p = 1; $p -le $total; $p++) {
      $body = [string](PageBody $doc $p $total)
      $blank[$p] = ($body.Length -eq 0)
      if (CopyStart $body) { $mark[$p] = $true }
    }
    $removed = $false
    for ($p = $total; $p -ge 2; $p--) {
      if (-not $blank[$p]) { continue }
      $later = $false
      for ($i = $p + 1; $i -le $total; $i++) {
        if ($mark[$i]) { break }
        if (-not $blank[$i]) { $later = $true; break }
      }
      if (-not $later) { continue }
      $beforePages = $total
      [void](DropEmptyPage $doc $word $p)
      $doc.Repaginate()
      $afterPages = [int]$doc.ComputeStatistics(2)
      if ($afterPages -lt $beforePages) { $removed = $true; break }
    }
    if (-not $removed) { return }
  }
}
function WriteCopyNumbers([object]$doc, [object]$word) {
  $doc.Repaginate()
  $total = [int]$doc.ComputeStatistics(2)
  if ($total -lt 1) { return }
  $blank = New-Object bool[] ($total + 1)
  $mark = New-Object bool[] ($total + 1)
  $numbered = New-Object bool[] ($total + 1)
  $mark[1] = $true
  for ($p = 1; $p -le $total; $p++) {
    $body = [string](PageBody $doc $p $total)
    $blank[$p] = ($body.Length -eq 0)
    if (CopyStart $body) { $mark[$p] = $true }
    try {
      $word.Selection.GoTo(1, 1, $p) | Out-Null
      $word.ActiveWindow.View.SeekView = 10
      $hf = $word.Selection.HeaderFooter
      if ($hf -ne $null) {
        $shown = ([string]$hf.Range.Text).Replace([string][char]13, "").Replace([string][char]7, "").Trim()
        if ($shown.Length -gt 0 -or [int]$hf.Range.Fields.Count -gt 0) { $numbered[$p] = $true }
      }
      $word.ActiveWindow.View.SeekView = 0
    } catch {}
  }
  $groupOn = @{}
  $gs = 1
  for ($p = 1; $p -le $total; $p++) {
    if ($mark[$p]) { $gs = $p }
    if ($numbered[$p]) { $groupOn[$gs] = $true }
  }
  $idx = New-Object int[] ($total + 1)
  $n = 0
  $gs = 1
  for ($p = 1; $p -le $total; $p++) {
    if ($mark[$p]) { $gs = $p; $n = 0 }
    if ($blank[$p]) { continue }
    if (-not $groupOn.ContainsKey($gs)) { continue }
    $n++
    $idx[$p] = $n
  }
  for ($p = $total; $p -ge 1; $p--) {
    try {
      $word.Selection.GoTo(1, 1, $p) | Out-Null
      $phys = [int]$word.Selection.Information(3)
      $sec = $word.Selection.Sections.Item(1)
      $origin = [int]$sec.Range.Start
      $word.Selection.SetRange($origin, $origin) | Out-Null
      $secPage = [int]$word.Selection.Information(3)
      if ($secPage -ne $phys) { continue }
      $endPos = [int]$sec.Range.End
      if ($endPos -gt $origin) { $word.Selection.SetRange($endPos - 1, $endPos - 1) | Out-Null } else { $word.Selection.SetRange($origin, $origin) | Out-Null }
      $secEnd = [int]$word.Selection.Information(3)
      if ($secEnd -ne $phys) { continue }
      if ($blank[$p]) { ClearHf $sec; continue }
      if ($idx[$p] -gt 0) {
        $footer = $sec.Footers.Item(1)
        $footer.LinkToPrevious = $false
        $footer.Range.Text = ([string]$idx[$p]) + [char]13
        $line = $footer.Range.Paragraphs.Item(1)
        $line.Alignment = 2
        $line.Range.Font.Name = "Times New Roman"
        $line.Range.Font.Size = 12
        $line.SpaceBefore = 0
        $line.SpaceAfter = 0
      }
    } catch {}
  }
}
function BalanceCopies([object]$doc, [object]$word) {
  for ($pass = 0; $pass -lt 12; $pass++) {
    $doc.Repaginate()
    $total = [int]$doc.ComputeStatistics(2)
    if ($total -lt 1) { return }
    $blank = New-Object bool[] ($total + 1)
    $mark = New-Object bool[] ($total + 1)
    $mark[1] = $true
    for ($p = 1; $p -le $total; $p++) {
      $body = [string](PageBody $doc $p $total)
      $blank[$p] = ($body.Length -eq 0)
      if (CopyStart $body) { $mark[$p] = $true }
    }
    $changed = $false
    $p = $total
    while ($p -ge 1) {
      $gs = $p
      while ($gs -gt 1 -and -not $mark[$gs]) { $gs-- }
      $content = 0
      $lastContent = 0
      for ($i = $gs; $i -le $p; $i++) {
        if (-not $blank[$i]) { $content++; $lastContent = $i }
      }
      $trail = 0
      if ($lastContent -gt 0) { $trail = $p - $lastContent } else { $trail = 0 }
      $want = 0
      if ($content -gt 0 -and ($content % 2) -eq 1) { $want = 1 }
      if ($trail -gt $want) {
        $beforePages = $total
        [void](DropEmptyPage $doc $word $p)
        $doc.Repaginate()
        $afterPages = [int]$doc.ComputeStatistics(2)
        if ($afterPages -lt $beforePages) { $changed = $true; break }
      } elseif ($content -gt 0 -and $trail -lt $want) {
        $word.Selection.GoTo(1, 1, $lastContent) | Out-Null
        $sec = $word.Selection.Sections.Item(1)
        $rng = $sec.Range.Duplicate
        $rng.Collapse(0)
        $rng.InsertBreak(2)
        $idx = [int]$sec.Index + 1
        if ($idx -le [int]$doc.Sections.Count) { ClearHf $doc.Sections.Item($idx) }
        $changed = $true
        break
      } elseif ($want -eq 1) {
        $word.Selection.GoTo(1, 1, $p) | Out-Null
        $sec = $word.Selection.Sections.Item(1)
        if (-not (IsBlank $sec)) {
          [void]$word.Selection.MoveUp(5, 1)
          $word.Selection.InsertBreak(2)
          $word.Selection.GoTo(1, 1, $p) | Out-Null
          $sec = $word.Selection.Sections.Item(1)
        }
        if (IsBlank $sec) { ClearHf $sec }
      }
      $p = $gs - 1
    }
    if (-not $changed) { return }
  }
}
function AddOddBlanks([object]$doc, [object]$word) {
  $n = [int]$doc.Sections.Count
  $blank = New-Object bool[] ($n + 1)
  $pages = New-Object int[] ($n + 1)
  for ($i = 1; $i -le $n; $i++) {
    $sec = $doc.Sections.Item($i)
    $blank[$i] = [bool](IsBlank $sec)
    if (-not $blank[$i]) { $pages[$i] = [int](PageCount $word $sec) }
  }
  for ($i = $n; $i -ge 1; $i--) {
    if ($blank[$i]) { continue }
    if (($pages[$i] % 2) -eq 0) { continue }
    $nextBlank = ($i -lt $n) -and $blank[$i + 1]
    if ($nextBlank) { continue }
    $rng = $doc.Sections.Item($i).Range.Duplicate
    $rng.Collapse(0)
    $rng.InsertBreak(2)
    ClearHf $doc.Sections.Item($i + 1)
  }
}
$exe = "C:\Program Files (x86)\Microsoft Office\root\Office16\WINWORD.EXE"
if (-not (Test-Path -LiteralPath $exe)) { $exe = "C:\Program Files\Microsoft Office\root\Office16\WINWORD.EXE" }
$ascii = Join-Path $env:TEMP "polish-once.docx"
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
  $wwg = [WordOnceAcc]::Child([WordOnceAcc]::Child([WordOnceAcc]::Child($proc.MainWindowHandle, "_WwF"), "_WwB"), "_WwG")
  $word = ([WordOnceAcc]::Obj($wwg)).Application
  $word.DisplayAlerts = 0
  $word.Visible = $false
  $word.ScreenUpdating = $false
  $doc = $word.Documents.Open($ascii, $false, $false, $false)
  KeepRows $doc
  KeepSignature $doc
  $doc.Repaginate()
  PullQuoteRow $doc $word
  ShrinkEmptyLastPages $doc $word
  $doc.Repaginate()
  $total = [int]$doc.ComputeStatistics(2)
  for ($p = $total; $p -ge 2; $p--) {
    try {
      $word.Selection.GoTo(1, 1, $p) | Out-Null
      if (([string](PageBody $doc $p $total)).Length -eq 0) { continue }
      $phys = [int]$word.Selection.Information(3)
      $secNow = $word.Selection.Sections.Item(1)
      if (IsBlank $secNow) { continue }
      $origin = [int]$secNow.Range.Start
      $word.Selection.SetRange($origin, $origin) | Out-Null
      $secPage = [int]$word.Selection.Information(3)
      $index = $phys - $secPage + 1
      if ($index -le 1) { continue }
      $word.Selection.GoTo(1, 1, $p) | Out-Null
      $word.ActiveWindow.View.SeekView = 10
      $hf = $word.Selection.HeaderFooter
      $hasField = $false
      if ($hf -ne $null -and [int]$hf.Range.Fields.Count -gt 0) { $hasField = $true }
      $word.ActiveWindow.View.SeekView = 0
      if (-not $hasField) { continue }
      $word.Selection.GoTo(1, 1, $p) | Out-Null
      try { if ([int]$word.Selection.Information(12) -ne 0) { continue } } catch {}
      $word.Selection.InsertBreak(2)
      [void]$word.Selection.MoveLeft(1, 1)
      $held = Clean $word.Selection.Paragraphs.Item(1)
      if ($held.Length -eq 0) {
        $word.Selection.ParagraphFormat.SpaceBefore = 0
        $word.Selection.ParagraphFormat.SpaceAfter = 0
        $word.Selection.Font.Size = 1
      }
      $word.Selection.GoTo(1, 1, $p) | Out-Null
      $footer = $word.Selection.Sections.Item(1).Footers.Item(1)
      $footer.LinkToPrevious = $false
      $footer.Range.Text = ([string]$index) + [char]13
      $line = $footer.Range.Paragraphs.Item(1)
      $line.Alignment = 2
      $line.Range.Font.Name = "Times New Roman"
      $line.Range.Font.Size = 12
      $line.SpaceBefore = 0
      $line.SpaceAfter = 0
    } catch {}
  }
  $doc.Repaginate()
  KeepRows $doc
  KeepSignature $doc
  BalanceCopies $doc $word
  SplitShared $doc $word
  KeepRows $doc
  KeepSignature $doc
  PullQuoteRow $doc $word
  DropInterior $doc $word
  BalanceCopies $doc $word
  WriteCopyNumbers $doc $word
  KeepRows $doc
  $doc.Save()
  $doc.Close($false)
  $word.Quit()
  $word = $null
  Start-Sleep -Milliseconds 400
  Copy-Item -LiteralPath $ascii -Destination $DocPath -Force
}
finally {
  if ($word -ne $null) { try { $word.Quit() } catch {} }
  Start-Sleep -Milliseconds 300
  if (-not $proc.HasExited) { Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue }
}
