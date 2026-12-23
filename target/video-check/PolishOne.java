import com.contracttool.service.WordExportService;
import java.lang.reflect.Method;
import java.nio.file.Path;
public class PolishOne {
  public static void main(String[] args) throws Exception {
    Method m = WordExportService.class.getDeclaredMethod("polishPrintedFile", Path.class);
    m.setAccessible(true);
    for (String arg : args) {
      long t = System.currentTimeMillis();
      m.invoke(null, Path.of(arg));
      System.out.println("POLISHED " + arg + " " + ((System.currentTimeMillis() - t) / 1000) + "s");
    }
  }
}