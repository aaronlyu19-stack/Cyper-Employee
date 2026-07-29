//package cn.sunline.cls.own.facility.tool;
//
//import cn.sunline.ppy.dictionary.exchange.fmp.TxnGl;
//
//import java.lang.reflect.Field;
//import java.math.BigDecimal;
//import java.util.Arrays;
//
//public class ObjectCopyPrint {
//
//    public static final String FIELD_NAME="FIELD_NAME";
//    public static final String FIELD_NAME_UP="FIELD_UP";
//    public static final String GET_METHOD="GET_METHOD";
//
//    public static final String LINE="txnGl.set"+FIELD_NAME_UP+"(clsTxnGl.get"+FIELD_NAME_UP+"());\n";
//
//
//    public static <T> void printObject2Map(Class<T> clazz){
//        StringBuffer stringBuffer = new StringBuffer();
//        Field[] fields = clazz.getDeclaredFields();
//        Arrays.stream(fields).forEach(field -> {
//
//            String l = LINE.replaceAll(FIELD_NAME, field.getName())
//                            .replaceAll(FIELD_NAME_UP, firstUpper(field.getName()));
//            stringBuffer.append(l);
//        });
//        System.out.println(stringBuffer);
//    }
//
//    public static String firstUpper(String str){
//        return str.substring(0,1).toUpperCase()+str.substring(1);
//    }
//
//    public static void main(String[] args) {
//        printObject2Map(TxnGl.class);
//    }
//}
