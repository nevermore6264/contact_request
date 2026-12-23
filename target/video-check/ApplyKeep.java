import com.contracttool.service.WordExportService;
import java.lang.reflect.Method;
import java.nio.file.*;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
public class ApplyKeep {
  public static void main(String[] args) throws Exception {
    Method m = WordExportService.class.getDeclaredMethod("keepSignatureTogether", XWPFDocument.class);
    m.setAccessible(true);
    try (var in = Files.newInputStream(Path.of(args[0])); var doc = new XWPFDocument(in)) {
      m.invoke(null, doc);
      try (var out = Files.newOutputStream(Path.of(args[1]))) { doc.write(out); }
    }
    System.out.println("WROTE");
  }
}