package cn.caijiajia.lendengine.configuration;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * Created by chencheng on 2018/5/9.
 */
@Data
public class LoanConfigBo {
    //版本号
    private Map<String, Integer> cashConfigVersion;

    private List<String> cashUids;

    //走新逻辑的业务类型
    private List<String> cashBusinessTypes;

    //走轻资产试算列表
    private List<String> trialLightAssets;

    //需要显示日利率的银行
    private List<String> trialDayRates;

    //每个银行对应的产品Id
    private Map<String, Map<String, String>> productIdConfigs;

    private Map<String, Map<Integer, Integer>> groupIdMapping;// key1-businessType, key2-stage

    //不支持使用优惠券的放款方
    private List<String> unSupportCoupons;

    private Map<String, Map<String, String>> feeTitles;

    private Map<String, Map<String, String>> feeResps;

    private Map<String, String> bankMapping;

    private List<String> createOrderNotNeedBusinessTypeBankList;

    /**
     * 支持路由限额的bank list
     */
    private List<String> lendMaxAmountConfigBankList;

    /**
     * @Description: 分期方式选择
     * key: #payBusinessType#-#assetId#
     * value: route or dockingLoanConfigBo.java
     */
    private Map<String, String> stageMethodConfig;

    // 借款限制 bank list
    private List<String> preLendLimitConfigBankList;

    // 优惠券 bank list
    private List<String> couponConfigBankList;

    // 其他信息 bank list
    private List<String> otherConfigBankList;

    // 管制 bank list
    private List<String> blockConfigBankList;

}
