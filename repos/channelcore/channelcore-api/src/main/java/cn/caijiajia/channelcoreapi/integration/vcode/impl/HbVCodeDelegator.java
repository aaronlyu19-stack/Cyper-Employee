package cn.caijiajia.channelcoreapi.integration.vcode.impl;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.constants.card.VcodeTemplateEnum;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.vcode.IVCodeDelegator;
import cn.caijiajia.vcode.common.req.SendVCodeReq;
import cn.caijiajia.vcode.common.req.VerifyVCodeReq;
import cn.caijiajia.vcode.feignclient.VcodeFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * 调用vode委托类
 *
 * @author 黄士民
 * @date 2025/1/26 15:32
 */
@Component
public class HbVCodeDelegator extends BaseHbDelegator implements IVCodeDelegator {

    @Autowired
    private VcodeFeignClient vcodeFeignClient;

    @Override
    protected String callError() {
        return CallError.CALL_VCODE_ERROR.getMsg();
    }

    /**
     * 发送短信验证码
     * 给验证码seqNo增加VCODE_前缀
     *
     * @param mobile        手机号
     * @param vcodeTemplate vcode模版
     * @param smsType       默认Meta.SmsType.SMS
     */
    @Override
    public String sendVCode(String mobile, VcodeTemplateEnum vcodeTemplate, String smsType) {
        return apply(() -> {
            Integer type = vcodeTemplate == null ? VcodeTemplateEnum.COMMON.getTemplateId() : vcodeTemplate.getTemplateId();
            Map<String, Object> resultMap = vcodeFeignClient.sendVCode(SendVCodeReq.builder().mobile(mobile).type(type).smsType(smsType).build());
            Object seqNoObj = resultMap.get("seqNo");
            return Objects.isNull(seqNoObj) ? null : seqNoObj.toString();
        });
    }

    @Override
    public void verifyVCode(String code, String mobile, String seqNo) {
        apply(() -> vcodeFeignClient.verifyVCode(VerifyVCodeReq.builder().mobile(mobile).vcode(code).seqNo(seqNo).build()));
    }
}
