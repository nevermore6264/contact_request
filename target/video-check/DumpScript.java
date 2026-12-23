public class DumpScript {
  public static void main(String[] args) throws Exception {
    var m = Class.forName("com.contracttool.service.WordExportService").getDeclaredMethod("polishScript");
    m.setAccessible(true);
    String s = (String) m.invoke(null);
    java.nio.file.Files.writeString(java.nio.file.Path.of(args[0]), s);
    System.out.println("chars=" + s.length());
  }
}
