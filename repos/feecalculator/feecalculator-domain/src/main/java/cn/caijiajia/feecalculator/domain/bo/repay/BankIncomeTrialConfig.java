package cn.caijiajia.feecalculator.domain.bo.repay;

import cn.caijiajia.feecalculator.common.constant.EarlySettleJudgeTypeEnum;
import cn.caijiajia.productconfig.common.bo.OrderedItem;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author zhangxin
 * @date 2020-11-02 14:44
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BankIncomeTrialConfig {

    @ApiModelProperty("资金成本")
    private BigDecimal capitalIrr;

    @ApiModelProperty("冲账顺序")
    private List<OrderedItem<ComponentsEnum>> incomeOrder;

    @ApiModelProperty("提前结清计算规则")
    private String earlySettleFeeRule;

    @ApiModelProperty("资金方收费上线")
    private BigDecimal highestIrr;

    @ApiModelProperty("提前结清判断规则")
    private EarlySettleJudgeTypeEnum earlySettleJudgeType;



}
