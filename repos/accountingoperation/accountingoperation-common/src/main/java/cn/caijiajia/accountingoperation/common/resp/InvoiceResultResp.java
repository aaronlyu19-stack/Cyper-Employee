package cn.caijiajia.accountingoperation.common.resp;

import cn.caijiajia.accountingoperation.common.dto.RepayInvoiceDetailDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 开票信息结果查询响应
 *
 * @author wangtaotao
 * @date 2026/04/03
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("开票信息结果查询响应")
public class InvoiceResultResp {

    @ApiModelProperty("业务流水号")
    private String bizSerial;

    @ApiModelProperty("查询状态: PROCESSING/SUCCESS/FAILED")
    private String status;

    @ApiModelProperty("失败原因")
    private String failReason;

    @ApiModelProperty("开票明细列表")
    private List<RepayInvoiceDetailDTO> invoiceDetails;
}
