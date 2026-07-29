package cn.caijiajia.feecalculator.common.v3.req;

import cn.caijiajia.feecalculator.common.constant.SubComponentsEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zhangxin
 * @date 2020-11-26 14:55
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel("还款单")
public class TrialDeduct {

    @ApiModelProperty("流水号，响应原样返回")
    @NotNull(message = "bizSerial 不能为空")
    private String bizSerial;

    @ApiModelProperty("试算金额")
    @NotNull(message = "trialAmount 不能为空")
    @Min(0)
    private Integer trialAmount;

    @ApiModelProperty("扣款方式")
    private String deductType;

//    @NotNull(message = "trialComponents 不能为空")
    @ApiModelProperty("抵扣成分列表")
    private List<ComponentsEnum> trialComponents;

    @ApiModelProperty("抵扣子成分列表")
    private List<SubComponentsEnum> trialSubComponents;

    @ApiModelProperty("试算单顺序，从小到大顺序入账")
    @NotNull(message = "order 不能为空")
    private Integer order;


}
