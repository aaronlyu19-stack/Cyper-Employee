package cn.caijiajia.hbloandeal.common.req.enjoypay;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 还享花二维码支付-交易密码凭证
 *
 * @author gyk
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "还享花二维码支付-交易密码凭证")
public class QrcodePwdVoucherReq {

    @ApiModelProperty("凭证")
    private String voucher;

    @ApiModelProperty("交易流水")
    private String tradeSeqNo;

    @ApiModelProperty("二维码")
    private String qrNo;


}

