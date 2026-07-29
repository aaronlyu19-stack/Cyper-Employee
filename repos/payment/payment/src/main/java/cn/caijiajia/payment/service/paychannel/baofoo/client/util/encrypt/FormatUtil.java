package cn.caijiajia.payment.service.paychannel.baofoo.client.util.encrypt;

import com.google.common.collect.Maps;

import java.util.Map;
import java.util.TreeMap;

/**
 * @author limingliang
 */
public final class FormatUtil {

    private FormatUtil() {
    }

    /**
     * 判断是否为空 ,为空返回true
     */
    public static boolean isEmpty(Object arg) {
        return toStringTrim(arg).length() == 0;
    }


    /**
     * Object 转换成 String 为null 返回空字符 <br>
     * 使用:toString(值,默认值[选填])
     */
    public static String toString(Object... args) {
        String def = "";
        if (args != null) {
            if (args.length > 1) {
                def = toString(args[args.length - 1]);
            }
            Object obj = args[0];
            if (obj == null) {
                return def;
            }
            return obj.toString();
        } else {
            return def;
        }
    }

    /**
     * Object 转换成 String[去除所以空格]; 为null 返回空字符 <br>
     * 使用:toStringTrim(值,默认值[选填])
     */
    private static String toStringTrim(Object... args) {
        String str = toString(args);
        return str.replaceAll("\\s*", "");
    }

    /**
     * 将byte[] 转换成字符串
     */
    public static String byte2Hex(byte[] srcBytes) {
        StringBuilder builder = new StringBuilder();
        for (byte b : srcBytes) {
            String hexString = Integer.toHexString(0x00ff & b);
            builder.append(hexString.length() == 1 ? 0 : "").append(hexString);
        }
        return builder.toString();
    }

    /**
     * 将16进制字符串转为转换成字符串
     */
    public static byte[] hex2Bytes(String source) {
        byte[] sourceBytes = new byte[source.length() / 2];
        for (int i = 0; i < sourceBytes.length; i++) {
            sourceBytes[i] = (byte) Integer.parseInt(source.substring(i * 2, i * 2 + 2), 16);
        }
        return sourceBytes;
    }

    /**
     * TreeMa集合2String
     *
     * @param data TreeMa
     * @return String
     */
    public static String coverMap2String(Map<String, String> data) {
        TreeMap<String, String> treeMap = Maps.newTreeMap();
        treeMap.putAll(data);
        StringBuilder sf = new StringBuilder();
        treeMap.forEach((key, value) -> {
            if (!isBlank(value)) {
                sf.append(key).append("=").append(value.trim()).append("&");
            }
        });
        return sf.substring(0, sf.length() - 1);
    }

    /**
     * 空值判断
     */
    public static boolean isBlank(final CharSequence cs) {
        int strLen;
        if (cs == null || (strLen = cs.length()) == 0) {
            return true;
        }
        for (int i = 0; i < strLen; i++) {
            if (!Character.isWhitespace(cs.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * 返回参数处理
     */
    public static Map<String, String> getParam(String str) {
        Map<String, String> dateArry = new TreeMap<>();
        String[] listObj = str.split("&");
        for (String temp : listObj) {
            if (temp.matches("(.+?)=(.+?)")) {
                String[] tempListObj = temp.split("=");
                dateArry.put(tempListObj[0], tempListObj[1]);
            } else if (temp.matches("(.+?)=")) {
                String[] tempListObj = temp.split("=");
                dateArry.put(tempListObj[0], "");
            } else {
                throw new IllegalArgumentException("参数无法分解！");
            }
        }
        return dateArry;
    }

    /**
     * 获取密钥
     */
    public static String getAesKey(String keyStr) {
        String[] listKeyObj = keyStr.split("\\|");
        if (listKeyObj.length == 2) {
            if (!listKeyObj[1].trim().isEmpty()) {
                return listKeyObj[1];
            } else {
                throw new IllegalArgumentException("Key is Null!");
            }
        } else {
            throw new IllegalArgumentException("Data format is incorrect!");
        }
    }
}
