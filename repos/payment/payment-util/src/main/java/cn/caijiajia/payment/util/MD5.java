package cn.caijiajia.payment.util;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class MD5 {

    /**
     * @deprecated 算法有缺陷，不可再次使用
     */
    @Deprecated
    public static String md5Common(String text, String charset) throws UnsupportedEncodingException, NoSuchAlgorithmException {
        if (charset == null || charset.length() == 0) {
            charset = "UTF-8";
        }
        byte[] bytes = text.getBytes(charset);

        MessageDigest messageDigest = MessageDigest.getInstance("MD5");
        messageDigest.update(bytes);
        bytes = messageDigest.digest();
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < bytes.length; i++) {
            if (Integer.toHexString(0xFF & bytes[i]).length() == 1) {
                builder.append("0").append(
                        Integer.toHexString(0xFF & bytes[i]));// NOSONAR 方法已废弃，该缺陷不再修改
            } else {
                builder.append(Integer.toHexString(0xFF & bytes[i]));// NOSONAR 方法已废弃，该缺陷不再修改
            }
        }
        return builder.toString();

    }

    /**
     * MD5方法
     *
     * @param text    明文
     * @param charset 密钥
     * @return 密文
     * @throws Exception
     */
    public static String md5(String text, String charset) throws Exception {
        if (charset == null || charset.length() == 0) {
            charset = "UTF-8";
        }

        byte[] bytes = text.getBytes(charset);

        MessageDigest messageDigest = MessageDigest.getInstance("MD5");
        messageDigest.update(bytes);
        bytes = messageDigest.digest();

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < bytes.length; i++) {
            if ((bytes[i] & 0xff) < 0x10) {
                sb.append("0");
            }

            sb.append(Long.toString(bytes[i] & 0xff, 16));
        }

        return sb.toString().toLowerCase();
    }

    /**
     * MD5验证方法
     *
     * @param text    明文
     * @param charset 字符编码
     * @param md5     密文
     * @return true/false
     * @throws Exception
     */
    public static boolean verify(String text, String charset, String md5) throws Exception {
        String md5Text = md5(text, charset);
        if (md5Text.equalsIgnoreCase(md5)) {
            return true;
        }

        return false;
    }

    /**
     * MD5值计算<p>
     * MD5的算法在RFC1321 中定义:
     * 在RFC 1321中，给出了Test suite用来检验你的实现是否正确：
     * MD5 ("") = d41d8cd98f00b204e9800998ecf8427e
     * MD5 ("a") = 0cc175b9c0f1b6a831c399e269772661
     * MD5 ("abc") = 900150983cd24fb0d6963f7d28e17f72
     * MD5 ("message digest") = f96b697d7cb7938d525a2f31aaf161d0
     * MD5 ("abcdefghijklmnopqrstuvwxyz") = c3fcd3d76192e4007dfb496cca67e13b
     * @param res 源字符串
     * @return md5值
     */
    public static final String md5Digest(String res) {
        if (res == null || "".equals(res)) {
            return null;
        }
        char[] hexDigits = { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f' };
        byte[] strTemp;
        try {
            strTemp = res.getBytes("GBK");
        } catch (UnsupportedEncodingException e1) {
            return null;
        }
        try {
            MessageDigest mdTemp = MessageDigest.getInstance("MD5");
            mdTemp.update(strTemp);
            byte[] md = mdTemp.digest();
            int j = md.length;
            char[] str = new char[j * 2];
            int k = 0;
            for (int i = 0; i < j; i++) {
                byte byte0 = md[i];
                str[k++] = hexDigits[byte0 >>> 4 & 0xf];
                str[k++] = hexDigits[byte0 & 0xf];
            }
            String dd = new String(str);
            return dd;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * MD5值计算+Base64<p>
     * MD5的算法在RFC1321 中定义:
     * 在RFC 1321中
     * @param res 源字符串
     * @return md5值
     */
    public static final byte[] md5SrcDigest(String res) {
        if (res == null || "".equals(res)) {
            return null;
        }
        byte[] strTemp = res.getBytes();
        try {
            MessageDigest mdTemp = MessageDigest.getInstance("MD5");
            mdTemp.update(strTemp);
            return mdTemp.digest();
        } catch (Exception e) {
            return null;
        }
    }
    public static void main(String[] args) {
        System.out.println(md5Digest("中文"));
    }
}
