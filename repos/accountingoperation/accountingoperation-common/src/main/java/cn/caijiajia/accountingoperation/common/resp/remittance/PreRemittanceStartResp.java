package cn.caijiajia.accountingoperation.common.resp.remittance;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * date 2019/8/26
 * time 下午3:04
 *
 * @author lilongsheng
 */
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@ApiModel("退汇订单提交前置校验响应参数")

public class PreRemittanceStartResp {
    @ApiModelProperty("已还款订单map")
    private Map<String, Integer> orderNoPayedMap;

    @ApiModelProperty("已还款订单数量")
    private int payedOrder;
}
