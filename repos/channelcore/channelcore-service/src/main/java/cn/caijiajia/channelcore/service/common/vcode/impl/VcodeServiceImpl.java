package cn.caijiajia.channelcore.service.common.vcode.impl;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.VcodeWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.VcodeTemplateEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.vcode.VcodeDelegator;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.consts.VcodePreFix;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.vcode.common.req.SendVCodeReq;
import cn.caijiajia.vcode.common.req.VerifyVCodeReq;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

@Service
public class VcodeServiceImpl implements IVcodeService {
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    @Resource
    private VcodeDelegator vcodeDelegator;
    @Resource
    private VcodeWrapMapper vcodeWrapMapper;

    /**
     * 发送短信验证码
     */
    @Override
    public String sendCode(String mobile, VcodeTemplateEnum vcodeTemplate, String identifier) {
        if (vcodeTemplate == null) {
            vcodeTemplate = VcodeTemplateEnum.COMMON;
        }


        Map<String, Object> result = vcodeDelegator.sendVCode(SendVCodeReq.builder().mobile(mobile).type(vcodeTemplate.getTemplateId()).smsType(identifier).build());
        String seqNo = (String) result.get("seqNo");
        saveSeqNo(mobile, seqNo, identifier);
        return seqNo;
    }

    @Override
    public boolean verifyCode(String code, String mobile, String identifier) {
        if (StringUtils.isBlank(code)) {
            return false;
        }
        try {
            String seqNo = getSeqNo(mobile, identifier);
            if(StringUtils.isBlank(seqNo)){
               return false;
            }
            vcodeDelegator.verifyVCode(VerifyVCodeReq.builder().mobile(mobile).seqNo(seqNo).vcode(code).build());
            return true;
        } catch (Exception e) {
            logger.warn("短信验证码验证出错, mobile:" + mobile + ", code:" + code, e);
            return false;
        }
    }

    /**
     * 发送短信验证码
     * 给验证码seqNo增加VCODE_前缀
     *
     * @param mobile        手机号
     * @param vcodeTemplate vcode模版
     * @param identifier    默认Meta.SmsType.SMS
     * @return
     */
    @Override
    public String sendCodeV2(String mobile, VcodeTemplateEnum vcodeTemplate, String identifier, String bindCardId) {
        if (vcodeTemplate == null) {
            vcodeTemplate = VcodeTemplateEnum.COMMON;
        }
        Map<String, Object> result = vcodeDelegator.sendVCode(SendVCodeReq.builder().mobile(mobile).type(vcodeTemplate.getTemplateId()).smsType(identifier).build());
        Object seqNoObj = result.get("seqNo");
        PreconditionUtil.checkArgument(seqNoObj != null, () -> new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode(), "动码序列号为空"));
        String seqNo = VcodePreFix.VCODE.getPrefix() + seqNoObj;
        saveSeqNo(mobile, seqNo, vcodeTemplate.name(), bindCardId);
        return seqNo;
    }

    /**
     * 验证短信验证码
     * 将验证码seqNo的VCODE_前缀截取
     *
     * @param code       验证码seqNo
     * @param mobile     手机号
     * @param identifier vcode模版
     * @return
     */
    @Override
    public boolean verifyCodeV2(String code, String mobile, String identifier) {
        if (StringUtils.isBlank(code)) {
            return false;
        }
        try {
            String seqNo = getSeqNo(mobile, identifier);
            seqNo = StringUtils.removeStart(seqNo, VcodePreFix.VCODE.getPrefix());
            vcodeDelegator.verifyVCode(VerifyVCodeReq.builder().mobile(mobile).seqNo(seqNo).vcode(code).build());
            return true;
        } catch (Exception e) {
            logger.warn("短信验证码验证出错, mobile:" + mobile + ", code:" + code, e);
            return false;
        }
    }

    @Override
    public boolean verifyCodeV3(String verifyCode, String mobile, String seqNo) {
        if (StringUtils.isBlank(verifyCode)) {
            return false;
        }
        try {
            seqNo = StringUtils.removeStart(seqNo, VcodePreFix.VCODE.getPrefix());
            vcodeDelegator.verifyVCode(VerifyVCodeReq.builder().mobile(mobile).seqNo(seqNo).vcode(verifyCode).build());
            return true;
        } catch (Exception e) {
            logger.warn("短信验证码验证出错, mobile:" + mobile + ", code:" + verifyCode, e);
            return false;
        }
    }

    @Override
    public void saveSeqNo(String mobile, String seqNo, String identifier) {
        this.saveSeqNo(mobile, seqNo, identifier, null, HttpReqContextLocal.getChannel());
    }

    private void saveSeqNo(String mobile, String seqNo, String identifier, String bindCardId) {
        this.saveSeqNo(mobile, seqNo, identifier, bindCardId, HttpReqContextLocal.getChannel());
    }

    @Override
    public void saveSeqNo(String mobile, String seqNo, String identifier, String bindCardID, String channel) {
        Vcode vcode = new Vcode();
        vcode.setIdentifier(identifier);
        vcode.setMobile(mobile);
        vcode.setChannel(channel);
        vcode.setSeqNo(seqNo);
        vcode.setBindCardId(bindCardID);
        vcodeWrapMapper.insertSelective(vcode);
    }

    private String getSeqNo(String mobile, String identifier) {
        Vcode vcode = vcodeWrapMapper.selectByMobile(mobile, identifier);
        if (vcode == null) {
            logger.warn("获取验证码序列号失败："
                    + "mobile:" + mobile + ",identifier:" + identifier);
            return null;
        }
        return vcode.getSeqNo();
    }

    @Override
    public Vcode getLastSeqNo(String mobile, String identifier) {
        Vcode vcode = vcodeWrapMapper.selectByMobile(mobile, identifier);
        if (vcode == null) {
            logger.info("获取验证码序列号失败 mobile:{} , identifier:{}", mobile, identifier);
            return null;
        }
        return vcode;
    }

    @Override
    public Vcode getLastVcode(String seqNo, String identifier, String channel) {
        Vcode vcode = vcodeWrapMapper.findOneBySeqAndIdenAndChannOrdCreat(seqNo, identifier, channel);
        if (vcode == null) {
            logger.info("获取验证码序列号失败  seqNo:{} , identifier:{} , channel:{}", seqNo, identifier, channel);
            return null;
        }
        return vcode;
    }

    @Override
    public Vcode findLastVcodeByMobile(String mobile, String identifier, String channel) {
        Vcode vcode = vcodeWrapMapper.findOneByMobilAndIdNoAndChannelOrdCreat(mobile, identifier, channel);
        if (vcode == null) {
            logger.info("获取验证码序列号失败  mobile:{} , identifier:{} , channel:{}", mobile, identifier, channel);
            return null;
        }
        return vcode;
    }

    @Override
    public void updateCheckPassById(Integer id, Boolean checkPass) {
        vcodeWrapMapper.updateCheckPassById(id, checkPass);
    }
}
