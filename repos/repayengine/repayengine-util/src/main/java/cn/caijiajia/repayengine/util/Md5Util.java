package cn.caijiajia.repayengine.util;

import lombok.extern.slf4j.Slf4j;

import java.security.MessageDigest;

/**
 * @author GengZhuozhuo
 * @date 2021-06-06
 */
@Slf4j
public class Md5Util {

    private static final String[] HEX_DIGITS = {"0", "1", "2", "3", "4", "5",
            "6", "7", "8", "9", "a", "b", "c", "d", "e", "f"};

    /**
     * MD5 加密方法
     *
     * @param origin      初始明文
     * @param charsetName 加密用编码
     * @return 密文
     */
    public static String md5Encode(String origin, String charsetName) {
        String resultString = null;
        try {
            resultString = origin;
            MessageDigest md = MessageDigest.getInstance("MD5");
            if (charsetName == null || "".equals(charsetName)) {
                resultString = byteArrayToHexString(md.digest(resultString.getBytes()));
            } else {
                resultString = byteArrayToHexString(md.digest(resultString.getBytes(charsetName)));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return resultString;
    }

    private static String byteArrayToHexString(byte[] b) {
        StringBuilder resultSb = new StringBuilder();
        for (byte aB : b) {
            resultSb.append(byteToHexString(aB));
        }
        return resultSb.toString();
    }

    private static String byteToHexString(byte b) {
        int n = b;
        if (n < 0) {
            n += 256;
        }
        int d1 = n / 16;
        int d2 = n % 16;
        return HEX_DIGITS[d1] + HEX_DIGITS[d2];
    }

    public static void main(String[] args) {
        String mobile = "15216342095";
        String idNum = "422323196004233456";
        String idNum2 = "422323196004233456";

        String md5Encode = md5Encode(mobile + idNum + idNum2, "");
        System.out.println(md5Encode);
    }
}
