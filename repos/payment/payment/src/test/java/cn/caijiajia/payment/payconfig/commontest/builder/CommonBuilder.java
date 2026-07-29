package cn.caijiajia.payment.payconfig.commontest.builder;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-06-28
 */
public class CommonBuilder {

    private CommonBuilder() {
    }

    public static Object buildFlagChannelMap() {
        Map<String, String> map = Maps.newHashMap();
        map.put("BAOFOOPAY_1", "BAOFOOCONTRACTPAY");
        map.put("ALLINPAY_1", "ALLINCONTRACTPAY");
        map.put("FUIOUPAY_1", "FUIOUCONTRACTPAY");
        map.put("KUAIQIANPAY_1", "KUAIQIANCONTRACTPAY");
        return map;
    }

    public static Map<String, List<String>> buildForBizCodeSupportChannels() {
        Map<String, List<String>> map = Maps.newHashMap();
        return JSON.parseObject("{\n" +
                "  \"HNBHFB\": [\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"JDPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"FUIOUPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"BAIDUPROXYPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\",\n" +
                "    \"ALLINCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"HFB\": [\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"JDPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"FUIOUPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\",\n" +
                "    \"ALLINCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"BOSC\": [\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"JDPAY\",\n" +
                "    \"FUIOUPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\",\n" +
                "    \"ALLINCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"REPAY_CREDIT\": [\n" +
                "    \"CHINAPAY\"\n" +
                "  ],\n" +
                "  \"SELF\": [\n" +
                "    \"FUIOUPAY\",\n" +
                "    \"JDPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\"\n" +
                "  ],\n" +
                "  \"ZYB\": [\n" +
                "    \"JDPAY\",\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"FUIOUPAY\",\n" +
                "    \"BAIDUPROXYPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\",\n" +
                "    \"ALLINCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"FOCUS_LOAN\": [\n" +
                "    \"JDPAY\",\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"FUIOUPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"BAIDUPROXYPAY\",\n" +
                "    \"ALLINCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"BQD\": [\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"JDPAY\",\n" +
                "    \"ALLINCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"ZAB\": [\n" +
                "    \"ALLINPAY\",\n" +
                "    \"FUIOUPAY\",\n" +
                "    \"JDPAY\",\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"ALLINCONTRACTPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"INSURE\": [\n" +
                "    \"ALLINPAY\",\n" +
                "    \"JDPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"ALLINCONTRACTPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"ZRB\": [\n" +
                "    \"JDPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"FUIOUPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\",\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"ALLINCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"FENGJR_HEAVY\": [\n" +
                "    \"JDPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"FUIOUPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\",\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"ALLINCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"TBJ\": [\n" +
                "    \"JDPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"FUIOUPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\",\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"ALLINCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"JINDAN\": [\n" +
                "    \"JDPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"FUIOUPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"ALLINCONTRACTPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"VIPSHIP\": [\n" +
                "    \"JDPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"ALLINCONTRACTPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"HAIER\": [\n" +
                "    \"JDPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"FUIOUPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\",\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"ALLINCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"BOSC_V2\": [\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"JDPAY\",\n" +
                "    \"FUIOUPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"ALLINCONTRACTPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"NOAH\": [\n" +
                "    \"JDPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"FUIOUPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\",\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"ALLINCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"ENJOY_FOCUS_LOAN\": [\n" +
                "    \"JDPAY\",\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"FUIOUPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"ALLINCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"LANSHAN_SERVICE\": [\n" +
                "    \"ALLINCONTRACTPAY\",\n" +
                "    \"JDPAY\"\n" +
                "  ],\n" +
                "  \"LANSHAN_INSURE\": [\n" +
                "    \"ALLINCONTRACTPAY\",\n" +
                "    \"JDPAY\"\n" +
                "  ],\n" +
                "  \"LANSHAN_TBJ\": [\n" +
                "    \"ALLINCONTRACTPAY\",\n" +
                "    \"JDPAY\"\n" +
                "  ],\n" +
                "  \"LANSHAN_SSJ\": [\n" +
                "    \"ALLINCONTRACTPAY\",\n" +
                "    \"JDPAY\"\n" +
                "  ],\n" +
                "  \"LANSHAN_ZRB\": [\n" +
                "    \"ALLINCONTRACTPAY\",\n" +
                "    \"JDPAY\"\n" +
                "  ],\n" +
                "  \"LANSHAN_MNW\": [\n" +
                "    \"ALLINCONTRACTPAY\",\n" +
                "    \"JDPAY\"\n" +
                "  ],\n" +
                "  \"SSJ\": [\n" +
                "    \"JDPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"FUIOUPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\",\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"ALLINCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"WACAI\": [\n" +
                "    \"JDPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"ALLINCONTRACTPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"GUOTONG\": [\n" +
                "    \"JDPAY\",\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\",\n" +
                "    \"ALLINCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"SNCFC\": [\n" +
                "    \"JDPAY\",\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\",\n" +
                "    \"ALLINCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"HFB_V2\": [\n" +
                "    \"JDPAY\",\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\",\n" +
                "    \"ALLINCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"BOBCFC\": [\n" +
                "    \"JDPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"ALLINCONTRACTPAY\",\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"JDJR\": [\n" +
                "    \"JDPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"ALLINCONTRACTPAY\",\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"WCXD\": [\n" +
                "    \"JDPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"ALLINCONTRACTPAY\",\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"NJCB\": [\n" +
                "    \"JDPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"ALLINCONTRACTPAY\",\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"COUPON\": [\n" +
                "    \"JDPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"ALLINCONTRACTPAY\",\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"YUECAI_1\": [\n" +
                "    \"ALLINPAY\",\n" +
                "    \"ALLINCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"YUECAI_2\": [\n" +
                "    \"ALLINPAY\",\n" +
                "    \"ALLINCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"YUECAI_3\": [\n" +
                "    \"ALLINPAY\",\n" +
                "    \"ALLINCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"HB-2\": [\n" +
                "    \"ALLINPAY\",\n" +
                "    \"ALLINCONTRACTPAY\"\n" +
                "  ],\n" +
                "  \"FOTIC\": [\n" +
                "    \"JDPAY\",\n" +
                "    \"BAIDUFULLCARDPAY\",\n" +
                "    \"ALLINPAY\",\n" +
                "    \"ALLINCONTRACTPAY\",\n" +
                "    \"BAOFOOPAY\",\n" +
                "    \"BAOFOOCONTRACTPAY\"\n" +
                "  ]\n" +
                "}", Map.class);
    }
}
