package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.client.wrapper.common.BaseTransResultResponse;
import cn.caijiajia.payment.common.enums.CurrencyEnum;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * 代付申请
 *
 * @date 2021-10-31 15:14
 */
@Setter
@Getter
public class QueryAccountElectronicBillInfoPayGwResponse extends BaseTransResultResponse implements IBaseResult {

    private PageInfo pageInfo;

    private AccountInfo accountInfo;

    private List<TransactionInfo> detailList;

    /**
     * 分页信息
     */
    @Setter
    @Getter
    public static class PageInfo {

        /**
         * 总数量
         */
        private int total;

        /**
         * 有下一页：true：有，false：没有
         */
        private boolean hasNextPage;

        /**
         * 最后一页，true：是，false：否
         */
        private boolean isLastPage;

        /**
         * 当前页码
         */
        private int currentPage;

        /**
         * 每页数据量
         */
        private int pageSize;

    }

    /**
     * 账户信息
     */
    @Setter
    @Getter
    public static class AccountInfo {

        /**
         * 账号
         */
        private String accountNo;

        /**
         * 账户名称
         */
        private String accountName;

        /**
         * 开户银行名称
         */
        private String openBank;

        /**
         * 开户行编码
         */
        private String bankType;

    }

    /**
     * 交易信息
     */
    @Setter
    @Getter
    public static class TransactionInfo {

        /**
         * 交易日期
         */
        private Date transactionDate;

        /**
         * 银行流水号
         */
        private String bankSerialNumber;

        /**
         * 借贷类型,1-借;2-贷
         */
        private String loanType;

        /**
         * 发生额
         */
        private long transactionAmount;

        /**
         * 交易用途
         */
        private String purpose;

        /**
         * 摘要
         */
        private String digest;

        /**
         * 对方账号
         */
        private String oppositeAccount;

        /**
         * 对方户名
         */
        private String oppositeName;

        /**
         * 对方开户行
         */
        private String oppositeOpeningBank;

        /**
         * 对账码
         */
        private String checkCode;

        /**
         * ERP业务参考号
         */
        private String settleBusinessReferenceCode;

        /**
         * 回单编号
         */
        private String printInstanceNumber;

        /**
         * 电子回单文件状态,0-未取回 1-已取回
         */
        private String electronicBillStatus;

        /**
         * 回单文件下载地址，从回单文件生成之日起7天内有效。
         */
        private String bucketFileUrl;

        /**
         * 回单文件名称
         */
        private String bucketFileName;

        /**
         * 币种
         */
        private CurrencyEnum currency;

    }

}
