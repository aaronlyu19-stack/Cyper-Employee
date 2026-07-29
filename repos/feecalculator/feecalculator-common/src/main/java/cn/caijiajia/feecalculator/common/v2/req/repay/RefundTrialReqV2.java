package cn.caijiajia.feecalculator.common.v2.req.repay;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author zhangxin
 * @date 2019-12-10 09:40
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RefundTrialReqV2 {

    @ApiModelProperty("还款流水号")
    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String repaySerial;

    @ApiModelProperty("还款订单列表-订单制还款使用")
    @NotEmpty
    @Valid
    private List<RefundTrialOrderV2> repayStageOrders;


}
