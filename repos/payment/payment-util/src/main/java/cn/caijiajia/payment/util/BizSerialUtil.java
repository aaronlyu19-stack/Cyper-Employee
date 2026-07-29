package cn.caijiajia.payment.util;

import cn.caijiajia.tradecommon.tradeutil.IDUtils;

/**
 * 渠道流水号工具
 *
 * @author: wuqingwu
 * @create: 2025/06/07 18:06
 */
public class BizSerialUtil {

    /**
     * 构建苏商流水号
     * 苏商商户号+时间戳(14)+随机流水号(10位)
     * @return 流水号
     */
    public static String buildSmbSerial(String merchantId){
        return merchantId + DateUtil.getDefaultNow() + IDUtils.getRandomStr(10);
    }
}
