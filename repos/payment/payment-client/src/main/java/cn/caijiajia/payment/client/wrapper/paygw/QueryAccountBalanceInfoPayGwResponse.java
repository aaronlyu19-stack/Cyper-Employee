package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.client.wrapper.common.BaseTransResultResponse;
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
public class QueryAccountBalanceInfoPayGwResponse extends BaseTransResultResponse implements IBaseResult {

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
         * 余额更新时间
         */
        private Date balanceUpdateTime;

        /**
         * 交易日期
         */
        private Date transactionDate;

        /**
         * 发生额
         */
        private long frozenBalance;

        private long accountBalance;

        /**
         * 最低备付金
         */
        private long minProvisions;

        /**
         * 可用金额
         */
        private long availableBalance;

    }

}
