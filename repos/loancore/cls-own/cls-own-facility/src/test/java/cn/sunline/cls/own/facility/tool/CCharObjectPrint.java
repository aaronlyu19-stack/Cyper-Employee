//package cn.sunline.cls.own.facility.tool;
//
//import java.io.*;
//
//public class CCharObjectPrint {
//    public static final String COUNT="COUNT";
//    public static final String COMMENT="COMMENT";
//    public static final String STRING="String";
//    public static final String DECIMAL="DECIMAL";
//    public static final String BigDECIMAL="BigDecimal";
//    public static final String TYPE="TYPE";
//    public static final String FIELD="FIELD";
//
//    public static final String CCHAR_ANNOTATION="@CChar(order ="+COUNT+")\n";
//    public static final String CCHAR_DECIMAL="@CChar(order = "+COUNT+", pointSupported=true, precision="+DECIMAL+")\n";
//    public static final String FIELD_LINE="public "+TYPE+" "+FIELD+";\n";
//    public static final String COMMENT_LINE="/** "+COMMENT+" */\n";
//    public static final String SPLIT_ANNOTATION="@SplitFiled\n";
//
//    public static void main(String[] args) {
//        StringBuffer stringBuffer = new StringBuffer();
//        try (BufferedReader bufferedReader = new BufferedReader(new FileReader(new File("C:\\Users\\lang\\Desktop\\print.txt")))) {
//            String line = null;
//            int count = 100;
//            while ((line=bufferedReader.readLine())!=null){
//                parseSingleLine(stringBuffer, line, count+=100);
//            }
//            System.out.println(stringBuffer);
//        } catch (FileNotFoundException e) {
//            e.printStackTrace();
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
//    public static StringBuffer parseSingleLine(StringBuffer stringBuffer, String line, int count){
//        String[] split = line.split("\t");
//        String fieldName = parseName(split[0]);
//        String comment = split[1];
//        String type = split[2];
//
//        stringBuffer.append(COMMENT_LINE.replaceAll(COMMENT, comment));
//        if (type.startsWith("decimal")){
//            String[] split1 = type.split("\\(")[1].split("\\)")[0].split(",");
//            String decimal = split1[1];
//            stringBuffer.append(SPLIT_ANNOTATION);
//            stringBuffer.append(CCHAR_DECIMAL.replaceAll(COUNT, String.valueOf(count)).replaceAll(DECIMAL, decimal));
//            stringBuffer.append(FIELD_LINE.replaceAll(TYPE, BigDECIMAL).replaceAll(FIELD, fieldName));
//        }else {
//            stringBuffer.append(CCHAR_ANNOTATION.replaceAll(COUNT, String.valueOf(count)));
//            stringBuffer.append(FIELD_LINE.replaceAll(TYPE, STRING).replaceAll(FIELD, fieldName));
//        }
//
//        return stringBuffer;
//    }
//
//    public static String parseName(String fieldName){
//        String[] fieldNameSplit = fieldName.split("_");
//        StringBuffer fieldNameSB = new StringBuffer();
//        for (int i = 0; i < fieldNameSplit.length; i++) {
//            String s = fieldNameSplit[i];
//            if (i==0) {
//                fieldNameSB.append(s.toLowerCase());
//            }else {
//
//                fieldNameSB.append(s.substring(0,1)+s.substring(1).toLowerCase());
//            }
//        }
//        return fieldNameSB.toString();
//    }
//
//}
