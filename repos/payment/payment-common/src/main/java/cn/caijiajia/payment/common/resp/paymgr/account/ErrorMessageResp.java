package cn.caijiajia.payment.common.resp.paymgr.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 错误信息明细
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "错误信息明细")
public class ErrorMessageResp {

    /**
     * 银行编号
     */
    @ApiModelProperty(value = "银行编号")
    private String bankCode;

    /**
     * 银行名称
     */
    @ApiModelProperty(value = "银行名称")
    private String bankName;

    /**
     * 错误字段
     */
    @ApiModelProperty(value = "错误字段")
    private String fieldName;

    /**
     * 错误信息
     */
    @ApiModelProperty(value = "错误信息")
    private String message;

    /**
     * 银行交易流水号，使用场景：交易流水明细上传时明细记录有误会
     */
    @ApiModelProperty(value = "银行交易流水号，使用场景：交易流水明细上传时明细记录有误会")
    private String bankSerialNumber;
}
