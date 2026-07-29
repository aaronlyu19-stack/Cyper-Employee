package cn.caijiajia.payment.common.req.paymgr.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 删除银行流水请求
 */
@Data
@ApiModel(value = "删除银行流水请求")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DeleteAccountTransInfoReq {

    /**
     * 银行编号
     */
    @ApiModelProperty(value = "银行编号")
    @NotBlank(message = "银行编号不能为空")
    private String bankCode;

    /**
     * 银行账号
     */
    @ApiModelProperty(value = "银行账号")
    @NotBlank(message = "银行账号")
    private String bankCardNo;

    /**
     * 交易开始时间
     */
    @ApiModelProperty(value = "交易开始时间")
    @NotNull(message = "交易开始时间")
    private Date startAt;

    /**
     * 交易结束时间
     */
    @ApiModelProperty(value = "交易结束时间")
    @NotNull(message = "交易结束时间")
    private Date endAt;

}
