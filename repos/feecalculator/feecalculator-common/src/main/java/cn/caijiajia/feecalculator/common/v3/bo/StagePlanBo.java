package cn.caijiajia.feecalculator.common.v3.bo;

import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;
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
public class StagePlanBo {

    @ApiModelProperty("分期号")
    private String stagePlanNo;

    @ApiModelProperty("账期")
    private String stmtNo;

    @ApiModelProperty("当前分期数")
    private Integer stageNo;

    @ApiModelProperty("分期应还日期")
    private Date repaymentDate;

    @ApiModelProperty("分期成分金额")
    private Map<ComponentsEnum, ComponentAmount> componentAmountMap;

    @ApiModelProperty("分期成分变动明细")
    private Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo;

    @ApiModelProperty("未还的成分")
    private List<ComponentsEnum> notRepayComponents;


}
