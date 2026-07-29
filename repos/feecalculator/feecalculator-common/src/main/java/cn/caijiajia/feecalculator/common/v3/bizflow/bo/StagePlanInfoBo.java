package cn.caijiajia.feecalculator.common.v3.bizflow.bo;

import cn.caijiajia.feecalculator.common.constant.RechargeTypeEnum;
import cn.caijiajia.feecalculator.common.constant.RepaySceneEnum;
import cn.caijiajia.feecalculator.common.constant.SubComponentsEnum;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.ComponentAmount;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.Map;

/**
 * @author zhangxin
 * @date 2020-12-01 16:34
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StagePlanInfoBo {

    private String orderNo;

    @ApiModelProperty("分期号")
    private String stagePlanNo;

    @ApiModelProperty("账期")
    private String stmtNo;

    @ApiModelProperty("当前分期数")
    private Integer stageNo;

    /**
     * 枚举值同loancore中termStatus
     * @see cn.sunline.cls.param.enums.TermStatus
     */
    @ApiModelProperty("分期状态")
    private String termStatus;

    @ApiModelProperty("本次还款订单回灌类型")
    private RechargeTypeEnum rechargeType;

    /**
     * 分期还款方式
     */
    @ApiModelProperty("分期状态")
    private RepaySceneEnum repayScene;

    @ApiModelProperty("分期应还日期")
    private Date repaymentDate;

    @ApiModelProperty("分期结清日期")
    private Date repaidAt;

    @ApiModelProperty("利息优惠金额")
    private Integer couponFee;

    @ApiModelProperty("担保费优惠金额")
    private Integer couponGuarFee;

    @ApiModelProperty("AMC优惠金额")
    private Integer couponAmcFee;

    @ApiModelProperty("切点内担保费优惠金额")
    private Integer couponGuarFeeIn;

    @ApiModelProperty("切点外担保费优惠金额")
    private Integer couponGuarFeeOut;

    @ApiModelProperty("支付标识-Y-支付锁单中，分期维度")
    private String payFlag;

    @ApiModelProperty("分期成分金额")
    private Map<ComponentsEnum, ComponentAmount> componentAmountMap;

    @ApiModelProperty("分期成分变动明细")
    private Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo;

    @ApiModelProperty("分期子成分变动明细")
    private Map<SubComponentsEnum, AdjustAmountInfoBo> subAdjustAmountInfoBo;

}
