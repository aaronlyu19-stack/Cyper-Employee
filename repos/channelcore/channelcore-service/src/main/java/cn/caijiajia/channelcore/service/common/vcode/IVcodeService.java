package cn.caijiajia.channelcore.service.common.vcode;

import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.enums.VcodeTemplateEnum;

public interface IVcodeService {

    String sendCode(String mobile, VcodeTemplateEnum vcodeTemplate, String identifier);

    /**
     * 发送短信验证码
     * 给验证码seqNo增加VCODE_前缀
     *
     * @param mobile        手机号
     * @param vcodeTemplate vcode模版
     * @param identifier    默认Meta.SmsType.SMS
     * @return
     */
    String sendCodeV2(String mobile, VcodeTemplateEnum vcodeTemplate, String identifier, String bindCardID);

    boolean verifyCode(String code, String mobile, String identifier);

    /**
     * 验证短信验证码
     * 将验证码seqNo的VCODE_前缀截取
     *
     * @param code       验证码seqNo
     * @param mobile     手机号
     * @param identifier vcode模版
     * @return
     */
    boolean verifyCodeV2(String code, String mobile, String identifier);

    /**
     * 验证短信验证码
     * 将验证码seqNo的VCODE_前缀截取
     *
     * @param verifyCode 验证码
     * @param mobile     手机号
     * @param seqNo      验证码seqNo
     * @return boolean
     */
    boolean verifyCodeV3(String verifyCode, String mobile, String seqNo);

    void saveSeqNo(String mobile, String seqNo, String identifier);

    void saveSeqNo(String mobile, String seqNo, String identifier, String bindCardID, String channel);

    Vcode getLastSeqNo(String mobile, String identifier);

    /**
     * <strong> 获取最新一条短信记录 </strong>
     *
     * @param seqNo      短信序列号
     * @param identifier 枚举值
     * @param channel    渠道
     * @return
     */
    Vcode getLastVcode(String seqNo, String identifier, String channel);

    Vcode findLastVcodeByMobile(String mobile, String identifier, String channel);

    void updateCheckPassById(Integer id, Boolean checkPass);
}
