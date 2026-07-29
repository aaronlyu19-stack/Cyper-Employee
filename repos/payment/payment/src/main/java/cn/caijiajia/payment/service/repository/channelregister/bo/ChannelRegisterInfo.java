package cn.caijiajia.payment.service.repository.channelregister.bo;

import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.service.paychannel.yqb.bo.resp.YqbSignUpResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author liMingLiang
 * @date 2019-01-15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChannelRegisterInfo {

    @NotBlank(message = "uid 不能为空")
    private String uid;

    /**
     * 支付渠道
     */
    @NotNull(message = "thirdPartyChannel 不能为空")
    private CreditCardPayChannel thirdPartyChannel;

    /**
     * 状态
     */
    @NotNull(message = "status 不能为空")
    private TransResultStatus status;

    private String transCode;

    private String transMessage;
    /**
     * 扩展信息
     */
    private ExtraInfo extraInfo;

    /**
     * 第三方支付渠道关联用户Id
     */
    private String channelUserId;

    public ExtraInfo fetchExtraInfo() {
        if (extraInfo == null) {
            extraInfo = new ExtraInfo();
        }
        return extraInfo;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExtraInfo {
        YqbSignUpResp signUpResp;
    }
}
