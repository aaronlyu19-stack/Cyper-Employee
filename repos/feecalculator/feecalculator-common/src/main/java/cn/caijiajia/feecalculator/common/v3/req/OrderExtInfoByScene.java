package cn.caijiajia.feecalculator.common.v3.req;

import cn.caijiajia.feecalculator.common.v3.bo.BankStagePlan;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.Valid;
import java.util.List;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/5/6 2:27 PM
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OrderExtInfoByScene {

    /**
     * HOLD：资方hold账标识，只要订单曾经hold过账，标记就会一直记成存在
     */
    @ApiModelProperty("hold账标识")
    private String fundTag;

    @ApiModelProperty("资方明细，入账试算时需传入")
    @Valid
    private List<BankStagePlan> bankRepayPlans;

    /**
     * 入账回灌类型，空默认非回灌
     * @see cn.caijiajia.feecalculator.common.constant.RechargeTypeEnum
     */
    @ApiModelProperty("本场景入账类型")
    private String rechargeTypeEnum;
}
