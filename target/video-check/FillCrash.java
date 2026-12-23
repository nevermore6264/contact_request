import com.contracttool.model.ContractInfo;
import com.contracttool.service.WordExportService;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

public class FillCrash {
    public static void main(String[] args) throws Exception {
        String p1 = "Que thu MET\nQuy cach: Hop 25 Test\nChemtron Biotech\nXuat xu: Trung Quoc";
        List<WordExportService.LineItem> rows = new ArrayList<>();
        int n = args.length > 0 ? Integer.parseInt(args[0]) : 13;
        for (int i = 0; i < n; i++) {
            rows.add(new WordExportService.LineItem(p1 + " " + i, "TEST", "2", "68.000", "136.000", "CHEMTRUE", true));
        }
        ContractInfo info = new ContractInfo();
        info.setThreeParty(false);
        info.setYear("2026");
        info.setContractNo("2026/HDMBYTLC-CTYDTPTKH");
        info.setPartyA("CONG TY KIM HUNG");
        info.setAddress("SO 415 KIM MA");
        info.setTaxCode("0105290641");
        info.setRepresentative1("ba PHAM THI ANH HONG");
        info.setTitle1("GIAM DOC");
        Path template = Path.of(args[1]);
        System.out.println("TEMPLATE " + template + " exists=" + Files.isRegularFile(template));
        Path temp = Files.createTempFile("fill-crash-", ".docx");
        Files.copy(template, temp, StandardCopyOption.REPLACE_EXISTING);
        WordExportService svc = new WordExportService();
        try (var input = Files.newInputStream(temp); XWPFDocument doc = new XWPFDocument(input)) {
            invoke(svc, "removePartyCSection", doc);
            System.out.println("removed C");
            invoke(svc, "fillTongRegions", doc, rows, info);
            System.out.println("filled");
            invoke(svc, "hideEmptyPairedInfoRows", doc);
            System.out.println("hid pairs");
            invoke(svc, "forceDotSeparators", doc);
            System.out.println("dots");
            invoke(svc, "repairDocumentTables", doc);
            System.out.println("repaired");
            invoke(svc, "keepProductRowsTogether", doc);
            System.out.println("cantSplit");
            Path out = Path.of("d:/HieuTT121/contact_request/target/video-check/fill-crash.docx");
            try (var dest = Files.newOutputStream(out)) {
                doc.write(dest);
            }
            System.out.println("WROTE " + out);
        } catch (Throwable t) {
            Throwable c = t;
            if (t instanceof java.lang.reflect.InvocationTargetException ite && ite.getCause() != null) c = ite.getCause();
            System.out.println("FAIL " + c.getClass().getName() + " msg=" + c.getMessage());
            c.printStackTrace(System.out);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    static void invoke(Object svc, String name, Object... args) throws Exception {
        for (Method m : WordExportService.class.getDeclaredMethods()) {
            if (!m.getName().equals(name) || m.getParameterCount() != args.length) continue;
            m.setAccessible(true);
            m.invoke(java.lang.reflect.Modifier.isStatic(m.getModifiers()) ? null : svc, args);
            return;
        }
        throw new NoSuchMethodException(name);
    }
}