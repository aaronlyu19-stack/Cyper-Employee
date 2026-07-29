package cn.caijiajia.hbloandeal.configuration;

import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * @ClassName BocConfig
 * @Author wangzhenbin
 * @Date 2019/3/18 5:50 PM
 * @Version 1.0
 **/
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class BocConfig {

    private String limitHint;
    /**
     * 上海银行首借礼，可用额度话术
     */
    private String limitHintFixedFeeRateCoupon;

    private String debitCardUnsupportedMsg;

    private String creditCardUnsupportedMsg;

    private Integer aVersion;  //安卓版本号

    private Integer iVersion;   //ios版本号

    private List<LoanPropuse> loanPropuses;

    private Map<String, OrderIsGray> orderIsGray;

    private Integer repayLimit; //中银扣款最大金额

    private List<StageConfig> stageConfigs;

    /**
     * prelend 合同和银行是否展示
     */
    private Map<String, PreLendContractAndBankConf> preLendContractAndBankConf;

    /**
     * assetId和productId的映射
     */
    private Map<String, Integer> productIdMapping;

    @Setter
    @Getter
    public static class LoanPropuse {
        private String key;
        private String label;
    }

    @Setter
    @Getter
    public static class OrderIsGray {

        /**
         * 逾期还
         */
        private Boolean exceedRepay;

        /**
         * 到期还
         */
        private Boolean expireRepay;

        /**
         * 提前还
         */
        private Boolean earlyRepay;

        /**
         * 全部结清
         */
        private Boolean allClear;
    }

    @Setter
    @Getter
    public static class StageConfig {
        private Integer key;
        private String text;
        private Integer min;
        private Integer max;
        private String isDefault;
    }

    private String currentPlanNotInTimeMsg = "您的分期计划未到期，暂不能还款，到期时系统会自动扣款，请耐心等待";
    private Map<String, String> currentPlanMsgByAssetId = null;
    private String prepaymentMsg = "根据放款机构要求，您此笔订单不能提前还部分分期计划，您可选择全部结清";

    /**
     * 还款卡不可用message
     */
    private String repayCardDisableMsg;

    private String uncreatedTrialTips;  //未授信试算提示

    /**
     * 还款中话术
     */
    private String thirdPayingMsg;

    @Setter
    @Getter
    public static class PreLendContractAndBankConf {

        /**
         * 合同是否展示
         */
        private Boolean contract;

        /**
         * 合作方银行是否展示
         */
        private Boolean bank;
    }

    private String step2Announcement;
    //是否展示step2Announcement，key是assetId
    private Map<String, Boolean> step2AnnouncementMap;

    private Map<String, String> feeTitles;

    private String lendNoChannelMsg;
}
