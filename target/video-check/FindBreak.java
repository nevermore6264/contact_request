import java.nio.file.*;
import java.util.zip.*;
public class FindBreak {
  public static void main(String[] args) throws Exception {
    byte[] data;
    try (ZipFile zip = new ZipFile(args[0])) {
      data = zip.getInputStream(zip.getEntry("word/document.xml")).readAllBytes();
    }
    String xml = new String(data, java.nio.charset.StandardCharsets.UTF_8);
    int from = 0;
    int n = 0;
    while (n < 4) {
      int q = xml.indexOf("QUANG", from);
      if (q < 0) break;
      int a = Math.max(0, q - 1800);
      String slice = xml.substring(a, q);
      String plain = slice.replaceAll("<[^>]+>", "");
      String tail = plain.length() > 180 ? plain.substring(plain.length() - 180) : plain;
      System.out.println("--- " + n + " at " + q);
      System.out.println(tail.replace('\n',' '));
      System.out.println("sect=" + count(slice, "w:sectPr") + " br=" + count(slice, "<w:br") + " pb=" + count(slice, "lastRenderedPageBreak"));
      from = q + 5;
      n++;
    }
    System.out.println("total QUANG done");
  }
  static int count(String s, String n) {
    int c = 0, i = 0;
    while ((i = s.indexOf(n, i)) >= 0) { c++; i += n.length(); }
    return c;
  }
}