package cn.caijiajia.channelcoreapi.integration.vcode;

import cn.caijiajia.channelcoreapi.constants.card.VcodeTemplateEnum;
import cn.caijiajia.channelcoreapi.integration.IDelegator;

/**
 * 动码相关接口
 *
 * @author 黄士民
 * @date 2025/1/26 15:31
 */
public interface IVCodeDelegator extends IDelegator {

    /**
     * 发送动码
     *
     * @param mobile        手机号
     * @param vcodeTemplate 动码模版
     * @param smsType       动码类型
     * @return seqNo
     */
    String sendVCode(String mobile, VcodeTemplateEnum vcodeTemplate, String smsType);

    /**
     * 验证动码
     *
     * @param code    动码
     * @param mobile  手机号
     * @param smsType 动码类型
     */
    void verifyVCode(String code, String mobile, String smsType);
}
