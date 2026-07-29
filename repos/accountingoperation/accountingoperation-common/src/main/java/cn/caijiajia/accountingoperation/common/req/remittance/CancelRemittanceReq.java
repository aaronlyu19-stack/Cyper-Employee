package cn.caijiajia.accountingoperation.common.req.remittance;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * date 2019/8/21
 * time 下午2:34
 *
 * @author lilongsheng
 */

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@ApiModel("取消退汇订单数")
public class CancelRemittanceReq {
    @ApiModelProperty("批次号")
    private String bizSerial;
}
