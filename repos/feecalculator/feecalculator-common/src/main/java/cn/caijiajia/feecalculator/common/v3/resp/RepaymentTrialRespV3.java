package cn.caijiajia.feecalculator.common.v3.resp;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * @author zhangxin
 * @date 2020-11-26 18:15
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RepaymentTrialRespV3 {

    @ApiModelProperty("还款详情")
    private List<RepaymentDetailByDeduct> repaymentDetailByDeducts;

    @ApiModelProperty("还款后订单终态信息")
    Map<String, RepaymentOrderResult> orderResultMap;

    @ApiModelProperty("订单配置，入账试算时使用，账期制试算时返回")
    JSONObject repayTrialConfigsMap;

}
