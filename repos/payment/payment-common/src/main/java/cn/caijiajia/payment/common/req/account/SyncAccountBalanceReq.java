package cn.caijiajia.payment.common.req.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * SyncAccountBalanceReq
 *
 * @author Chongming Zhou
 */
@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "账户余额同步请求参数")
public class SyncAccountBalanceReq {

    @NotEmpty(message = "账户余额列表不能为空")
    @ApiModelProperty(value = "账户余额信息列表")
    private List<AccountBalance> balanceList;


    /**
     * 账户余额参数
     */
    @Getter
    @Setter
    @ToString
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "账户余额参数")
    public static class AccountBalance {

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

        @NotNull(message = "银行交易日期不能为空")
        @ApiModelProperty(value = "银行交易日期")
        private Date bankTransactionDate;

        @NotNull(message = "账户余额不能为空")
        @ApiModelProperty(value = "账户余额，单位：分")
        private Long accountBalance;

        @ApiModelProperty(value = "可用余额，单位：分")
        private Long availableBalance;

        @ApiModelProperty(value = "冻结余额，单位：分")
        private Long frozenBalance;

    }

}
