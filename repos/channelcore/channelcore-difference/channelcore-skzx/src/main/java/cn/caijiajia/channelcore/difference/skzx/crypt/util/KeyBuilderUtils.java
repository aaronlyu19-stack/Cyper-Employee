package cn.caijiajia.channelcore.difference.skzx.crypt.util;

import cn.caijiajia.channelcore.difference.skzx.crypt.enums.EncryptEnum;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.Random;

/**
 * 秘钥生产工具类
 *
 * @author wangtaotao
 */
public class KeyBuilderUtils {
    /**
     * 所有可选字符的长度
     */
    private static final int CHAR_LENGTH = 94;
    /**
     * ACSII码表中非空格可显示字符的起始index
     */
    private static final int ASCII_START_INDEX = 33;

    public static String randomPsd(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            int randomInx = (new Random().nextInt() & Integer.MAX_VALUE) % CHAR_LENGTH;
            sb.append((char) (randomInx + ASCII_START_INDEX));
        }
        return sb.toString();
    }

    public static String initKey(String algorithm) throws NoSuchAlgorithmException, InvalidKeyException, InvalidKeySpecException {
        if (algorithm.equalsIgnoreCase(EncryptEnum.AES.getCode())) {
            return AesKeyBuilder.initKey();
        }
        if (algorithm.equalsIgnoreCase(EncryptEnum.DES.getCode())) {
            return DesKeyBuilder.initKey();
        }
        throw new NoSuchAlgorithmException();
    }
}
