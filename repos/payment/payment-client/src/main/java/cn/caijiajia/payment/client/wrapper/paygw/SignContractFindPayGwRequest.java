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
public class SignContractFindPayGwRequest extends BasePayGwRequest {

    /**
     * 和渠道方交互参数
     */
    private ThirdChannelForm thirdChannelForm;

    @Getter
    @Setter
    public static class ThirdChannelForm {

        /**
         * 商户号
         */
        private String merchId;

        /**
         * 请求扩展参数
         */
        private JSONObject extend;

        /**
         * 用户信息
         */
        private UserInfo userInfo;

        /**
         * 银行卡信息
         */
        private CardInfo cardInfo;
    }

    /**
     * 用户信息
     */
    @Setter
    @Getter
    public static class UserInfo {

        /**
         * 用户姓名
         */
        private String name;

        /**
         * 证件号
         */
        private String certificateNo;

    }

    /**
     * 银行卡信息
     */
    @Setter
    @Getter
    public static class CardInfo {

        /**
         * 卡号
         */
        private String cardNo;

        /**
         * 手机号
         */
        private String mobile;

    }

    /**
     * 构建代扣结果查询请求
     *
     * @param thirdPartyChannel
     * @param thirdChannelForm
     * @return
     */
    public static SignContractFindPayGwRequest buildUserPayQueryPayGwRequest(ThirdPartyChannel thirdPartyChannel, String appId, String interfaceId, SignContractFindPayGwRequest.ThirdChannelForm thirdChannelForm) {
        SignContractFindPayGwRequest signContractFindPayGwRequest = new SignContractFindPayGwRequest();

        signContractFindPayGwRequest.setThirdPartyChannel(thirdPartyChannel);
        signContractFindPayGwRequest.setAppId(appId);
        signContractFindPayGwRequest.setInterfaceId(interfaceId);
        signContractFindPayGwRequest.setThirdChannelForm(thirdChannelForm);

        return signContractFindPayGwRequest;
    }

}
