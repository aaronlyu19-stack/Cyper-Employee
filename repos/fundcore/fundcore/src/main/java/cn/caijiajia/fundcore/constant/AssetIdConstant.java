package cn.caijiajia.fundcore.constant;


import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;

import java.util.*;

/**
 * AssetId常量信息
 */
public class AssetIdConstant {

    public static final String CITICCFC_APICHANNEL = "CITICCFC_APICHANNEL";

    /**
     * 灵活还款资金包
     */
    public static List<String> ANY_REPAY_ASSETID_LIST = Lists.newArrayList("NJBANK_SXJJXZ_LHHK", "NJBANK_ZHX_LHHK", "FMBANK_ZSPH_LHHK","FMBANK_YLC_LHHK");

    /**
     * 需要根据assetId获取放款业务流的资金包
     */
    public static List<String> LEND_BIZKEY_BY_ASSETID_LIST = Lists.newArrayList("NANTU_FOCUSLOAN");

    /**
     * 小贷联合贷业务流key
     */
    public static String JOINT_LOAN_BIZ_KEY = "JOINT_LOAN_BIZ_KEY";

    /**
     * 资方联合贷业务流key
     */
    public static String FUND_JOINT_LOAN_LEND_BIZ_KEY = "FUND_JOINT_LOAN_LEND_BIZ_KEY";


    public static Map<String, String> AssetIdMap = new HashMap<>();


    static {
        AssetIdMap.put("CITICCFC_ZSPH", "CITICCFC_ZSPH");
        AssetIdMap.put("CITICCFC_ZSPH_24", "CITICCFC_ZSPH_24");
        AssetIdMap = Collections.unmodifiableMap(AssetIdMap);

    }
}
