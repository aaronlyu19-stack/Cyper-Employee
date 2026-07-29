package cn.caijiajia.payment.client.wrapper.paygw;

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
public class QueryAccountElectronicBillInfoPayGwRequest extends BasePayGwRequest {
    /**
     * 请求第三方渠道参数
     */
    private QueryAccountElectronicBillInfoPayGwRequest.ThirdChannelForm thirdChannelForm;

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
}
