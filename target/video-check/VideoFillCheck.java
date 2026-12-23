import com.contracttool.model.ContractInfo;
import com.contracttool.service.WordExportService;
import java.nio.file.Path;
import java.util.List;

public class VideoFillCheck {
    public static void main(String[] args) throws Exception {
        String p1 = String.join("\n",
                "Que thử xét nghiệm định tính MET(MAMP)-THC-MOR-MDMA-KET trong nước tiểu (5.1)",
                "- Morphine/ Heroin (MOP)",
                "- Cần sa (THC)",
                "- Ma túy đá (MET)",
                "- Thuốc lắc (MDMA)",
                "- Ketamine (KET)",
                "Quy cách: Hộp 25 Test",
                "Chemtron Biotech – Mỹ",
                "Xuất xứ: Trung Quốc");
        String p2 = String.join("\n",
                "Bộ kit xét nghiệm chất gây nghiện MOR-MET(MAMP)-THC-MDMA-KET-COC trong nước tiểu (6.1)",
                "- Morphine (MOP)",
                "- Cần sa (THC)",
                "- Ma túy đá (MET)",
                "- Thuốc lắc (MDMA)",
                "- Ketamine (KET)",
                "- Cocaine (COC)",
                "Quy cách: Hộp 25 Test",
                "Chemtron Biotech – Mỹ",
                "Xuất xứ: Trung Quốc");
        List<WordExportService.LineItem> rows = List.of(
                new WordExportService.LineItem(p1, "TEST", "2", "63.800", "127.600", "CHEMTRUE", true),
                new WordExportService.LineItem(p2, "TEST", "2", "56.800", "113.600", "CHEMTRUE", true));
        ContractInfo info = new ContractInfo();
        info.setThreeParty(false);
        info.setYear("2026");
        info.setContractNo("2026/HDMBYTLC-CTYDTPTKH");
        info.setPartyA("CÔNG TY TNHH ĐẦU TƯ & PHÁT TRIỂN KIM HƯNG");
        info.setAddress("SỐ 415 KIM MÃ, TỔ 7, PHƯỜNG GIẢNG VÕ, THÀNH PHỐ HÀ NỘI");
        info.setTaxCode("0105290641");
        info.setRepresentative1("bà PHẠM THỊ ANH HỒNG");
        info.setTitle1("GIÁM ĐỐC");
        Path in = Path.of("d:/HieuTT121/contact_request/dist/TOOL - HOP DONG/1 - LONG CHÂU - 2B");
        Path outDir = Path.of("d:/HieuTT121/contact_request/target/video-check/filled");
        Path out = new WordExportService().writeTongFromTemplate(in, outDir, rows, info);
        System.out.println(out == null ? "NO_TEMPLATE" : out.toString());
    }
}
