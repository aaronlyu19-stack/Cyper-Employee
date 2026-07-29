package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.common.req.MulShareInfo;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * 分账
 *
 * @date 2021-09-17 20:20
 */
@Setter
@Getter
public class UserPayLedgerAccountPayGwRequest extends BasePayGwRequest {

    /**
     * 和渠道方交互参数
     */
    private ThirdChannelForm thirdChannelForm;

    @Getter
    @Setter
    public static class ThirdChannelForm {

        /**
         * payment 生成，申请时传给外部的交易流水号
         */
        private String merchSerial;

        /**
         * 商户信息
         */
        private MerchInfo merchInfo;

        /**
         * 代收交易信息
         */
        private TransInfo transInfo;
        
    }

    /**
     * 交易信息
     */
    @Setter
    @Getter
    public static class TransInfo {

        /**
         * 交易创建时间，trans_share_log.created_at
         */
        private Date createdAt;

        private Date thirdPartyPayTime;

        /**
         * 分账流水号
         */
        private String ledgerAccountMerchSerial;

        /**
         * 交易流水号
         */
        private String userPayThirdPartySerial;

        /**
         * 交易金额，单位：分
         */
        private Long amount;

        /**
         * 分账信息
         */
        private List<MulShareInfo> userPayMulShareInfoList;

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
