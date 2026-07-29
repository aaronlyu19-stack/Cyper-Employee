package cn.caijiajia.channelcore.difference.fql.util;

import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;

/**
 * @description: URL工具类
 * @author: xiajiyun
 * @createDate: 2023-04-03 2:55 下午
 */
public class URLDecoderUtil {

    /**
     * URL解码
     * @param encodeStr
     * @return
     * @throws UnsupportedEncodingException
     */
    @SneakyThrows
    public static String getDecode(String encodeStr) {
        String[] uppercase = new String[0XFF + 1];
        String[] lowercase = new String[0XFF + 1];
        for (int i = 0; i <= 0XFF; i++) {
            uppercase[i] = "%" + String.format("%02x", i);
            lowercase[i] = uppercase[i];
            uppercase[i] = uppercase[i].toUpperCase();
        }
        String s = StringUtils.replaceEach(encodeStr, lowercase, uppercase);
        return URLDecoder.decode(s,"UTF-8");
    }

//    public static void main(String[] args) {
//        String url = "https%3A%2F%2Fimg1.fenqile.com%2Fhumanface%2FM00%2F21%2FE2%2FEgkFAFd6TWaACeNMAAAo0yu6xmE278.jpg%3Fe%3D1680548556%26token%3Da7e1ce3b9d78dcce3130ae35dfd7f945d7df54fa%3Aa9efaee305dcb49da9c0dbfd69c1b59c7d5c429c%3A8C2ADC40F537A4F2A18DFFB13BAB69CA3BF8BD0D562C3247570C8CCAEFF28E009CAEF060305F8E8D05F0A98A37FFA3B6AA397D7DE12F776562E39A9DC4957D6D";
//        String decode = getDecode(url);
//        System.out.println(decode);
//    }

}
