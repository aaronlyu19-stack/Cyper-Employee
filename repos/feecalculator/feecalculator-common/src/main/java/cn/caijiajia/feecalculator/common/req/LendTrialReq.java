package cn.caijiajia.feecalculator.common.req;

import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.productconfig.common.constant.RateType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Created by wangzhiwei on 17/9/5.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("试算请求")
public class LendTrialReq {
    @NonNull
    private Integer principal;

    @NotNull
    @Size(min = 1, max = 1)
    private Map<RateType, BigDecimal> rate;

    @NotNull
    private Integer totalStage;

    /**
     * 算息方式(CalculationMethodEnum枚举值)
     */
    @ApiModelProperty("算息方式")
    @NotNull
    private String types;

    private String couponId;

    private Coupon coupon;

    /**
     * 优惠券只调减保费
     */
    private Boolean couponAdjustWarrantyFee;

    /**
     * 优惠券条件成分 warrantyFee, fee, 以","分割
     */
    @Deprecated
    private List<ComponentsEnum> allowAdjustComponents;

    /**
     * 优惠券条件成分 warrantyFee, fee, 以","分割
     */
    private List<ComponentsEnum> allowCouponComponents;

    /**
     * 目前只有新上海银行有多挡费率
     */
    @ApiModelProperty("多挡费率")
    private List<BigDecimal> multiAnnualFeeRate;

    /**
     * 资金成本IRR
     */
    private BigDecimal capitalIRR;
    /**
     * 对客IRR,用户年化费率
     */
    private BigDecimal annualFeeRate;
    /**
     * 原始对客定价
     */
    private BigDecimal originalFeeRate;
    /**
     * 倍数
     */
    private BigDecimal multiple;

    @ApiModelProperty("起息日")
    private Date initInterestDate;

    /**
     * 算息天数
     */
    @ApiModelProperty("算息天数")
    private Integer interestDays;

    @ApiModelProperty("资金方分期明细")
    private BankStageOrderBo bankStageOrderBo;

    @ApiModelProperty("借款日期")
    private Date lendDate;

    /**=================== 轻资产 =======================*/
    private String uid;
    private String bank;
    private Integer amount;
    private Integer stage;
    private String assetId;
    private String businessType;

}
