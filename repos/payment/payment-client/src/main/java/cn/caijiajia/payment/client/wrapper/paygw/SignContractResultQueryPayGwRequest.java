package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.Setter;

/**
 * 协议签约结果查询请求
 */
@Setter
@Getter
public class SignContractResultQueryPayGwRequest extends BasePayGwRequest {

    /**
     * 签约数据
     */
    public static final String EXTEND_KEY_SIGN_CONTRACT_INFO = "signContractInfo";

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
         * 请求扩展参数
         */
        private JSONObject extend;

    }

    /**
     * 构建代扣结果查询请求
     *
     * @param thirdPartyChannel
     * @param thirdChannelForm
     * @return
     */
    public static SignContractResultQueryPayGwRequest buildUserPayQueryPayGwRequest(ThirdPartyChannel thirdPartyChannel, String appId, String interfaceId, SignContractResultQueryPayGwRequest.ThirdChannelForm thirdChannelForm) {
        SignContractResultQueryPayGwRequest userPayQueryPayGwRequest = new SignContractResultQueryPayGwRequest();

        userPayQueryPayGwRequest.setThirdPartyChannel(thirdPartyChannel);
        userPayQueryPayGwRequest.setAppId(appId);
        userPayQueryPayGwRequest.setInterfaceId(interfaceId);
        userPayQueryPayGwRequest.setThirdChannelForm(thirdChannelForm);

        return userPayQueryPayGwRequest;
    }
}
