package cn.caijiajia.payment.service.paychannel.lianlianpay.client.extra.util;

import cn.caijiajia.payment.util.PayLog;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @author limingliang
 */
@Slf4j
public class SignUtils {

    private SignUtils() {
    }

    public static String genRsaSign(JSONObject reqObj, String privateKey) {
        // 生成待签名串
        String signSrc = genSignData(reqObj);
        return TraderRSAUtils.sign(privateKey, signSrc);
    }

    /**
     * 生成待签名串
     */
    public static String genSignData(JSONObject jsonObject) {
        StringBuilder content = new StringBuilder();

        // 按照key做首字母升序排列
        List<String> keys = new ArrayList<>(jsonObject.keySet());
        keys.sort(String.CASE_INSENSITIVE_ORDER);
        for (int i = 0; i < keys.size(); i++) {
            String key = keys.get(i);
            // sign 和ip_client 不参与签名
            if ("sign".equals(key)) {
                continue;
            }
            String value = jsonObject.getString(key);
            // 空串不参与签名
            if (StringUtils.isEmpty(value)) {
                continue;
            }
            content.append(i == 0 ? "" : "&").append(key).append("=").append(value);

        }
        String signSrc = content.toString();
        if (signSrc.startsWith("&")) {
            signSrc = signSrc.replaceFirst("&", "");
        }
        return signSrc;
    }

}
