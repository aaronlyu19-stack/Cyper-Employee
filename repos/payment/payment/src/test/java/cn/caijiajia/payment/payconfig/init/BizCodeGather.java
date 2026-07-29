package cn.caijiajia.payment.payconfig.init;

import com.google.common.collect.Lists;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2019-07-09
 */
public class BizCodeGather {

    public static List<String> normalShare() {
        return Lists.newArrayList(
                "ZAB",
                "YUECAI_1",
                "HB-101"
        );
    }

    public static List<String> normalLanShan() {
        return Lists.newArrayList(
                "LANSHAN_SERVICE",
                "LANSHAN_INSURE",
                "LANSHAN_TBJ",
                "LANSHAN_SSJ",
                "LANSHAN_MNW",
                "LANSHAN_ZRB"
        );
    }

    public static List<String> normal() {
        return Lists.newArrayList(
                "FOCUS_LOAN",
                "HNBHFB",
                "HFB",
                "BOSC",
                "SELF",
                "ZYB",
                "BQD",
                "INSURE",
                "ZRB",
                "FENGJR_HEAVY",
                "TBJ",
                "JINDAN",
                "BOSC_V2",
                "VIPSHIP",
                "HAIER",
                "ENJOY_FOCUS_LOAN",
                "NOAH",
                "SNCFC",
                "WACAI",
                "GUOTONG",
                "HFB_V2",
                "JDJR",
                "BOBCFC",
                "WCXD",
                "NJCB",
                "COUPON",
                "FOTIC",
                "SSJ",
                "YNTRUST"
        );
    }

    public static List<String> merchPay() {
        return Lists.newArrayList(
                "CT_REFUND",
                "VIP_REFUND",
                "INSURE_REFUND",
                "BALANCE_WITHDRAW",
                "FOCUS_LOAN"
        );
    }

    public static List<String> corporateMerchPay() {
        return Lists.newArrayList(
                "SNCFC_MERCH_PAY",
                "NJCB_MERCH_PAY"
        );
    }
}
