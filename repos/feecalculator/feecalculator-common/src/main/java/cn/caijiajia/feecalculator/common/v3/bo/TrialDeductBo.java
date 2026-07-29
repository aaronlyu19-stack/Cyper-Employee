package cn.caijiajia.feecalculator.common.v3.bo;

import cn.caijiajia.feecalculator.common.constant.SubComponentsEnum;
import cn.caijiajia.feecalculator.common.constant.TrialDeductTypeEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * @author zhangxin
 * @date 2020-11-26 14:55
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("还款单")
public class TrialDeductBo {

    @ApiModelProperty("流水号，响应原样返回")
    private String bizSerial;

    @ApiModelProperty("试算金额")
    private Integer trialAmount;

    @ApiModelProperty("扣款方式")
    private String deductType;

    @ApiModelProperty("抵扣成分列表")
    private List<ComponentsEnum> trialComponents;

    @ApiModelProperty("抵扣子成分列表")
    private List<SubComponentsEnum> trialSubComponents;

    @ApiModelProperty("试算单顺序，从小到大顺序入账")
    private Integer order;

    @ApiModelProperty("溢缴款单还是银行卡单")
    private TrialDeductTypeEnum type;


}
