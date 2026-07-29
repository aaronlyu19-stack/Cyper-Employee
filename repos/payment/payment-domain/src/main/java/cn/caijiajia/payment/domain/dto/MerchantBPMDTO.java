package cn.caijiajia.payment.domain.dto;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import io.swagger.annotations.ApiModelProperty;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

public class MerchantBPMDTO {
    /**
     * 支付渠道
     */
    @NotNull(message = "payChannel 不能为空")
    private PayChannelEnum payChannel;
    /**
     * 商户号
     */
    @NotBlank(message = "merchantId 不能为空")
    private String merchantId;
    /**
     * 商户名称
     */
    @NotBlank(message = "merchantName 不能为空")
    private String merchantName;

    /**
     * 支持分账
     */
    @ApiModelProperty("支持分账")
    private Boolean supportShare;

    @NotNull(message = "enabled不能为空")

    @ApiModelProperty("是否生效")
    private Boolean enabled;

    @NotBlank(message = "merchantSubject不能为空")
    private String merchantSubject;

    @NotNull(message = "expireTime不能为空")
    private Date expireTime;

    @Length(max = 500, message = "remark不能超过500个字符")
    private String remark;

    private String merchantInfo;

    @ApiModelProperty("结算银行名称")
    private String settleBankName;
    @ApiModelProperty("结算银行账号")
    private String settleBankAccount;
    @ApiModelProperty("付款银行名称")
    private String paymentBankName;
    @ApiModelProperty("付款银行编码")
    private String paymentBankCode;
    @ApiModelProperty("付款银行账号")
    private String paymentBankAccount;
}
