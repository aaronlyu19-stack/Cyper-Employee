package cn.caijiajia.lendengine.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author 黄昊
 * @date 2024/6/11 10:54 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UseConditionsBo {

    private String offerType;

    private String offerPeriodsType;

    private Integer offerPeriods;

    private String discountRatioLimit;

    private Double discountRatioLimitValue;

    private Integer minTrade;

    private Integer maxTrade;

    private Integer minLoan;

    private Integer maxLoan;

    private Integer minTradeStage;

    private Integer maxTradeStage;

    private Integer minStages;

    private Integer maxStages;

    private List<String> tradeTypes;

    private String dcpSupportMerchantType;

    private List<String> dcpAccountTypes;

    private List<String> dcpPayChannels;

    private List<String> dcpSupportMerchants;

    private List<String> applyToBizTypes;

    private String mallPayRange;

    private List<String> goodId;

    private List<String> pageId;

    private List<String> vipId;

    private Boolean fluctuant;

    private String formula;

    private String fixedRate;

    private Integer feerateDiscount;

    private BigDecimal fixedFeerate;

    private BigDecimal feerateDiscountLimit;

    private String discountRatio;

    /**
     * 免息天数
     */
    private Integer freeDays;

    /**
     * 新免息券外层提示
     */
    private String lendPageTitle;

    /**
     * 满额借款使用
     */
    private boolean fullMinus;

    /**
     * 首次借款使用
     */
    private Boolean firstLoan;
}
