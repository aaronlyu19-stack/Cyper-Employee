//package cn.sunline.cls.own.facility.tool;
//
//import cn.sunline.ppy.dictionary.exchange.fmp.*;
//
//import java.lang.reflect.Field;
//import java.util.Arrays;
//
///**
// * 将object打印出map方法
// */
//public class Object2MapPrint {
//    public static final String MAP_STR_BEGIN = "public Map<String, Serializable> convertToMap() {\n" +
//            "\tHashMap<String, Serializable> map = new HashMap<String, Serializable>();\n";
//
//    public static final String FIELD="FIELD";
//    public static final String PUT_LINE="\tmap.put(\""+FIELD+"\", "+FIELD+");\n";
//    public static final String MAP_STR_END="\treturn map;\n}";
//
//    public static <T> void printObject2Map(Class<T> clazz){
//        StringBuffer stringBuffer = new StringBuffer();
//        stringBuffer.append(MAP_STR_BEGIN);
//        Field[] fields = clazz.getDeclaredFields();
//        Arrays.stream(fields).forEach(field -> {
//            stringBuffer.append(PUT_LINE.replaceAll(FIELD, field.getName()));
//        });
//        stringBuffer.append(MAP_STR_END);
//        System.out.println(stringBuffer);
//    }
//
//    public static void main(String[] args) {
//        printObject2Map(TxnGl.class);
//    }
//}
