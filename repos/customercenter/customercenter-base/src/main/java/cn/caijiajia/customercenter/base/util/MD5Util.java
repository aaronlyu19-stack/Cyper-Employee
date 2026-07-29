package cn.caijiajia.customercenter.base.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;

/**
 * md5工具
 *
 * @author 林选伟
 * @date 2024-04-15
 */
@Slf4j
public class MD5Util {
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

        if (StringUtils.isBlank(origin)) {
            return null;
        }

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

    public static String sha256(String data) {
        if (StringUtils.isBlank(data)) {
            return null;
        }

        byte[] bytes = sha("SHA-256", data.getBytes(StandardCharsets.UTF_8));
        if (Objects.nonNull(bytes)) {
            return byteArrayToHexString(bytes);
        }
        return null;
    }

    private static byte[] sha(String algorithm, byte[] bytes) {
        try {
            MessageDigest md = MessageDigest.getInstance(algorithm);
            return md.digest(bytes);
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return null;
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
}
