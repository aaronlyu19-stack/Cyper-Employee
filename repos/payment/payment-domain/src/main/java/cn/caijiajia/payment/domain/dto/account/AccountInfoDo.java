package cn.caijiajia.payment.domain.dto.account;

import cn.caijiajia.payment.common.enums.AccountStatusEnum;
import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import cn.caijiajia.payment.common.enums.CurrencyEnum;
import cn.caijiajia.payment.domain.bo.account.QueryAccountDataInput;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Objects;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountInfoDo {

    private Long id;

    private String accountId;

    private String accountNo;

    private AccountTypeV2Enum accountType;

    private String bankType;

    private String bankTypeName;

    private String accountName;

    private String accountStatus;

    private Date openDate;

    private Date cancelDate;

    private String cancelReason;

    private CurrencyEnum currency;

    /**
     * 账户来源，上游通过接口方式查询时创建的账户还是交易明细文件导入时创建的账户
     */
    private String ext;

    private String ext2;

    private ExtJson extJson;

    private Date createdAt;

    private Date updatedAt;

    public AccountInfoDo.ExtJson fetchExtend() {
        if (Objects.isNull(extJson)) {
            extJson = new AccountInfoDo.ExtJson();
        }
        return extJson;
    }

    @Data
    public static class ExtJson {

        /**
         * 担保方
         */
        private String guarantor;

        /**
         * 资金方
         */
        private String funder;

        /**
         * 担保模式
         */
        private String guaranteeMode;

        /**
         * 预存款类型
         */
        private String preDepositType;
    }

    public static AccountInfoDo initAccountInfoDo(QueryAccountDataInput queryAccountDataInput) {
        AccountInfoDo accountInfoDo = new AccountInfoDo();
        AccountTypeV2Enum accountTypeEnum = queryAccountDataInput.getAccountType();
        accountInfoDo.setAccountNo(queryAccountDataInput.getAccountNo());
        accountInfoDo.setAccountType(accountTypeEnum);
        accountInfoDo.setBankType(queryAccountDataInput.getBankType());
        accountInfoDo.setAccountStatus(AccountStatusEnum.NORMAL.getCode());
        accountInfoDo.setCurrency(queryAccountDataInput.getCurrency());


        return accountInfoDo;
    }
}
