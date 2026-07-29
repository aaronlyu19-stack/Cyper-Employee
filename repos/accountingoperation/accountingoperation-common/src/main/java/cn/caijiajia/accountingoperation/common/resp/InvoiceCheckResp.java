package cn.caijiajia.accountingoperation.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 开票信息校验申请响应
 *
 * @author wangtaotao
 * @date 2026/04/03
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("开票信息校验申请响应")
public class InvoiceCheckResp {

    @ApiModelProperty("业务流水号")
    private String bizSerial;

    @ApiModelProperty("每个订单的校验结果")
    private List<OrderCheckResult> checkResults;
}
