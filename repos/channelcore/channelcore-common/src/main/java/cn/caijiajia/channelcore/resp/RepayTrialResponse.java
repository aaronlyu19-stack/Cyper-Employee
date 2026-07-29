package cn.caijiajia.channelcore.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * <pre>
 *todo-gzz: error 和查询公用一个响应
 * </pre>
 * Created by wangtaotao on 2024/8/14.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RepayTrialResponse extends BaseResp {

    @ApiModelProperty("本次还款总金额")
    private Integer repayTotalAmount;

    @ApiModelProperty("还款订单")
    private List<RepayTrialOrderInfo> repayStageOrderList;

}
