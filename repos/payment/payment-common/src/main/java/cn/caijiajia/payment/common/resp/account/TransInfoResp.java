package cn.caijiajia.payment.common.resp.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "交易信息")
public class TransInfoResp {

    @ApiModelProperty(value = "银行流水号")
    private String bankSerialNumber;

    @ApiModelProperty(value = "交易流水号")
    private String transactionSerialNumber;

    @ApiModelProperty(value = "银行交易日期")
    private Date bankTransactionDate;

    @ApiModelProperty(value = "起息日")
    private Date valueDate;

    @ApiModelProperty(value = "借贷类型", example = "[{\"code\":\"BORROW\",\"message\":\"借币\"},{\"code\":\"LOAN\",\"message\":\"贷\"}]")
    private String loanType;

    @ApiModelProperty(value = "发生额")
    private long incurredAmount;

    @ApiModelProperty(value = "交易后余额")
    private long accountBalance;

    @ApiModelProperty(value = "用途")
    private String purpose;

    @ApiModelProperty(value = "摘要")
    private String digest;

    @ApiModelProperty(value = "对方账号")
    private String oppositeAccount;

    @ApiModelProperty(value = "对方户名")
    private String oppositeName;

    @ApiModelProperty(value = "对方开户行")
    private String oppositeOpeningBank;

    @ApiModelProperty(value = "交易代码")
    private String transactionCode;

    @ApiModelProperty(value = "币种")
    private String currency;

    @ApiModelProperty(value = "对账码")
    private String checkCode;

    @ApiModelProperty(value = "扩展信息")
    private TransInfoExtend extend;


    /**
     * 扩展信息
     */
    @Data
    public static class TransInfoExtend {

        @ApiModelProperty(value = "认领段")
        private String claimCode;

    }

}
