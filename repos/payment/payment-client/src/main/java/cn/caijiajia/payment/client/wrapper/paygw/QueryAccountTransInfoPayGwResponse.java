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
public class QueryAccountTransInfoPayGwResponse extends BaseTransResultResponse implements IBaseResult {

    private PageInfo pageInfo;

    private List<DetailInfo> detailList;

    /**
     * 分页信息
     */
    @Setter
    @Getter
    public static class DetailInfo {

        private AccountInfo accountInfo;

        private List<TransactionInfo> transactionInfoList;

    }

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

//        "oppositeAccount":"755930515810902",
//        "transactionSerialNumber":"2023111500000155",
//        "loanType":"2",
//        "purpose":"上划",
//        "detailSource":"B",
//        "oppositeName":"银企直联票据测试企业1",
//        "detailType":"2",
//        "accountStatus":"0",
//        "accountNature":"Z",
//        "unitCode":"0001",
//        "bankTransactionDate":1699971873000,
//        "digest":"资金上收",
//        "unitName":"上海分行演示环境",
//        "oppositeOpeningBank":"招商银行深圳分行深圳蛇口支行测试最长一二三四五六七八九十壹贰",
//        "valueDate":1699891200000,
//        "transactionCode":"CPUA",
//        "bankSerialNumber":"C0446Q60004EGBZ",
//        "checkCode":"DZM202311150000004418",
//        "paymentNatureFlag":"3",
//        "accountBalance":574558908157,
//        "incurredAmount":191428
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
         * 交易流水号
         */
        private String transactionSerialNumber;

        /**
         * 银行流水号
         */
        private String bankSerialNumber;

        /**
         * 借贷类型,1-借;2-贷
         */
        private String loanType;

        /**
         * 交易用途
         */
        private String purpose;

        /**
         * 交易日期
         */
        private Date bankTransactionDate;

        /**
         * 起息日
         */
        private Date valueDate;

        /**
         * 摘要
         */
        private String digest;

        /**
         * 交易后余额
         */
        private long accountBalance;

        /**
         * 发生额
         */
        private long incurredAmount;

        /**
         * 账户状态,0-正常，1-销户
         */
        private String accountStatus;

        private String transactionCode;

        private String voucherCode;

        private Date bookingDate;

        /**
         * 单位编码
         */
        private String unitCode;

        /**
         * 单位名称
         */
        private String unitName;

        /**
         * 对账码
         */
        private String checkCode;

        /**
         * 币种
         */
        private CurrencyEnum currency;

    }

}
