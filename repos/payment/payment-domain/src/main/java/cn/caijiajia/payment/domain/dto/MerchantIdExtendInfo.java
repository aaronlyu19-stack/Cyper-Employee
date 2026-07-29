package cn.caijiajia.payment.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class MerchantIdExtendInfo {
    @ApiModelProperty("结算银行名称")
    private String settleBankName;
    @ApiModelProperty("结算银行账号")
    private String settleBankAccount;
    @ApiModelProperty("合作方类型")
    private String partnerType;
    @ApiModelProperty("合作方名称")
    private String partnerName;
    @ApiModelProperty("付款银行名称")
    private String paymentBankName;
    @ApiModelProperty("付款银行编码")
    private String paymentBankCode;
    @ApiModelProperty("付款银行账号")
    private String paymentBankAccount;
    @ApiModelProperty("结算时效")
    private String settlementTimeEffectuate;
    @ApiModelProperty("支付能力")
    private List<String> payCapacityList;
}
