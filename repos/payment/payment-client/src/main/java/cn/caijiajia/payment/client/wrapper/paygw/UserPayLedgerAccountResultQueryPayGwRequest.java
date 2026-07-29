package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.common.constant.BizTypeEnumV2;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * 分账
 */
@Setter
@Getter
public class UserPayLedgerAccountResultQueryPayGwRequest extends BasePayGwRequest {

    /**
     * 和渠道方交互参数
     */
    private ThirdChannelForm thirdChannelForm;

    @Getter
    @Setter
    public static class ThirdChannelForm {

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

        private List<TransShareLog> transShareLogList;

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

    /**
     * 分账交易信息
     */
    @Setter
    @Getter
    public static class TransShareLog {

        private String memberId;

        private Date merchDate;

        private String merchSerial;

        private String shareMemberId;

        private Integer shareAmount;

        private ApplyThirdPartyResult applyThirdPartyResult;
    }

    /**
     * 扩展参数
     */
    @Data
    public static class ApplyThirdPartyResult {

        /**
         * 支付渠道分账流水号
         */
        private String thirdPartySerial;

        /**
         * 当前分账交易对应的代扣交易流水号
         */
        private String userPayThirdPartySerial;

    }

    /**
     * 构建代扣结果查询请求
     *
     * @param thirdPartyChannel
     * @param thirdChannelForm
     * @return
     */
    public static UserPayLedgerAccountResultQueryPayGwRequest buildUserPayQueryPayGwRequest(ThirdPartyChannel thirdPartyChannel, UserPayLedgerAccountResultQueryPayGwRequest.ThirdChannelForm thirdChannelForm) {
        UserPayLedgerAccountResultQueryPayGwRequest userPayQueryPayGwRequest = new UserPayLedgerAccountResultQueryPayGwRequest();

        userPayQueryPayGwRequest.setBizTypeEnumV2(BizTypeEnumV2.WITHHOLD_QUERY);
        userPayQueryPayGwRequest.setThirdPartyChannel(thirdPartyChannel);
        userPayQueryPayGwRequest.setThirdChannelForm(thirdChannelForm);

        return userPayQueryPayGwRequest;
    }
}
