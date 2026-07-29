package cn.caijiajia.payment.service.paychannel.yqb.service.iaps.util;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.service.paychannel.yqb.bo.YqbBaseConfig;
import cn.caijiajia.payment.service.paychannel.yqb.constant.YqbConstant;
import cn.caijiajia.payment.util.PayExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/9/23
 */
public class RespDealUtils {

    private RespDealUtils() {
    }

    public static Map<String, String> checkAndDealResp(String respStr, YqbBaseConfig yqbBaseConfig) {
        Map<String, String> checkedMap = RespDealUtils.createTreeMap(respStr);
        Map<String, String> returnMap = Maps.newHashMap(checkedMap);
        RespDealUtils.checkResponse(checkedMap, yqbBaseConfig);
        return returnMap;
    }

    private static void checkResponse(Map<String, String> map, YqbBaseConfig yqbBaseConfig) {
        String signMethod = map.remove("signMethod");
        if (!YqbConstant.IAPS_HASH_FUNC.equals(signMethod)) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.YQB_IAPS_HASH_FUNC, "IAPS_HASH_FUNC：" + YqbConstant.IAPS_HASH_FUNC + " ,signMethod: " + signMethod + " " + JSON.toJSONString(map));
        }
        String signatureRemote = map.remove("signature");
        String signatureLocal = IapsEncryptUtils.createSignature(map, yqbBaseConfig);
        if (!StringUtils.equals(signatureLocal, signatureRemote)) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.YQB_IAPS_SIGNITURE_VERIFY_ERROR, "IAPS_HASH_FUNC：" + YqbConstant.IAPS_HASH_FUNC + " ,signMethod: " + signMethod + " " + JSON.toJSONString(map));
        }
    }

    private static Map<String, String> createTreeMap(String s) {
        Map<String, String> map = Maps.newTreeMap();
        if (StringUtils.isNotBlank(s)) {
            for (String entryStr : s.split("&")) {
                String[] entryArray = entryStr.split("=");
                if (entryArray.length <= 1) {
                    continue;
                }
                String key = StringUtils.trimToNull(entryArray[0]);
                String value = StringUtils.trimToNull(entryArray[1]);
                if (key == null || value == null) {
                    continue;
                }
                map.put(key, value);
            }
        }
        return map;
    }

}
