package cn.caijiajia.payment.common.req.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * SyncAccountTransInfoReq
 *
 * @author Chongming Zhou
 */
@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "账户交易明细同步请求参数")
public class SyncAccountTransInfoReq {

    @NotEmpty(message = "账户交易明细列表不能为空")
    @ApiModelProperty(value = "账户交易明细列表")
    private List<AccountTransInfo> transInfoList;


    /**
     * 账户交易明细参数
     */
    @Getter
    @Setter
    @ToString
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "账户交易明细参数")
    public static class AccountTransInfo {

        /**
         * 账户类型
         *
         * @see cn.caijiajia.payment.common.enums.AccountTypeV2Enum
         */
        @NotEmpty(message = "账户类型不能为空")
        @ApiModelProperty(value = "账户类型")
        private String accountType;

        @NotEmpty(message = "银行编码不能为空")
        @ApiModelProperty(value = "银行编码")
        private String bankType;

        @NotEmpty(message = "账号不能为空")
        @ApiModelProperty(value = "账号")
        private String accountNo;

        @NotEmpty(message = "银行流水号不能为空")
        @ApiModelProperty(value = "银行流水号")
        private String bankSerialNumber;

        @NotNull(message = "银行交易日期不能为空")
        @ApiModelProperty(value = "银行交易日期")
        private Date bankTransactionDate;

        @NotNull(message = "交易类型不能为空")
        @ApiModelProperty(value = "借贷类型", example = "[{\"code\":\"BORROW\",\"message\":\"借币\"},{\"code\":\"LOAN\",\"message\":\"贷\"}]")
        private String loanType;

        @NotNull(message = "发生额不能为空")
        @ApiModelProperty(value = "发生额")
        private Long incurredAmount;

        @ApiModelProperty(value = "交易后余额")
        private Long accountBalance;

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

    }

}
