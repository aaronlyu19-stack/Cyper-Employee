package cn.caijiajia.channelcoreapi.domain.lend;

import cn.caijiajia.lendengine.common.bo.AssetBank;
import cn.caijiajia.lendengine.common.bo.RepayPlanBo;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.List;

/**
 * lendengine借款试算结果
 *
 * @author liuchenglong
 * @date 2025-02-25 19:10
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LeLendSchemeTrailResultBO {

    /**
     * LE原始响应码
     */
    private Integer respCode;
    /**
     * LE响应描述
     */
    private String respMsg;

    /**
     * 还款计划列表
     */
    private List<RepayPlanBo> repayPlans;
    /**
     * 总还款金额（含手续费）
     */
    private Integer totalRepayAmount;
    /**
     * 总借款金额
     */
    private Integer totalLendAmount;
    /**
     * 总保费
     */
    private Integer totalWarrantyFee;
    /**
     * 总手续费
     */
    private Integer totalFee;
    /**
     * 费率
     */
    private String feeRate;
    /**
     * 费率类型
     */
    private String feeType;

    /**
     * 客户层年化费率「仅重资产会返回该值」\n用 customerIRRPreposition 替代
     */
    private BigDecimal customerIRR;

    /**
     * 实际试算的年化费率「仅重资产会返回该值」\n用lendRateIRRPreposition替代
     */
    private BigDecimal lendRateIRR;
    /**
     * 费率描述，某些轻资产方会返回此信息
     */
    private String feeRateDsp;
    /**
     * 费率区间(主要用于TT_NO_CREDIT)
     */
    private String minFeeRate;
    /**
     * 费率区间(主要用于TT_NO_CREDIT)
     */
    private String maxFeeRate;
    /**
     * 总手续费区间(主要用于TT_NO_CREDIT)
     */
    private Integer minTotalFee;
    /**
     * 总手续费区间(主要用于TT_NO_CREDIT)
     */
    private Integer maxTotalFee;
    /**
     * 资方列表
     */
    private List<AssetBank> assetBanks;
    /**
     * 名义综合年化成本
     */
    private BigDecimal nameAnnualFeeRate;
    /**
     * 实际综合年化成本
     */
    private BigDecimal realAnnualFeeRate;
    /**
     * 原始年化
     */
    private BigDecimal originFeeRate;
    /**
     * 借款本金(试算提交金额)
     */
    private Integer applyPrincipal;
    /**
     * 营销减免本金
     */
    private Integer reducePrincipal;
    /**
     * 总抵扣金额;优惠券的总抵扣金额
     */
    private Integer discountAmount;
    /**
     * 借款最终年化利率
     */
    private BigDecimal actualAnnualFeeRate;
    /**
     * 降息总金额（如果有优惠券，包含了优惠券优惠金额）
     */
    private Integer totalCutInterestAmount;
    /**
     * 总服务费
     */
    private Integer totalMerchantFee;
    /**
     * 总利息
     */
    private Integer totalInterest;
    /**
     * 客户层年化费率-统一小数格式
     */
    private BigDecimal customerIRRPreposition;
    /**
     * 实际年化费率-统一小数格式
     */
    private BigDecimal lendRateIRRPreposition;
    /**
     * 资金成本-小数格式
     */
    private BigDecimal capitalIRRPreposition;
    /**
     * 按日反算年化-小数格式
     */
    private BigDecimal irrByDay;
    /**
     * 借款使用天数
     */
    private Integer lendDays;

    public boolean isSuccess() {
        return 200 == this.respCode;
    }

}
