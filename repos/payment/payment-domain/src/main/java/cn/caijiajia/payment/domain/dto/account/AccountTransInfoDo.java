package cn.caijiajia.payment.domain.dto.account;

import java.util.Date;
import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import cn.caijiajia.payment.common.enums.CurrencyEnum;
import cn.caijiajia.payment.common.enums.LoanTypeEnum;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountTransInfoDo {

    private Long id;

    // not null
    private String accountId;

    // not null 银行交易日
    private Date bankTransactionDate;

    // not null 交易流水号
    private String transactionSerialNumber;

    private String bankSerialNumber;

    private LoanTypeEnum loanType;

    private Long incurredAmount;

    private Long accountBalance;

    private String purpose;

    private String digest;

    private String oppositeAccount;

    private String oppositeName;

    private String oppositeOpeningBank;

    private Date valueDate;

    private String transactionCode;

    private String checkCode;

    private String voucherCode;

    private Date bookingDate;

    private String electronicBillStatus;

    private String bucketFileUrl;

    private String bucketFileName;

    private String ext;

    private String ext2;

    private AccountTransInfoDo.ExtJson extJson;

    private Date createdAt;

    private String createdBy;

    private Date updatedAt;

    private String updatedBy;

    private CurrencyEnum currency;


    public AccountTransInfoDo.ExtJson fetchExtend() {
        if (Objects.isNull(extJson)) {
            extJson = new AccountTransInfoDo.ExtJson();
        }
        return extJson;
    }

    /**
     * 添加认领段
     *
     * @param claimCode 认领段
     */
    public void addExtJsonClaimCode(String claimCode) {
        AccountTransInfoDo.ExtJson extJson = fetchExtend();
        extJson.setClaimCode(claimCode);
        this.extJson = extJson;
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

        /**
         * 认领段
         */
        private String claimCode;

    }

}
