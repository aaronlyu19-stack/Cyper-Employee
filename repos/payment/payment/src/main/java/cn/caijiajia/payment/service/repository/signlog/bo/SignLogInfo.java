package cn.caijiajia.payment.service.repository.signlog.bo;

import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.service.paychannel.yqb.bo.resp.YqbSignApplyResp;
import cn.caijiajia.payment.service.paychannel.yqb.bo.resp.YqbSignSmsResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019-01-15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignLogInfo {
    /**
     * 主键
     */
    private Long id;

    /**
     * 外部流水号
     */
    private String transSerialNo;

    /**
     * 内部流水号
     */
    private String transId;

    private String uid;
    /**
     * 用户姓名
     */
    private String name;
    /**
     * 手机号码
     */
    private String mobile;

    private String certificateNo;

    private String cardType;
    /**
     * 身份证号
     */
    private String cardNo;

    private String bizCode;

    private String merchId;
    /**
     * 支付渠道
     */
    private CreditCardPayChannel thirdPartyChannel;

    private ThirdPartyChannelInfo thirdPartyChannelInfo;
    /**
     * 状态
     */
    private TransResultStatus status;

    private String statusOriginal;

    private String bankInfo;

    private String bankName;

    public ThirdPartyChannelInfo fetchThirdPartyChannelInfo() {
        if (thirdPartyChannelInfo == null) {
            thirdPartyChannelInfo = new ThirdPartyChannelInfo();
            thirdPartyChannelInfo.fetchSignInfo();
        }
        return thirdPartyChannelInfo;
    }

    @Data
    public static class ThirdPartyChannelInfo {
        private YqbSignApplyResp signCardApplyResp;
        private YqbSignSmsResp signCardSmsResp;
        private SignInfo signInfo;

        public SignInfo fetchSignInfo() {
            if (signInfo == null) {
                signInfo = new SignInfo();
            }
            return signInfo;
        }

    }

    @Data
    public static class SignInfo {
        /**
         * 是否需要验动码
         */
        private Boolean verifyVcode;
        /**
         * 平安付cardId
         */
        private String bankCardId;
        /**
         * 动码token
         */
        private String traceNo;
        /**
         * 动码
         */
        private String vcode;
    }
}
