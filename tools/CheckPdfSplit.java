import com.liangyuchen.timetable.pdf.*;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.List;

// Run with JDK 17: java -cp "<release Kotlin classes>;<kotlin-stdlib.jar>" tools/CheckPdfSplit.java
class CheckPdfSplit {
    static String line(int x, int y, String text) {
        String hex = HexFormat.of().formatHex(text.getBytes(StandardCharsets.UTF_16BE));
        return "1 0 0 1 "+x+" "+y+" Tm\n<"+hex+"> Tj\n";
    }
    static String page(int id, String content) {
        return id+" 0 obj\n<</Type/Page/Contents "+(id+1)+" 0 R>>\nendobj\n"+
            (id+1)+" 0 obj\n<</Length "+content.length()+">>stream\n"+content+"endstream\nendobj\n";
    }
    static ParsedTimetable parse(String end, String start) {
        String first = "100 0 100 500 re\n"+line(130,510,"星期一")+line(70,460,"1")+
            line(105,440,"基础数学")+line(105,428,"(1-2节)1-16周/场地:A101")+end;
        String pdf = "%PDF-1.4\n"+page(1,first)+page(3,start)+"%%EOF";
        return TimetablePdfParser.INSTANCE.parse(pdf.getBytes(StandardCharsets.US_ASCII));
    }
    static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }
    public static void main(String[] args) {
        String tail = line(105,26,"程序设计");
        String header = line(105,567,"(7-8节)5-11周(单)/场地:B203/教学班:程序设计-003");
        var result = parse(tail,header);
        check(result.getCourses().size()==2 && result.getWarnings().isEmpty());
        var c = result.getCourses().get(1);
        check(c.getName().equals("程序设计") && c.getDay()==0 && c.getRoom().equals("B203"));
        check(c.getPeriodFrom()==7 && c.getPeriodTo()==8 && c.getWeeks().equals(List.of(5,7,9,11)));
        check(parse(tail,line(105,579,"程序设计")+header).getCourses().size()==2);
        for (String wrong : List.of("",line(105,26,"学分:2.0"),line(105,26,"其他课程"))) {
            var rejected = parse(wrong,header);
            check(rejected.getCourses().size()==1 && !rejected.getWarnings().isEmpty());
        }
        System.out.println("PASS: split title, complete card, missing title, field fragment, mismatched title");
    }
}
