/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.poi.xwpf.usermodel.ParagraphAlignment
 *  org.apache.poi.xwpf.usermodel.UnderlinePatterns
 *  org.apache.poi.xwpf.usermodel.XWPFDocument
 *  org.apache.poi.xwpf.usermodel.XWPFParagraph
 *  org.apache.poi.xwpf.usermodel.XWPFRun
 *  org.apache.poi.xwpf.usermodel.XWPFTable
 *  org.apache.poi.xwpf.usermodel.XWPFTableCell
 *  org.apache.poi.xwpf.usermodel.XWPFTableRow
 *  org.openxmlformats.schemas.wordprocessingml.x2006.main.CTBorder
 *  org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblWidth
 *  org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTcBorders
 *  org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTcPr
 *  org.openxmlformats.schemas.wordprocessingml.x2006.main.STBorder
 *  org.openxmlformats.schemas.wordprocessingml.x2006.main.STMerge
 *  org.openxmlformats.schemas.wordprocessingml.x2006.main.STTblWidth
 */
package com.contracttool.service;

import com.contracttool.model.ContractInfo;
import com.contracttool.model.ExportDoc;
import com.contracttool.util.MoneyWords;
import com.contracttool.util.NumberUtil;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.w3c.dom.Attr;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.apache.xmlbeans.XmlCursor;
import org.apache.poi.openxml4j.opc.PackagePartName;
import org.apache.poi.openxml4j.opc.PackageRelationship;
import org.apache.poi.openxml4j.opc.PackagingURIHelper;
import org.apache.poi.openxml4j.opc.TargetMode;
import org.apache.poi.xwpf.usermodel.IBodyElement;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.UnderlinePatterns;
import org.apache.poi.xwpf.usermodel.XWPFAbstractNum;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFFactory;
import org.apache.poi.xwpf.usermodel.XWPFFooter;
import org.apache.poi.xwpf.usermodel.XWPFHeader;
import org.apache.poi.xwpf.usermodel.XWPFHeaderFooter;
import org.apache.poi.xwpf.usermodel.XWPFNum;
import org.apache.poi.xwpf.usermodel.XWPFNumbering;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFPictureData;
import org.apache.poi.xwpf.usermodel.XWPFRelation;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFStyle;
import org.apache.poi.xwpf.usermodel.XWPFStyles;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTAbstractNum;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTBody;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTBorder;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTFldChar;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTHdrFtr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTText;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTNum;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTP;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageNumber;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectType;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTStyle;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTStyles;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblWidth;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTcBorders;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTcPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STBorder;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STFldCharType;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STMerge;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STSectionMark;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STTblWidth;

public class WordExportService {
    private int nextBookmarkId = 1;
    private int nextShapeId = 1;
    private int nextNsid = 1;
    private final HashSet<String> usedDrawingIds = new HashSet<String>();
    private final HashMap<String, String> drawingIdMap = new HashMap<String, String>();
    private int styleBundleSeq = 0;
    private final Map<String, StyleBundle> styleBundles = new HashMap<String, StyleBundle>();

    public List<Path> export(Path inputFolder, Path outputFolder, List<LineItem> rows, ContractInfo info, Set<ExportDoc> selectedTypes) throws IOException {
        if (inputFolder == null || outputFolder == null) {
            throw new IllegalArgumentException("B\u1ea1n ch\u01b0a ch\u1ecdn th\u01b0 m\u1ee5c g\u1ed1c ho\u1eb7c th\u01b0 m\u1ee5c xu\u1ea5t.");
        }
        if (rows == null || rows.isEmpty()) {
            throw new IllegalArgumentException("Kh\u00f4ng c\u00f3 d\u00f2ng h\u1ee3p l\u1ec7 \u0111\u1ec3 xu\u1ea5t (c\u1ea7n \u00edt nh\u1ea5t 1 d\u00f2ng c\u00f3 s\u1ed1 l\u01b0\u1ee3ng > 0).");
        }
        if (selectedTypes == null || selectedTypes.isEmpty()) {
            throw new IllegalArgumentException("H\u00e3y ch\u1ecdn \u00edt nh\u1ea5t m\u1ed9t m\u1eabu xu\u1ea5t.");
        }
        ArrayList<Path> written = new ArrayList<Path>();
        Files.createDirectories(outputFolder, new FileAttribute[0]);
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(inputFolder, "*.docx");){
            for (Path input : stream) {
                String name = input.getFileName().toString();
                if (name.startsWith("~$") || ExportDoc.isGuideFile(name) || WordExportService.isTongHopFile(name) || !this.matchesAny(name, selectedTypes)) continue;
                boolean omitPrices = WordExportService.isBaoPhatDeliveryFile(name);
                if (omitPrices && WordExportService.mixedDrug(rows)) {
                    Path medical = outputFolder.resolve(WordExportService.suffixedFileName(name, " - y tế"));
                    Path drug = outputFolder.resolve(WordExportService.suffixedFileName(name, " - ma tuý"));
                    this.writeOne(input, medical, WordExportService.withoutDrug(rows), info, true);
                    this.writeOne(input, drug, WordExportService.onlyDrug(rows), info, true);
                    written.add(medical);
                    written.add(drug);
                    continue;
                }
                Path output = outputFolder.resolve(name);
                this.writeOne(input, output, rows, info, omitPrices);
                written.add(output);
            }
        }
        if (written.isEmpty()) {
            throw new IllegalArgumentException("Kh\u00f4ng t\u00ecm th\u1ea5y file Word n\u00e0o kh\u1edbp m\u1eabu \u0111\u00e3 ch\u1ecdn trong th\u01b0 m\u1ee5c g\u1ed1c.\nH\u00e3y ch\u1ecdn \u0111\u00fang th\u01b0 m\u1ee5c ch\u1ee9a m\u1eabu h\u1ee3p \u0111\u1ed3ng (v\u00ed d\u1ee5 folder H\u1ee2P \u0110\u1ed2NG), kh\u00f4ng ch\u1ecdn folder ch\u1ee9a file h\u01b0\u1edbng d\u1eabn.");
        }
        return written;
    }

    /**
     * Gộp các file vừa xuất thành 100. Tổng.docx theo thứ tự lắp giấy in.
     * Báo giá 2 đứng đầu. Mỗi loại được lặp đúng số bản.
     * Hết mỗi bản thì sang trang mới, số trang của bản đó bắt đầu lại từ 1.
     * Bản có số trang lẻ được thêm một trang trắng thật, không header và không số trang.
     */
    public Path writeTongHop(Path outputFolder, List<Path> produced) throws IOException {
        if (outputFolder == null || produced == null || produced.isEmpty()) {
            return null;
        }
        ArrayList<Path> producedFiles = new ArrayList<Path>();
        for (Path file : produced) {
            if (file == null || !Files.isRegularFile(file)) {
                continue;
            }
            String name = file.getFileName().toString();
            if (name.startsWith("~$") || WordExportService.isTongHopFile(name)) {
                continue;
            }
            producedFiles.add(file);
        }
        ArrayList<Path> sources = WordExportService.printSequence(producedFiles);
        if (sources.isEmpty()) {
            return null;
        }
        Path out = this.mergeSources(outputFolder.resolve("100. Tổng.docx"), sources, true);
        WordExportService.polishPrintedFile(out);
        return out;
    }

    /**
     * Mẫu 100. Tổng.docx của một bộ: đúng thứ tự lắp giấy in, mỗi loại đúng số bản.
     * Trang trắng chỉ được thêm khi bản đó có số trang lẻ.
     */
    public Path writeSetTemplate(Path templateFolder) throws IOException {
        if (templateFolder == null || !Files.isDirectory(templateFolder)) {
            return null;
        }
        ArrayList<Path> sources = new ArrayList<Path>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(templateFolder, "*.docx");){
            for (Path input : stream) {
                String name = input.getFileName().toString();
                if (name.startsWith("~$") || WordExportService.isTongHopFile(name)) {
                    continue;
                }
                sources.add(input);
            }
        }
        ArrayList<Path> sequence = WordExportService.printSequence(sources);
        if (sequence.isEmpty()) {
            return null;
        }
        return this.mergeSources(templateFolder.resolve("100. Tổng.docx"), sequence, true);
    }

    private Path mergeSources(Path out, List<Path> sources, boolean padOddPage) throws IOException {
        Map<String, Integer> pageCounts = WordExportService.pageCounts(sources);
        Path temp = Files.createTempFile("tong-hop-", ".docx");
        try {
            Files.copy(sources.get(0), temp, StandardCopyOption.REPLACE_EXISTING);
            XWPFDocument merged;
            try (InputStream baseIn = Files.newInputStream(temp, new OpenOption[0]);){
                merged = new XWPFDocument(baseIn);
            }
            try (merged) {
                WordExportService.restartFirstSection(merged);
                this.seedIds(merged);
                int firstPages = pageCounts.get(WordExportService.pageKey(sources.get(0)));
                if (padOddPage && firstPages % 2 == 1) {
                    WordExportService.appendBlankBack(merged);
                }
                for (int i = 1; i < sources.size(); ++i) {
                    Path srcPath = sources.get(i);
                    try (InputStream srcIn = Files.newInputStream(srcPath, new OpenOption[0]);
                         XWPFDocument src = new XWPFDocument(srcIn);){
                        int pages = pageCounts.get(WordExportService.pageKey(srcPath));
                        this.appendReport(merged, src, srcPath.toAbsolutePath().toString());
                        if (padOddPage && pages % 2 == 1) {
                            WordExportService.appendBlankBack(merged);
                        }
                    }
                    catch (Exception ex) {
                        throw new IOException("Không ghép được " + srcPath.getFileName() + ": " + ex.getMessage(), ex);
                    }
                }
                this.repairDocumentTables(merged);
                try (OutputStream dest = Files.newOutputStream(temp, new OpenOption[0]);){
                    merged.write(dest);
                }
            }
            try {
                Files.move(temp, out, StandardCopyOption.REPLACE_EXISTING);
            }
            catch (IOException moveEx) {
                throw new IOException("Không ghi được 100. Tổng.docx. Hãy đóng file này trong Word rồi chạy lại.", moveEx);
            }
        }
        catch (RuntimeException ex) {
            throw new IOException("Không tạo được 100. Tổng.docx: " + ex.getMessage(), ex);
        }
        finally {
            Files.deleteIfExists(temp);
        }
        return out;
    }

    /**
     * Xuất 100. Tổng.docx từ mẫu đã ghép sẵn trong thư mục gốc.
     * Chỉ điền dữ liệu vào mẫu, không ghép lại các file vừa render.
     */
    public Path writeTongFromTemplate(Path inputFolder, Path outputFolder, List<LineItem> rows, ContractInfo info) throws IOException {
        Path template = WordExportService.findTongTemplate(inputFolder);
        if (template == null || outputFolder == null || rows == null || info == null) {
            return null;
        }
        Files.createDirectories(outputFolder, new FileAttribute[0]);
        Path out = outputFolder.resolve("100. Tổng.docx");
        Path temp = Files.createTempFile("tong-fill-", ".docx");
        try {
            Files.copy(template, temp, StandardCopyOption.REPLACE_EXISTING);
            try (InputStream in = Files.newInputStream(temp, new OpenOption[0]);
                 XWPFDocument doc = new XWPFDocument(in);){
                if (!info.isThreeParty()) {
                    this.removePartyCSection(doc);
                }
                this.fillTongRegions(doc, rows, info);
                this.hideEmptyPairedInfoRows(doc);
                this.forceDotSeparators(doc);
                this.repairDocumentTables(doc);
                WordExportService.keepSignatureTogether(doc);
                WordExportService.keepProductRowsTogether(doc);
                try (OutputStream dest = Files.newOutputStream(temp, new OpenOption[0]);){
                    doc.write(dest);
                }
            }
            WordExportService.polishPrintedFile(temp);
            try {
                Files.move(temp, out, StandardCopyOption.REPLACE_EXISTING);
            }
            catch (IOException moveEx) {
                throw new IOException("Không ghi được 100. Tổng.docx. Hãy đóng file này trong Word rồi chạy lại.", moveEx);
            }
        }
        finally {
            Files.deleteIfExists(temp);
        }
        return out;
    }

    /**
     * Một lần mở Word: kéo chữ ký lên, chèn hoặc bỏ trang trắng theo số trang chẵn/lẻ,
     * rồi ghi số chân trang. Không mở file lần thứ hai.
     */
    private static void polishPrintedFile(Path file) {
        if (file == null || !Files.isRegularFile(file) || WordExportService.wordExecutable() == null || WordExportService.powershell32() == null) {
            return;
        }
        Path dir = null;
        try {
            dir = Files.createTempDirectory("tpl-once-");
            Path script = dir.resolve("polish.ps1");
            Files.writeString(script, "\uFEFF" + WordExportService.polishScript(), StandardCharsets.UTF_8);
            Process process = new ProcessBuilder(
                    WordExportService.powershell32().toString(),
                    "-STA", "-NoProfile", "-ExecutionPolicy", "Bypass", "-File", script.toString(),
                    file.toAbsolutePath().toString())
                    .redirectErrorStream(true)
                    .start();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));){
                while (reader.readLine() != null) {
                    // xả log để tiến trình không bị đầy bộ đệm
                }
            }
            if (!process.waitFor(420, java.util.concurrent.TimeUnit.SECONDS)) {
                process.destroyForcibly();
            }
            WordExportService.keepRowsOnDisk(file);
        }
        catch (Exception ex) {
            // Không có Word thì giữ file vừa điền, vẫn xuất được.
            try {
                WordExportService.keepRowsOnDisk(file);
            }
            catch (IOException ignored) {
                // file đang mở
            }
        }
        finally {
            if (dir != null) {
                try {
                    Files.walk(dir).sorted(Comparator.reverseOrder()).forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        }
                        catch (IOException ex) {
                            // thư mục tạm
                        }
                    });
                }
                catch (IOException ex) {
                    // thư mục tạm
                }
            }
        }
    }

    private static String polishScript() {
        return """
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
                      if ($u.Length -gt 400) { break }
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
                        $beforePages = $total
                        $next = $lastContent + 1
                        if ($next -le $total) {
                          $word.Selection.GoTo(1, 1, $next) | Out-Null
                          $word.Selection.InsertBreak(7)
                          $doc.Repaginate()
                          $word.Selection.GoTo(1, 1, $next) | Out-Null
                          $sec = $word.Selection.Sections.Item(1)
                          $word.Selection.SetRange([int]$sec.Range.Start, [int]$sec.Range.Start) | Out-Null
                          if ([int]$word.Selection.Information(3) -lt $next) {
                            $word.Selection.GoTo(1, 1, $next) | Out-Null
                            $word.Selection.InsertBreak(2)
                            $doc.Repaginate()
                          }
                          $word.Selection.GoTo(1, 1, $next) | Out-Null
                          $sec = $word.Selection.Sections.Item(1)
                          $endPos = [int]$sec.Range.End
                          if ($endPos -gt [int]$sec.Range.Start) { $word.Selection.SetRange($endPos - 1, $endPos - 1) | Out-Null }
                          if ([int]$word.Selection.Information(3) -gt $next) {
                            $word.Selection.GoTo(1, 1, ($next + 1)) | Out-Null
                            $word.Selection.InsertBreak(2)
                            $doc.Repaginate()
                          }
                          $word.Selection.GoTo(1, 1, $next) | Out-Null
                          $blankSec = $word.Selection.Sections.Item(1)
                          if (IsBlank $blankSec) { ClearHf $blankSec }
                        } else {
                          $word.Selection.GoTo(1, 1, $lastContent) | Out-Null
                          $sec = $word.Selection.Sections.Item(1)
                          $rng = $sec.Range.Duplicate
                          $rng.Collapse(0)
                          $rng.InsertBreak(2)
                          $idx = [int]$sec.Index + 1
                          if ($idx -le [int]$doc.Sections.Count) { ClearHf $doc.Sections.Item($idx) }
                        }
                        $doc.Repaginate()
                        $afterPages = [int]$doc.ComputeStatistics(2)
                        if ($afterPages -gt $beforePages) { $changed = $true; break }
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
                $exe = "C:\\Program Files (x86)\\Microsoft Office\\root\\Office16\\WINWORD.EXE"
                if (-not (Test-Path -LiteralPath $exe)) { $exe = "C:\\Program Files\\Microsoft Office\\root\\Office16\\WINWORD.EXE" }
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
                """;
    }

    /**
     * Dòng hàng vừa một trang thì không được xẻ giữa hai trang.
     * Ghi thẳng vào file sau khi Word lưu, vì lần mở Word có thể không giữ cờ này.
     */
    static void keepRowsOnDisk(Path file) throws IOException {
        if (file == null || !Files.isRegularFile(file)) {
            return;
        }
        Path rewritten = Files.createTempFile("tong-rows-", ".docx");
        try (InputStream in = Files.newInputStream(file);
             XWPFDocument doc = new XWPFDocument(in);) {
            WordExportService.keepProductRowsTogether(doc);
            try (OutputStream dest = Files.newOutputStream(rewritten);) {
                doc.write(dest);
            }
        }
        catch (IOException | RuntimeException ex) {
            Files.deleteIfExists(rewritten);
            throw ex instanceof IOException ? (IOException) ex : new IOException(ex);
        }
        Files.move(rewritten, file, StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * Tiêu đề chữ ký, các dòng trống và tên phải cùng một trang.
     * Không kéo cả dòng hàng hóa vào khối này, vì khối cao hơn một trang thì Word vẫn cắt tên xuống trang sau.
     */
    private static void keepSignatureTogether(XWPFDocument doc) {
        if (doc == null) {
            return;
        }
        List<XWPFParagraph> paras = doc.getParagraphs();
        for (int i = 0; i < paras.size(); i++) {
            String name = WordExportService.paragraphText(paras.get(i));
            if (!WordExportService.isSignatureName(name)) {
                continue;
            }
            int start = i;
            int j = i - 1;
            int blanks = 0;
            while (j >= 0 && blanks < 14) {
                String text = WordExportService.paragraphText(paras.get(j));
                if (text.isEmpty()) {
                    blanks++;
                    j--;
                    continue;
                }
                start = j;
                break;
            }
            if (start >= i) {
                continue;
            }
            int pulled = 0;
            int gap = 0;
            j = start - 1;
            while (j >= 0 && pulled < 8 && gap < 3) {
                String text = WordExportService.paragraphText(paras.get(j));
                if (text.isEmpty()) {
                    gap++;
                    j--;
                    continue;
                }
                if (text.length() > 400 || WordExportService.isSignatureName(text) || WordExportService.isCopyHeading(text)) {
                    break;
                }
                start = j;
                pulled++;
                gap = 0;
                if (text.startsWith("\u0110I\u1ec0U ")) {
                    break;
                }
                j--;
            }
            for (int k = start; k <= i; k++) {
                WordExportService.pinKeep(paras.get(k), k < i);
            }
        }
    }

    private static boolean isSignatureName(String text) {
        return text.contains("B\u00e1c s\u1ef9:") || text.contains("NGUY\u1ec4N \u0110\u1ee8C M\u1ea0NH") || text.contains("NGUY\u1ec4N THANH T\u00d9NG");
    }

    private static boolean isCopyHeading(String text) {
        return text.contains("C\u1ed8NG H\u00d2A") || text.contains("BI\u00caN B\u1ea2N") || text.contains("B\u1ea2N CH\u00c0O")
                || text.contains("B\u1ea2NG B\u00c1O") || text.contains("B\u1ea2NG CH\u00c0O") || text.contains("M\u1eabu s\u1ed1");
    }

    private static void pinKeep(XWPFParagraph paragraph, boolean withNext) {
        if (paragraph == null || paragraph.getCTP() == null) {
            return;
        }
        var props = paragraph.getCTP().isSetPPr() ? paragraph.getCTP().getPPr() : paragraph.getCTP().addNewPPr();
        if (withNext) {
            if (!props.isSetKeepNext()) {
                props.addNewKeepNext();
            }
        } else if (props.isSetKeepNext()) {
            props.unsetKeepNext();
        }
        if (!props.isSetKeepLines()) {
            props.addNewKeepLines();
        }
    }

    private static void keepProductRowsTogether(XWPFDocument doc) {
        if (doc == null) {
            return;
        }
        for (XWPFTable table : doc.getTables()) {
            try {
                if (!WordExportService.isProductTable(table)) {
                    continue;
                }
                for (XWPFTableRow row : table.getRows()) {
                    if (row != null) {
                        row.setCantSplitRow(true);
                    }
                }
            }
            catch (RuntimeException ignored) {
                // Bảng đã bị gỡ khi điền mẫu. Đụng vào nó làm văng cả lần xuất mà không có nội dung lỗi.
            }
        }
    }

    private static boolean isProductTable(XWPFTable table) {
        if (table == null || table.getNumberOfRows() < 2) {
            return false;
        }
        StringBuilder head = new StringBuilder();
        int limit = Math.min(2, table.getNumberOfRows());
        for (int r = 0; r < limit; r++) {
            for (XWPFTableCell cell : table.getRow(r).getTableCells()) {
                String text = cell.getText();
                if (text != null) {
                    head.append(' ').append(text);
                }
            }
        }
        String h = head.toString().toLowerCase(Locale.ROOT);
        return h.contains("\u0111\u01a1n gi\u00e1")
                || h.contains("m\u00f4 t\u1ea3")
                || h.contains("n\u1ed9i dung")
                || h.contains("th\u01b0\u01a1ng hi\u1ec7u")
                || h.contains("stt");
    }

    /**
     * Mẫu tổng chèn trang trắng theo số trang lúc chưa điền.
     * Bảng hàng dài thêm một trang thì trang trắng đó thừa, và dòng chữ ký bị các đoạn trống
     * đẩy xuống một trang gần như trắng. Đo lại bằng Word rồi kéo chữ ký lên, bỏ trang trắng thừa.
     */
    private static void fitFilledPagination(Path file) throws IOException {
        List<SectionFact> facts = WordExportService.measureSections(file);
        if (facts.isEmpty()) {
            return;
        }
        boolean pulled;
        Path rewritten = Files.createTempFile("tong-fit-", ".docx");
        try {
            try (InputStream in = Files.newInputStream(file, new OpenOption[0]);
                 XWPFDocument doc = new XWPFDocument(in);){
                pulled = WordExportService.tightenStrandedSignatures(doc, facts);
                boolean changed = pulled;
                if (!pulled) {
                    changed = WordExportService.rebalanceBlankBacks(doc, facts);
                }
                if (!changed) {
                    return;
                }
                try (OutputStream dest = Files.newOutputStream(rewritten, new OpenOption[0]);){
                    doc.write(dest);
                }
            }
            Files.move(rewritten, file, StandardCopyOption.REPLACE_EXISTING);
        }
        finally {
            Files.deleteIfExists(rewritten);
        }
        if (!pulled) {
            return;
        }
        facts = WordExportService.measureSections(file);
        if (facts.isEmpty()) {
            return;
        }
        Path second = Files.createTempFile("tong-fit2-", ".docx");
        try {
            try (InputStream in = Files.newInputStream(file, new OpenOption[0]);
                 XWPFDocument doc = new XWPFDocument(in);){
                if (!WordExportService.rebalanceBlankBacks(doc, facts)) {
                    return;
                }
                try (OutputStream dest = Files.newOutputStream(second, new OpenOption[0]);){
                    doc.write(dest);
                }
            }
            Files.move(second, file, StandardCopyOption.REPLACE_EXISTING);
        }
        finally {
            Files.deleteIfExists(second);
        }
    }

    /**
     * Chân trang đang lưu số 1 cho cả trang 2, 3. Tách mỗi trang có số riêng thành một section
     * và ghi số đó thành chữ thường, để Word hiện 1, 2, 3 mà không hỏi cập nhật field.
     */
    private static void stampPageNumbers(Path file) {
        if (file == null || !Files.isRegularFile(file) || WordExportService.wordExecutable() == null || WordExportService.powershell32() == null) {
            return;
        }
        Path dir = null;
        try {
            dir = Files.createTempDirectory("tpl-num-");
            Path script = dir.resolve("stamp.ps1");
            Files.writeString(script, WordExportService.stampPageScript(), StandardCharsets.UTF_8);
            Process process = new ProcessBuilder(
                    WordExportService.powershell32().toString(),
                    "-STA", "-NoProfile", "-ExecutionPolicy", "Bypass", "-File", script.toString(),
                    file.toAbsolutePath().toString())
                    .redirectErrorStream(true)
                    .start();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));){
                while (reader.readLine() != null) {
                    // xả log để tiến trình không bị đầy bộ đệm
                }
            }
            if (!process.waitFor(120, java.util.concurrent.TimeUnit.SECONDS)) {
                process.destroyForcibly();
            }
        }
        catch (Exception ex) {
            // Không có Word thì giữ số cũ, file vẫn xuất được.
        }
        finally {
            if (dir != null) {
                try {
                    Files.walk(dir).sorted(Comparator.reverseOrder()).forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        }
                        catch (IOException ex) {
                            // thư mục tạm
                        }
                    });
                }
                catch (IOException ex) {
                    // thư mục tạm
                }
            }
        }
    }

    private static String stampPageScript() {
        return """
                param([string]$DocPath)
                $ErrorActionPreference = "Stop"
                Add-Type @"
                using System;
                using System.Runtime.InteropServices;
                public class WordStampAcc {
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
                $exe = "C:\\Program Files (x86)\\Microsoft Office\\root\\Office16\\WINWORD.EXE"
                if (-not (Test-Path -LiteralPath $exe)) { $exe = "C:\\Program Files\\Microsoft Office\\root\\Office16\\WINWORD.EXE" }
                $ascii = Join-Path $env:TEMP "stamp-pages.docx"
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
                  $wwg = [WordStampAcc]::Child([WordStampAcc]::Child([WordStampAcc]::Child($proc.MainWindowHandle, "_WwF"), "_WwB"), "_WwG")
                  $word = ([WordStampAcc]::Obj($wwg)).Application
                  $word.DisplayAlerts = 0
                  $word.Visible = $false
                  $word.ScreenUpdating = $false
                  $doc = $word.Documents.Open($ascii, $false, $false, $false)
                  $total = [int]$doc.ComputeStatistics(2)
                  for ($p = $total; $p -ge 2; $p--) {
                    try {
                      $word.Selection.GoTo(1, 1, $p) | Out-Null
                      $adj = [int]$word.Selection.Information(1)
                      if ($adj -le 1) { continue }
                      $word.ActiveWindow.View.SeekView = 10
                      $hf = $word.Selection.HeaderFooter
                      $hasField = $false
                      if ($hf -ne $null -and [int]$hf.Range.Fields.Count -gt 0) { $hasField = $true }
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
                      $footer = $word.Selection.Sections.Item(1).Footers.Item(1)
                      $footer.LinkToPrevious = $false
                      $footer.Range.Text = ([string]$adj) + [char]13
                      $line = $footer.Range.Paragraphs.Item(1)
                      $line.Alignment = 2
                      $line.Range.Font.Name = "Times New Roman"
                      $line.Range.Font.Size = 12
                      $line.SpaceBefore = 0
                      $line.SpaceAfter = 0
                    } catch {}
                  }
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
                """;
    }

    private static boolean tightenStrandedSignatures(XWPFDocument doc, List<SectionFact> facts) {
        List<List<IBodyElement>> sections = WordExportService.splitSections(doc);
        if (sections.size() != facts.size()) {
            return false;
        }
        ArrayList<XWPFParagraph> kill = new ArrayList<XWPFParagraph>();
        for (int i = 0; i < sections.size(); ++i) {
            SectionFact fact = facts.get(i);
            if (fact.pages < 2 || WordExportService.isBlankSection(sections.get(i)) || !WordExportService.signatureNeedsPull(sections.get(i))) {
                continue;
            }
            WordExportService.collectSignatureSpacers(sections.get(i), kill);
        }
        return WordExportService.removeParagraphs(doc, kill);
    }

    /**
     * Dòng chữ ký ngắn bị ít nhất 3 đoạn trống (khoảng cách căn đáy của mẫu 1 trang)
     * đẩy ra xa nội dung. Bản đã sang trang thì kéo chữ ký lên sát dòng phía trước.
     */
    private static boolean signatureNeedsPull(List<IBodyElement> elements) {
        int lastText = WordExportService.lastTextIndex(elements);
        if (lastText < 0 || WordExportService.paragraphText((XWPFParagraph)elements.get(lastText)).length() > 45) {
            return false;
        }
        int blanks = 0;
        for (int j = lastText - 1; j >= 0; --j) {
            IBodyElement element = elements.get(j);
            if (!(element instanceof XWPFParagraph paragraph) || WordExportService.paragraphHasSectPr(paragraph) || !WordExportService.paragraphText(paragraph).isEmpty()) {
                break;
            }
            ++blanks;
        }
        return blanks >= 3;
    }

    private static int lastTextIndex(List<IBodyElement> elements) {
        for (int j = elements.size() - 1; j >= 0; --j) {
            IBodyElement element = elements.get(j);
            if (element instanceof XWPFParagraph paragraph && !WordExportService.paragraphText(paragraph).isEmpty()) {
                return j;
            }
        }
        return -1;
    }

    /** Xóa đoạn trống ngay trước dòng chữ ký, và đoạn trống phía sau nó, để chữ ký không bị đẩy sang trang riêng. */
    private static void collectSignatureSpacers(List<IBodyElement> elements, List<XWPFParagraph> kill) {
        int lastText = -1;
        for (int j = elements.size() - 1; j >= 0; --j) {
            IBodyElement element = elements.get(j);
            if (element instanceof XWPFParagraph paragraph && !WordExportService.paragraphText(paragraph).isEmpty()) {
                lastText = j;
                break;
            }
        }
        if (lastText < 0) {
            return;
        }
        for (int j = lastText - 1; j >= 0; --j) {
            IBodyElement element = elements.get(j);
            if (!(element instanceof XWPFParagraph paragraph)) {
                break;
            }
            if (WordExportService.paragraphHasSectPr(paragraph) || !WordExportService.paragraphText(paragraph).isEmpty()) {
                break;
            }
            kill.add(paragraph);
        }
        for (int j = lastText + 1; j < elements.size(); ++j) {
            IBodyElement element = elements.get(j);
            if (!(element instanceof XWPFParagraph paragraph)) {
                break;
            }
            if (WordExportService.paragraphHasSectPr(paragraph)) {
                continue;
            }
            if (!WordExportService.paragraphText(paragraph).isEmpty()) {
                break;
            }
            kill.add(paragraph);
        }
    }

    private static boolean rebalanceBlankBacks(XWPFDocument doc, List<SectionFact> facts) throws IOException {
        List<List<IBodyElement>> sections = WordExportService.splitSections(doc);
        if (sections.size() != facts.size()) {
            return false;
        }
        IdentityHashMap<IBodyElement, Integer> pagesByAnchor = new IdentityHashMap<IBodyElement, Integer>();
        for (int i = 0; i < sections.size(); ++i) {
            if (!sections.get(i).isEmpty() && !WordExportService.isBlankSection(sections.get(i))) {
                pagesByAnchor.put(sections.get(i).get(0), facts.get(i).pages);
            }
        }
        boolean changed = false;
        for (int i = sections.size() - 1; i >= 1; --i) {
            if (!WordExportService.isBlankSection(sections.get(i)) || WordExportService.isBlankSection(sections.get(i - 1))) {
                continue;
            }
            if (facts.get(i - 1).pages % 2 != 0) {
                continue;
            }
            WordExportService.removeBlankSection(doc, sections.get(i), sections.get(i - 1));
            changed = true;
        }
        if (changed) {
            sections = WordExportService.splitSections(doc);
        }
        for (int i = 0; i < sections.size(); ++i) {
            if (sections.get(i).isEmpty() || WordExportService.isBlankSection(sections.get(i))) {
                continue;
            }
            Integer pages = pagesByAnchor.get(sections.get(i).get(0));
            if (pages == null || pages % 2 == 0) {
                continue;
            }
            boolean nextBlank = i + 1 < sections.size() && WordExportService.isBlankSection(sections.get(i + 1));
            if (nextBlank) {
                continue;
            }
            WordExportService.insertBlankAfter(doc, sections.get(i));
            changed = true;
        }
        return changed;
    }

    private static void removeBlankSection(XWPFDocument doc, List<IBodyElement> blank, List<IBodyElement> previous) {
        boolean closedByParagraph = false;
        ArrayList<XWPFParagraph> paragraphs = new ArrayList<XWPFParagraph>();
        for (IBodyElement element : blank) {
            if (element instanceof XWPFParagraph paragraph) {
                paragraphs.add(paragraph);
                if (WordExportService.paragraphHasSectPr(paragraph)) {
                    closedByParagraph = true;
                }
            }
        }
        if (!closedByParagraph) {
            XWPFParagraph ending = null;
            for (int i = previous.size() - 1; i >= 0; --i) {
                if (previous.get(i) instanceof XWPFParagraph paragraph && WordExportService.paragraphHasSectPr(paragraph)) {
                    ending = paragraph;
                    break;
                }
            }
            if (ending != null) {
                CTSectPr content = (CTSectPr)ending.getCTP().getPPr().getSectPr().copy();
                ending.getCTP().getPPr().unsetSectPr();
                doc.getDocument().getBody().setSectPr(content);
            }
        }
        WordExportService.removeParagraphs(doc, paragraphs);
    }

    /** Chèn một trang trắng sau bản có số trang lẻ, không header, không số trang. */
    private static void insertBlankAfter(XWPFDocument doc, List<IBodyElement> content) throws IOException {
        XWPFParagraph ending = null;
        for (int i = content.size() - 1; i >= 0; --i) {
            if (content.get(i) instanceof XWPFParagraph paragraph && WordExportService.paragraphHasSectPr(paragraph)) {
                ending = paragraph;
                break;
            }
        }
        if (ending == null) {
            WordExportService.appendBlankBack(doc);
            return;
        }
        CTSectPr contentSect = ending.getCTP().getPPr().getSectPr();
        WordExportService.markNextDocumentStartsOnNextPage(contentSect);
        XmlCursor cursor = ending.getCTP().newCursor();
        XWPFParagraph blankParagraph;
        try {
            cursor.toEndToken();
            cursor.toNextToken();
            blankParagraph = doc.insertNewParagraph(cursor);
        }
        finally {
            cursor.dispose();
        }
        if (blankParagraph == null) {
            return;
        }
        CTPPr props = blankParagraph.getCTP().isSetPPr() ? blankParagraph.getCTP().getPPr() : blankParagraph.getCTP().addNewPPr();
        CTSectPr blank = (CTSectPr)contentSect.copy();
        WordExportService.stripHeaderFooter(blank);
        if (blank.isSetPgNumType()) {
            blank.unsetPgNumType();
        }
        WordExportService.markNextDocumentStartsOnNextPage(blank);
        props.setSectPr(blank);
        WordExportService.addEmptyHeaderFooter(doc, props.getSectPr(), true);
        WordExportService.addEmptyHeaderFooter(doc, props.getSectPr(), false);
    }

    private static boolean removeParagraphs(XWPFDocument doc, List<XWPFParagraph> paragraphs) {
        ArrayList<Integer> positions = new ArrayList<Integer>();
        for (XWPFParagraph paragraph : paragraphs) {
            int pos = doc.getPosOfParagraph(paragraph);
            if (pos >= 0) {
                positions.add(pos);
            }
        }
        if (positions.isEmpty()) {
            return false;
        }
        positions.sort(Comparator.reverseOrder());
        for (int pos : positions) {
            doc.removeBodyElement(pos);
        }
        return true;
    }

    private static List<List<IBodyElement>> splitSections(XWPFDocument doc) {
        ArrayList<List<IBodyElement>> sections = new ArrayList<List<IBodyElement>>();
        ArrayList<IBodyElement> current = new ArrayList<IBodyElement>();
        boolean closed = false;
        for (IBodyElement element : doc.getBodyElements()) {
            current.add(element);
            if (element instanceof XWPFParagraph paragraph && WordExportService.paragraphHasSectPr(paragraph)) {
                sections.add(current);
                current = new ArrayList<IBodyElement>();
                closed = true;
            } else {
                closed = false;
            }
        }
        if (!closed) {
            sections.add(current);
        } else if (doc.getDocument().getBody().isSetSectPr()) {
            sections.add(new ArrayList<IBodyElement>());
        }
        return sections;
    }

    private static boolean isBlankSection(List<IBodyElement> elements) {
        for (IBodyElement element : elements) {
            if (element instanceof XWPFTable) {
                return false;
            }
            if (element instanceof XWPFParagraph paragraph && !WordExportService.paragraphText(paragraph).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private static String paragraphText(XWPFParagraph paragraph) {
        String text = paragraph.getText();
        if (text == null) {
            return "";
        }
        return text.replace('\u00a0', ' ').trim();
    }

    private static final class SectionFact {
        private final int pages;
        private final int lastLength;

        private SectionFact(int pages, int lastLength) {
            this.pages = pages;
            this.lastLength = lastLength;
        }
    }

    private static List<SectionFact> measureSections(Path file) {
        ArrayList<SectionFact> facts = new ArrayList<SectionFact>();
        if (WordExportService.wordExecutable() == null || WordExportService.powershell32() == null || file == null || !Files.isRegularFile(file)) {
            return facts;
        }
        Path dir = null;
        try {
            dir = Files.createTempDirectory("tpl-fit-");
            Path script = dir.resolve("fit.ps1");
            Path report = dir.resolve("sections.txt");
            Files.writeString(script, WordExportService.sectionMeasureScript(), StandardCharsets.UTF_8);
            Process process = new ProcessBuilder(
                    WordExportService.powershell32().toString(),
                    "-STA", "-NoProfile", "-ExecutionPolicy", "Bypass", "-File", script.toString(),
                    file.toAbsolutePath().toString(), report.toAbsolutePath().toString())
                    .redirectErrorStream(true)
                    .start();
            if (!process.waitFor(90, java.util.concurrent.TimeUnit.SECONDS)) {
                process.destroyForcibly();
                return facts;
            }
            if (!Files.isRegularFile(report)) {
                return facts;
            }
            for (String line : Files.readAllLines(report, StandardCharsets.UTF_8)) {
                String[] parts = line.split("\t", 4);
                if (parts.length < 3) {
                    continue;
                }
                try {
                    int pages = Integer.parseInt(parts[1].trim());
                    int length = Integer.parseInt(parts[2].trim());
                    if (pages > 0) {
                        facts.add(new SectionFact(pages, Math.max(length, 0)));
                    }
                }
                catch (NumberFormatException ex) {
                    // dòng không phải số đo
                }
            }
        }
        catch (Exception ex) {
            facts.clear();
        }
        finally {
            if (dir != null) {
                try {
                    Files.walk(dir).sorted(Comparator.reverseOrder()).forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        }
                        catch (IOException ex) {
                            // thư mục tạm, bỏ qua
                        }
                    });
                }
                catch (IOException ex) {
                    // thư mục tạm, bỏ qua
                }
            }
        }
        return facts;
    }

    private static String sectionMeasureScript() {
        return """
                param([string]$DocPath, [string]$Report)
                $ErrorActionPreference = "Stop"
                Add-Type @"
                using System;
                using System.Runtime.InteropServices;
                public class WordFitAcc {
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
                $exe = "C:\\Program Files (x86)\\Microsoft Office\\root\\Office16\\WINWORD.EXE"
                if (-not (Test-Path -LiteralPath $exe)) { $exe = "C:\\Program Files\\Microsoft Office\\root\\Office16\\WINWORD.EXE" }
                $proc = Start-Process -FilePath $exe -ArgumentList "/a" -WindowStyle Minimized -PassThru
                $word = $null
                try {
                  $deadline = (Get-Date).AddSeconds(20)
                  while ((Get-Date) -lt $deadline) {
                    $proc.Refresh()
                    if ($proc.MainWindowHandle -ne [IntPtr]::Zero) { break }
                    Start-Sleep -Milliseconds 400
                  }
                  $wwg = [WordFitAcc]::Child([WordFitAcc]::Child([WordFitAcc]::Child($proc.MainWindowHandle, "_WwF"), "_WwB"), "_WwG")
                  $word = ([WordFitAcc]::Obj($wwg)).Application
                  $word.DisplayAlerts = 0
                  $word.Visible = $false
                  $word.ScreenUpdating = $false
                  $ascii = Join-Path $env:TEMP "fit-measure.docx"
                  Copy-Item -LiteralPath $DocPath -Destination $ascii -Force
                  $doc = $word.Documents.Open($ascii, $false, $true, $false)
                  $n = $doc.Sections.Count
                  $lines = New-Object System.Collections.Generic.List[string]
                  for ($i = 1; $i -le $n; $i++) {
                    $sec = $doc.Sections.Item($i)
                    $start = [int]$sec.Range.Start
                    $end = [int]$sec.Range.End
                    $word.Selection.SetRange($start, $start)
                    $startPage = [int]$word.Selection.Information(3)
                    if ($end -gt $start) { $word.Selection.SetRange($end - 1, $end - 1) } else { $word.Selection.SetRange($start, $start) }
                    $endPage = [int]$word.Selection.Information(3)
                    $pages = $endPage - $startPage + 1
                    if ($pages -lt 1) { $pages = 1 }
                    $goto = $doc.GoTo(1, 1, $endPage)
                    $from = [Math]::Max([int]$goto.Start, $start)
                    $text = ($doc.Range($from, $end).Text -replace "[\\r\\n\\t\\a\\f]+", " ").Trim()
                    $lines.Add(("{0}`t{1}`t{2}`t{3}" -f $i, $pages, $text.Length, $text))
                  }
                  [System.IO.File]::WriteAllLines($Report, $lines, (New-Object System.Text.UTF8Encoding $false))
                  $doc.Close($false)
                }
                finally {
                  if ($word -ne $null) { try { $word.Quit() } catch {} }
                  Start-Sleep -Milliseconds 300
                  if (-not $proc.HasExited) { Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue }
                }
                """;
    }

    private static Path findTongTemplate(Path inputFolder) throws IOException {
        if (inputFolder == null || !Files.isDirectory(inputFolder)) {
            return null;
        }
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(inputFolder, "*.docx");){
            for (Path input : stream) {
                String name = input.getFileName().toString();
                if (!name.startsWith("~$") && WordExportService.isTongHopFile(name)) {
                    return input;
                }
            }
        }
        return null;
    }

    /** Đánh dấu đầu mỗi bản trong mẫu tổng để lúc điền biết báo giá, hợp đồng hay giao nhận. */
    private static void insertTongMarker(XWPFDocument doc, String marker) {
        if (doc == null || marker == null || marker.isEmpty()) {
            return;
        }
        CTP paragraph = doc.getDocument().getBody().insertNewP(0);
        paragraph.addNewR().addNewT().setStringValue(marker);
    }

    private static String tongMarker(Path file) {
        if (file == null) {
            return null;
        }
        String name = file.getFileName().toString();
        for (ExportDoc type : PRINT_ORDER) {
            if (type.matchesFileName(name)) {
                return "{{TONG:" + type.name() + "}}";
            }
        }
        return null;
    }

    private static final Pattern TONG_MARKER = Pattern.compile("\\{\\{TONG:([A-Z0-9_]+)\\}\\}");

    private static final class TongRegion {
        private final String key;
        private final ArrayList<IBodyElement> elements = new ArrayList<IBodyElement>();

        private TongRegion(String key) {
            this.key = key;
        }
    }

    private void fillTongRegions(XWPFDocument doc, List<LineItem> rows, ContractInfo info) {
        ArrayList<TongRegion> regions = new ArrayList<TongRegion>();
        ArrayList<XWPFParagraph> markers = new ArrayList<XWPFParagraph>();
        TongRegion current = null;
        for (IBodyElement element : doc.getBodyElements()) {
            if (element instanceof XWPFParagraph paragraph) {
                String key = WordExportService.tongKey(paragraph.getText());
                if (key != null) {
                    current = new TongRegion(key);
                    regions.add(current);
                    markers.add(paragraph);
                    continue;
                }
            }
            if (current != null) {
                current.elements.add(element);
            }
        }
        if (regions.isEmpty()) {
            this.splitPrintedCopies(doc, regions);
        }
        for (TongRegion region : regions) {
            this.fillTongRegion(doc, region, rows, info);
        }
        for (int i = markers.size() - 1; i >= 0; --i) {
            XWPFParagraph marker = markers.get(i);
            if (WordExportService.paragraphHasSectPr(marker)) {
                continue;
            }
            int pos = doc.getPosOfParagraph(marker);
            if (pos >= 0) {
                doc.removeBodyElement(pos);
            }
        }
    }

    /** File tổng không có dấu {{TONG:...}} thì cắt theo tiêu đề, đúng thứ tự và số bản in. */
    private void splitPrintedCopies(XWPFDocument doc, List<TongRegion> regions) {
        String[] keys = WordExportService.tongCopyKeys();
        if (keys.length == 0) {
            return;
        }
        int next = 1;
        TongRegion current = new TongRegion(keys[0]);
        regions.add(current);
        for (IBodyElement element : doc.getBodyElements()) {
            if (next < keys.length && element instanceof XWPFParagraph paragraph && WordExportService.startsTongCopy(paragraph.getText(), keys[next])) {
                current = new TongRegion(keys[next]);
                regions.add(current);
                next++;
            }
            current.elements.add(element);
        }
    }

    private static String[] tongCopyKeys() {
        ArrayList<String> keys = new ArrayList<String>();
        for (ExportDoc type : PRINT_ORDER) {
            int copies = WordExportService.printCopies(type);
            for (int copy = 0; copy < copies; ++copy) {
                keys.add(type.name());
            }
        }
        return keys.toArray(new String[0]);
    }

    private static boolean startsTongCopy(String text, String key) {
        if (text == null || key == null) {
            return false;
        }
        String title = text.replace('\u00a0', ' ').replaceAll("\\s+", " ").trim();
        if (title.isEmpty()) {
            return false;
        }
        return switch (key) {
            case "HOP_DONG" -> title.equals("HỢP ĐỒNG");
            case "NT_BG" -> title.startsWith("BIÊN BẢN NGHIỆM THU");
            case "THANH_LY" -> title.startsWith("BIÊN BẢN THANH LÝ");
            case "BBGN", "BAO_PHAT" -> title.startsWith("BIÊN BẢN GIAO NHẬN");
            case "MAU_08A" -> title.startsWith("BẢNG XÁC ĐỊNH GIÁ TRỊ KHỐI LƯỢNG") || title.toLowerCase(Locale.ROOT).contains("08a");
            case "DOI_CHIEU" -> title.contains("ĐỐI CHIẾU CÔNG NỢ");
            case "BAO_GIA_1" -> title.startsWith("BẢNG BÁO GIÁ");
            case "BAO_GIA_2" -> title.startsWith("BẢN CHÀO GIÁ");
            case "BAO_GIA_CUNG" -> title.startsWith("BẢNG CHÀO GIÁ");
            default -> false;
        };
    }

    private static String tongKey(String text) {
        if (text == null) {
            return null;
        }
        Matcher matcher = TONG_MARKER.matcher(text.replace('\u00a0', ' ').trim());
        if (!matcher.find()) {
            return null;
        }
        return matcher.group(1);
    }

    private void fillTongRegion(XWPFDocument doc, TongRegion region, List<LineItem> rows, ContractInfo info) {
        boolean omitPrices = "BAO_PHAT".equals(region.key);
        boolean hardcoded = "BAO_GIA_1".equals(region.key) || "BAO_GIA_2".equals(region.key);
        boolean cungUng = "BAO_GIA_CUNG".equals(region.key);
        long bump = "BAO_GIA_1".equals(region.key) ? 5000L : "BAO_GIA_2".equals(region.key) ? 10000L : 0L;
        List<LineItem> regionRows = bump > 0L ? WordExportService.quoteRows(rows, bump) : rows;
        long grand = regionRows.stream().mapToLong(item -> NumberUtil.parseAmount(item.total())).sum();
        String totalNumber = NumberUtil.formatDot(grand);
        String totalText = MoneyWords.toWords(grand);
        Map<String, String> placeholders = this.buildPlaceholders(info, totalNumber, totalText);
        ArrayList<XWPFParagraph> empty = new ArrayList<XWPFParagraph>();
        XWPFParagraph placeholder = null;
        XWPFTable firstTable = null;
        for (IBodyElement element : region.elements) {
            if (element instanceof XWPFParagraph paragraph) {
                String text = paragraph.getText();
                if (placeholder == null && text != null && text.contains("{{TABLE_PLACEHOLDER}}")) {
                    placeholder = paragraph;
                }
                if (this.replaceInParagraph(paragraph, placeholders)) {
                    empty.add(paragraph);
                }
                continue;
            }
            if (element instanceof XWPFTable table) {
                if (firstTable == null) {
                    firstTable = table;
                }
                this.replaceInTable(table, placeholders);
            }
        }
        for (XWPFParagraph paragraph : empty) {
            if (paragraph == placeholder || WordExportService.paragraphHasSectPr(paragraph)) {
                continue;
            }
            int pos = doc.getPosOfParagraph(paragraph);
            if (pos >= 0) {
                doc.removeBodyElement(pos);
            }
        }
        if (placeholder != null) {
            XWPFTable created = this.insertTableAt(doc, placeholder, regionRows, totalNumber, omitPrices);
            if (cungUng && created != null) {
                this.applyCungUngLayout(created);
            }
            return;
        }
        if (hardcoded && firstTable != null) {
            this.fillHardcodedQuoteTable(firstTable, regionRows, totalNumber);
        }
    }

    private void replaceInTable(XWPFTable table, Map<String, String> placeholders) {
        for (XWPFTableRow row : table.getRows()) {
            for (XWPFTableCell cell : row.getTableCells()) {
                for (XWPFParagraph paragraph : cell.getParagraphs()) {
                    this.replaceInParagraph(paragraph, placeholders);
                }
                for (XWPFTable nested : cell.getTables()) {
                    this.replaceInTable(nested, placeholders);
                }
            }
        }
    }

    private static boolean paragraphHasSectPr(XWPFParagraph paragraph) {
        return paragraph != null && paragraph.getCTP().isSetPPr() && paragraph.getCTP().getPPr().isSetSectPr();
    }

    /**
     * Ghép nội dung thật vào cùng một file Word.
     * Hết một bản thì ngắt section để bản sau sang trang mới.
     * Số trang của bản đó bắt đầu lại từ 1. Trang trắng, nếu cần, được chèn riêng sau đó.
     */
    private void appendReport(XWPFDocument dest, XWPFDocument src, String styleKey) throws Exception {
        StyleBundle styles = this.importSourceStyles(dest, src, styleKey);
        HashMap<String, String> relMap = new HashMap<String, String>();
        this.copyDocumentPictures(dest, src, relMap);
        this.copyHeaderFooterParts(dest, src, relMap, styles);
        this.copyExternalRelationships(dest, src, relMap);
        HashMap<String, String> numMap = this.copyNumbering(dest, src);
        WordExportService.restartFirstSection(src);
        CTBody srcBody = src.getDocument().getBody();
        CTBody destBody = dest.getDocument().getBody();
        if (!destBody.isSetSectPr()) {
            destBody.addNewSectPr();
        }
        CTSectPr ending = (CTSectPr)destBody.getSectPr().copy();
        WordExportService.markNextDocumentStartsOnNextPage(ending);
        WordExportService.closeSection(destBody, ending);
        boolean onlyOneSection = WordExportService.sectionProperties(src).size() <= 1;
        CTSectPr incoming = srcBody.isSetSectPr() ? (CTSectPr)srcBody.getSectPr().copy() : CTSectPr.Factory.newInstance();
        if (onlyOneSection) {
            WordExportService.restartPageNumber(incoming);
        }
        String incomingXml = WordExportService.remapIds(incoming.xmlText(), relMap, numMap);
        CTSectPr incomingSect = CTSectPr.Factory.parse(incomingXml);
        this.appendBodyChildren(destBody, srcBody, relMap, numMap, styles);
        destBody.setSectPr(incomingSect);
    }

    /**
     * Mỗi file giữ bộ style riêng. Style trùng tên (Normal, Title) không được lấy của báo giá 2,
     * nếu không giãn dòng và font của hợp đồng sẽ đổi, nội dung bị đẩy sang trang khác.
     */
    private StyleBundle importSourceStyles(XWPFDocument dest, XWPFDocument src, String styleKey) throws Exception {
        StyleBundle cached = this.styleBundles.get(styleKey);
        if (cached != null) {
            return cached;
        }
        if (src.getStyles() == null) {
            StyleBundle empty = new StyleBundle(new HashMap<String, String>(), null);
            this.styleBundles.put(styleKey, empty);
            return empty;
        }
        XWPFStyles destStyles = dest.getStyles() != null ? dest.getStyles() : dest.createStyles();
        CTStyles live = WordExportService.liveStyles(src.getStyles());
        HashSet<String> keep = WordExportService.stylesToKeep(src, live);
        String prefix = "k" + (++this.styleBundleSeq);
        HashMap<String, String> ids = new HashMap<String, String>();
        ArrayList<CTStyle> copies = new ArrayList<CTStyle>();
        CTStyle defaultStyle = null;
        if (live != null) {
            for (CTStyle style : live.getStyleList()) {
                String id = style.getStyleId();
                if (id == null || id.isEmpty() || !keep.contains(id)) {
                    continue;
                }
                CTStyle copy = (CTStyle)style.copy();
                WordExportService.clearDefaultFlag(copy);
                WordExportService.markCustomStyle(copy);
                if (copy.isSetRsid()) {
                    copy.unsetRsid();
                }
                if (copy.isSetName() && copy.getName().getVal() != null) {
                    copy.getName().setVal(copy.getName().getVal() + " " + prefix);
                }
                if (WordExportService.isDefaultParagraphStyle(style)) {
                    defaultStyle = copy;
                }
                copies.add(copy);
            }
        }
        WordExportService.alignLinkedStyleNames(copies);
        for (CTStyle copy : copies) {
            String name = copy.isSetName() && copy.getName().getVal() != null ? copy.getName().getVal() : copy.getStyleId();
            String renamed = WordExportService.styleIdFromName(name);
            while (ids.containsValue(renamed)) {
                name = name + "x";
                if (copy.isSetName()) {
                    copy.getName().setVal(name);
                }
                renamed = WordExportService.styleIdFromName(name);
            }
            ids.put(copy.getStyleId(), renamed);
            copy.setStyleId(renamed);
        }
        String defaultParagraphId = defaultStyle == null ? null : defaultStyle.getStyleId();
        for (CTStyle copy : copies) {
            WordExportService.applySourceStyles(copy.getDomNode(), new StyleBundle(ids, null));
        }
        for (CTStyle copy : copies) {
            destStyles.addStyle(new XWPFStyle(copy));
        }
        StyleBundle bundle = new StyleBundle(ids, defaultParagraphId);
        this.styleBundles.put(styleKey, bundle);
        return bundle;
    }

    /** Chỉ chép style đang dùng, kể cả style cha và style ký tự đi kèm. Bỏ style rác kiểu Char Char Char. */
    private static HashSet<String> stylesToKeep(XWPFDocument src, CTStyles live) {
        HashSet<String> keep = new HashSet<String>();
        HashSet<String> known = new HashSet<String>();
        WordExportService.collectUsedStyles(src.getDocument().getBody().getDomNode(), keep);
        for (XWPFHeader header : src.getHeaderList()) {
            WordExportService.collectUsedStyles(header._getHdrFtr().getDomNode(), keep);
        }
        for (XWPFFooter footer : src.getFooterList()) {
            WordExportService.collectUsedStyles(footer._getHdrFtr().getDomNode(), keep);
        }
        if (src.getNumbering() != null) {
            for (XWPFAbstractNum abs : src.getNumbering().getAbstractNums()) {
                WordExportService.collectUsedStyles(abs.getCTAbstractNum().getDomNode(), keep);
            }
            for (XWPFNum num : src.getNumbering().getNums()) {
                WordExportService.collectUsedStyles(num.getCTNum().getDomNode(), keep);
            }
        }
        if (live == null) {
            return keep;
        }
        for (CTStyle style : live.getStyleList()) {
            if (style.getStyleId() != null) {
                known.add(style.getStyleId());
                if (WordExportService.isDefaultParagraphStyle(style)) {
                    keep.add(style.getStyleId());
                }
            }
        }
        boolean grew = true;
        while (grew) {
            grew = false;
            for (CTStyle style : live.getStyleList()) {
                if (style.getStyleId() == null || !keep.contains(style.getStyleId())) {
                    continue;
                }
                grew |= WordExportService.keepStyleRef(style.isSetBasedOn() ? style.getBasedOn().getVal() : null, known, keep);
                grew |= WordExportService.keepStyleRef(style.isSetLink() ? style.getLink().getVal() : null, known, keep);
                grew |= WordExportService.keepStyleRef(style.isSetNext() ? style.getNext().getVal() : null, known, keep);
            }
        }
        return keep;
    }

    private static boolean keepStyleRef(String id, Set<String> known, Set<String> keep) {
        return id != null && known.contains(id) && keep.add(id);
    }

    private static void collectUsedStyles(Node node, Set<String> ids) {
        if (node instanceof Element && (WordExportService.isTag(node, "pStyle") || WordExportService.isTag(node, "rStyle") || WordExportService.isTag(node, "tblStyle"))) {
            String val = WordExportService.attr((Element)node, "val");
            if (val != null) {
                ids.add(val);
            }
        }
        for (Node child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
            WordExportService.collectUsedStyles(child, ids);
        }
    }

    private static boolean isDefaultParagraphStyle(CTStyle style) {
        Element element = WordExportService.styleElement(style);
        if (element == null) {
            return false;
        }
        String type = WordExportService.attr(element, "type");
        String flag = WordExportService.attr(element, "default");
        boolean paragraph = type == null || "paragraph".equals(type);
        return paragraph && ("1".equals(flag) || "true".equals(flag) || "on".equals(flag));
    }

    private static void clearDefaultFlag(CTStyle style) {
        if (style.isSetDefault()) {
            style.unsetDefault();
        }
    }

    /** Word bắt mã style đúng bằng tên sau khi bỏ dấu cách. Lệch mã là file bị báo hỏng. */
    private static String styleIdFromName(String name) {
        StringBuilder id = new StringBuilder();
        for (int i = 0; i < name.length(); ++i) {
            char c = name.charAt(i);
            if (c != ' ' && c != '_') {
                id.append(c);
            }
        }
        return id.length() == 0 ? "Style" : id.toString();
    }

    /** Style đổi mã không còn là style có sẵn của Word. Thiếu cờ này thì Word báo lỗi Styles. */
    private static void markCustomStyle(CTStyle style) {
        if (!style.isSetCustomStyle()) {
            style.setCustomStyle("1");
        }
    }

    /** Style ký tự gắn với style đoạn phải tên đúng dạng "Tên đoạn Char". */
    private static void alignLinkedStyleNames(List<CTStyle> styles) {
        HashMap<String, CTStyle> byId = new HashMap<String, CTStyle>();
        for (CTStyle style : styles) {
            if (style.getStyleId() != null) {
                byId.put(style.getStyleId(), style);
            }
        }
        for (CTStyle style : styles) {
            if (!WordExportService.isParagraphStyle(style) || !style.isSetLink() || style.getLink().getVal() == null || !style.isSetName() || style.getName().getVal() == null) {
                continue;
            }
            CTStyle linked = byId.get(style.getLink().getVal());
            if (linked == null || !linked.isSetName() || !"character".equals(WordExportService.styleType(linked))) {
                continue;
            }
            linked.getName().setVal(style.getName().getVal() + " Char");
        }
    }

    private static boolean isParagraphStyle(CTStyle style) {
        return "paragraph".equals(WordExportService.styleType(style));
    }

    private static String styleType(CTStyle style) {
        if (!style.isSetType() || style.getType() == null) {
            return "";
        }
        return style.getType().toString();
    }

    private static Element styleElement(CTStyle style) {
        Node node = style.getDomNode();
        if (node instanceof Element) {
            return (Element)node;
        }
        for (Node child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child instanceof Element) {
                return (Element)child;
            }
        }
        return null;
    }

    /** Đọc danh sách style đang mở. Parse lại file XML thì XmlBeans trả về 0 style. */
    private static CTStyles liveStyles(XWPFStyles styles) throws Exception {
        java.lang.reflect.Field field = XWPFStyles.class.getDeclaredField("ctStyles");
        field.setAccessible(true);
        return (CTStyles)field.get(styles);
    }

    private void copyDocumentPictures(XWPFDocument dest, XWPFDocument src, Map<String, String> relMap) throws Exception {
        for (XWPFPictureData picture : src.getAllPictures()) {
            String oldId = src.getRelationId(picture);
            if (oldId == null) {
                continue;
            }
            relMap.put(oldId, dest.addPictureData(picture.getData(), picture.getPictureType()));
        }
    }

    private void copyHeaderFooterParts(XWPFDocument dest, XWPFDocument src, Map<String, String> relMap, StyleBundle styles) throws Exception {
        for (XWPFHeader header : src.getHeaderList()) {
            String oldId = src.getRelationId(header);
            if (oldId == null) {
                continue;
            }
            relMap.put(oldId, this.cloneHeaderFooter(dest, header, true, styles));
        }
        for (XWPFFooter footer : src.getFooterList()) {
            String oldId = src.getRelationId(footer);
            if (oldId == null) {
                continue;
            }
            relMap.put(oldId, this.cloneHeaderFooter(dest, footer, false, styles));
        }
    }

    private String cloneHeaderFooter(XWPFDocument dest, XWPFHeaderFooter source, boolean header, StyleBundle styles) throws Exception {
        HashMap<String, String> local = new HashMap<String, String>();
        XWPFHeaderFooter created = (XWPFHeaderFooter)dest.createRelationship(header ? XWPFRelation.HEADER : XWPFRelation.FOOTER, XWPFFactory.getInstance(), WordExportService.freePartIndex(dest, header ? "header" : "footer"));
        for (XWPFPictureData picture : source.getAllPictures()) {
            String oldId = source.getRelationId(picture);
            if (oldId == null) {
                continue;
            }
            local.put(oldId, created.addPictureData(picture.getData(), picture.getPictureType()));
        }
        this.copyExternalRelationships(created, source, local);
        String xml = WordExportService.remapIds(source._getHdrFtr().xmlText(), local, null);
        created.setHeaderFooter(CTHdrFtr.Factory.parse(xml));
        this.uniquifyNode(created._getHdrFtr().getDomNode(), new HashMap<String, String>());
        WordExportService.applySourceStyles(created._getHdrFtr().getDomNode(), styles);
        return dest.getRelationId(created);
    }

    private void copyExternalRelationships(org.apache.poi.ooxml.POIXMLDocumentPart target, org.apache.poi.ooxml.POIXMLDocumentPart source, Map<String, String> relMap) throws Exception {
        for (PackageRelationship rel : source.getPackagePart().getRelationships()) {
            if (rel.getTargetMode() != TargetMode.EXTERNAL) {
                continue;
            }
            PackageRelationship created = target.getPackagePart().addRelationship(rel.getTargetURI(), TargetMode.EXTERNAL, rel.getRelationshipType());
            relMap.put(rel.getId(), created.getId());
        }
    }

    private HashMap<String, String> copyNumbering(XWPFDocument dest, XWPFDocument src) {
        HashMap<String, String> numMap = new HashMap<String, String>();
        XWPFNumbering srcNumbering = src.getNumbering();
        if (srcNumbering == null) {
            return numMap;
        }
        XWPFNumbering destNumbering = dest.getNumbering() != null ? dest.getNumbering() : dest.createNumbering();
        HashMap<BigInteger, BigInteger> abstractIds = new HashMap<BigInteger, BigInteger>();
        BigInteger nextAbs = WordExportService.nextAbstractId(destNumbering);
        for (XWPFAbstractNum abs : srcNumbering.getAbstractNums()) {
            CTAbstractNum copy = (CTAbstractNum)abs.getCTAbstractNum().copy();
            BigInteger oldId = copy.getAbstractNumId();
            copy.setAbstractNumId(nextAbs);
            WordExportService.dropPictureBulletRefs(copy);
            this.uniqueNsid(copy);
            destNumbering.addAbstractNum(new XWPFAbstractNum(copy, destNumbering));
            this.forceLastAbstractId(destNumbering, nextAbs);
            if (oldId != null) {
                abstractIds.put(oldId, nextAbs);
            }
            nextAbs = nextAbs.add(BigInteger.ONE);
        }
        for (XWPFNum num : srcNumbering.getNums()) {
            CTNum copy = (CTNum)num.getCTNum().copy();
            BigInteger oldNumId = copy.getNumId();
            if (copy.getAbstractNumId() != null && copy.getAbstractNumId().getVal() != null && abstractIds.containsKey(copy.getAbstractNumId().getVal())) {
                copy.getAbstractNumId().setVal(abstractIds.get(copy.getAbstractNumId().getVal()));
            }
            BigInteger newNumId = WordExportService.nextNumId(destNumbering);
            copy.setNumId(newNumId);
            destNumbering.addNum(new XWPFNum(copy, destNumbering));
            BigInteger stored = WordExportService.forceLastNumId(destNumbering, newNumId);
            if (oldNumId != null && stored != null) {
                numMap.put(oldNumId.toString(), stored.toString());
            }
        }
        return numMap;
    }

    private static BigInteger nextAbstractId(XWPFNumbering numbering) {
        BigInteger next = BigInteger.ZERO;
        for (XWPFAbstractNum existing : numbering.getAbstractNums()) {
            BigInteger id = existing.getCTAbstractNum().getAbstractNumId();
            if (id != null && id.compareTo(next) >= 0) {
                next = id.add(BigInteger.ONE);
            }
        }
        return next;
    }

    private void forceLastAbstractId(XWPFNumbering numbering, BigInteger id) {
        List<XWPFAbstractNum> all = numbering.getAbstractNums();
        if (all.isEmpty()) {
            return;
        }
        CTAbstractNum live = all.get(all.size() - 1).getCTAbstractNum();
        live.setAbstractNumId(id);
        this.uniqueNsid(live);
    }

    private static BigInteger forceLastNumId(XWPFNumbering numbering, BigInteger id) {
        List<XWPFNum> all = numbering.getNums();
        if (all.isEmpty()) {
            return id;
        }
        CTNum live = all.get(all.size() - 1).getCTNum();
        live.setNumId(id);
        if (live.getAbstractNumId() != null) {
            return live.getNumId();
        }
        return id;
    }

    /**
     * Mức danh sách trỏ tới ảnh bullet (lvlPicBulletId) nhưng ảnh đó nằm ở numbering.xml.rels,
     * không được chép theo abstractNum. Word coi tham chiếu hụt là file hỏng.
     * Giữ ký tự bullet trong lvlText.
     */
    private static void dropPictureBulletRefs(CTAbstractNum abs) {
        Node node = abs.getDomNode();
        if (node != null) {
            WordExportService.dropPictureBulletRefs(node);
        }
    }

    private static void dropPictureBulletRefs(Node node) {
        Node child = node.getFirstChild();
        while (child != null) {
            Node next = child.getNextSibling();
            if (child.getNodeType() == Node.ELEMENT_NODE && "lvlPicBulletId".equals(child.getLocalName())) {
                node.removeChild(child);
            } else {
                WordExportService.dropPictureBulletRefs(child);
            }
            child = next;
        }
    }

    private void uniqueNsid(CTAbstractNum abs) {
        Node node = abs.getDomNode();
        if (node == null) {
            return;
        }
        for (Node child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child.getNodeType() != Node.ELEMENT_NODE || !"nsid".equals(child.getLocalName())) {
                continue;
            }
            Element el = (Element)child;
            Attr val = el.getAttributeNodeNS(WordExportService.W_NS, "val");
            if (val != null) {
                val.setValue(String.format("%08X", this.nextNsid++ & 0x7FFFFFFF));
            }
            return;
        }
    }

    private static BigInteger nextNumId(XWPFNumbering numbering) {
        BigInteger next = BigInteger.ONE;
        for (XWPFNum existing : numbering.getNums()) {
            BigInteger id = existing.getCTNum().getNumId();
            if (id != null && id.compareTo(next) >= 0) {
                next = id.add(BigInteger.ONE);
            }
        }
        return next;
    }

    private static void restartFirstSection(XWPFDocument doc) {
        List<CTSectPr> sections = WordExportService.sectionProperties(doc);
        if (!sections.isEmpty()) {
            WordExportService.restartPageNumber(sections.get(0));
        }
    }

    private static void restartPageNumber(CTSectPr sect) {
        CTPageNumber numbering = sect.isSetPgNumType() ? sect.getPgNumType() : sect.addNewPgNumType();
        numbering.setStart(BigInteger.ONE);
    }

    private static void markNextDocumentStartsOnNextPage(CTSectPr sect) {
        CTSectType mark = sect.isSetType() ? sect.getType() : sect.addNewType();
        mark.setVal(STSectionMark.NEXT_PAGE);
    }

    private static final String W_NS = "http://schemas.openxmlformats.org/wordprocessingml/2006/main";
    private static final String R_NS = "http://schemas.openxmlformats.org/officeDocument/2006/relationships";

    /** Chép từng thẻ thật (đoạn, bảng, ảnh). Không parse lại thành xml-fragment và không lồng w:body. */
    private void appendBodyChildren(CTBody dest, CTBody src, Map<String, String> relMap, Map<String, String> numMap, StyleBundle styles) {
        Node destNode = dest.getDomNode();
        org.w3c.dom.Document destDoc = destNode.getOwnerDocument();
        HashMap<String, String> bookmarks = new HashMap<String, String>();
        Node child = src.getDomNode().getFirstChild();
        while (child != null) {
            Node next = child.getNextSibling();
            if (!WordExportService.isBodySectPr(child)) {
                Node copy = destDoc.importNode(child, true);
                WordExportService.remapNode(copy, relMap, numMap);
                this.uniquifyNode(copy, bookmarks);
                WordExportService.applySourceStyles(copy, styles);
                destNode.appendChild(copy);
            }
            child = next;
        }
    }

    private void seedIds(XWPFDocument doc) {
        this.nextBookmarkId = 1;
        this.nextShapeId = 1;
        this.usedDrawingIds.clear();
        this.scanIds(doc.getDocument().getBody().getDomNode(), false);
        for (XWPFHeader header : doc.getHeaderList()) {
            this.scanIds(header._getHdrFtr().getDomNode(), false);
        }
        for (XWPFFooter footer : doc.getFooterList()) {
            this.scanIds(footer._getHdrFtr().getDomNode(), false);
        }
    }

    private void uniquifyNode(Node node, Map<String, String> bookmarks) {
        this.drawingIdMap.clear();
        this.scanIds(node, true, bookmarks);
        WordExportService.rewriteShapeTypes(node, this.drawingIdMap);
    }

    private static void rewriteShapeTypes(Node node, Map<String, String> renamed) {
        if (renamed.isEmpty()) {
            return;
        }
        if (node.getNodeType() == Node.ELEMENT_NODE) {
            Element el = (Element)node;
            Attr type = el.getAttributeNode("type");
            if (type != null && type.getValue() != null && type.getValue().startsWith("#")) {
                String neu = renamed.get(type.getValue().substring(1));
                if (neu != null) {
                    type.setValue("#" + neu);
                }
            }
        }
        for (Node child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
            WordExportService.rewriteShapeTypes(child, renamed);
        }
    }

    private void scanIds(Node node, boolean assign) {
        this.scanIds(node, assign, null);
    }

    private void scanIds(Node node, boolean assign, Map<String, String> bookmarks) {
        if (node.getNodeType() == Node.ELEMENT_NODE) {
            Element el = (Element)node;
            String local = el.getLocalName();
            if ("bookmarkStart".equals(local) || "bookmarkEnd".equals(local)) {
                Attr id = el.getAttributeNodeNS(WordExportService.W_NS, "id");
                if (id != null) {
                    int value = WordExportService.parseId(id.getValue());
                    if (assign && bookmarks != null) {
                        String neu = bookmarks.get(id.getValue());
                        if (neu == null) {
                            neu = Integer.toString(this.nextBookmarkId++);
                            bookmarks.put(id.getValue(), neu);
                        }
                        id.setValue(neu);
                    } else if (value >= this.nextBookmarkId) {
                        this.nextBookmarkId = value + 1;
                    }
                }
            } else if ("shapetype".equals(local) || "shape".equals(local)) {
                Attr id = el.getAttributeNode("id");
                if (id != null && id.getValue() != null && !id.getValue().isEmpty()) {
                    String value = id.getValue();
                    if (assign) {
                        if (this.usedDrawingIds.contains(value)) {
                            String neu = value + "x" + this.nextShapeId++;
                            if ("shapetype".equals(local)) {
                                this.drawingIdMap.put(value, neu);
                            }
                            id.setValue(neu);
                            this.usedDrawingIds.add(neu);
                        } else {
                            this.usedDrawingIds.add(value);
                        }
                    } else {
                        this.usedDrawingIds.add(value);
                    }
                }
            } else if ("docPr".equals(local) || "cNvPr".equals(local)) {
                Attr id = el.getAttributeNode("id");
                if (id != null) {
                    int value = WordExportService.parseId(id.getValue());
                    if (assign && value >= 0) {
                        id.setValue(Integer.toString(this.nextShapeId++));
                    } else if (value >= this.nextShapeId) {
                        this.nextShapeId = value + 1;
                    }
                }
            }
        }
        for (Node next = node.getFirstChild(); next != null; next = next.getNextSibling()) {
            this.scanIds(next, assign, bookmarks);
        }
    }

    private void repairDocumentTables(XWPFDocument doc) {
        this.repairTables(doc.getDocument().getBody().getDomNode());
        WordExportService.normalizeRunProperties(doc.getDocument().getBody().getDomNode());
        WordExportService.cleanMergedPart(doc.getDocument().getBody().getDomNode());
        for (org.apache.poi.ooxml.POIXMLDocumentPart rel : doc.getRelations()) {
            if (rel instanceof XWPFHeaderFooter) {
                Node part = ((XWPFHeaderFooter)rel)._getHdrFtr().getDomNode();
                this.repairTables(part);
                WordExportService.normalizeRunProperties(part);
                WordExportService.cleanMergedPart(part);
            }
        }
    }

    /** Bookmark _GoBack trùng tên và bookmarkEnd mồ côi làm Word báo file hỏng. */
    private static void cleanMergedPart(Node node) {
        WordExportService.stripBookmarks(node);
        WordExportService.orderSectionReferences(node);
    }

    private static void stripBookmarks(Node node) {
        Node child = node.getFirstChild();
        while (child != null) {
            Node next = child.getNextSibling();
            if (WordExportService.isTag(child, "bookmarkStart") || WordExportService.isTag(child, "bookmarkEnd")) {
                node.removeChild(child);
            } else {
                WordExportService.stripBookmarks(child);
            }
            child = next;
        }
    }

    private static void orderSectionReferences(Node node) {
        if (WordExportService.isTag(node, "sectPr")) {
            WordExportService.orderHeaderFooter(node);
        }
        Node child = node.getFirstChild();
        while (child != null) {
            Node next = child.getNextSibling();
            WordExportService.orderSectionReferences(child);
            child = next;
        }
    }

    /** w:headerReference phải đứng trước w:footerReference. */
    private static void orderHeaderFooter(Node sect) {
        ArrayList<Node> headers = new ArrayList<Node>();
        ArrayList<Node> footers = new ArrayList<Node>();
        boolean seenHeader = false;
        boolean footerBeforeHeader = false;
        for (Node child = sect.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (WordExportService.isTag(child, "headerReference")) {
                headers.add(child);
                seenHeader = true;
            } else if (WordExportService.isTag(child, "footerReference")) {
                footers.add(child);
                if (!seenHeader) {
                    footerBeforeHeader = true;
                }
            }
        }
        if (!footerBeforeHeader || headers.isEmpty()) {
            return;
        }
        Node anchor = null;
        for (Node child = sect.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (!WordExportService.isTag(child, "headerReference") && !WordExportService.isTag(child, "footerReference")) {
                anchor = child;
                break;
            }
        }
        for (Node header : headers) {
            sect.removeChild(header);
        }
        for (Node footer : footers) {
            sect.removeChild(footer);
        }
        for (Node header : headers) {
            if (anchor != null) {
                sect.insertBefore(header, anchor);
            } else {
                sect.appendChild(header);
            }
        }
        for (Node footer : footers) {
            if (anchor != null) {
                sect.insertBefore(footer, anchor);
            } else {
                sect.appendChild(footer);
            }
        }
    }

    /** Word bắt buộc w:b đứng trước w:sz. POI ghi theo thứ tự gọi, nên file bị báo lỗi. */
    private static final String[] RPR_ORDER = new String[] {
        "rStyle", "rFonts", "b", "bCs", "i", "iCs", "caps", "smallCaps", "strike", "dstrike",
        "outline", "shadow", "emboss", "imprint", "noProof", "snapToGrid", "vanish", "webHidden",
        "color", "spacing", "w", "kern", "position", "sz", "szCs", "highlight", "u", "effect",
        "bdr", "shd", "fitText", "vertAlign", "rtl", "cs", "em", "lang", "eastAsianLayout", "specVanish", "oMath"
    };

    private static void normalizeRunProperties(Node node) {
        if (WordExportService.isTag(node, "rPr") && node instanceof Element) {
            WordExportService.reorderRunProperties((Element)node);
        }
        Node child = node.getFirstChild();
        while (child != null) {
            Node next = child.getNextSibling();
            WordExportService.normalizeRunProperties(child);
            child = next;
        }
    }

    private static void reorderRunProperties(Element rPr) {
        ArrayList<Element> elements = new ArrayList<Element>();
        for (Node child = rPr.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child instanceof Element) {
                elements.add((Element)child);
            }
        }
        if (elements.size() < 2) {
            return;
        }
        elements.sort((a, b) -> Integer.compare(WordExportService.runPropertyRank(a), WordExportService.runPropertyRank(b)));
        for (Element element : elements) {
            rPr.appendChild(element);
        }
    }

    private static int runPropertyRank(Element element) {
        String local = element.getLocalName();
        for (int i = 0; i < WordExportService.RPR_ORDER.length; i++) {
            if (WordExportService.RPR_ORDER[i].equals(local)) {
                return i;
            }
        }
        return WordExportService.RPR_ORDER.length;
    }

    private void repairTables(Node root) {
        ArrayList<Element> tables = new ArrayList<Element>();
        WordExportService.collectElements(root, "tbl", tables);
        for (int i = tables.size() - 1; i >= 0; --i) {
            WordExportService.dropEmptyTable(tables.get(i));
        }
        tables.clear();
        WordExportService.collectElements(root, "tbl", tables);
        for (Element table : tables) {
            if (table.getParentNode() == null) {
                continue;
            }
            WordExportService.ensureTableGrid(table);
            WordExportService.completeTableBorders(table);
            WordExportService.completeFloatingTable(table);
        }
    }

    private static void collectElements(Node node, String local, List<Element> out) {
        if (node.getNodeType() == Node.ELEMENT_NODE && local.equals(node.getLocalName())) {
            out.add((Element)node);
        }
        for (Node child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
            WordExportService.collectElements(child, local, out);
        }
    }

    private static void dropEmptyTable(Element table) {
        if (table.getParentNode() == null || WordExportService.hasChild(table, "tr")) {
            return;
        }
        Node parent = table.getParentNode();
        Node child = table.getFirstChild();
        while (child != null) {
            Node next = child.getNextSibling();
            if (child.getNodeType() == Node.ELEMENT_NODE) {
                String local = child.getLocalName();
                if (!"tblPr".equals(local) && !"tblGrid".equals(local)) {
                    parent.insertBefore(child, table);
                }
            }
            child = next;
        }
        parent.removeChild(table);
    }

    private static void ensureTableGrid(Element table) {
        int columns = WordExportService.columnCount(table);
        if (columns <= 0) {
            return;
        }
        Element grid = WordExportService.child(table, "tblGrid");
        int existing = grid == null ? 0 : WordExportService.countChildren(grid, "gridCol");
        if (grid != null && existing == columns) {
            return;
        }
        org.w3c.dom.Document document = table.getOwnerDocument();
        if (grid == null) {
            grid = document.createElementNS(WordExportService.W_NS, "w:tblGrid");
            Element props = WordExportService.child(table, "tblPr");
            if (props != null && props.getNextSibling() != null) {
                table.insertBefore(grid, props.getNextSibling());
            } else if (props != null) {
                table.appendChild(grid);
            } else if (table.getFirstChild() != null) {
                table.insertBefore(grid, table.getFirstChild());
            } else {
                table.appendChild(grid);
            }
        }
        while (grid.getFirstChild() != null) {
            grid.removeChild(grid.getFirstChild());
        }
        int[] widths = WordExportService.columnWidths(table, columns);
        for (int width : widths) {
            Element col = document.createElementNS(WordExportService.W_NS, "w:gridCol");
            col.setAttributeNS(WordExportService.W_NS, "w:w", Integer.toString(Math.max(width, 1)));
            grid.appendChild(col);
        }
    }

    private static int columnCount(Element table) {
        int max = 0;
        for (Node row = table.getFirstChild(); row != null; row = row.getNextSibling()) {
            if (row.getNodeType() != Node.ELEMENT_NODE || !"tr".equals(row.getLocalName())) {
                continue;
            }
            int span = 0;
            for (Node cell = row.getFirstChild(); cell != null; cell = cell.getNextSibling()) {
                if (cell.getNodeType() == Node.ELEMENT_NODE && "tc".equals(cell.getLocalName())) {
                    span += WordExportService.gridSpan((Element)cell);
                }
            }
            if (span > max) {
                max = span;
            }
        }
        return max;
    }

    private static int[] columnWidths(Element table, int columns) {
        int[] widths = new int[columns];
        for (int i = 0; i < columns; ++i) {
            widths[i] = 1000;
        }
        for (Node row = table.getFirstChild(); row != null; row = row.getNextSibling()) {
            if (row.getNodeType() != Node.ELEMENT_NODE || !"tr".equals(row.getLocalName())) {
                continue;
            }
            int index = 0;
            for (Node cell = row.getFirstChild(); cell != null && index < columns; cell = cell.getNextSibling()) {
                if (cell.getNodeType() != Node.ELEMENT_NODE || !"tc".equals(cell.getLocalName())) {
                    continue;
                }
                Element tc = (Element)cell;
                int span = WordExportService.gridSpan(tc);
                int total = WordExportService.cellWidth(tc);
                int each = Math.max(1, total / Math.max(span, 1));
                for (int i = 0; i < span && index < columns; ++i) {
                    widths[index++] = each;
                }
            }
            if (index == columns) {
                return widths;
            }
        }
        return widths;
    }

    private static int gridSpan(Element cell) {
        Element props = WordExportService.child(cell, "tcPr");
        Element span = props == null ? null : WordExportService.child(props, "gridSpan");
        int value = WordExportService.parseId(span == null ? null : WordExportService.attr(span, "val"));
        return value > 0 ? value : 1;
    }

    private static int cellWidth(Element cell) {
        Element props = WordExportService.child(cell, "tcPr");
        Element width = props == null ? null : WordExportService.child(props, "tcW");
        int value = WordExportService.parseId(width == null ? null : WordExportService.attr(width, "w"));
        return value > 0 ? value : 1000;
    }

    private static void completeTableBorders(Element table) {
        ArrayList<Element> containers = new ArrayList<Element>();
        WordExportService.collectElements(table, "tblBorders", containers);
        WordExportService.collectElements(table, "tcBorders", containers);
        for (Element container : containers) {
            for (Node node = container.getFirstChild(); node != null; node = node.getNextSibling()) {
                if (node.getNodeType() != Node.ELEMENT_NODE) {
                    continue;
                }
                Element border = (Element)node;
                String val = WordExportService.attr(border, "val");
                if (val == null || val.isEmpty() || "nil".equals(val) || "none".equals(val)) {
                    continue;
                }
                if (WordExportService.attr(border, "sz") == null) {
                    border.setAttributeNS(WordExportService.W_NS, "w:sz", "4");
                }
                if (WordExportService.attr(border, "space") == null) {
                    border.setAttributeNS(WordExportService.W_NS, "w:space", "0");
                }
                if (WordExportService.attr(border, "color") == null) {
                    border.setAttributeNS(WordExportService.W_NS, "w:color", "auto");
                }
            }
        }
    }

    private static void completeFloatingTable(Element table) {
        Element props = WordExportService.child(table, "tblPr");
        Element position = props == null ? null : WordExportService.child(props, "tblpPr");
        if (position == null) {
            return;
        }
        if (WordExportService.attr(position, "horzAnchor") != null && WordExportService.attr(position, "tblpX") == null && WordExportService.attr(position, "tblpXSpec") == null) {
            position.setAttributeNS(WordExportService.W_NS, "w:tblpX", "0");
        }
        if (WordExportService.attr(position, "vertAnchor") != null && WordExportService.attr(position, "tblpY") == null && WordExportService.attr(position, "tblpYSpec") == null) {
            position.setAttributeNS(WordExportService.W_NS, "w:tblpY", "0");
        }
    }

    private static boolean hasChild(Element parent, String local) {
        return WordExportService.child(parent, local) != null;
    }

    private static Element child(Element parent, String local) {
        for (Node node = parent.getFirstChild(); node != null; node = node.getNextSibling()) {
            if (node.getNodeType() == Node.ELEMENT_NODE && local.equals(node.getLocalName())) {
                return (Element)node;
            }
        }
        return null;
    }

    private static int countChildren(Element parent, String local) {
        int count = 0;
        for (Node node = parent.getFirstChild(); node != null; node = node.getNextSibling()) {
            if (node.getNodeType() == Node.ELEMENT_NODE && local.equals(node.getLocalName())) {
                ++count;
            }
        }
        return count;
    }

    private static String attr(Element element, String local) {
        Attr attribute = element.getAttributeNodeNS(WordExportService.W_NS, local);
        if (attribute == null) {
            attribute = element.getAttributeNode(local);
        }
        if (attribute == null) {
            attribute = element.getAttributeNode("w:" + local);
        }
        if (attribute == null || attribute.getValue() == null || attribute.getValue().isEmpty()) {
            return null;
        }
        return attribute.getValue();
    }

    private static int parseId(String raw) {
        if (raw == null || raw.isEmpty()) {
            return -1;
        }
        try {
            return Integer.parseInt(raw);
        }
        catch (NumberFormatException ex) {
            return -1;
        }
    }

    private static boolean isBodySectPr(Node node) {
        return node.getNodeType() == Node.ELEMENT_NODE && "sectPr".equals(node.getLocalName()) && WordExportService.W_NS.equals(node.getNamespaceURI());
    }

    private static void remapNode(Node node, Map<String, String> relMap, Map<String, String> numMap) {
        if (node.getNodeType() == Node.ELEMENT_NODE) {
            Element el = (Element)node;
            WordExportService.remapAttr(el, WordExportService.R_NS, "id", relMap);
            WordExportService.remapAttr(el, WordExportService.R_NS, "embed", relMap);
            WordExportService.remapAttr(el, WordExportService.R_NS, "link", relMap);
            if ("numId".equals(el.getLocalName()) && WordExportService.W_NS.equals(el.getNamespaceURI())) {
                WordExportService.remapAttr(el, WordExportService.W_NS, "val", numMap);
            }
        }
        for (Node next = node.getFirstChild(); next != null; next = next.getNextSibling()) {
            WordExportService.remapNode(next, relMap, numMap);
        }
    }

    private static void remapAttr(Element el, String ns, String local, Map<String, String> map) {
        if (map == null || map.isEmpty() || !el.hasAttributeNS(ns, local)) {
            return;
        }
        Attr attr = el.getAttributeNodeNS(ns, local);
        if (attr == null) {
            return;
        }
        String neu = map.get(attr.getValue());
        if (neu != null) {
            attr.setValue(neu);
        }
    }

    private static String remapIds(String xml, Map<String, String> relMap, Map<String, String> numMap) {
        if (xml == null || xml.isEmpty()) {
            return xml;
        }
        xml = WordExportService.swapAttribute(xml, relMap, "r:id=\"", "\"");
        xml = WordExportService.swapAttribute(xml, relMap, "r:embed=\"", "\"");
        xml = WordExportService.swapAttribute(xml, relMap, "r:link=\"", "\"");
        if (numMap == null || numMap.isEmpty()) {
            return xml;
        }
        ArrayList<String> keys = new ArrayList<String>(numMap.keySet());
        keys.sort((a, b) -> Integer.compare(b.length(), a.length()));
        HashMap<String, String> tokens = new HashMap<String, String>();
        int n = 0;
        for (String key : keys) {
            String token = "NUMTOKEN" + n + "X";
            ++n;
            tokens.put(token, numMap.get(key));
            xml = xml.replaceAll("(<w:numId\\b[^>]*\\bw:val=\")" + Pattern.quote(key) + "(\")", "$1" + token + "$2");
        }
        for (Map.Entry<String, String> entry : tokens.entrySet()) {
            xml = xml.replaceAll("(<w:numId\\b[^>]*\\bw:val=\")" + Pattern.quote(entry.getKey()) + "(\")", "$1" + Matcher.quoteReplacement(entry.getValue()) + "$2");
        }
        return xml;
    }

    private static String swapAttribute(String xml, Map<String, String> map, String before, String after) {
        if (map == null || map.isEmpty()) {
            return xml;
        }
        ArrayList<String> keys = new ArrayList<String>(map.keySet());
        keys.sort((a, b) -> Integer.compare(b.length(), a.length()));
        HashMap<String, String> tokens = new HashMap<String, String>();
        int n = 0;
        for (String key : keys) {
            String token = "RIDTOKEN" + n + "X";
            ++n;
            tokens.put(token, map.get(key));
            xml = xml.replace(before + key + after, before + token + after);
        }
        for (Map.Entry<String, String> entry : tokens.entrySet()) {
            xml = xml.replace(before + entry.getKey() + after, before + entry.getValue() + after);
        }
        return xml;
    }

    private static int freePartIndex(XWPFDocument doc, String kind) throws Exception {
        for (int i = 1; i < 400; ++i) {
            PackagePartName name = PackagingURIHelper.createPartName("/word/" + kind + i + ".xml");
            if (doc.getPackage().getPart(name) == null) {
                return i;
            }
        }
        throw new IOException("Không tạo thêm được " + kind);
    }

    private static List<CTSectPr> sectionProperties(XWPFDocument doc) {
        ArrayList<CTSectPr> sections = new ArrayList<CTSectPr>();
        for (IBodyElement element : doc.getBodyElements()) {
            if (!(element instanceof XWPFParagraph)) {
                continue;
            }
            XWPFParagraph paragraph = (XWPFParagraph)element;
            if (paragraph.getCTP().isSetPPr() && paragraph.getCTP().getPPr().isSetSectPr()) {
                sections.add(paragraph.getCTP().getPPr().getSectPr());
            }
        }
        CTBody body = doc.getDocument().getBody();
        if (body.isSetSectPr()) {
            sections.add(body.getSectPr());
        }
        return sections;
    }

    private static boolean isTongHopFile(String fileName) {
        String n = ExportDoc.strip(fileName);
        return n.startsWith("100.tong");
    }

    /** Thứ tự lắp giấy: báo giá 2 trước, rồi các loại còn lại. Đề nghị thanh toán không vào file tổng. */
    private static final ExportDoc[] PRINT_ORDER = new ExportDoc[]{
        ExportDoc.BAO_GIA_2,
        ExportDoc.HOP_DONG,
        ExportDoc.NT_BG,
        ExportDoc.THANH_LY,
        ExportDoc.BBGN,
        ExportDoc.MAU_08A,
        ExportDoc.DOI_CHIEU,
        ExportDoc.BAO_PHAT,
        ExportDoc.BAO_GIA_1,
        ExportDoc.BAO_GIA_CUNG
    };

    private static int printCopies(ExportDoc type) {
        return switch (type) {
            case HOP_DONG, NT_BG, THANH_LY -> 4;
            case BBGN, BAO_PHAT -> 2;
            default -> 1;
        };
    }

    private static ArrayList<Path> printSequence(List<Path> produced) {
        HashSet<Path> used = new HashSet<Path>();
        ArrayList<Path> sequence = new ArrayList<Path>();
        for (ExportDoc type : PRINT_ORDER) {
            ArrayList<Path> matched = new ArrayList<Path>();
            for (Path file : produced) {
                if (used.contains(file) || !type.matchesFileName(file.getFileName().toString())) {
                    continue;
                }
                matched.add(file);
            }
            matched.sort(Comparator.comparing(p -> p.getFileName().toString(), String.CASE_INSENSITIVE_ORDER));
            int copies = WordExportService.printCopies(type);
            for (Path file : matched) {
                used.add(file);
                for (int copy = 0; copy < copies; ++copy) {
                    sequence.add(file);
                }
            }
        }
        return sequence;
    }

    /**
     * Số trang Word đang bố trí. Mốc ngắt trang và số chân trang trong XML hay lệch
     * (nghiệm thu, thanh lý bị đếm thành 1 trang rồi bị chèn trắng nhầm).
     */
    private static Map<String, Integer> pageCounts(List<Path> sources) {
        LinkedHashMap<String, Path> unique = new LinkedHashMap<String, Path>();
        for (Path source : sources) {
            if (source != null) {
                unique.putIfAbsent(WordExportService.pageKey(source), source);
            }
        }
        HashMap<String, Integer> counts = new HashMap<String, Integer>();
        try {
            counts.putAll(WordExportService.countWithWord(new ArrayList<Path>(unique.values())));
        }
        catch (Exception ex) {
            counts.clear();
        }
        for (Map.Entry<String, Path> entry : unique.entrySet()) {
            Integer pages = counts.get(entry.getKey());
            if (pages == null || pages <= 0) {
                counts.put(entry.getKey(), WordExportService.xmlPageCount(entry.getValue()));
            }
        }
        return counts;
    }

    private static String pageKey(Path file) {
        return file.toAbsolutePath().normalize().toString();
    }

    private static int xmlPageCount(Path file) {
        int saved = WordExportService.savedPageCount(file);
        int explicitBreaks = 0;
        int rendered = 0;
        try (ZipFile zip = new ZipFile(file.toFile());){
            ZipEntry entry = zip.getEntry("word/document.xml");
            if (entry != null) {
                String xml = new String(zip.getInputStream(entry).readAllBytes(), StandardCharsets.UTF_8);
                explicitBreaks = WordExportService.countMatches(xml, "w:type=\"page\"");
                rendered = WordExportService.countMatches(xml, "lastRenderedPageBreak");
            }
        }
        catch (IOException ex) {
            return Math.max(saved, 1);
        }
        if (saved > 0) {
            return Math.max(saved, explicitBreaks + 1);
        }
        return Math.max(Math.max(rendered, explicitBreaks) + 1, 1);
    }

    private static int savedPageCount(Path file) {
        try (ZipFile zip = new ZipFile(file.toFile());){
            ZipEntry entry = zip.getEntry("docProps/app.xml");
            if (entry == null) {
                return 0;
            }
            String xml = new String(zip.getInputStream(entry).readAllBytes(), StandardCharsets.UTF_8);
            int start = xml.indexOf("<Pages>");
            int end = xml.indexOf("</Pages>");
            if (start < 0 || end <= start) {
                return 0;
            }
            return Integer.parseInt(xml.substring(start + "<Pages>".length(), end).trim());
        }
        catch (Exception ex) {
            return 0;
        }
    }

    private static int countMatches(String xml, String token) {
        int count = 0;
        int from = 0;
        while (from >= 0) {
            from = xml.indexOf(token, from);
            if (from < 0) {
                break;
            }
            ++count;
            from += token.length();
        }
        return count;
    }

    /** Hỏi Word số trang thật. File tên tiếng Việt được chép sang tên ASCII vì Word cắt tên. */
    private static Map<String, Integer> countWithWord(List<Path> files) throws IOException, InterruptedException {
        HashMap<String, Integer> counts = new HashMap<String, Integer>();
        if (files.isEmpty() || WordExportService.wordExecutable() == null || WordExportService.powershell32() == null) {
            return counts;
        }
        Path dir = Files.createTempDirectory("tpl-pages-");
        Path list = dir.resolve("list.txt");
        Path script = dir.resolve("count.ps1");
        ArrayList<String> lines = new ArrayList<String>();
        HashMap<String, String> asciiToKey = new HashMap<String, String>();
        int index = 0;
        for (Path file : files) {
            Path ascii = dir.resolve("f" + (++index) + ".docx");
            Files.copy(file, ascii, StandardCopyOption.REPLACE_EXISTING);
            String asciiPath = ascii.toAbsolutePath().toString();
            lines.add(asciiPath);
            asciiToKey.put(asciiPath, WordExportService.pageKey(file));
        }
        Files.write(list, lines, StandardCharsets.UTF_8);
        Files.writeString(script, WordExportService.pageCountScript(), StandardCharsets.UTF_8);
        Process process = new ProcessBuilder(
                WordExportService.powershell32().toString(),
                "-STA", "-NoProfile", "-ExecutionPolicy", "Bypass", "-File", script.toString(), list.toString())
                .redirectErrorStream(true)
                .start();
        String output;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));){
            StringBuilder text = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                text.append(line).append('\n');
            }
            output = text.toString();
        }
        if (!process.waitFor(90, java.util.concurrent.TimeUnit.SECONDS)) {
            process.destroyForcibly();
            return counts;
        }
        for (String line : output.split("\\R")) {
            int tab = line.indexOf('\t');
            if (tab <= 0) {
                continue;
            }
            try {
                int pages = Integer.parseInt(line.substring(0, tab).trim());
                String key = line.substring(tab + 1).trim();
                String original = asciiToKey.get(key);
                if (pages > 0 && original != null) {
                    counts.put(original, pages);
                }
            }
            catch (NumberFormatException ex) {
                // dòng log của Word, bỏ qua
            }
        }
        return counts;
    }

    private static Path wordExecutable() {
        String[] candidates = new String[]{
            "C:\\Program Files (x86)\\Microsoft Office\\root\\Office16\\WINWORD.EXE",
            "C:\\Program Files\\Microsoft Office\\root\\Office16\\WINWORD.EXE",
            "C:\\Program Files (x86)\\Microsoft Office\\root\\Office15\\WINWORD.EXE"
        };
        for (String candidate : candidates) {
            if (Files.isRegularFile(Path.of(candidate))) {
                return Path.of(candidate);
            }
        }
        return null;
    }

    private static Path powershell32() {
        Path powershell = Path.of("C:\\Windows\\SysWOW64\\WindowsPowerShell\\v1.0\\powershell.exe");
        return Files.isRegularFile(powershell) ? powershell : null;
    }

    private static String pageCountScript() {
        return """
                param([string]$ListFile)
                $ErrorActionPreference = "Stop"
                Add-Type @"
                using System;
                using System.Runtime.InteropServices;
                public class WordPageAcc {
                  [DllImport("oleacc.dll")]
                  public static extern int AccessibleObjectFromWindow(IntPtr hwnd, uint dwId, ref Guid riid, [MarshalAs(UnmanagedType.IUnknown)] ref object ppvObject);
                  [DllImport("user32.dll", CharSet=CharSet.Unicode)]
                  public static extern IntPtr FindWindowEx(IntPtr parent, IntPtr child, string cls, string window);
                  public static IntPtr Child(IntPtr parent, string cls) {
                    return FindWindowEx(parent, IntPtr.Zero, cls, null);
                  }
                  public static object Obj(IntPtr hwnd) {
                    Guid iid = new Guid("00020400-0000-0000-C000-000000000046");
                    object obj = null;
                    int hr = AccessibleObjectFromWindow(hwnd, 0xFFFFFFF0, ref iid, ref obj);
                    if (hr != 0) throw new System.Runtime.InteropServices.COMException("hr", hr);
                    return obj;
                  }
                }
                "@
                $exe = "C:\\Program Files (x86)\\Microsoft Office\\root\\Office16\\WINWORD.EXE"
                if (-not (Test-Path -LiteralPath $exe)) { $exe = "C:\\Program Files\\Microsoft Office\\root\\Office16\\WINWORD.EXE" }
                $proc = Start-Process -FilePath $exe -ArgumentList "/a" -WindowStyle Minimized -PassThru
                $word = $null
                try {
                  $deadline = (Get-Date).AddSeconds(20)
                  while ((Get-Date) -lt $deadline) {
                    $proc.Refresh()
                    if ($proc.MainWindowHandle -ne [IntPtr]::Zero) { break }
                    Start-Sleep -Milliseconds 400
                  }
                  $wwg = [WordPageAcc]::Child([WordPageAcc]::Child([WordPageAcc]::Child($proc.MainWindowHandle, "_WwF"), "_WwB"), "_WwG")
                  $word = ([WordPageAcc]::Obj($wwg)).Application
                  $word.DisplayAlerts = 0
                  $word.Visible = $false
                  $word.ScreenUpdating = $false
                  Get-Content -LiteralPath $ListFile -Encoding UTF8 | ForEach-Object {
                    $path = $_.Trim()
                    if ($path -eq "") { return }
                    $doc = $word.Documents.Open($path, $false, $true, $false)
                    $pages = $doc.ComputeStatistics(2)
                    Write-Output ("{0}`t{1}" -f $pages, $path)
                    $doc.Close($false)
                  }
                }
                finally {
                  if ($word -ne $null) { $word.Quit() }
                  else { Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue }
                }
                """;
    }

    /**
     * Số trang Word đã lưu trong file: mốc ngắt trang, và số đang hiện ở chân trang nếu lớn hơn.
     * Dùng để biết bản này đang lẻ hay chẵn, không đoán theo tên file.
     */
    private static int documentPageCount(XWPFDocument doc) {
        Node body = doc.getDocument().getBody().getDomNode();
        int markers = Math.max(WordExportService.countLocal(body, "lastRenderedPageBreak"), WordExportService.countPageBreaks(body));
        int pages = markers + 1;
        int shown = 0;
        for (XWPFFooter footer : doc.getFooterList()) {
            shown = Math.max(shown, WordExportService.pageFieldResult(footer._getHdrFtr().getDomNode()));
        }
        for (XWPFHeader header : doc.getHeaderList()) {
            shown = Math.max(shown, WordExportService.pageFieldResult(header._getHdrFtr().getDomNode()));
        }
        return Math.max(pages, Math.max(shown, 1));
    }

    private static int countLocal(Node node, String localName) {
        int count = 0;
        if (node.getNodeType() == Node.ELEMENT_NODE && localName.equals(node.getLocalName())) {
            count = 1;
        }
        for (Node child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
            count += WordExportService.countLocal(child, localName);
        }
        return count;
    }

    private static int countPageBreaks(Node node) {
        int count = 0;
        if (node.getNodeType() == Node.ELEMENT_NODE && "br".equals(node.getLocalName())) {
            Element el = (Element)node;
            String type = el.getAttributeNS(WordExportService.W_NS, "type");
            if (type == null || type.isEmpty()) {
                Attr attr = el.getAttributeNode("w:type");
                type = attr == null ? "" : attr.getValue();
            }
            if ("page".equals(type)) {
                count = 1;
            }
        }
        for (Node child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
            count += WordExportService.countPageBreaks(child);
        }
        return count;
    }

    /** Số đang lưu trong trường PAGE. Bỏ qua NUMPAGES. */
    private static int pageFieldResult(Node node) {
        int best = 0;
        if (WordExportService.isTag(node, "p")) {
            boolean pageField = false;
            int value = 0;
            for (Node child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
                String instr = WordExportService.instrText(child);
                if (instr != null) {
                    String token = instr.toUpperCase(Locale.ROOT);
                    if (token.contains("NUMPAGES")) {
                        continue;
                    }
                    if (token.matches("(?s).*\\bPAGE\\b.*")) {
                        pageField = true;
                    }
                }
                String text = WordExportService.directText(child);
                if (pageField && text != null && text.matches("\\d+")) {
                    value = Integer.parseInt(text);
                }
            }
            best = value;
        }
        for (Node child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
            best = Math.max(best, WordExportService.pageFieldResult(child));
        }
        return best;
    }

    private static boolean isTag(Node node, String local) {
        if (node.getNodeType() != Node.ELEMENT_NODE) {
            return false;
        }
        if (local.equals(node.getLocalName())) {
            return true;
        }
        String name = node.getNodeName();
        return local.equals(name) || name != null && name.endsWith(":" + local);
    }

    private static String instrText(Node run) {
        if (run.getNodeType() != Node.ELEMENT_NODE) {
            return null;
        }
        for (Node child = run.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (WordExportService.isTag(child, "instrText")) {
                return WordExportService.nodeText(child);
            }
        }
        return null;
    }

    private static String directText(Node run) {
        if (run.getNodeType() != Node.ELEMENT_NODE) {
            return null;
        }
        for (Node child = run.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (WordExportService.isTag(child, "t")) {
                String text = WordExportService.nodeText(child);
                return text == null ? null : text.trim();
            }
        }
        return null;
    }

    private static String nodeText(Node node) {
        StringBuilder text = new StringBuilder();
        WordExportService.appendText(node, text);
        return text.toString();
    }

    private static void appendText(Node node, StringBuilder text) {
        if (node.getNodeType() == Node.TEXT_NODE && node.getNodeValue() != null) {
            text.append(node.getNodeValue());
            return;
        }
        for (Node child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
            WordExportService.appendText(child, text);
        }
    }

    /** Gắn sectPr vào đoạn cuối, không thêm đoạn trống kẻo Word đẻ thêm một trang trắng. */
    private static void closeSection(CTBody body, CTSectPr ending) {
        Node last = body.getDomNode().getLastChild();
        while (last != null && WordExportService.isBodySectPr(last)) {
            last = last.getPreviousSibling();
        }
        CTP target = null;
        if (last != null && WordExportService.isTag(last, "p") && body.sizeOfPArray() > 0) {
            CTP paragraph = body.getPArray(body.sizeOfPArray() - 1);
            if (paragraph.getDomNode() == last && !(paragraph.isSetPPr() && paragraph.getPPr().isSetSectPr())) {
                target = paragraph;
            }
        }
        if (target != null) {
            CTPPr props = target.isSetPPr() ? target.getPPr() : target.addNewPPr();
            props.setSectPr(ending);
        } else {
            CTP breakParagraph = body.addNewP();
            CTPPr breakProps = breakParagraph.isSetPPr() ? breakParagraph.getPPr() : breakParagraph.addNewPPr();
            breakProps.setSectPr(ending);
        }
        if (body.isSetSectPr()) {
            body.unsetSectPr();
        }
    }

    private static boolean hasSectPr(Node paragraph) {
        Element pPr = WordExportService.childElement(paragraph, "pPr");
        return pPr != null && WordExportService.childElement(pPr, "sectPr") != null;
    }

    private static Element childElement(Node parent, String local) {
        for (Node child = parent.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (WordExportService.isTag(child, local) && child instanceof Element) {
                return (Element)child;
            }
        }
        return null;
    }

    private static void applySourceStyles(Node node, StyleBundle bundle) {
        if (bundle == null || node == null) {
            return;
        }
        if (WordExportService.isTag(node, "p")) {
            WordExportService.ensureParagraphStyle(node, bundle);
        }
        if (WordExportService.isStylePointer(node) && node instanceof Element) {
            WordExportService.rewriteStyleVal((Element)node, bundle.ids);
        }
        for (Node child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
            WordExportService.applySourceStyles(child, bundle);
        }
    }

    private static boolean isStylePointer(Node node) {
        return WordExportService.isTag(node, "pStyle") || WordExportService.isTag(node, "rStyle") || WordExportService.isTag(node, "tblStyle") || WordExportService.isTag(node, "basedOn") || WordExportService.isTag(node, "link") || WordExportService.isTag(node, "next");
    }

    private static void ensureParagraphStyle(Node paragraph, StyleBundle bundle) {
        if (bundle.defaultParagraphId == null) {
            return;
        }
        Element pPr = WordExportService.childElement(paragraph, "pPr");
        if (pPr != null && WordExportService.childElement(pPr, "pStyle") != null) {
            return;
        }
        org.w3c.dom.Document document = paragraph.getOwnerDocument();
        if (pPr == null) {
            pPr = document.createElementNS(WordExportService.W_NS, "w:pPr");
            paragraph.insertBefore(pPr, paragraph.getFirstChild());
        }
        Element pStyle = document.createElementNS(WordExportService.W_NS, "w:pStyle");
        pStyle.setAttributeNS(WordExportService.W_NS, "w:val", bundle.defaultParagraphId);
        pPr.insertBefore(pStyle, pPr.getFirstChild());
    }

    private static void rewriteStyleVal(Element element, Map<String, String> ids) {
        String val = WordExportService.attr(element, "val");
        if (val == null || ids == null || !ids.containsKey(val)) {
            return;
        }
        element.setAttributeNS(WordExportService.W_NS, "w:val", ids.get(val));
    }

    /** Một trang trắng thật: không header, không chân trang, nên mặt đó không in gì. */
    private static void appendBlankBack(XWPFDocument dest) throws IOException {
        CTBody body = dest.getDocument().getBody();
        if (!body.isSetSectPr()) {
            body.addNewSectPr();
        }
        CTSectPr ending = (CTSectPr)body.getSectPr().copy();
        WordExportService.markNextDocumentStartsOnNextPage(ending);
        if (!ending.isSetPgNumType()) {
            WordExportService.restartPageNumber(ending);
        }
        WordExportService.closeSection(body, ending);
        CTSectPr blank = (CTSectPr)ending.copy();
        WordExportService.stripHeaderFooter(blank);
        if (blank.isSetPgNumType()) {
            blank.unsetPgNumType();
        }
        WordExportService.markNextDocumentStartsOnNextPage(blank);
        body.addNewP();
        body.setSectPr(blank);
        CTSectPr live = body.getSectPr();
        WordExportService.addEmptyHeaderFooter(dest, live, true);
        WordExportService.addEmptyHeaderFooter(dest, live, false);
    }

    /** Header/footer rỗng riêng, để Word không kéo số trang của bản trước sang trang trắng. */
    private static void addEmptyHeaderFooter(XWPFDocument dest, CTSectPr sect, boolean header) throws IOException {
        try {
            XWPFHeaderFooter part = (XWPFHeaderFooter)dest.createRelationship(header ? XWPFRelation.HEADER : XWPFRelation.FOOTER, XWPFFactory.getInstance(), WordExportService.freePartIndex(dest, header ? "header" : "footer"));
            CTHdrFtr empty = CTHdrFtr.Factory.newInstance();
            empty.addNewP();
            part.setHeaderFooter(empty);
            String relId = dest.getRelationId(part);
            Element ref = sect.getDomNode().getOwnerDocument().createElementNS(WordExportService.W_NS, header ? "w:headerReference" : "w:footerReference");
            ref.setAttributeNS(WordExportService.W_NS, "w:type", "default");
            ref.setAttributeNS(WordExportService.R_NS, "r:id", relId);
            Node parent = sect.getDomNode();
            Node anchor = null;
            for (Node child = parent.getFirstChild(); child != null; child = child.getNextSibling()) {
                if (!WordExportService.isTag(child, "headerReference") && !WordExportService.isTag(child, "footerReference")) {
                    anchor = child;
                    break;
                }
            }
            if (anchor != null) {
                parent.insertBefore(ref, anchor);
            } else {
                parent.appendChild(ref);
            }
        }
        catch (IOException ex) {
            throw ex;
        }
        catch (Exception ex) {
            throw new IOException(ex);
        }
    }

    /** Bảo Word tính lại PAGE khi mở file, để mỗi bản hiện 1, 2, 3 chứ không giữ số cũ. */
    private static void markPageFieldsDirty(XWPFDocument doc) {
        for (org.apache.poi.ooxml.POIXMLDocumentPart rel : doc.getRelations()) {
            if (rel instanceof XWPFHeaderFooter) {
                WordExportService.markPartFieldsDirty((XWPFHeaderFooter)rel);
            }
        }
    }

    private static void markPartFieldsDirty(XWPFHeaderFooter part) {
        for (XWPFParagraph paragraph : part.getParagraphs()) {
            boolean pageField = false;
            for (XWPFRun run : paragraph.getRuns()) {
                for (CTText instr : run.getCTR().getInstrTextList()) {
                    String token = instr.getStringValue() == null ? "" : instr.getStringValue().toUpperCase(Locale.ROOT);
                    if (!token.contains("NUMPAGES") && token.matches("(?s).*\\bPAGE\\b.*")) {
                        pageField = true;
                    }
                }
            }
            if (!pageField) {
                continue;
            }
            for (XWPFRun run : paragraph.getRuns()) {
                for (CTFldChar field : run.getCTR().getFldCharList()) {
                    if (field.getFldCharType() == STFldCharType.BEGIN) {
                        field.setDirty("true");
                    }
                }
            }
        }
    }

    private static void stripHeaderFooter(CTSectPr sect) {
        Node node = sect.getDomNode();
        Node child = node.getFirstChild();
        while (child != null) {
            Node next = child.getNextSibling();
            String name = child.getLocalName();
            if ("headerReference".equals(name) || "footerReference".equals(name)) {
                node.removeChild(child);
            }
            child = next;
        }
    }

    /** 1. … → 1, 99-1. … → 99.01, 99-3. … → 99.03. */
    private static double fileOrder(Path file) {
        String name = file.getFileName().toString();
        Matcher matcher = Pattern.compile("^\\s*(\\d+)(?:\\s*-\\s*(\\d+))?").matcher(name);
        if (!matcher.find()) {
            return 1000.0;
        }
        double major = Double.parseDouble(matcher.group(1));
        if (matcher.group(2) != null) {
            major += Double.parseDouble(matcher.group(2)) / 100.0;
        }
        return major;
    }

    /**
     * @deprecated Không còn dùng: lọc theo STT catalog làm lệch với bảng đã dựng từ UI (STT 1..n).
     */
    public void filterQuoteTables(Path outputFolder, List<Integer> keepIndexes) throws IOException {
        // no-op — giữ API cũ để không gãy chỗ gọi
    }

    private static boolean isHardcodedQuoteFile(String fileName) {
        String n = ExportDoc.strip(fileName);
        return n.contains("99-1") || n.contains("99-2") || n.contains("baogia-1") || n.contains("baogia-2");
    }

    private int writeOne(Path input, Path output, List<LineItem> rows, ContractInfo info, boolean omitPrices) throws IOException {
        long priceBump = WordExportService.quotePriceBump(input.getFileName().toString());
        if (priceBump > 0L) {
            rows = WordExportService.quoteRows(rows, priceBump);
        }
        long grand = rows.stream().mapToLong(r -> NumberUtil.parseAmount(r.total())).sum();
        String totalNumber = NumberUtil.formatDot(grand);
        String totalText = MoneyWords.toWords(grand);
        Map<String, String> placeholders = this.buildPlaceholders(info, totalNumber, totalText);
        try (InputStream in = Files.newInputStream(input, new OpenOption[0]);
             XWPFDocument doc = new XWPFDocument(in);){
            if (!info.isThreeParty()) {
                this.removePartyCSection(doc);
            }
            this.replaceInDocument(doc, placeholders);
            // Ẩn dòng trống Tài khoản / Đại diện / Chức vụ (đôi); cả 2 trống thì giữ 1.
            this.hideEmptyPairedInfoRows(doc);
            boolean filled = this.insertOrReplaceTable(doc, rows, totalNumber, omitPrices);
            // Mẫu báo giá cứng (99-1/99-2): điền đúng SP đã chọn trên tool, không lọc theo STT catalog.
            if (!filled && WordExportService.isHardcodedQuoteFile(input.getFileName().toString())) {
                this.fillHardcodedQuoteTable(doc, rows, totalNumber);
            }
            this.forceDotSeparators(doc);
            this.repairDocumentTables(doc);
            WordExportService.keepSignatureTogether(doc);
            try (OutputStream out = Files.newOutputStream(output, new OpenOption[0]);){
                doc.write(out);
            }
        }
        return 1;
    }

    /** Có cả đơn vị TEST (ma túy) và đơn vị khác (y tế) — báo phát tách thành 2 file. */
    private static boolean mixedDrug(List<LineItem> rows) {
        boolean drug = false;
        boolean normal = false;
        for (LineItem item : rows) {
            if (item.drug()) {
                drug = true;
            } else {
                normal = true;
            }
            if (drug && normal) {
                return true;
            }
        }
        return false;
    }

    private static List<LineItem> onlyDrug(List<LineItem> rows) {
        ArrayList<LineItem> out = new ArrayList<LineItem>();
        for (LineItem item : rows) {
            if (item.drug()) {
                out.add(item);
            }
        }
        return out;
    }

    private static List<LineItem> withoutDrug(List<LineItem> rows) {
        ArrayList<LineItem> out = new ArrayList<LineItem>();
        for (LineItem item : rows) {
            if (!item.drug()) {
                out.add(item);
            }
        }
        return out;
    }

    /** "8. Báo Phát.docx" + " - y tế" → "8. Báo Phát - y tế.docx" */
    private static String suffixedFileName(String fileName, String suffix) {
        int dot = fileName.lastIndexOf('.');
        if (dot <= 0) {
            return fileName + suffix;
        }
        return fileName.substring(0, dot) + suffix + fileName.substring(dot);
    }

    /** BBGN báo phát: bảng hàng hóa không hiện Đơn giá / Thành tiền / Tổng cộng. */
    private static boolean isBaoPhatDeliveryFile(String fileName) {
        String n = ExportDoc.strip(fileName);
        if (n.contains("baogia")) {
            return false;
        }
        return n.contains("baophat") || n.contains("bbgn") && n.contains("phat");
    }

    public int processCungUngFiles(Path outputFolder) throws IOException {
        if (outputFolder == null) {
            throw new IllegalArgumentException("B\u1ea1n ch\u01b0a ch\u1ecdn th\u01b0 m\u1ee5c xu\u1ea5t.");
        }
        int count = 0;
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(outputFolder, "*.docx");){
            for (Path file : stream) {
                String name = file.getFileName().toString().toLowerCase();
                if (name.startsWith("~$") || ExportDoc.isGuideFile(name) || !name.contains("cung")) continue;
                InputStream in = Files.newInputStream(file, new OpenOption[0]);
                try (XWPFDocument doc = new XWPFDocument(in);){
                    if (doc.getTables().isEmpty()) continue;
                    XWPFTable table = (XWPFTable)doc.getTables().get(0);
                    if (!this.applyCungUngLayout(table)) continue;
                    this.repairDocumentTables(doc);
                    try (OutputStream out = Files.newOutputStream(file, new OpenOption[0]);){
                        doc.write(out);
                    }
                    ++count;
                }
                finally {
                    if (in == null) continue;
                    in.close();
                }
            }
        }
        return count;
    }

    /** Báo giá đơn vị cung ứng: số lượng 1, bỏ cột thành tiền và dòng tổng. */
    private boolean applyCungUngLayout(XWPFTable table) {
        if (table == null || table.getNumberOfRows() == 0) {
            return false;
        }
        XWPFTableRow header = table.getRow(0);
        int colQty = -1;
        int colAmount = -1;
        for (int i = 0; i < header.getTableCells().size(); ++i) {
            String txt = header.getCell(i).getText().trim().toLowerCase(Locale.ROOT);
            if (txt.contains("s\u1ed1 l\u01b0\u1ee3ng") || txt.contains("so luong")) {
                colQty = i;
                continue;
            }
            if (txt.contains("th\u00e0nh ti\u1ec1n") || txt.contains("thanh tien")) {
                colAmount = i;
            }
        }
        if (colQty < 0 || colAmount < 0) {
            return false;
        }
        for (int i = table.getNumberOfRows() - 1; i >= 0; --i) {
            boolean isTotal = false;
            for (XWPFTableCell cell : table.getRow(i).getTableCells()) {
                String t = cell.getText().toLowerCase(Locale.ROOT);
                if (t.contains("t\u1ed5ng c\u1ed9ng") || t.contains("tong cong")) {
                    isTotal = true;
                    break;
                }
            }
            if (isTotal) {
                table.removeRow(i);
            }
        }
        for (int i = 1; i < table.getNumberOfRows(); ++i) {
            XWPFTableRow row = table.getRow(i);
            if (colQty >= row.getTableCells().size()) {
                continue;
            }
            this.setCellText(row.getCell(colQty), "1", true);
        }
        for (int i = 0; i < table.getNumberOfRows(); ++i) {
            XWPFTableRow row = table.getRow(i);
            if (colAmount >= row.getTableCells().size()) {
                continue;
            }
            row.removeCell(colAmount);
        }
        return true;
    }

    public int trimTrailingEmptyParagraphs(Path outputFolder) throws IOException {
        if (outputFolder == null) {
            throw new IllegalArgumentException("B\u1ea1n ch\u01b0a ch\u1ecdn th\u01b0 m\u1ee5c xu\u1ea5t.");
        }
        int count = 0;
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(outputFolder, "*.docx");){
            for (Path file : stream) {
                String name = file.getFileName().toString();
                if (name.startsWith("~$") || ExportDoc.isGuideFile(name) || WordExportService.isTongHopFile(name)) continue;
                InputStream in = Files.newInputStream(file, new OpenOption[0]);
                try (XWPFDocument doc = new XWPFDocument(in);){
                    XWPFParagraph p;
                    String text;
                    boolean changed = false;
                    List paragraphs = doc.getParagraphs();
                    for (int i = paragraphs.size() - 1; i >= 0 && ((text = (p = (XWPFParagraph)paragraphs.get(i)).getText()) == null || text.trim().isEmpty()); --i) {
                        int pos = doc.getPosOfParagraph(p);
                        if (pos < 0) continue;
                        doc.removeBodyElement(pos);
                        changed = true;
                    }
                    if (!changed) continue;
                    this.repairDocumentTables(doc);
                    try (OutputStream out = Files.newOutputStream(file, new OpenOption[0]);){
                        doc.write(out);
                    }
                    ++count;
                }
                finally {
                    if (in == null) continue;
                    in.close();
                }
            }
        }
        return count;
    }

    public List<Integer> selectedIndexes(List<Long> quantities) {
        ArrayList<Integer> keep = new ArrayList<Integer>();
        for (int i = 0; i < quantities.size(); ++i) {
            if (quantities.get(i) == null || quantities.get(i) <= 0L) continue;
            keep.add(i + 1);
        }
        return keep;
    }

    private Map<String, String> buildPlaceholders(ContractInfo info, String totalNumber, String totalText) {
        HashMap<String, String> map = new HashMap<String, String>();
        map.put("{{TOTAL_NUMBER}}", totalNumber);
        map.put("{{TOTAL_TEXT}}", totalText);
        map.put("{{BenA}}", this.nullToEmpty(info.getPartyA()));
        map.put("{{DiaChi}}", this.nullToEmpty(info.getAddress()));
        map.put("{{DienThoai}}", this.nullToEmpty(info.getPhone()));
        map.put("{{TaiKhoan1}}", WordExportService.oneLine(info.getAccount1()));
        map.put("{{TaiKhoan2}}", WordExportService.oneLine(info.getAccount2()));
        map.put("{{MaSoThue}}", this.nullToEmpty(info.getTaxCode()));
        map.put("{{DaiDien1}}", this.nullToEmpty(info.getRepresentative1()));
        map.put("{{DaiDien2}}", this.nullToEmpty(info.getRepresentative2()));
        map.put("{{ChucVu1}}", this.nullToEmpty(info.getTitle1()));
        map.put("{{ChucVu2}}", this.nullToEmpty(info.getTitle2()));
        map.put("{{BenC}}", this.nullToEmpty(info.getPartyC()));
        map.put("{{DiaChi1}}", this.nullToEmpty(info.getAddressC()));
        map.put("{{DienThoai1}}", this.nullToEmpty(info.getPhoneC()));
        map.put("{{TaiKhoan3}}", WordExportService.oneLine(info.getAccountC()));
        map.put("{{TaiKhoan4}}", WordExportService.oneLine(info.getAccountC2()));
        map.put("{{MaSoThue1}}", this.nullToEmpty(info.getTaxCodeC()));
        map.put("{{MaQHNS1}}", this.nullToEmpty(info.getBudgetCodeC()));
        map.put("{{DaiDien3}}", this.nullToEmpty(info.getRepresentativeC()));
        map.put("{{DaiDien4}}", this.nullToEmpty(info.getRepresentativeC2()));
        map.put("{{ChucVu3}}", this.nullToEmpty(info.getTitleC()));
        map.put("{{ChucVu4}}", this.nullToEmpty(info.getTitleC2()));
        map.put("{{HopDong}}", this.nullToEmpty(info.getContractNo()));
        map.put("{{MaQHNS}}", this.nullToEmpty(info.getBudgetCode()));
        map.put("{{Nam}}", this.nullToEmpty(info.getYear()));
        return map;
    }

    private void replaceInDocument(XWPFDocument doc, Map<String, String> placeholders) {
        ArrayList<XWPFParagraph> toRemove = new ArrayList<XWPFParagraph>();
        for (XWPFParagraph paragraph : new ArrayList<XWPFParagraph>(doc.getParagraphs())) {
            if (!this.replaceInParagraph(paragraph, placeholders)) continue;
            toRemove.add(paragraph);
        }
        for (XWPFParagraph paragraph : toRemove) {
            int pos = doc.getPosOfParagraph(paragraph);
            if (pos < 0) continue;
            doc.removeBodyElement(pos);
        }
        for (XWPFTable table : doc.getTables()) {
            for (XWPFTableRow row : table.getRows()) {
                for (XWPFTableCell cell : row.getTableCells()) {
                    for (XWPFParagraph paragraph : cell.getParagraphs()) {
                        this.replaceInParagraph(paragraph, placeholders);
                    }
                }
            }
        }
    }

    private boolean replaceInParagraph(XWPFParagraph paragraph, Map<String, String> placeholders) {
        String full = paragraph.getText();
        if (full == null || full.isEmpty()) {
            return false;
        }
        boolean needsReplace = false;
        for (String key : placeholders.keySet()) {
            if (!full.contains(key)) continue;
            needsReplace = true;
            break;
        }
        if (!needsReplace) {
            return false;
        }
        boolean changed = this.replacePlaceholdersInRuns(paragraph, placeholders);
        String updated = paragraph.getText();
        if (updated == null) {
            updated = "";
        }
        if (!changed || WordExportService.stillHasPlaceholder(updated, placeholders)) {
            updated = full;
            for (Map.Entry<String, String> e : WordExportService.placeholdersLongestFirst(placeholders)) {
                updated = updated.replace(e.getKey(), e.getValue() == null ? "" : (CharSequence)e.getValue());
            }
            while (!paragraph.getRuns().isEmpty()) {
                paragraph.removeRun(0);
            }
            if (updated.trim().isEmpty()) {
                return true;
            }
            this.writeFormattedParagraph(paragraph, updated);
        }
        this.breaksForTypedNewlines(paragraph);
        String updatedText = paragraph.getText() == null ? "" : paragraph.getText();
        return updatedText.trim().isEmpty();
    }

    /** Chỉ xuống dòng khi dữ liệu anh nhập có Enter. Không thêm ngắt dòng của riêng tool. */
    private void breaksForTypedNewlines(XWPFParagraph paragraph) {
        for (XWPFRun run : paragraph.getRuns()) {
            String text = run.getText(0);
            if (text == null || text.indexOf('\n') < 0) {
                continue;
            }
            String[] lines = text.replace("\r\n", "\n").replace('\r', '\n').split("\n", -1);
            run.setText(lines.length == 0 ? "" : lines[0], 0);
            for (int i = 1; i < lines.length; ++i) {
                run.addBreak();
                run.setText(lines[i]);
            }
        }
    }

    private boolean replacePlaceholdersInRuns(XWPFParagraph paragraph, Map<String, String> placeholders) {
        boolean changed = false;
        for (XWPFRun run : paragraph.getRuns()) {
            String text = run.text();
            if (text == null || text.isEmpty()) continue;
            String next = text;
            for (Map.Entry<String, String> e : WordExportService.placeholdersLongestFirst(placeholders)) {
                if (!next.contains(e.getKey())) continue;
                next = next.replace(e.getKey(), e.getValue() == null ? "" : (CharSequence)e.getValue());
                changed = true;
            }
            if (next.equals(text)) continue;
            run.setText(next, 0);
        }
        return changed;
    }

    /** {{DiaChi1}} phải thay trước {{DiaChi}}, kẻo mã Bên C bị cắt thành mã Bên A. */
    private static List<Map.Entry<String, String>> placeholdersLongestFirst(Map<String, String> placeholders) {
        ArrayList<Map.Entry<String, String>> list = new ArrayList<Map.Entry<String, String>>(placeholders.entrySet());
        list.sort((a, b) -> Integer.compare(b.getKey().length(), a.getKey().length()));
        return list;
    }

    private static boolean stillHasPlaceholder(String text, Map<String, String> placeholders) {
        for (String key : placeholders.keySet()) {
            if (!text.contains(key)) continue;
            return true;
        }
        return false;
    }

    private void writeFormattedParagraph(XWPFParagraph paragraph, String text) {
        String lower = text.toLowerCase(Locale.ROOT);
        if ((lower.contains("b\u00ean a") || lower.contains("b\u00ean c")) && text.contains(":")) {
            int colon = text.indexOf(58);
            String label = text.substring(0, colon + 1);
            String value = text.substring(colon + 1);
            XWPFRun labelRun = paragraph.createRun();
            labelRun.setText(label);
            labelRun.setFontFamily("Times New Roman");
            labelRun.setBold(true);
            labelRun.setFontSize(12);
            labelRun.setUnderline(UnderlinePatterns.SINGLE);
            if (!value.isEmpty()) {
                XWPFRun valueRun = paragraph.createRun();
                valueRun.setText((String)(value.startsWith(" ") ? value : " " + value.trim()));
                valueRun.setFontFamily("Times New Roman");
                valueRun.setBold(true);
                valueRun.setFontSize(12);
            }
            return;
        }
        this.writeTextWithBreaks(paragraph.createRun(), text, 12, false);
    }

    private void reformatCanCuPartyLines(XWPFParagraph paragraph) {
        int afterGiua;
        String text = paragraph.getText();
        if (text == null) {
            return;
        }
        String lower = text.toLowerCase(Locale.ROOT).trim();
        if (!lower.startsWith("c\u0103n c\u1ee9") && !lower.startsWith("can cu")) {
            return;
        }
        if (!lower.contains("gi\u1eefa") || !lower.contains(" v\u00e0 ") && !lower.contains(" va ")) {
            return;
        }
        int giua = WordExportService.indexOfIgnoreCase(text, " gi\u1eefa ");
        if (giua < 0) {
            return;
        }
        for (afterGiua = giua + 6; afterGiua < text.length() && Character.isWhitespace(text.charAt(afterGiua)); ++afterGiua) {
        }
        int va = WordExportService.indexOfIgnoreCase(text, " v\u00e0 ", afterGiua);
        if (va < 0) {
            va = WordExportService.indexOfIgnoreCase(text, " va ", afterGiua);
        }
        if (va < 0 || va <= afterGiua) {
            return;
        }
        String prefix = text.substring(0, giua + 6).replaceAll("\\s+$", "");
        String party = text.substring(afterGiua, va).trim();
        String company = text.substring(va + 4).trim();
        if (party.length() < 8 || company.length() < 4) {
            return;
        }
        String partyLower = party.toLowerCase(Locale.ROOT);
        if (partyLower.equals("hai b\u00ean") || partyLower.equals("hai ben") || partyLower.equals("c\u00e1c b\u00ean")) {
            return;
        }
        while (!paragraph.getRuns().isEmpty()) {
            paragraph.removeRun(0);
        }
        paragraph.setAlignment(ParagraphAlignment.LEFT);
        paragraph.setIndentationFirstLine(0);
        paragraph.setIndentationLeft(0);
        paragraph.setIndentationHanging(0);
        // Chỉ ngắt sau "giữa". Không ép xuống dòng sau "và" — để Word tự wrap khi hết dòng.
        XWPFRun r1 = paragraph.createRun();
        r1.setText(prefix);
        r1.setFontFamily("Times New Roman");
        r1.setFontSize(12);
        r1.addBreak();
        XWPFRun r2 = paragraph.createRun();
        r2.setText(party + " v\u00e0 ");
        r2.setFontFamily("Times New Roman");
        r2.setBold(true);
        r2.setFontSize(12);
        XWPFRun r3 = paragraph.createRun();
        r3.setText(company);
        r3.setFontFamily("Times New Roman");
        r3.setBold(true);
        r3.setFontSize(12);
    }

    private static int indexOfIgnoreCase(String text, String needle) {
        return WordExportService.indexOfIgnoreCase(text, needle, 0);
    }

    private static int indexOfIgnoreCase(String text, String needle, int from) {
        if (text == null || needle == null) {
            return -1;
        }
        return text.toLowerCase(Locale.ROOT).indexOf(needle.toLowerCase(Locale.ROOT), from);
    }

    private void applyValueHangingIndent(XWPFParagraph paragraph, String text) {
        int valueStart;
        boolean account;
        if (text == null || text.isBlank()) {
            return;
        }
        String trimmed = text.stripLeading();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        boolean partyA = lower.startsWith("b\u00ean a") || lower.startsWith("ben a") || lower.startsWith("i. \u0111\u1ea1i di\u1ec7n b\u00ean a") || lower.startsWith("i. dai dien ben a");
        boolean bl = account = lower.startsWith("t\u00e0i kho\u1ea3n") || lower.startsWith("tai khoan");
        if (!partyA && !account) {
            return;
        }
        int colon = trimmed.indexOf(58);
        if (colon < 0) {
            return;
        }
        for (valueStart = colon + 1; valueStart < trimmed.length() && Character.isWhitespace(trimmed.charAt(valueStart)); ++valueStart) {
        }
        int charWidth = partyA ? 130 : 115;
        int twips = Math.max(partyA ? 2200 : 1800, valueStart * charWidth);
        paragraph.setIndentationFirstLine(0);
        paragraph.setIndentationLeft(twips);
        paragraph.setIndentationHanging(twips);
    }

    private void writeTextWithBreaks(XWPFRun run, String text, int fontSize, boolean bold) {
        String[] lines;
        run.setFontFamily("Times New Roman");
        if (bold) {
            run.setBold(true);
        }
        run.setFontSize(fontSize);
        if (text == null) {
            text = "";
        }
        if ((lines = text.replace("\r\n", "\n").replace('\r', '\n').split("\n", -1)).length == 0) {
            run.setText("", 0);
            return;
        }
        run.setText(lines[0] == null ? "" : lines[0], 0);
        for (int i = 1; i < lines.length; ++i) {
            run.addBreak();
            run.setText(lines[i] == null ? "" : lines[i], i);
        }
    }

    private static String oneLine(String s) {
        if (s == null) {
            return "";
        }
        return s.replace('\r', ' ').replace('\n', ' ').replaceAll("\\s+", " ").trim();
    }

    private boolean insertOrReplaceTable(XWPFDocument doc, List<LineItem> rows, String totalNumber) {
        return this.insertOrReplaceTable(doc, rows, totalNumber, false);
    }

    private boolean insertOrReplaceTable(XWPFDocument doc, List<LineItem> rows, String totalNumber, boolean omitPrices) {
        XWPFParagraph placeholderPara = null;
        for (XWPFParagraph p : doc.getParagraphs()) {
            if (p.getText() == null || !p.getText().contains("{{TABLE_PLACEHOLDER}}")) continue;
            placeholderPara = p;
            break;
        }
        if (placeholderPara == null) {
            return false;
        }
        return this.insertTableAt(doc, placeholderPara, rows, totalNumber, omitPrices) != null;
    }

    private XWPFTable insertTableAt(XWPFDocument doc, XWPFParagraph placeholderPara, List<LineItem> rows, String totalNumber, boolean omitPrices) {
        while (!placeholderPara.getRuns().isEmpty()) {
            placeholderPara.removeRun(0);
        }
        XWPFTable table = doc.insertNewTbl(placeholderPara.getCTP().newCursor());
        int pos = doc.getPosOfParagraph(placeholderPara);
        if (pos >= 0) {
            doc.removeBodyElement(pos);
        }
        String[] headers = omitPrices
                ? new String[]{"STT", "N\u1ed9i dung c\u00f4ng vi\u1ec7c", "\u0110\u01a1n v\u1ecb t\u00ednh", "S\u1ed1 l\u01b0\u1ee3ng"}
                : new String[]{"STT", "N\u1ed9i dung c\u00f4ng vi\u1ec7c", "\u0110\u01a1n v\u1ecb t\u00ednh", "S\u1ed1 l\u01b0\u1ee3ng", "\u0110\u01a1n gi\u00e1", "Th\u00e0nh ti\u1ec1n"};
        int colCount = headers.length;
        this.ensureColumns(table, colCount);
        XWPFTableRow header = table.getRow(0);
        for (int i = 0; i < headers.length; ++i) {
            this.setCellText(header.getCell(i), headers[i], true);
            this.addCellBorder(header.getCell(i));
        }
        for (int i = 0; i < rows.size(); ++i) {
            LineItem item = rows.get(i);
            XWPFTableRow row = table.createRow();
            this.ensureRowColumns(row, colCount);
            this.setCellText(row.getCell(0), String.valueOf(i + 1), true);
            this.setCellText(row.getCell(1), item.content(), false);
            this.setCellText(row.getCell(2), item.unit(), true);
            this.setCellText(row.getCell(3), item.qty(), true);
            if (!omitPrices) {
                this.setCellText(row.getCell(4), item.price(), true);
                this.setCellText(row.getCell(5), item.total(), true);
            }
            for (int c = 0; c < colCount; ++c) {
                this.addCellBorder(row.getCell(c));
            }
        }
        if (!omitPrices) {
            XWPFTableRow totalRow = table.createRow();
            this.ensureRowColumns(totalRow, colCount);
            this.mergeCellsHorizontally(totalRow, 0, 4);
            this.setCellText(totalRow.getCell(0), "T\u1ed5ng c\u1ed9ng", false);
            this.setCellText(totalRow.getCell(5), totalNumber, true);
            for (int c = 0; c < colCount; ++c) {
                this.addCellBorder(totalRow.getCell(c));
            }
        }
        int[] widths = omitPrices
                ? new int[]{800, 5500, 1500, 1500}
                : new int[]{800, 4500, 1200, 1200, 1500, 1500};
        for (XWPFTableRow row : table.getRows()) {
            for (int i2 = 0; i2 < Math.min(widths.length, row.getTableCells().size()); ++i2) {
                this.setCellWidth(row.getCell(i2), widths[i2]);
            }
        }
        return table;
    }

    /** Báo giá 1 = giá cung ứng + 5.000đ, báo giá 2 = + 10.000đ. Số lượng luôn là 1. */
    private static long quotePriceBump(String fileName) {
        String n = ExportDoc.strip(fileName);
        if (n.contains("99-1") || n.contains("baogia-1")) {
            return 5000L;
        }
        if (n.contains("99-2") || n.contains("baogia-2") || n.contains("baogia") && n.contains("-2") && !n.contains("cung")) {
            return 10000L;
        }
        return 0L;
    }

    private static List<LineItem> quoteRows(List<LineItem> rows, long priceBump) {
        ArrayList<LineItem> adjusted = new ArrayList<LineItem>();
        for (LineItem item : rows) {
            long price = NumberUtil.parseAmount(item.price()) + priceBump;
            String amount = NumberUtil.formatDot(price);
            adjusted.add(new LineItem(item.content(), item.unit(), "1", amount, amount, item.brand(), item.drug()));
        }
        return adjusted;
    }

    /** Điền lại bảng báo giá cứng (99-1/99-2) bằng đúng các dòng đã chọn trên tool. */
    private void fillHardcodedQuoteTable(XWPFDocument doc, List<LineItem> rows, String totalNumber) {
        if (doc.getTables().isEmpty()) {
            return;
        }
        this.fillHardcodedQuoteTable(doc.getTables().get(0), rows, totalNumber);
    }

    private void fillHardcodedQuoteTable(XWPFTable table, List<LineItem> rows, String totalNumber) {
        if (table == null || table.getNumberOfRows() == 0 || rows == null || rows.isEmpty()) {
            return;
        }
        XWPFTableRow header = table.getRow(0);
        int colCount = Math.max(6, header.getTableCells().size());
        int colContent = 1;
        int colBrand = 2;
        int colUnit = 3;
        int colQty = 4;
        int colPrice = 5;
        int colAmount = -1;
        for (int c = 0; c < header.getTableCells().size(); ++c) {
            String h = header.getCell(c).getText().trim().toLowerCase(Locale.ROOT);
            if (h.contains("h\u00e0ng h\u00f3a") || h.contains("n\u1ed9i dung") || h.contains("hang hoa")) {
                colContent = c;
            } else if (h.contains("th\u01b0\u01a1ng hi\u1ec7u") || h.contains("xu\u1ea5t x\u1ee9") || h.contains("thuong hieu")) {
                colBrand = c;
            } else if (h.contains("\u0111\u01a1n v\u1ecb") || h.contains("don vi")) {
                colUnit = c;
            } else if (h.contains("s\u1ed1 l\u01b0\u1ee3ng") || h.equals("sl") || h.contains("so luong")) {
                colQty = c;
            } else if (h.contains("\u0111\u01a1n gi\u00e1") || h.contains("don gia")) {
                colPrice = c;
            } else if (h.contains("th\u00e0nh ti\u1ec1n") || h.contains("thanh tien")) {
                colAmount = c;
            }
        }
        for (int i = table.getNumberOfRows() - 1; i >= 1; --i) {
            table.removeRow(i);
        }
        for (int i = 0; i < rows.size(); ++i) {
            LineItem item = rows.get(i);
            XWPFTableRow row = table.createRow();
            this.ensureRowColumns(row, colCount);
            this.setCellText(row.getCell(0), String.valueOf(i + 1), true);
            if (colContent >= 0 && colContent < row.getTableCells().size()) {
                this.setCellText(row.getCell(colContent), item.content(), false);
            }
            if (colBrand >= 0 && colBrand < row.getTableCells().size()) {
                this.setCellText(row.getCell(colBrand), item.brand() == null ? "" : item.brand(), true);
            }
            if (colUnit >= 0 && colUnit < row.getTableCells().size()) {
                this.setCellText(row.getCell(colUnit), item.unit(), true);
            }
            if (colQty >= 0 && colQty < row.getTableCells().size()) {
                this.setCellText(row.getCell(colQty), item.qty(), true);
            }
            if (colPrice >= 0 && colPrice < row.getTableCells().size()) {
                this.setCellText(row.getCell(colPrice), item.price(), true);
            }
            if (colAmount >= 0 && colAmount < row.getTableCells().size()) {
                this.setCellText(row.getCell(colAmount), item.total(), true);
            }
            for (int c = 0; c < row.getTableCells().size(); ++c) {
                this.addCellBorder(row.getCell(c));
            }
        }
        // Dòng tổng (nếu mẫu có cột thành tiền)
        if (colAmount >= 0) {
            XWPFTableRow totalRow = table.createRow();
            this.ensureRowColumns(totalRow, colCount);
            this.setCellText(totalRow.getCell(0), "T\u1ed5ng c\u1ed9ng", false);
            if (colContent >= 0 && colContent < totalRow.getTableCells().size()) {
                this.setCellText(totalRow.getCell(colContent), "", false);
            }
            this.setCellText(totalRow.getCell(colAmount), totalNumber, true);
            for (int c = 0; c < totalRow.getTableCells().size(); ++c) {
                this.addCellBorder(totalRow.getCell(c));
            }
        }
    }

    private void mergeCellsHorizontally(XWPFTableRow row, int from, int to) {
        for (int i = from; i <= to; ++i) {
            CTTcPr tcPr;
            CTTcPr cTTcPr = tcPr = row.getCell(i).getCTTc().isSetTcPr() ? row.getCell(i).getCTTc().getTcPr() : row.getCell(i).getCTTc().addNewTcPr();
            if (tcPr.isSetHMerge()) {
                tcPr.unsetHMerge();
            }
            if (i == from) {
                tcPr.addNewHMerge().setVal(STMerge.RESTART);
                continue;
            }
            tcPr.addNewHMerge().setVal(STMerge.CONTINUE);
        }
    }

    private boolean matchesAny(String fileName, Set<ExportDoc> types) {
        for (ExportDoc type : types) {
            if (!type.matchesFileName(fileName)) continue;
            return true;
        }
        return false;
    }

    public List<ExportDoc> findUnmatchedTypes(Path inputFolder, Set<ExportDoc> selectedTypes) throws IOException {
        EnumSet<ExportDoc> matched = EnumSet.noneOf(ExportDoc.class);
        if (inputFolder == null || selectedTypes == null || selectedTypes.isEmpty()) {
            return List.of();
        }
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(inputFolder, "*.docx");){
            for (Path input : stream) {
                String name = input.getFileName().toString();
                if (name.startsWith("~$") || ExportDoc.isGuideFile(name)) continue;
                for (ExportDoc type : selectedTypes) {
                    if (!type.matchesFileName(name)) continue;
                    matched.add(type);
                }
            }
        }
        ArrayList<ExportDoc> missing = new ArrayList<ExportDoc>();
        for (ExportDoc type : selectedTypes) {
            if (matched.contains((Object)type)) continue;
            missing.add(type);
        }
        return missing;
    }

    private void ensureColumns(XWPFTable table, int cols) {
        XWPFTableRow first = table.getRow(0);
        if (first == null) {
            first = table.createRow();
        }
        this.ensureRowColumns(first, cols);
    }

    private void ensureRowColumns(XWPFTableRow row, int cols) {
        while (row.getTableCells().size() < cols) {
            row.addNewTableCell();
        }
    }

    /** Mọi số dạng 10,000 / 1,000,000 trong file Word đổi thành 10.000 / 1.000.000. */
    private void forceDotSeparators(XWPFDocument doc) {
        for (XWPFParagraph paragraph : doc.getParagraphs()) {
            this.forceDotSeparators(paragraph);
        }
        for (XWPFTable table : doc.getTables()) {
            this.forceDotSeparators(table);
        }
        for (XWPFHeader header : doc.getHeaderList()) {
            for (XWPFParagraph paragraph : header.getParagraphs()) {
                this.forceDotSeparators(paragraph);
            }
            for (XWPFTable table : header.getTables()) {
                this.forceDotSeparators(table);
            }
        }
        for (XWPFFooter footer : doc.getFooterList()) {
            for (XWPFParagraph paragraph : footer.getParagraphs()) {
                this.forceDotSeparators(paragraph);
            }
            for (XWPFTable table : footer.getTables()) {
                this.forceDotSeparators(table);
            }
        }
    }

    private void forceDotSeparators(XWPFTable table) {
        for (XWPFTableRow row : table.getRows()) {
            for (XWPFTableCell cell : row.getTableCells()) {
                for (XWPFParagraph paragraph : cell.getParagraphs()) {
                    this.forceDotSeparators(paragraph);
                }
                for (XWPFTable nested : cell.getTables()) {
                    this.forceDotSeparators(nested);
                }
            }
        }
    }

    private void forceDotSeparators(XWPFParagraph paragraph) {
        for (XWPFRun run : paragraph.getRuns()) {
            String text = run.getText(0);
            if (text == null || text.indexOf(',') < 0) {
                continue;
            }
            String next = NumberUtil.dotsNotCommas(text);
            if (!next.equals(text)) {
                run.setText(next, 0);
            }
        }
    }

    private void setCellText(XWPFTableCell cell, String text, boolean center) {
        if (cell == null) {
            return;
        }
        for (int i = cell.getParagraphs().size() - 1; i >= 0; --i) {
            cell.removeParagraph(i);
        }
        String raw = text == null ? "" : text.replace("\r\n", "\n").replace('\r', '\n');
        String[] lines = raw.split("\n", -1);
        if (lines.length == 0) {
            lines = new String[]{""};
        }
        boolean boldAll = "T\u1ed5ng c\u1ed9ng".equals(raw.trim()) || center;
        for (int i = 0; i < lines.length; ++i) {
            XWPFParagraph p = cell.addParagraph();
            p.setAlignment(center ? ParagraphAlignment.CENTER : ParagraphAlignment.LEFT);
            p.setSpacingBefore(0);
            p.setSpacingAfter(0);
            XWPFRun run = p.createRun();
            run.setText(lines[i] == null ? "" : NumberUtil.dotsNotCommas(lines[i]));
            run.setFontFamily("Times New Roman");
            if (boldAll) {
                run.setBold(true);
            }
            run.setFontSize(11);
        }
    }

    private void addCellBorder(XWPFTableCell cell) {
        CTTcPr tcPr = cell.getCTTc().isSetTcPr() ? cell.getCTTc().getTcPr() : cell.getCTTc().addNewTcPr();
        CTTcBorders borders = tcPr.isSetTcBorders() ? tcPr.getTcBorders() : tcPr.addNewTcBorders();
        this.setBorder(borders.isSetTop() ? borders.getTop() : borders.addNewTop());
        this.setBorder(borders.isSetBottom() ? borders.getBottom() : borders.addNewBottom());
        this.setBorder(borders.isSetLeft() ? borders.getLeft() : borders.addNewLeft());
        this.setBorder(borders.isSetRight() ? borders.getRight() : borders.addNewRight());
    }

    private void setBorder(CTBorder border) {
        border.setVal(STBorder.SINGLE);
        border.setSz(BigInteger.valueOf(4L));
        border.setColor((Object)"000000");
    }

    private void setCellWidth(XWPFTableCell cell, int width) {
        CTTcPr tcPr = cell.getCTTc().isSetTcPr() ? cell.getCTTc().getTcPr() : cell.getCTTc().addNewTcPr();
        CTTblWidth tblWidth = tcPr.isSetTcW() ? tcPr.getTcW() : tcPr.addNewTcW();
        tblWidth.setType(STTblWidth.DXA);
        tblWidth.setW((Object)BigInteger.valueOf(width));
    }

    /** Placeholder chỉ có ở khối Bên C (bên nhận). Hợp đồng 2 bên thì xóa cả dòng. */
    private static final String[] PARTY_C_MARKERS = new String[]{
        "{{BenC}}", "{{DiaChi1}}", "{{DienThoai1}}", "{{TaiKhoan3}}", "{{TaiKhoan4}}",
        "{{MaSoThue1}}", "{{MaQHNS1}}", "{{DaiDien3}}", "{{DaiDien4}}", "{{ChucVu3}}", "{{ChucVu4}}"
    };

    private void removePartyCSection(XWPFDocument doc) {
        ArrayList<XWPFParagraph> paragraphs = new ArrayList<XWPFParagraph>(doc.getParagraphs());
        for (XWPFParagraph paragraph : paragraphs) {
            if (WordExportService.containsPartyCMarker(paragraph.getText()) && !WordExportService.paragraphHasSectPr(paragraph)) {
                int pos = doc.getPosOfParagraph(paragraph);
                if (pos >= 0) {
                    doc.removeBodyElement(pos);
                }
            }
        }
        for (XWPFTable table : new ArrayList<XWPFTable>(doc.getTables())) {
            this.removePartyCRows(table);
        }
    }

    private void removePartyCRows(XWPFTable table) {
        for (int i = table.getNumberOfRows() - 1; i >= 0; --i) {
            XWPFTableRow row = table.getRow(i);
            if (WordExportService.rowContainsPartyC(row)) {
                table.removeRow(i);
                continue;
            }
            for (XWPFTableCell cell : row.getTableCells()) {
                for (XWPFTable nested : new ArrayList<XWPFTable>(cell.getTables())) {
                    this.removePartyCRows(nested);
                }
            }
        }
    }

    private static boolean rowContainsPartyC(XWPFTableRow row) {
        StringBuilder text = new StringBuilder();
        for (XWPFTableCell cell : row.getTableCells()) {
            for (XWPFParagraph paragraph : cell.getParagraphs()) {
                String line = paragraph.getText();
                if (line != null) {
                    text.append(line);
                }
            }
        }
        return WordExportService.containsPartyCMarker(text.toString());
    }

    private static boolean containsPartyCMarker(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        for (String marker : PARTY_C_MARKERS) {
            if (text.contains(marker)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Ẩn dòng trống của cặp: Tài khoản số / Đại diện / Chức vụ.
     * - Có dữ liệu: giữ. Không có: ẩn.
     * - Cả 2 dòng cùng loại đều trống: giữ lại 1 dòng.
     */
    private void hideEmptyPairedInfoRows(XWPFDocument doc) {
        for (XWPFTable table : doc.getTables()) {
            this.hideEmptyPairedInfoRowsInTable(table);
        }
    }

    private void hideEmptyPairedInfoRowsInTable(XWPFTable table) {
        if (table == null || table.getNumberOfRows() == 0) {
            return;
        }
        String[] kinds = new String[]{"taikhoan", "daidien", "chucvu"};
        for (String kind : kinds) {
            ArrayList<Integer> idxs = new ArrayList<Integer>();
            for (int i = 0; i < table.getNumberOfRows(); ++i) {
                if (WordExportService.pairKindOf(table.getRow(i)) == null) {
                    continue;
                }
                if (!kind.equals(WordExportService.pairKindOf(table.getRow(i)))) {
                    continue;
                }
                idxs.add(i);
            }
            if (idxs.size() < 2) {
                // 1 dòng: trống thì vẫn giữ (không có cặp để ẩn)
                continue;
            }
            ArrayList<Integer> emptyIdxs = new ArrayList<Integer>();
            ArrayList<Integer> filledIdxs = new ArrayList<Integer>();
            for (Integer idx : idxs) {
                if (WordExportService.isPairRowValueEmpty(table.getRow(idx))) {
                    emptyIdxs.add(idx);
                } else {
                    filledIdxs.add(idx);
                }
            }
            ArrayList<Integer> toRemove = new ArrayList<Integer>();
            if (filledIdxs.isEmpty()) {
                // cả 2 (hoặc nhiều) trống → giữ 1 dòng đầu, xóa phần còn lại
                for (int k = 1; k < idxs.size(); ++k) {
                    toRemove.add(idxs.get(k));
                }
            } else {
                // có dữ liệu → ẩn hết dòng trống
                toRemove.addAll(emptyIdxs);
            }
            toRemove.sort((a, b) -> Integer.compare(b, a));
            for (Integer ri : toRemove) {
                if (ri != null && ri >= 0 && ri < table.getNumberOfRows()) {
                    table.removeRow(ri);
                }
            }
        }
    }

    /** null nếu không phải 3 loại cặp cần xử lý. */
    private static String pairKindOf(XWPFTableRow row) {
        if (row == null || row.getTableCells().isEmpty()) {
            return null;
        }
        String label = WordExportService.normalizeAscii(row.getCell(0).getText());
        if (label.isEmpty()) {
            return null;
        }
        // Bỏ qua dòng kiểu "I. Đại diện Bên A..."
        if (label.contains("bena") || label.contains("benb") || label.contains("benmua") || label.contains("benban")
                || label.contains("bennhan") || label.contains("bengiao")) {
            return null;
        }
        if (label.contains("taikhoan")) {
            return "taikhoan";
        }
        if (label.contains("daidien") && !label.contains("doong")) {
            // chỉ label ngắn "Đại diện"
            if (label.length() <= 20 || label.startsWith("daidien")) {
                return "daidien";
            }
        }
        if (label.contains("chucvu") && label.length() <= 20) {
            return "chucvu";
        }
        return null;
    }

    private static boolean isPairRowValueEmpty(XWPFTableRow row) {
        StringBuilder sb = new StringBuilder();
        for (XWPFTableCell cell : row.getTableCells()) {
            if (cell == null) {
                continue;
            }
            String t = cell.getText();
            if (t != null) {
                sb.append(t).append(' ');
            }
        }
        String full = sb.toString().replace('\u00a0', ' ').replace('\r', ' ').replace('\n', ' ');
        int colon = full.lastIndexOf(':');
        String value = colon >= 0 ? full.substring(colon + 1) : full;
        value = value.replace('|', ' ').trim();
        // còn sót placeholder thì coi như trống
        if (value.contains("{{") && value.contains("}}")) {
            return true;
        }
        return value.isBlank();
    }

    private static String normalizeAscii(String input) {
        if (input == null) {
            return "";
        }
        String s = java.text.Normalizer.normalize(input, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .replace('\u0111', 'd')
                .replace('\u00a0', ' ');
        return s.replaceAll("[^a-z0-9]", "");
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private static final class StyleBundle {
        private final Map<String, String> ids;
        private final String defaultParagraphId;

        private StyleBundle(Map<String, String> ids, String defaultParagraphId) {
            this.ids = ids;
            this.defaultParagraphId = defaultParagraphId;
        }
    }

    public record LineItem(String content, String unit, String qty, String price, String total, String brand, boolean drug) {
        public LineItem(String content, String unit, String qty, String price, String total) {
            this(content, unit, qty, price, total, "", false);
        }

        public LineItem(String content, String unit, String qty, String price, String total, String brand) {
            this(content, unit, qty, price, total, brand, false);
        }
    }
}

