package cn.caijiajia.feecalculator.common.req.repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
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
public class RefundTrialReq {

    @ApiModelProperty("还款流水号")
    private String repaySerial;

    @ApiModelProperty("还款订单列表-订单制还款使用")
    @NotEmpty
    @Valid
    private List<RefundTrialOrder> repayStageOrders;


}
