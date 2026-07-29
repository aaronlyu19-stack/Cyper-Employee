package cn.caijiajia.payment.service.paychannel.yqb.service.caps.util;

import cn.caijiajia.payment.service.paychannel.yqb.bo.YqbBaseConfig;
import cn.caijiajia.payment.service.paychannel.yqb.service.caps.util.encrypt.MspSign;

import java.util.SortedMap;
import java.util.TreeMap;

/**
 * @author liMingLiang
 * @date 2019-04-30
 */
public class CapsEncryptUtils {

    private CapsEncryptUtils() {
    }

    private static SortedMap<String, String> stringToMap(String string) {
        TreeMap<String, String> map = new TreeMap<>();
        String[] arr = string.split("&");
        for (String s : arr) {
            String[] text = s.split("=");
            map.put(text[0], text[1]);
        }
        return map;
    }

    /**
     * 把数组所有元素排序，并按照“参数=参数值”的模式用“&”字符拼接成字符串
     *
     * @param sortedMap 需要排序并参与字符拼接的参数组
     * @return 拼接后字符串
     */
    private static String mapToString(SortedMap<String, String> sortedMap) {
        StringBuilder builder = new StringBuilder();
        sortedMap.forEach((key, value) -> builder.append(key).append("=").append(value).append("&"));
        return builder.substring(0, builder.length() - 1);
    }

    public static void verifySignForMerchantAmount(String respSignaturePlaintext, String signature, YqbBaseConfig yqbBaseConfig) {
        SortedMap<String, String> map = stringToMap(respSignaturePlaintext);
        respSignaturePlaintext = mapToString(map);
        MspSign.verifySign(yqbBaseConfig.getRsaPublicKey(), signature, respSignaturePlaintext);
    }
}
