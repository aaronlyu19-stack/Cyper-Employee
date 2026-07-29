package cn.caijiajia.feecalculator.common.v3.resp;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RepaymentTrialVirtuallyRespV3 {

    @ApiModelProperty("还款后订单终态信息")
    Map<String, RepaymentOrderResult> orderResultMap;

    @ApiModelProperty("订单配置，入账试算时使用，账期制试算时返回")
    JSONObject repayTrialConfigsMap;

}
