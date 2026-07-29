package cn.caijiajia.accountingoperation.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 开票信息查询提交响应
 *
 * @author wangtaotao
 * @date 2026/04/03
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("开票信息查询提交响应")
public class InvoiceQueryResp {

    @ApiModelProperty("业务流水号")
    private String bizSerial;

    @ApiModelProperty("查询状态: PROCESSING/FAILED")
    private String status;

    @ApiModelProperty("失败原因")
    private String failReason;
}
