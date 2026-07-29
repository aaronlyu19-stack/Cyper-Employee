package cn.caijiajia.channelcore.difference.tcfq.utils;

/**
 * 加解密工具
 *
 * @author wangtaotao
 */
public class SecretTools {
    public SecretTools() {
    }

    public static String getEncString(byte[] src, String key) throws Exception {
        return ThreeDesUtil.encryptModeString(src, key);
    }

    public static String getEncString(String src, String key) throws Exception {
        return src != null && src.length() != 0 ? ThreeDesUtil.encryptModeString(src.getBytes(), key) : null;
    }

    public static String getDesString(byte[] src, String key) throws Exception {
        return ThreeDesUtil.decryptModeString(src, key);
    }

    public static String getDesString(String src, String key, String encode) throws Exception {
        return ThreeDesUtil.decryptModeString(src.getBytes(encode), key, encode);
    }
}
