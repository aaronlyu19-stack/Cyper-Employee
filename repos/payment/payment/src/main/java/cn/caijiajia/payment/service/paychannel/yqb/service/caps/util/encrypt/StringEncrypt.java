package cn.caijiajia.payment.service.paychannel.yqb.service.caps.util.encrypt;

import org.apache.commons.lang3.StringUtils;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * @author liMingLiang
 * @date 2019-01-09
 */
public class StringEncrypt {

    private StringEncrypt() {
    }

    /**
     * 对字符串加密,加密算法使用MD5,SHA-1,SHA-256,默认使用SHA-1
     *
     * @param strSrc  要加密的字符串
     * @param encName 加密类型 SHA-256
     * @param charset UTF-8
     */
    public static String encryptPwd(String strSrc, String encName, String charset, String hashKey) throws UnsupportedEncodingException {
        if (strSrc == null) {
            return null;
        }
        if (StringUtils.isNotBlank(hashKey)) {
            strSrc = strSrc + hashKey;
        }
        byte[] bt = strSrc.getBytes(charset);
        MessageDigest md;
        String strDes;
        try {
            if (StringUtils.isBlank(encName)) {
                encName = "SHA-1";
            }
            md = MessageDigest.getInstance(encName);
            md.update(bt);
            // to HexString
            strDes = bytes2Hex(md.digest());
        } catch (NoSuchAlgorithmException e) {
            return null;
        }
        return strDes;
    }

    private static String bytes2Hex(byte[] bts) {
        StringBuilder des = new StringBuilder();
        String tmp;
        for (byte bt : bts) {
            tmp = (Integer.toHexString(bt & 0xFF));
            if (tmp.length() == 1) {
                des.append("0");
            }
            des.append(tmp);
        }
        return des.toString();
    }
}
