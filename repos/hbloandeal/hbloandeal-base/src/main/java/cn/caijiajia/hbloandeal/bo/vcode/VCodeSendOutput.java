package cn.caijiajia.hbloandeal.bo.vcode;

import lombok.*;

/**
 * @author liMingLiang
 * @date 2018/11/9
 * @description
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VCodeSendOutput {

    /**
     * 是否需要验证动码<br/>
     * 若该值为 false，则不需要进行动码验证<br/>
     * NOT NULL
     */
    private boolean needVerifyCode;

    /**
     * 是否使用之前的接口验证动码<br/>
     * 若该值为 true，则使用之前的接口验证动码，否则使用新接口验证动码<br/>
     */
    private Boolean needLegacyVerify;

    /**
     * 动码 token<br/>
     * 需要验证动码时 NOT NULL
     */
    private String seqNo;

    /**
     * 话术提示
     */
    private String tip;

    /**
     * 是否可以使用语音验证码
     */
    private boolean showVoiceOpt;

    /**
     * 动码发送手机号
     */
    private String mobile;

    /**
     * 错误信息
     */
    private String errorMsg;

    /**
     * 更换手机号是否显示，借款环节
     */

    private Boolean changeMobile;

    /**
     * 设置默认卡场景判断当前卡是否支持设置默认卡时返回
     */
    private Boolean notSupportSetDefaultCard;
}
