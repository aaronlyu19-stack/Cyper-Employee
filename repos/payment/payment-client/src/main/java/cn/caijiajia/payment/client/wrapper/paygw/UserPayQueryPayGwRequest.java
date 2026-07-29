package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.common.constant.BizTypeEnumV2;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.Getter;
import lombok.Setter;

/**
 * 代扣结果查询请求
 *
 * @date 2021-09-17 20:20
 */
@Setter
@Getter
public class UserPayQueryPayGwRequest extends BasePayGwRequest {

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
         * 商户号
         */
        private String merchId;

        /**
         * 使用渠道：支付宝
         */
        private String thirdPartyAppId;
        
    }

    /**
     * 构建代扣结果查询请求
     *
     * @param thirdPartyChannel
     * @param thirdChannelForm
     * @return
     */
    public static UserPayQueryPayGwRequest buildUserPayQueryPayGwRequest(ThirdPartyChannel thirdPartyChannel, UserPayQueryPayGwRequest.ThirdChannelForm thirdChannelForm) {
        UserPayQueryPayGwRequest userPayQueryPayGwRequest = new UserPayQueryPayGwRequest();

        userPayQueryPayGwRequest.setBizTypeEnumV2(BizTypeEnumV2.WITHHOLD_QUERY);
        userPayQueryPayGwRequest.setThirdPartyChannel(thirdPartyChannel);
        userPayQueryPayGwRequest.setThirdChannelForm(thirdChannelForm);

        return userPayQueryPayGwRequest;
    }
}
