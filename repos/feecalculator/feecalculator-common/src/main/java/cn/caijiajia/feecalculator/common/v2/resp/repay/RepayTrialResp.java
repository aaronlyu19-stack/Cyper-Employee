package cn.caijiajia.feecalculator.common.v2.resp.repay;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author lujie
 * @desc:还款试算响应参数
 * @date 2019-07-08 16:59:52
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("还款试算响应参数")
public class RepayTrialResp {

    @ApiModelProperty("还款试算结果列表")
    List<StageOrderRepayTrial> stageOrderRepayTrials;

}
