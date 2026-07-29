/**
 * 版权所有(C)，洛哈网络，2015，所有权利保留。
 * <p/>
 * 项目名：	yqc-core
 * 文件名：	Utils.java
 * 模块说明：
 * 修改历史：
 * 2015-7-23 - houjun - 创建。
 */
package cn.caijiajia.lendengine.util;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

/**
 * code生成辅助工具
 *
 * @author houjun
 */
public class CodeUtils {

    public static void main(String[] args) {

//        System.output.println("===============resultMap=============");
//        resultMap(Event.class);
//        System.output.println("===============insertSql=============");
//        insertSql(Event.class);
//        System.output.println("===============updateSql=============");
//        updateSql(Event.class);

//        assignValue(CardDom.class, "dom", "bo");
//		System.output.println("000900000000020160105161310008001".length());
//        genEnumClassByTemplate(BillType.class);
//        genEnumJudgeMethods(BizTypeCode.class);
//        System.output.println(JSON.toJSONString("ss"));

        String tites = "uid,orderNo,cardId";
        String content = "407c6ae2-0660-4800-9dcf-e946585802dd, BT20181203006965, 6ea0d437-cd88-431c-aaef-d58b1cf16207\n" +
                "94796b67-83a9-4afc-b814-9b40497913d9, BT20181203008692, 67c1c87a-6db0-4b31-b84b-4918623ba29c\n" +
                "cd65d4d4-23fc-4965-8de1-13870c58f227, BT20181204007249, 316e00dd-72bb-445e-88f5-25856e92f915\n" +
                "e3e63bd0-5b24-44b6-89af-fcb16962b3c0, BT20181204009141, 7ea96231-dd4c-44eb-8df2-da844cc36168";
        toJsonFormat(tites, content);

    }

    public static void genEnumClassByTemplate(Class<? extends Enum> enumClazz) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("public enum %s implements BaseEnum {\r\n", enumClazz.getSimpleName()));
        sb.append("         ;\r\n");


        sb.append("private int intValue;\r\n");
        sb.append("private String caption;\r\n");
        sb.append("\r\n");
        sb.append(String.format("%s(int intValue, String caption) {\r\n", enumClazz.getSimpleName()));
        sb.append("this.intValue = intValue;\r\n");
        sb.append("this.caption = caption;\r\n");
        sb.append("}\r\n");
        sb.append("\r\n");

        sb.append("@Override\r\n");
        sb.append("public int getIntValue() {\r\n");
        sb.append("return intValue;\r\n");
        sb.append("}\r\n");
        sb.append("\r\n");

        sb.append("@Override\r\n");
        sb.append("public String caption() {\r\n");
        sb.append("return caption;\r\n");
        sb.append("}\r\n");
        sb.append("\r\n");

        sb.append(String.format("public static %s getEnum(int intValue) {\r\n", enumClazz.getSimpleName()));
        sb.append(String.format("%s[] enums = %s.values();\r\n", enumClazz.getSimpleName(), enumClazz.getSimpleName()));
        sb.append("for (int i = 0; i < enums.length; i++) {\r\n");
        sb.append("if (intValue == enums[i].intValue) {\r\n");
        sb.append("return enums[i];\r\n");
        sb.append("}\r\n");
        sb.append("}\r\n");
        sb.append(" return null;\r\n");
        sb.append("}\r\n");
        sb.append("\r\n");

        sb.append("public static void validate(int intValue) {\r\n");
        sb.append("if (isValid(intValue) == false)\r\n");
        sb.append("throw new IllegalArgumentException(\"无效的值\");\r\n");
        sb.append(" }\r\n");
        sb.append("\r\n");

        sb.append("public static boolean isValid(int intValue) {\r\n");
        sb.append("return getEnum(intValue) != null;\r\n");
        sb.append("}\r\n");
        sb.append("\r\n");

        sb.append("}");

        System.out.println(sb.toString());

    }

    public static List<Field> getFields(Class clazz) {
        List<Field> list = new ArrayList();
        do {
            Field[] dfs = clazz.getDeclaredFields();
            if (dfs != null) {
                for (Field f : dfs) {
                    if (Modifier.isPrivate(f.getModifiers())
                            && Modifier.isStatic(f.getModifiers()) == false)
                        list.add(f);
                }
            }
            clazz = clazz.getSuperclass();
        } while (clazz != null
                && clazz.getSimpleName().equals("Object") == false); //NOSONAR
        return list;
    }

    public static void genEnumJudgeMethods(Class<? extends Enum> enumClazz) {
        StringBuilder sb = new StringBuilder();
        Enum[] enums = enumClazz.getEnumConstants();
        for (Enum e : enums) {
            //字符串参数
            if (isExistsMethod(enumClazz, "is" + StringUtils.capitalize(normalize(e.name())), String.class) == false) {
                System.out.println(String.format("public static boolean is%s(String value) {", StringUtils.capitalize(normalize(e.name()))));
                System.out.println(String.format("return %s.name().equals(value);", e.name()));
                System.out.println("}");
                System.out.println("");
            }
            //枚举参数
            if (isExistsMethod(enumClazz, "is" + StringUtils.capitalize(normalize(e.name())), enumClazz) == false) {
                System.out.println(String.format("public static boolean is%s(%s value) {", StringUtils.capitalize(normalize(e.name())), enumClazz.getSimpleName()));
                System.out.println(String.format("return %s.equals(value);", e.name()));
                System.out.println("}");
                System.out.println("");
            }

            //无参数
            if (isExistsMethod(enumClazz, "is" + StringUtils.capitalize(normalize(e.name())), null) == false) {
                System.out.println(String.format("public boolean is%s() {", StringUtils.capitalize(normalize(e.name()))));
                System.out.println(String.format("return %s.equals(this);", e.name()));
                System.out.println("}");
                System.out.println("");
            }


            //intValue判断
//            if (isExistsMethod(enumClazz, "is" + StringUtils.capitalize(normalize(e.name())), int.class) == false) {
//                System.output.println(String.format("public static boolean is%s(int intValue) {", StringUtils.capitalize(normalize(e.name()))));
//                System.output.println(String.format("return %s.intValue==intValue;", e.name()));
//                System.output.println("}");
//                System.output.println("");
//            }
        }
    }

    public static boolean isExistsMethod(Class<?> clazz, String methodName, Class<?>... parameterTypes) {
        try {
            if (clazz.getDeclaredMethod(methodName, parameterTypes) != null)
                return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
        return false;
    }

    public static String normalize(String str) {
        if (str == null)
            return str;
        if (StringUtils.contains(str, "_")) {
            return camelCaseName(str.toLowerCase());
        } else if (StringUtils.isAllUpperCase(str))
            return str.toLowerCase();

        return str;
    }

    public static String camelCaseName(String underscoreName) {
        StringBuilder result = new StringBuilder();
        if (underscoreName != null && underscoreName.length() > 0) {
            boolean flag = false;
            for (int i = 0; i < underscoreName.length(); i++) {
                char ch = underscoreName.charAt(i);
                if ("_".charAt(0) == ch) {
                    flag = true;
                } else {
                    if (flag) {
                        result.append(Character.toUpperCase(ch));
                        flag = false;
                    } else {
                        result.append(ch);
                    }
                }
            }
        }
        return result.toString();
    }

    public static void toJsonFormat(String keys, String content) {
        String[] lines = StringUtils.split(content, "\n");
        String[] keyList = StringUtils.split(keys, ",");

        JSONArray ja = new JSONArray();
        for (String line : lines) {
            line = StringUtils.deleteWhitespace(line);
            JSONObject jo = new JSONObject();
            String[] lineArr = StringUtils.split(line, ",");
            for (int i = 0; i < keyList.length; i++) {
                jo.put(keyList[i], lineArr[i]);
            }
            ja.add(jo);

        }
        System.out.println(ja.toJSONString());
    }

}
