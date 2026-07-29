package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.common.constant.TransType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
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
@NoArgsConstructor
@AllArgsConstructor
public class QueryAccountBalanceInfoPayGwRequest extends BasePayGwRequest {
    /**
     * 请求第三方渠道参数
     */
    private QueryAccountBalanceInfoPayGwRequest.ThirdChannelForm thirdChannelForm;

    /**
     * 和第三方渠道交互参数
     */
    @Setter
    @Getter
    public static class ThirdChannelForm {

        /**
         * 账号信息
         */
        private List<AccountInfo> accountInfoList;

        /**
         * 交易信息
         */
        private TransInfo transInfo;

        /**
         * 分页信息
         */
        private PageInfo pageInfo;

        /**
         * 商户号信息，可选，通联支付需要
         */
        private MerchInfo merchInfo;

    }

    @Setter
    @Getter
    public static class AccountInfo {

        /**
         * 账号
         */
        private String accountNo;

    }

    /**
     * 交易信息
     */
    @Setter
    @Getter
    public static class TransInfo {

        /**
         * 交易开始时间
         */
        private Date startDate;

        /**
         * 交易结束时间
         */
        private Date endDate;

        /**
         * 交易类型
         */
        private TransType transType;

    }

    /**
     * 分页信息
     */
    @Setter
    @Getter
    public static class PageInfo {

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
     * 商户信息
     */
    @Setter
    @Getter
    public static class MerchInfo {

        /**
         * 商户号
         */
        private String merchId;

        /**
         * 商户个性化配置信息
         */
        private String merchIdInfoJson;
    }
}
