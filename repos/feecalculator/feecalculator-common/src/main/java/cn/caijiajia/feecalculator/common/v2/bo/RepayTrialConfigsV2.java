package cn.caijiajia.feecalculator.common.v2.bo;

import cn.caijiajia.feecalculator.common.constant.EarlySettleJudgeTypeEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author yinjiaqi
 * @Date 2019/8/31 18:28
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayTrialConfigsV2 {

    @ApiModelProperty("提前结清计算规则")
    private String earlySettleFeeRule;

    @ApiModelProperty("资金方收费上限")
    private BigDecimal highestIrr;

    @ApiModelProperty("提前结清判断规则")
    private EarlySettleJudgeTypeEnum earlySettleJudgeTypeEnum;

    private BigDecimal capitalIrr;

    @Deprecated
    @ApiModelProperty("资方提前结清收取金额明细")
    private BankEarlySettleInfo bankEarlySettleInfo;

    /**
     * 允许使用优惠券的余额成分 null or empty 所有都允许(默认)
     */
    @ApiModelProperty("还款优惠券可抵扣的余额成分 null or empty 所有都允许(默认)")
    private List<ComponentsEnum> allowCouponComponents;


}
