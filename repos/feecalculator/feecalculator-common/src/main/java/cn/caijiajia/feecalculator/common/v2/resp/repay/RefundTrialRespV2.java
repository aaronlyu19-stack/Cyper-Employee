package cn.caijiajia.feecalculator.common.v2.resp.repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author zhangxin
 * @date 2019-12-10 11:03
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RefundTrialRespV2 {

    @ApiModelProperty("还款流水号")
    private String repaySerial;

    private List<RefundTrialOrderResp> orderRespList;
}
